
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hospital.dto.DashboardResponse;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.BillingRepository;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.MedicalRecordRepository;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private BillingRepository billingRepository;

    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @InjectMocks
    private DashboardService dashboardService;

    // Test 1: Dashboard statistics successfully retrieved
    @Test
    void testGetDashboardStatistics() {

        when(patientRepository.count()).thenReturn(10L);
        when(doctorRepository.count()).thenReturn(5L);
        when(appointmentRepository.count()).thenReturn(20L);
        when(prescriptionRepository.count()).thenReturn(15L);
        when(medicalRecordRepository.count()).thenReturn(12L);

        when(billingRepository.getTotalRevenueByPaymentStatus("PAID"))
                .thenReturn(50000.0);

        when(billingRepository.countByPaymentStatusIgnoreCase("PENDING"))
                .thenReturn(3L);

        DashboardResponse response =
                dashboardService.getDashboardStatistics();

        assertNotNull(response);

        verify(patientRepository).count();
        verify(doctorRepository).count();
        verify(appointmentRepository).count();
        verify(prescriptionRepository).count();
        verify(medicalRecordRepository).count();

        verify(billingRepository)
                .getTotalRevenueByPaymentStatus("PAID");

        verify(billingRepository)
                .countByPaymentStatusIgnoreCase("PENDING");
    }

    // Test 2: Dashboard statistics when database has no records
    @Test
    void testGetDashboardStatisticsWithZeroValues() {

        when(patientRepository.count()).thenReturn(0L);
        when(doctorRepository.count()).thenReturn(0L);
        when(appointmentRepository.count()).thenReturn(0L);
        when(prescriptionRepository.count()).thenReturn(0L);
        when(medicalRecordRepository.count()).thenReturn(0L);

        when(billingRepository.getTotalRevenueByPaymentStatus("PAID"))
                .thenReturn(0.0);

        when(billingRepository.countByPaymentStatusIgnoreCase("PENDING"))
                .thenReturn(0L);

        DashboardResponse response =
                dashboardService.getDashboardStatistics();

        assertNotNull(response);
    }

    // Test 3: Verify pending and paid billing queries
    @Test
    void testDashboardBillingStatistics() {

        when(patientRepository.count()).thenReturn(1L);
        when(doctorRepository.count()).thenReturn(1L);
        when(appointmentRepository.count()).thenReturn(1L);
        when(prescriptionRepository.count()).thenReturn(1L);
        when(medicalRecordRepository.count()).thenReturn(1L);

        when(billingRepository.getTotalRevenueByPaymentStatus("PAID"))
                .thenReturn(25000.0);

        when(billingRepository.countByPaymentStatusIgnoreCase("PENDING"))
                .thenReturn(2L);

        dashboardService.getDashboardStatistics();

        verify(billingRepository, times(1))
                .getTotalRevenueByPaymentStatus("PAID");

        verify(billingRepository, times(1))
                .countByPaymentStatusIgnoreCase("PENDING");
    }
}
