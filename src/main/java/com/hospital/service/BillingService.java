
package com.hospital.service;

import com.hospital.exception.BillingNotFoundException;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.hospital.entity.Patient;
import com.hospital.repository.PatientRepository;
import org.springframework.stereotype.Service;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.entity.Billing;
import com.hospital.repository.BillingRepository;
import com.hospital.dto.BillingRequest;

@Service
public class BillingService {

	private final BillingRepository billingRepository;
	private final PatientRepository patientRepository;

	public BillingService(BillingRepository billingRepository, PatientRepository patientRepository) {

		this.billingRepository = billingRepository;
		this.patientRepository = patientRepository;
	}

	// Create bill
	public Billing saveBilling(Billing billing) {
		return billingRepository.save(billing);
	}

	// Get all bills
	public List<Billing> getAllBillings() {
		return billingRepository.findAllWithPatient();
	}

	// Get bill by ID
	public Billing getBillingById(Long id) {
		return billingRepository.findByIdWithPatient(id)
				.orElseThrow(() -> new BillingNotFoundException("Bill not found with ID: " + id));
	}

	// Delete bill
	public void deleteBilling(Long id) {
		Billing billing = getBillingById(id);
		billingRepository.delete(billing);
	}

	// Update bill
	public Billing updateBilling(Long id, Billing updatedBilling) {

		Billing existingBilling = getBillingById(id);

		existingBilling.setTotalAmount(updatedBilling.getTotalAmount());
		existingBilling.setPaymentStatus(updatedBilling.getPaymentStatus());
		existingBilling.setPaymentDate(updatedBilling.getPaymentDate());

		billingRepository.save(existingBilling);

		return billingRepository.findByIdWithPatient(id)
				.orElseThrow(() -> new BillingNotFoundException("Bill not found with ID: " + id));
	}

	public Billing createBilling(BillingRequest request) {

		Patient patient = patientRepository.findById(request.getPatientId()).orElseThrow(
				() -> new PatientNotFoundException("Patient not found with ID: " + request.getPatientId()));

		Billing billing = new Billing();

		billing.setPatient(patient);
		billing.setTotalAmount(request.getTotalAmount());
		billing.setPaymentStatus(request.getPaymentStatus());
		billing.setPaymentDate(request.getPaymentDate());

		return billingRepository.save(billing);
	}

	public List<Billing> getBillingsByPaymentStatus(String status) {
		return billingRepository.findByPaymentStatusWithPatient(status);
	}

	public Page<Billing> getAllBillings(Pageable pageable) {
		return billingRepository.findAllWithPatient(pageable);
	}

	public List<Billing> getMyBillings(String email) {
		return billingRepository.findByPatientEmailWithPatient(email);
	}
}
