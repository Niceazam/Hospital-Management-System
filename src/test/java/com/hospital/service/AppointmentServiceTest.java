
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.exception.AppointmentConflictException;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AppointmentService appointmentService;

    // Test 1: Successful appointment booking
    @Test
    void testBookAppointmentSuccessfully() {

        Patient patient = new Patient();
        patient.setId(1L);
        patient.setName("Test Patient");
        patient.setEmail("test@gmail.com");

        Doctor doctor = new Doctor();
        doctor.setId(2L);
        doctor.setName("Dr. Rahul Sharma");

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);
        request.setAppointmentDate("2027-01-15");
        request.setAppointmentTime("10:30");
        request.setReason("General Checkup");
        request.setStatus("BOOKED");

        when(patientRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(2L))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.existsActiveDoctorAppointment(
                2L, "2027-01-15", "10:30"))
                .thenReturn(false);

        when(appointmentRepository.existsActivePatientAppointment(
                1L, "2027-01-15", "10:30"))
                .thenReturn(false);

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Appointment result = appointmentService.bookAppointment(
                request, "test@gmail.com");

        assertNotNull(result);
        assertEquals("BOOKED", result.getStatus());
        assertEquals("2027-01-15", result.getAppointmentDate());
        assertEquals("10:30", result.getAppointmentTime());

        verify(appointmentRepository).save(any(Appointment.class));

        verify(emailService).sendAppointmentConfirmation(
                "test@gmail.com",
                "Test Patient",
                "Dr. Rahul Sharma",
                "2027-01-15",
                "10:30");
    }

    // Test 2: Doctor already booked
    @Test
    void testBookAppointmentWhenDoctorAlreadyBooked() {

        Patient patient = new Patient();
        patient.setId(1L);

        Doctor doctor = new Doctor();
        doctor.setId(2L);

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);
        request.setAppointmentDate("2027-01-15");
        request.setAppointmentTime("10:30");

        when(patientRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(2L))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.existsActiveDoctorAppointment(
                2L, "2027-01-15", "10:30"))
                .thenReturn(true);

        assertThrows(AppointmentConflictException.class, () -> {
            appointmentService.bookAppointment(request, "test@gmail.com");
        });

        verify(appointmentRepository, never()).save(any(Appointment.class));
        verifyNoInteractions(emailService);
    }

    // Test 3: Patient already has an appointment
    @Test
    void testBookAppointmentWhenPatientAlreadyBooked() {

        Patient patient = new Patient();
        patient.setId(1L);

        Doctor doctor = new Doctor();
        doctor.setId(2L);

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);
        request.setAppointmentDate("2027-01-15");
        request.setAppointmentTime("10:30");

        when(patientRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(2L))
                .thenReturn(Optional.of(doctor));

        when(appointmentRepository.existsActiveDoctorAppointment(
                2L, "2027-01-15", "10:30"))
                .thenReturn(false);

        when(appointmentRepository.existsActivePatientAppointment(
                1L, "2027-01-15", "10:30"))
                .thenReturn(true);

        assertThrows(AppointmentConflictException.class, () -> {
            appointmentService.bookAppointment(request, "test@gmail.com");
        });

        verify(appointmentRepository, never()).save(any(Appointment.class));
        verifyNoInteractions(emailService);
    }

    // Test 4: Patient profile not found
    @Test
    void testBookAppointmentWhenPatientNotFound() {

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(2L);

        when(patientRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            appointmentService.bookAppointment(request, "unknown@gmail.com");
        });

        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    // Test 5: Doctor not found
    @Test
    void testBookAppointmentWhenDoctorNotFound() {

        Patient patient = new Patient();
        patient.setId(1L);

        AppointmentRequest request = new AppointmentRequest();
        request.setDoctorId(99L);

        when(patientRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(DoctorNotFoundException.class, () -> {
            appointmentService.bookAppointment(request, "test@gmail.com");
        });

        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
}
