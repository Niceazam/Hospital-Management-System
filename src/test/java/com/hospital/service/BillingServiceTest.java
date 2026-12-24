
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

import com.hospital.entity.Billing;
import com.hospital.entity.Patient;
import com.hospital.repository.BillingRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.exception.BillingNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.dto.BillingRequest;

@ExtendWith(MockitoExtension.class)
public class BillingServiceTest {

    @Mock
    private BillingRepository billingRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private BillingService billingService;

    // Test 1: Save billing
    @Test
    void testSaveBilling() {

        Billing billing = new Billing();

        when(billingRepository.save(billing)).thenReturn(billing);

        Billing result = billingService.saveBilling(billing);

        assertNotNull(result);
        verify(billingRepository).save(billing);
    }

    // Test 2: Get all billings
    @Test
    void testGetAllBillings() {

        Billing billing = new Billing();

        when(billingRepository.findAllWithPatient())
                .thenReturn(List.of(billing));

        List<Billing> result = billingService.getAllBillings();

        assertEquals(1, result.size());
        verify(billingRepository).findAllWithPatient();
    }

    // Test 3: Get billing by ID
    @Test
    void testGetBillingById() {

        Billing billing = new Billing();

        when(billingRepository.findByIdWithPatient(1L))
                .thenReturn(Optional.of(billing));

        Billing result = billingService.getBillingById(1L);

        assertNotNull(result);
        assertEquals(billing, result);
    }

    // Test 4: Billing not found
    @Test
    void testGetBillingByIdNotFound() {

        when(billingRepository.findByIdWithPatient(99L))
                .thenReturn(Optional.empty());

        assertThrows(BillingNotFoundException.class, () -> {
            billingService.getBillingById(99L);
        });
    }

    // Test 5: Create billing successfully
    @Test
    void testCreateBilling() {

        Patient patient = new Patient();
        patient.setId(1L);

        BillingRequest request = new BillingRequest();
        request.setPatientId(1L);

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(billingRepository.save(any(Billing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Billing result = billingService.createBilling(request);

        assertNotNull(result);
        assertEquals(patient, result.getPatient());

        verify(billingRepository).save(any(Billing.class));
    }

    // Test 6: Patient not found while creating billing
    @Test
    void testCreateBillingPatientNotFound() {

        BillingRequest request = new BillingRequest();
        request.setPatientId(99L);

        when(patientRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(PatientNotFoundException.class, () -> {
            billingService.createBilling(request);
        });

        verify(billingRepository, never()).save(any(Billing.class));
    }
}
