
package com.hospital.service;

import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.exception.AppointmentConflictException;
import com.hospital.exception.AppointmentNotFoundException;
import com.hospital.exception.DoctorNotFoundException;
import com.hospital.exception.PatientNotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;

@Service
public class AppointmentService {

    private static final Logger logger =
            LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final EmailService emailService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            EmailService emailService) {

        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.emailService = emailService;
    }

    // Save appointment
    public Appointment saveAppointment(Appointment appointment) {
        return appointmentRepository.save(appointment);
    }

    // Get all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllWithPatientAndDoctor();
    }

    // Get appointment by ID
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findByIdWithPatientAndDoctor(id)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found with ID: " + id));
    }

    // Update appointment and send cancellation email when applicable
    public Appointment updateAppointment(
            Long id,
            Appointment updatedAppointment) {

        Appointment existingAppointment = getAppointmentById(id);

        String oldStatus = existingAppointment.getStatus();
        String newStatus = updatedAppointment.getStatus();

        logger.info("Updating appointment ID: {}", id);
        logger.info("Old status: {}", oldStatus);
        logger.info("New status: {}", newStatus);

        existingAppointment.setAppointmentDate(
                updatedAppointment.getAppointmentDate());

        existingAppointment.setAppointmentTime(
                updatedAppointment.getAppointmentTime());

        existingAppointment.setReason(updatedAppointment.getReason());
        existingAppointment.setStatus(newStatus);

        Appointment savedAppointment =
                appointmentRepository.save(existingAppointment);

        boolean wasCancelled =
                "CANCELLED".equalsIgnoreCase(oldStatus);

        boolean isNowCancelled =
                "CANCELLED".equalsIgnoreCase(newStatus);

        if (!wasCancelled && isNowCancelled) {

            logger.info("Cancellation condition matched for appointment ID: {}", id);

            sendCancellationEmail(savedAppointment);

        } else {
            logger.warn("Cancellation email condition not matched for appointment ID: {}", id);
        }

        return getAppointmentById(id);
    }

    // Delete appointment
    public void deleteAppointment(Long id) {

        Appointment appointment = getAppointmentById(id);

        appointmentRepository.delete(appointment);
    }

    // Book appointment with double-booking prevention
    public Appointment bookAppointment(
            AppointmentRequest request,
            String patientEmail) {

        // Find logged-in patient's profile
        Patient patient = patientRepository.findByEmail(patientEmail)
                .orElseThrow(() -> new PatientNotFoundException(
                        "Patient profile not found for email: " + patientEmail));

        // Find selected doctor
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new DoctorNotFoundException(
                        "Doctor not found with ID: " + request.getDoctorId()));

        // Check doctor availability
        boolean doctorBooked =
                appointmentRepository.existsActiveDoctorAppointment(
                        doctor.getId(),
                        request.getAppointmentDate(),
                        request.getAppointmentTime());

        if (doctorBooked) {
            throw new AppointmentConflictException(
                    "Doctor already has an appointment at this date and time.");
        }

        // Check patient availability
        boolean patientBooked =
                appointmentRepository.existsActivePatientAppointment(
                        patient.getId(),
                        request.getAppointmentDate(),
                        request.getAppointmentTime());

        if (patientBooked) {
            throw new AppointmentConflictException(
                    "You already have an appointment at this date and time.");
        }

        // Create new appointment
        Appointment appointment = new Appointment();

        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setReason(request.getReason());
     // Every newly booked patient appointment starts as BOOKED
        appointment.setStatus("BOOKED");

        // Save appointment first
        Appointment savedAppointment =
                appointmentRepository.save(appointment);

        // Send confirmation email after successful booking
        if (!"CANCELLED".equalsIgnoreCase(savedAppointment.getStatus())) {
            sendConfirmationEmail(savedAppointment);
        }

        return savedAppointment;
    }

    // Send appointment confirmation email
    private void sendConfirmationEmail(Appointment appointment) {

        try {
            Patient patient = appointment.getPatient();
            Doctor doctor = appointment.getDoctor();

            emailService.sendAppointmentConfirmation(
                    patient.getEmail(),
                    patient.getName(),
                    doctor.getName(),
                    appointment.getAppointmentDate(),
                    appointment.getAppointmentTime()
            );

            logger.info(
                    "Appointment confirmation email sent to {}",
                    patient.getEmail());

        } catch (Exception e) {
            logger.error(
                    "Failed to send appointment confirmation email",
                    e);
        }
    }

    // Send appointment cancellation email
    private void sendCancellationEmail(Appointment appointment) {

        try {
            Patient patient = appointment.getPatient();
            Doctor doctor = appointment.getDoctor();

            emailService.sendAppointmentCancellation(
                    patient.getEmail(),
                    patient.getName(),
                    doctor.getName(),
                    appointment.getAppointmentDate(),
                    appointment.getAppointmentTime()
            );

            logger.info(
                    "Appointment cancellation email sent to {}",
                    patient.getEmail());

        } catch (Exception e) {
            logger.error(
                    "Failed to send appointment cancellation email",
                    e);
        }
    }

    // Search appointments by status
    public List<Appointment> getAppointmentsByStatus(String status) {
        return appointmentRepository.findByStatusWithPatientAndDoctor(status);
    }

    // Get appointments with pagination
    public Page<Appointment> getAllAppointments(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

    // Get logged-in patient's appointments
    public List<Appointment> getMyAppointments(String email) {
        return appointmentRepository
                .findByPatientEmailWithPatientAndDoctor(email);
    }
 // Get appointments assigned to the logged-in doctor
    public List<Appointment> getMyDoctorAppointments(String doctorEmail) {
        return appointmentRepository
                .findByDoctorEmailWithPatientAndDoctor(doctorEmail);
    }
    public Appointment cancelMyAppointment(Long id, String patientEmail) {

        Appointment appointment = getAppointmentById(id);

        // Verify that this appointment belongs to the logged-in patient
        if (!appointment.getPatient().getEmail().equalsIgnoreCase(patientEmail)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You can cancel only your own appointments.");
        }

        // Only BOOKED appointments can be cancelled
        if (!"BOOKED".equalsIgnoreCase(appointment.getStatus())) {
            throw new IllegalStateException(
                    "Only booked appointments can be cancelled.");
        }

        appointment.setStatus("CANCELLED");

        return appointmentRepository.save(appointment);
    }
}
