
package com.hospital.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.entity.Appointment;
import com.hospital.repository.AppointmentRepository;

@Service
public class AppointmentReminderService {

    private static final Logger logger =
            LoggerFactory.getLogger(AppointmentReminderService.class);

    private final AppointmentRepository appointmentRepository;
    private final EmailService emailService;

    public AppointmentReminderService(
            AppointmentRepository appointmentRepository,
            EmailService emailService) {
        this.appointmentRepository = appointmentRepository;
        this.emailService = emailService;
    }

    // Runs every day at 9:00 AM Indian time
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void sendAppointmentReminders() {

        String tomorrow = LocalDate.now(ZoneId.of("Asia/Kolkata"))
                .plusDays(1)
                .toString();

        logger.info("Checking appointment reminders for date: {}", tomorrow);

        List<Appointment> appointments =
                appointmentRepository.findAppointmentsForReminder(tomorrow);

        if (appointments.isEmpty()) {
            logger.info("No appointment reminders are due.");
            return;
        }

        for (Appointment appointment : appointments) {

            try {
                if (appointment.getPatient().getEmail() == null
                        || appointment.getPatient().getEmail().isBlank()) {
                    logger.warn("No patient email for appointment ID: {}",
                            appointment.getId());
                    continue;
                }

                emailService.sendAppointmentReminder(
                        appointment.getPatient().getEmail(),
                        appointment.getPatient().getName(),
                        appointment.getDoctor().getName(),
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime()
                );

                // Mark as sent only after email sending succeeds
                appointment.setReminderSent(true);
                appointmentRepository.save(appointment);

                logger.info("Reminder email sent for appointment ID: {}",
                        appointment.getId());

            } catch (Exception e) {
                logger.error("Failed to send reminder for appointment ID: {}",
                        appointment.getId(), e);
            }
        }
    }
}
