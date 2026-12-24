
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hospital.dto.AuthRequest;
import com.hospital.dto.AuthResponse;
import com.hospital.dto.RegisterRequest;
import com.hospital.entity.Role;
import com.hospital.entity.User;
import com.hospital.repository.UserRepository;
import com.hospital.security.CustomUserDetails;
import com.hospital.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    // Test 1: Register successfully
    @Test
    void testRegisterSuccessfully() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test Patient");
        request.setEmail("testpatient@gmail.com");
        request.setPassword("Patient@123");

        when(userRepository.existsByEmail("testpatient@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Patient@123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any(CustomUserDetails.class)))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(request);

        assertNotNull(response);

        verify(userRepository).save(any(User.class));
        verify(passwordEncoder).encode("Patient@123");
        verify(jwtService).generateToken(any(CustomUserDetails.class));
    }

    // Test 2: Verify public registration assigns PATIENT role
    @Test
    void testRegisterAssignsPatientRole() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test Patient");
        request.setEmail("patient@gmail.com");
        request.setPassword("Patient@123");

        when(userRepository.existsByEmail("patient@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Patient@123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any(CustomUserDetails.class)))
                .thenReturn("test-jwt-token");

        authService.register(request);

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals(Role.PATIENT, savedUser.getRole());
        assertEquals("encodedPassword", savedUser.getPassword());
    }

    // Test 3: Registration with duplicate email
    @Test
    void testRegisterWithDuplicateEmail() {

        RegisterRequest request = new RegisterRequest();
        request.setName("Test Patient");
        request.setEmail("existing@gmail.com");
        request.setPassword("Patient@123");

        when(userRepository.existsByEmail("existing@gmail.com"))
                .thenReturn(true);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.register(request)
        );

        assertEquals("Email already registered", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    // Test 4: Login successfully
    @Test
    void testLoginSuccessfully() {

        AuthRequest request = new AuthRequest();
        request.setEmail("patient@gmail.com");
        request.setPassword("Patient@123");

        User user = new User();
        user.setName("Test Patient");
        user.setEmail("patient@gmail.com");
        user.setPassword("encodedPassword");
        user.setRole(Role.PATIENT);

        when(userRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(any(CustomUserDetails.class)))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(request);

        assertNotNull(response);

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );

        verify(jwtService).generateToken(any(CustomUserDetails.class));
    }

    // Test 5: Login when user is not found
    @Test
    void testLoginWhenUserNotFound() {

        AuthRequest request = new AuthRequest();
        request.setEmail("unknown@gmail.com");
        request.setPassword("Password@123");

        when(userRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> authService.login(request)
        );

        assertEquals("User not found", exception.getMessage());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class)
        );
    }

    // Test 6: Verify login uses the supplied credentials
    @Test
    void testLoginAuthenticatesCredentials() {

        AuthRequest request = new AuthRequest();
        request.setEmail("patient@gmail.com");
        request.setPassword("Patient@123");

        User user = new User();
        user.setEmail("patient@gmail.com");
        user.setRole(Role.PATIENT);

        when(userRepository.findByEmail("patient@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(any(CustomUserDetails.class)))
                .thenReturn("test-jwt-token");

        authService.login(request);

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(
                        UsernamePasswordAuthenticationToken.class
                );

        verify(authenticationManager).authenticate(captor.capture());

        UsernamePasswordAuthenticationToken token = captor.getValue();

        assertEquals("patient@gmail.com", token.getPrincipal());
        assertEquals("Patient@123", token.getCredentials());
    }
}
