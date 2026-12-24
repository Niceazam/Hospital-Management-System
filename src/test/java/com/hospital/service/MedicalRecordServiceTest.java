
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Patient;
import com.hospital.exception.MedicalRecordNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.MedicalRecordRepository;
import com.hospital.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    // Admin authentication helper
    private Authentication adminAuthentication() {
        return new UsernamePasswordAuthenticationToken(
                "admin@hospital.com",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    // Test 1: Create medical record successfully
    @Test
    void testCreateMedicalRecord() {

        Authentication authentication = adminAuthentication();

        Patient patient = new Patient();
        patient.setId(1L);

        MedicalRecordRequest request = new MedicalRecordRequest();
        request.setPatientId(1L);

        MedicalRecord savedRecord = new MedicalRecord();
        savedRecord.setId(1L);
        savedRecord.setPatient(patient);

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(medicalRecordRepository.save(any(MedicalRecord.class)))
                .thenReturn(savedRecord);

        when(medicalRecordRepository.findByIdWithPatient(1L))
                .thenReturn(Optional.of(savedRecord));

        MedicalRecord result =
                medicalRecordService.createMedicalRecord(
                        request, authentication);

        assertNotNull(result);
        assertEquals(1L, result.getId());

        verify(medicalRecordRepository).save(any(MedicalRecord.class));
    }

    // Test 2: Patient not found
    @Test
    void testCreateMedicalRecordPatientNotFound() {

        Authentication authentication = adminAuthentication();

        MedicalRecordRequest request = new MedicalRecordRequest();
        request.setPatientId(99L);

        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            medicalRecordService.createMedicalRecord(
                    request, authentication);
        });

        verify(medicalRecordRepository, never())
                .save(any(MedicalRecord.class));
    }

    // Test 3: Get all medical records
    @Test
    void testGetAllMedicalRecords() {

        MedicalRecord record = new MedicalRecord();

        when(medicalRecordRepository.findAllWithPatient())
                .thenReturn(List.of(record));

        List<MedicalRecord> result =
                medicalRecordService.getAllMedicalRecords();

        assertEquals(1, result.size());

        verify(medicalRecordRepository).findAllWithPatient();
    }

    // Test 4: Get medical record by ID
    @Test
    void testGetMedicalRecordByID() {

        Authentication authentication = adminAuthentication();

        Patient patient = new Patient();
        patient.setId(1L);

        MedicalRecord record = new MedicalRecord();
        record.setId(1L);
        record.setPatient(patient);

        when(medicalRecordRepository.findByIdWithPatient(1L))
                .thenReturn(Optional.of(record));

        MedicalRecord result =
                medicalRecordService.getMedicalRecordByIdForUser(
                        1L, authentication);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    // Test 5: Medical record not found
    @Test
    void testGetMedicalRecordByIDNotFound() {

        Authentication authentication = adminAuthentication();

        when(medicalRecordRepository.findByIdWithPatient(99L))
                .thenReturn(Optional.empty());

        assertThrows(MedicalRecordNotFoundException.class, () -> {
            medicalRecordService.getMedicalRecordByIdForUser(
                    99L, authentication);
        });
    }

    // Test 6: Delete medical record
    @Test
    void testDeleteMedicalRecord() {

        MedicalRecord record = new MedicalRecord();

        when(medicalRecordRepository.findByIdWithPatient(1L))
                .thenReturn(Optional.of(record));

        medicalRecordService.deleteMedicalRecord(1L);

        verify(medicalRecordRepository).delete(record);
    }
}
