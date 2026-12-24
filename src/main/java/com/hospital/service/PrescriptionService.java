
package com.hospital.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import com.hospital.dto.PrescriptionRequest;
import com.hospital.entity.Prescription;
import com.hospital.entity.Patient;
import com.hospital.entity.Doctor;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.AppointmentRepository;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.PrescriptionNotFoundException;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionService(
            PrescriptionRepository prescriptionRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository) {

        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Check ADMIN role
    private boolean isAdmin(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    // Check DOCTOR role
    private boolean isDoctor(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_DOCTOR"::equals);
    }

    // Check PATIENT role
    private boolean isPatient(Authentication authentication) {

        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_PATIENT"::equals);
    }

    // Check whether doctor has an appointment with patient
    private void checkDoctorPatientAccess(
            Long patientId,
            Authentication authentication) {

        if (isAdmin(authentication)) {
            return;
        }

        if (!isDoctor(authentication)) {
            throw new AccessDeniedException("Access denied.");
        }

        boolean assigned = appointmentRepository
                .existsByDoctorEmailAndPatientId(
                        authentication.getName(),
                        patientId);

        if (!assigned) {
            throw new AccessDeniedException(
                    "You cannot access this patient's prescriptions.");
        }
    }

    // Check prescription ownership
    private void checkPrescriptionAccess(
            Prescription prescription,
            Authentication authentication) {

        // ADMIN can access all prescriptions
        if (isAdmin(authentication)) {
            return;
        }

        // PATIENT can access only their own prescriptions
        if (isPatient(authentication)) {

            if (prescription.getPatient() == null
                    || prescription.getPatient().getEmail() == null
                    || !prescription.getPatient().getEmail()
                            .equalsIgnoreCase(authentication.getName())) {

                throw new AccessDeniedException(
                        "You can access only your own prescriptions.");
            }

            return;
        }

        // DOCTOR can access only their own patients' prescriptions
        if (isDoctor(authentication)) {

            checkDoctorPatientAccess(
                    prescription.getPatient().getId(),
                    authentication);

            if (prescription.getDoctor() == null
                    || prescription.getDoctor().getEmail() == null
                    || !prescription.getDoctor().getEmail()
                            .equalsIgnoreCase(authentication.getName())) {

                throw new AccessDeniedException(
                        "You can access only prescriptions created under your doctor account.");
            }

            return;
        }

        throw new AccessDeniedException("Access denied.");
    }

    // Create Prescription
    public Prescription createPrescription(
            PrescriptionRequest request,
            Authentication authentication) {

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient not found with ID: "
                                + request.getPatientId()));

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new DoctorNotFoundException(
                        "Doctor not found with ID: "
                                + request.getDoctorId()));

        if (!isAdmin(authentication)) {

            if (!isDoctor(authentication)) {
                throw new AccessDeniedException(
                        "Only administrators and doctors can create prescriptions.");
            }

            if (doctor.getEmail() == null
                    || !doctor.getEmail().equalsIgnoreCase(
                            authentication.getName())) {

                throw new AccessDeniedException(
                        "You can create prescriptions only under your own doctor account.");
            }

            checkDoctorPatientAccess(patient.getId(), authentication);
        }

        Prescription prescription = new Prescription();

        prescription.setPatient(patient);
        prescription.setDoctor(doctor);
        prescription.setMedicineName(request.getMedicineName());
        prescription.setDosage(request.getDosage());
        prescription.setFrequency(request.getFrequency());
        prescription.setDuration(request.getDuration());
        prescription.setPrescriptionDate(request.getPrescriptionDate());

        Prescription saved = prescriptionRepository.save(prescription);

        return prescriptionRepository
                .findByIdWithPatientAndDoctor(saved.getId())
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: "
                                + saved.getId()));
    }

    // Get All Prescriptions - ADMIN only
    public List<Prescription> getAllPrescriptions() {

        return prescriptionRepository.findAllWithPatientAndDoctor();
    }

    // Get Prescription By ID with access check
    public Prescription getPrescriptionByIdForUser(
            Long id,
            Authentication authentication) {

        Prescription prescription = prescriptionRepository
                .findByIdWithPatientAndDoctor(id)
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: " + id));

        checkPrescriptionAccess(prescription, authentication);

        return prescription;
    }

    // Update Prescription
    public Prescription updatePrescription(
            Long id,
            Prescription updatedPrescription,
            Authentication authentication) {

        Prescription existing = prescriptionRepository
                .findByIdWithPatientAndDoctor(id)
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: " + id));

        checkPrescriptionAccess(existing, authentication);

        existing.setMedicineName(updatedPrescription.getMedicineName());
        existing.setDosage(updatedPrescription.getDosage());
        existing.setFrequency(updatedPrescription.getFrequency());
        existing.setDuration(updatedPrescription.getDuration());
        existing.setPrescriptionDate(
                updatedPrescription.getPrescriptionDate());

        Prescription saved = prescriptionRepository.save(existing);

        return prescriptionRepository
                .findByIdWithPatientAndDoctor(saved.getId())
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: "
                                + saved.getId()));
    }

    // Delete Prescription - ADMIN only
    public void deletePrescription(Long id) {

        Prescription prescription = prescriptionRepository
                .findByIdWithPatientAndDoctor(id)
                .orElseThrow(() -> new PrescriptionNotFoundException(
                        "Prescription not found with ID: " + id));

        prescriptionRepository.delete(prescription);
    }

    // Get Prescriptions By Patient ID
    public List<Prescription> getPrescriptionsByPatientId(
            Long patientId,
            Authentication authentication) {

        if (isAdmin(authentication)) {

            return prescriptionRepository
                    .findByPatientIdWithPatientAndDoctor(patientId);
        }

        checkDoctorPatientAccess(patientId, authentication);

        return prescriptionRepository
                .findByPatientIdAndDoctorEmail(
                        patientId,
                        authentication.getName());
    }

    // Get Prescriptions By Logged-in Patient Email
    public List<Prescription> getMyPrescriptions(String email) {

        return prescriptionRepository
                .findByPatientEmailWithPatientAndDoctor(email);
    }

    // Get All Prescriptions With Pagination - ADMIN
    public Page<Prescription> getAllPrescriptions(Pageable pageable) {

        return prescriptionRepository
                .findAllWithPatientAndDoctor(pageable);
    }
}
