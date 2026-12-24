
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.hospital.dto.PrescriptionRequest;
import com.hospital.entity.Prescription;
import com.hospital.entity.Patient;
import com.hospital.entity.Doctor;
import com.hospital.exception.PrescriptionNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.AppointmentRepository;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceTest {

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private PrescriptionService prescriptionService;

    // Admin authentication
    private Authentication adminAuthentication() {

        return new UsernamePasswordAuthenticationToken(
                "admin@hospital.com",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    // Test 1: Create prescription successfully
    @Test
    void testCreatePrescription() {

        Patient patient = new Patient();
        patient.setId(1L);

        Doctor doctor = new Doctor();
        doctor.setId(2L);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setPatientId(1L);
        request.setDoctorId(2L);

        Prescription savedPrescription = new Prescription();
        savedPrescription.setId(1L);

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(2L))
                .thenReturn(Optional.of(doctor));

        when(prescriptionRepository.save(any(Prescription.class)))
                .thenReturn(savedPrescription);

        when(prescriptionRepository.findByIdWithPatientAndDoctor(1L))
                .thenReturn(Optional.of(savedPrescription));

        Prescription result = prescriptionService.createPrescription(
                request, adminAuthentication());

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(prescriptionRepository)
                .save(any(Prescription.class));
    }

    // Test 2: Patient not found
    @Test
    void testCreatePrescriptionPatientNotFound() {

        PrescriptionRequest request = new PrescriptionRequest();
        request.setPatientId(99L);

        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            prescriptionService.createPrescription(
                    request, adminAuthentication());
        });

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    // Test 3: Doctor not found
    @Test
    void testCreatePrescriptionDoctorNotFound() {

        Patient patient = new Patient();
        patient.setId(1L);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setPatientId(1L);
        request.setDoctorId(99L);

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(DoctorNotFoundException.class, () -> {
            prescriptionService.createPrescription(
                    request, adminAuthentication());
        });

        verify(prescriptionRepository, never())
                .save(any(Prescription.class));
    }

    // Test 4: Get all prescriptions
    @Test
    void testGetAllPrescriptions() {

        Prescription prescription = new Prescription();

        when(prescriptionRepository.findAllWithPatientAndDoctor())
                .thenReturn(List.of(prescription));

        List<Prescription> result =
                prescriptionService.getAllPrescriptions();

        assertEquals(1, result.size());

        verify(prescriptionRepository)
                .findAllWithPatientAndDoctor();
    }

    // Test 5: Get prescription by ID
    @Test
    void testGetPrescriptionById() {

        Prescription prescription = new Prescription();

        when(prescriptionRepository.findByIdWithPatientAndDoctor(1L))
                .thenReturn(Optional.of(prescription));

        Prescription result =
                prescriptionService.getPrescriptionByIdForUser(
                        1L, adminAuthentication());

        assertNotNull(result);
        assertEquals(prescription, result);
    }

    // Test 6: Prescription not found
    @Test
    void testGetPrescriptionByIdNotFound() {

        when(prescriptionRepository.findByIdWithPatientAndDoctor(99L))
                .thenReturn(Optional.empty());

        assertThrows(PrescriptionNotFoundException.class, () -> {
            prescriptionService.getPrescriptionByIdForUser(
                    99L, adminAuthentication());
        });
    }
}
