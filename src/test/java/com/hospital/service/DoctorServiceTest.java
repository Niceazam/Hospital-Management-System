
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

import com.hospital.entity.Doctor;
import com.hospital.repository.DoctorRepository;

@ExtendWith(MockitoExtension.class)
public class DoctorServiceTest {

    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorService doctorService;

    @Test
    void testSaveDoctor() {

        Doctor doctor = new Doctor();

        when(doctorRepository.save(doctor)).thenReturn(doctor);

        Doctor result = doctorService.saveDoctor(doctor);

        assertSame(doctor, result);

        verify(doctorRepository).save(doctor);
    }

    @Test
    void testGetAllDoctors() {

        Doctor doctor = new Doctor();

        when(doctorRepository.findAll()).thenReturn(List.of(doctor));

        List<Doctor> result = doctorService.getAllDoctors();

        assertEquals(1, result.size());

        verify(doctorRepository).findAll();
    }

    @Test
    void testSearchDoctorsBySpecialization() {

        Doctor doctor = new Doctor();

        when(doctorRepository
                .findBySpecializationContainingIgnoreCase("Cardiology"))
                .thenReturn(List.of(doctor));

        List<Doctor> result =
                doctorService.searchDoctorsBySpecialization("Cardiology");

        assertEquals(1, result.size());

        verify(doctorRepository)
                .findBySpecializationContainingIgnoreCase("Cardiology");
    }
}
