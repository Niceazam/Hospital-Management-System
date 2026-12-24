package com.hospital.entity;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Doctor {
	public Doctor() {

	}

	public Doctor(String name, String specialization, String email, String phoneNumber, String qualification) {
		super();
		this.name = name;
		this.specialization = specialization;
		this.email = email;
		this.phoneNumber = phoneNumber;
		this.qualification = qualification;
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSpecialization() {
		return specialization;
	}

	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getQualification() {
		return qualification;
	}

	public void setQualification(String qualification) {
		this.qualification = qualification;
	}

	@NotBlank(message = "Doctor name is required")
	private String name;
	@NotBlank(message = "Doctor specialization is required")
	private String specialization;
	@NotBlank(message = "Doctor email is required")
	@Email(message = "Please enter a valid doctor email")
	private String email;

	private String phoneNumber;

	private String qualification;

	@Override
	public String toString() {
		return "Doctor [id=" + id + ", name=" + name + ", specialization=" + specialization + ", email=" + email
				+ ", phoneNumber=" + phoneNumber + ", qualification=" + qualification + "]";
	}
}
