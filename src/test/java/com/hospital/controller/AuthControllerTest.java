
package com.hospital.controller;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import com.hospital.security.JwtAuthenticationFilter;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hospital.dto.AuthResponse;
import com.hospital.entity.Role;
import com.hospital.service.AuthService;

@WebMvcTest(
	    controllers = AuthController.class,
	    excludeFilters = @ComponentScan.Filter(
	        type = FilterType.ASSIGNABLE_TYPE,
	        classes = JwtAuthenticationFilter.class
	    )
	)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    // Test 1: User Registration
    @Test
    void testRegister() throws Exception {

        AuthResponse response = new AuthResponse(
            "test-jwt-token",
            "Registration successful"
        );

        when(authService.register(any()))
            .thenReturn(response);

        String requestJson =
            "{"
            + "\"name\":\"Test Patient\","
            + "\"email\":\"testpatient@example.com\","
            + "\"password\":\"Test@12345\","
            + "\"role\":\"PATIENT\""
            + "}";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("test-jwt-token"))
            .andExpect(jsonPath("$.message").value("Registration successful"));

        verify(authService).register(any());
    }

    // Test 2: User Login
    @Test
    void testLogin() throws Exception {

        AuthResponse response = new AuthResponse(
            "test-jwt-token",
            "Login successful"
        );

        when(authService.login(any()))
            .thenReturn(response);

        String requestJson =
            "{"
            + "\"email\":\"testpatient@example.com\","
            + "\"password\":\"Test@12345\""
            + "}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("test-jwt-token"))
            .andExpect(jsonPath("$.message").value("Login successful"));

        verify(authService).login(any());
    }
}
