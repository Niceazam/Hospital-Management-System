
package com.hospital.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.hospital.entity.Prescription;
import com.hospital.dto.PrescriptionRequest;
import com.hospital.service.PrescriptionService;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    // Create Prescription
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @PostMapping
    public Prescription createPrescription(
            @Valid @RequestBody PrescriptionRequest request,
            Authentication authentication) {

        return prescriptionService.createPrescription(
                request, authentication);
    }

    // Get All Prescriptions - Admin only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Prescription> getAllPrescriptions() {
        return prescriptionService.getAllPrescriptions();
    }

    // Get Prescription By ID
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @GetMapping("/{id}")
    public Prescription getPrescriptionById(
            @PathVariable Long id,
            Authentication authentication) {

        return prescriptionService.getPrescriptionByIdForUser(
                id, authentication);
    }

    // Update Prescription
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @PutMapping("/{id}")
    public Prescription updatePrescription(
            @PathVariable Long id,
            @Valid @RequestBody Prescription prescription,
            Authentication authentication) {

        return prescriptionService.updatePrescription(
                id, prescription, authentication);
    }

    // Delete Prescription - Admin only
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deletePrescription(@PathVariable Long id) {

        prescriptionService.deletePrescription(id);

        return "Prescription deleted successfully";
    }

    // Get Prescriptions By Patient ID
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    @GetMapping("/patient/{patientId}")
    public List<Prescription> getPrescriptionsByPatientId(
            @PathVariable Long patientId,
            Authentication authentication) {

        return prescriptionService.getPrescriptionsByPatientId(
                patientId, authentication);
    }

    // Pagination - Admin only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/page")
    public Page<Prescription> getPrescriptionsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortBy).ascending());

        return prescriptionService.getAllPrescriptions(pageable);
    }

    // Patient's Own Prescriptions
    @GetMapping("/my-prescriptions")
    @PreAuthorize("hasRole('PATIENT')")
    public List<Prescription> getMyPrescriptions(
            Authentication authentication) {

        return prescriptionService.getMyPrescriptions(
                authentication.getName());
    }
}
