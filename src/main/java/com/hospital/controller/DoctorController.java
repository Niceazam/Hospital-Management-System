package com.hospital.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.hospital.entity.Doctor;
import com.hospital.service.DoctorService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

	private final DoctorService doctorService;

	public DoctorController(DoctorService doctorService) {
		this.doctorService = doctorService;
	}

	// Save a new doctor
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public Doctor saveDoctor(@Valid @RequestBody Doctor doctor) {
		return doctorService.saveDoctor(doctor);
	}

	// Get all doctors
	@PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
	@GetMapping
	public List<Doctor> getAllDoctors() {
		return doctorService.getAllDoctors();
	}

	// Get doctor by ID
	@PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
	@GetMapping("/{id}")
	public Doctor getDoctorById(@PathVariable Long id) {
		return doctorService.getDoctorById(id);
	}

	// Update doctor
	@PreAuthorize("hasRole('ADMIN')")
	@PutMapping("/{id}")
	public Doctor updateDoctor(@PathVariable Long id, @Valid @RequestBody Doctor doctor) {

		return doctorService.updateDoctor(id, doctor);
	}

	// Delete doctor
	@PreAuthorize("hasRole('ADMIN')")
	@DeleteMapping("/{id}")
	public String deleteDoctor(@PathVariable Long id) {

		doctorService.deleteDoctor(id);

		return "Doctor deleted successfully";
	}

	// Search Doctors By Specialization
	@PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
	@GetMapping("/search")
	public List<Doctor> searchDoctorsBySpecialization(@RequestParam String specialization) {

		return doctorService.searchDoctorsBySpecialization(specialization);
	}

	@PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
	@GetMapping("/page")
	public Page<Doctor> getDoctorsWithPagination(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "id") String sortBy) {

		Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());

		return doctorService.getAllDoctors(pageable);
	}
}