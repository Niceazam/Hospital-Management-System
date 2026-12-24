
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

import com.hospital.entity.MedicalRecord;
import com.hospital.dto.MedicalRecordRequest;
import com.hospital.service.MedicalRecordService;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(
            MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    // ADMIN and DOCTOR: Create record
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public MedicalRecord createMedicalRecord(
            @Valid @RequestBody MedicalRecordRequest request,
            Authentication authentication) {

        return medicalRecordService.createMedicalRecord(
                request, authentication);
    }

    // ADMIN only: Get all medical records
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<MedicalRecord> getAllMedicalRecords() {
        return medicalRecordService.getAllMedicalRecords();
    }

    // ADMIN and DOCTOR: Get record by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public MedicalRecord getMedicalRecordById(
            @PathVariable Long id,
            Authentication authentication) {

        return medicalRecordService.getMedicalRecordByIdForUser(
                id, authentication);
    }

    // ADMIN and DOCTOR: Update record
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public MedicalRecord updateMedicalRecord(
            @PathVariable Long id,
            @Valid @RequestBody MedicalRecord record,
            Authentication authentication) {

        return medicalRecordService.updateMedicalRecord(
                id, record, authentication);
    }

    // ADMIN only: Delete record
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteMedicalRecord(@PathVariable Long id) {

        medicalRecordService.deleteMedicalRecord(id);

        return "Medical record deleted successfully";
    }

    // ADMIN and DOCTOR: Get records for a patient
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public List<MedicalRecord> getMedicalRecordsByPatientId(
            @PathVariable Long patientId,
            Authentication authentication) {

        return medicalRecordService.getMedicalRecordsByPatientId(
                patientId, authentication);
    }

    // ADMIN only: Pagination
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<MedicalRecord> getMedicalRecordsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortBy).ascending());

        return medicalRecordService.getAllMedicalRecords(pageable);
    }

    // PATIENT: Get own medical records
    @GetMapping("/my-records")
    @PreAuthorize("hasRole('PATIENT')")
    public List<MedicalRecord> getMyMedicalRecords(
            Authentication authentication) {

        return medicalRecordService.getMyMedicalRecords(
                authentication.getName());
    }
}
