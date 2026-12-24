
package com.hospital.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.Patient;
import com.hospital.exception.MedicalRecordNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.MedicalRecordRepository;
import com.hospital.repository.PatientRepository;

@Service
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordService(
            MedicalRecordRepository medicalRecordRepository,
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository) {

        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Create medical record
    @Transactional
    public MedicalRecord createMedicalRecord(
            MedicalRecordRequest request,
            Authentication authentication) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: " + request.getPatientId()));

        checkDoctorPatientAccess(patient.getId(), authentication);

        MedicalRecord record = new MedicalRecord();

        record.setPatient(patient);
        record.setDiagnosis(request.getDiagnosis());
        record.setTreatment(request.getTreatment());
        record.setPrescription(request.getPrescription());
        record.setRecordDate(request.getRecordDate());

        MedicalRecord savedRecord = medicalRecordRepository.save(record);

        return medicalRecordRepository.findByIdWithPatient(savedRecord.getId())
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + savedRecord.getId()));
    }

    // ADMIN: Get all medical records
    public List<MedicalRecord> getAllMedicalRecords() {
        return medicalRecordRepository.findAllWithPatient();
    }

    // Get medical record by ID with ownership verification
    public MedicalRecord getMedicalRecordByIdForUser(
            Long id, Authentication authentication) {

        MedicalRecord record = medicalRecordRepository.findByIdWithPatient(id)
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + id));

        checkDoctorPatientAccess(record.getPatient().getId(), authentication);

        return record;
    }

    // Update medical record with ownership verification
    @Transactional
    public MedicalRecord updateMedicalRecord(
            Long id,
            MedicalRecord updatedRecord,
            Authentication authentication) {

        MedicalRecord existingRecord =
                medicalRecordRepository.findByIdWithPatient(id)
                        .orElseThrow(() -> new MedicalRecordNotFoundException(
                                "Medical record not found with ID: " + id));

        checkDoctorPatientAccess(existingRecord.getPatient().getId(), authentication);

        existingRecord.setDiagnosis(updatedRecord.getDiagnosis());
        existingRecord.setTreatment(updatedRecord.getTreatment());
        existingRecord.setPrescription(updatedRecord.getPrescription());
        existingRecord.setRecordDate(updatedRecord.getRecordDate());

        MedicalRecord savedRecord = medicalRecordRepository.save(existingRecord);

        return medicalRecordRepository.findByIdWithPatient(savedRecord.getId())
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + savedRecord.getId()));
    }

    // Delete medical record
    public void deleteMedicalRecord(Long id) {

        MedicalRecord record = medicalRecordRepository.findByIdWithPatient(id)
                .orElseThrow(() -> new MedicalRecordNotFoundException(
                        "Medical record not found with ID: " + id));

        medicalRecordRepository.delete(record);
    }

    // Get records for a patient with ownership verification
    public List<MedicalRecord> getMedicalRecordsByPatientId(
            Long patientId, Authentication authentication) {

        if (!patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(
                    "Patient not found with ID: " + patientId);
        }

        checkDoctorPatientAccess(patientId, authentication);

        return medicalRecordRepository.findByPatientIdWithPatient(patientId);
    }

    // ADMIN: Get all records with pagination
    public Page<MedicalRecord> getAllMedicalRecords(Pageable pageable) {
        return medicalRecordRepository.findAllWithPatient(pageable);
    }

    // PATIENT: Get own medical records
    public List<MedicalRecord> getMyMedicalRecords(String email) {
        return medicalRecordRepository.findByPatientEmailWithPatient(email);
    }

    // Verify that a doctor is assigned to the requested patient.
    // ADMIN does not need this ownership check.
    private void checkDoctorPatientAccess(
            Long patientId, Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        boolean isDoctor = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_DOCTOR"));

        if (!isDoctor) {
            throw new AccessDeniedException("Access denied.");
        }

        String doctorEmail = authentication.getName();

        boolean assigned = appointmentRepository
                .existsByDoctorEmailAndPatientId(doctorEmail, patientId);

        if (!assigned) {
            throw new AccessDeniedException(
                    "You are not authorized to access this patient's medical records.");
        }
    }
}
