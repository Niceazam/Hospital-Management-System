
package com.hospital.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hospital.entity.Patient;
import com.hospital.service.PatientService;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // ADMIN: Add patient
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Patient savePatient(@Valid @RequestBody Patient patient) {
        return patientService.savePatient(patient);
    }

    // ADMIN: Get all patients
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    // ADMIN: Get patient by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Patient getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    // ADMIN: Update patient
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Patient updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody Patient patient) {

        return patientService.updatePatient(id, patient);
    }

    // ADMIN: Delete patient
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
        return "Patient deleted successfully";
    }

    // ADMIN: Search patients
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Patient> searchPatientsByName(
            @RequestParam String name) {

        return patientService.searchPatientsByName(name);
    }

    // ADMIN: Patient pagination
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<Patient> getPatientsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortBy).ascending()
        );

        return patientService.getAllPatients(pageable);
    }

    // PATIENT: View own profile
    @GetMapping("/my-profile")
    @PreAuthorize("hasRole('PATIENT')")
    public Patient getMyProfile(Authentication authentication) {

        String email = authentication.getName();

        return patientService.getPatientByEmail(email);
    }

    // PATIENT: Update own profile
    @PutMapping("/my-profile")
    @PreAuthorize("hasRole('PATIENT')")
    public Patient updateMyProfile(
            @Valid @RequestBody Patient patient,
            Authentication authentication) {

        String email = authentication.getName();

        return patientService.updateMyProfile(email, patient);
    }
}
