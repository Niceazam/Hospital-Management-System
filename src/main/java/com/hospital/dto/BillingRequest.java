
package com.hospital.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class BillingRequest {

	public BillingRequest() {

	}

	public BillingRequest(@NotNull(message = "Patient ID is required") Long patientId,
			@NotNull(message = "Total amount is required") @Positive(message = "Total amount must be greater than zero") Double totalAmount,
			@NotNull(message = "Payment status is required") String paymentStatus,
			@NotNull(message = "Payment date is required") LocalDate paymentDate) {
		super();
		this.patientId = patientId;
		this.totalAmount = totalAmount;
		this.paymentStatus = paymentStatus;
		this.paymentDate = paymentDate;
	}

	@NotNull(message = "Patient ID is required")
	private Long patientId;

	public Long getPatientId() {
		return patientId;
	}

	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}

	public Double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(Double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(String paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public LocalDate getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(LocalDate paymentDate) {
		this.paymentDate = paymentDate;
	}

	@NotNull(message = "Total amount is required")
	@Positive(message = "Total amount must be greater than zero")
	private Double totalAmount;

	@NotNull(message = "Payment status is required")
	private String paymentStatus;

	@NotNull(message = "Payment date is required")
	private LocalDate paymentDate;
}
