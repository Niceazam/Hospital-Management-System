
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hospital.entity.Patient;
import com.hospital.repository.PatientRepository;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    @Test
    void testSavePatient() {

        Patient patient = new Patient();

        when(patientRepository.save(patient)).thenReturn(patient);

        Patient result = patientService.savePatient(patient);

        assertSame(patient, result);

        verify(patientRepository).save(patient);
    }

    @Test
    void testGetAllPatients() {

        Patient patient = new Patient();

        when(patientRepository.findAll()).thenReturn(List.of(patient));

        List<Patient> result = patientService.getAllPatients();

        assertEquals(1, result.size());

        verify(patientRepository).findAll();
    }

    @Test
    void testSearchPatientsByName() {

        Patient patient = new Patient();

        when(patientRepository.findByNameContainingIgnoreCase("Amit"))
                .thenReturn(List.of(patient));

        List<Patient> result = patientService.searchPatientsByName("Amit");

        assertEquals(1, result.size());

        verify(patientRepository).findByNameContainingIgnoreCase("Amit");
    }
}
