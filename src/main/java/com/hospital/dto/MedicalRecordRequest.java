
package com.hospital.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class MedicalRecordRequest {

	public MedicalRecordRequest() {

	}

	public Long getPatientId() {
		return patientId;
	}

	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}

	public String getDiagnosis() {
		return diagnosis;
	}

	public void setDiagnosis(String diagnosis) {
		this.diagnosis = diagnosis;
	}

	public String getTreatment() {
		return treatment;
	}

	public void setTreatment(String treatment) {
		this.treatment = treatment;
	}

	public String getPrescription() {
		return prescription;
	}

	public void setPrescription(String prescription) {
		this.prescription = prescription;
	}

	public LocalDate getRecordDate() {
		return recordDate;
	}

	public void setRecordDate(LocalDate recordDate) {
		this.recordDate = recordDate;
	}

	@NotNull(message = "Patient ID is required")
	private Long patientId;

	@NotBlank(message = "Diagnosis is required")
	private String diagnosis;

	@NotBlank(message = "Treatment is required")
	private String treatment;

	@NotBlank(message = "Prescription is required")
	private String prescription;

	@NotNull(message = "Record date is required")
	private LocalDate recordDate;

}
