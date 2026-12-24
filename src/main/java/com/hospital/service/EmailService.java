
package com.hospital.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Reusable email method
    public void sendEmail(String to, String subject, String body) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }

    // Test email
    public void sendTestEmail(String to) {

        String subject = "Hospital Management System - Test Email";

        String body = """
                Hello,

                This is a test email from Hospital Management System.

                Your email notification system is working successfully!

                Thank you.
                Hospital Management Team
                """;

        sendEmail(to, subject, body);
    }

    // Appointment confirmation
    public void sendAppointmentConfirmation(
            String patientEmail,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime) {

        String subject = "Appointment Booking Confirmation";

        String body = "Hello " + patientName + ",\n\n"
                + "Your appointment has been booked successfully.\n\n"
                + "Doctor: " + doctorName + "\n"
                + "Date: " + appointmentDate + "\n"
                + "Time: " + appointmentTime + "\n\n"
                + "Thank you,\nHospital Management Team";

        sendEmail(patientEmail, subject, body);
    }

    // Appointment cancellation
    public void sendAppointmentCancellation(
            String patientEmail,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime) {

        String subject = "Appointment Cancellation";

        String body = "Hello " + patientName + ",\n\n"
                + "Your appointment has been cancelled.\n\n"
                + "Doctor: " + doctorName + "\n"
                + "Date: " + appointmentDate + "\n"
                + "Time: " + appointmentTime + "\n\n"
                + "Thank you,\nHospital Management Team";

        sendEmail(patientEmail, subject, body);
    }

    // Appointment reminder
    public void sendAppointmentReminder(
            String patientEmail,
            String patientName,
            String doctorName,
            String appointmentDate,
            String appointmentTime) {

        String subject = "Hospital Appointment Reminder";

        String body = "Hello " + patientName + ",\n\n"
                + "This is a reminder for your upcoming appointment.\n\n"
                + "Doctor: " + doctorName + "\n"
                + "Date: " + appointmentDate + "\n"
                + "Time: " + appointmentTime + "\n\n"
                + "Please arrive on time.\n\n"
                + "Hospital Management Team";

        sendEmail(patientEmail, subject, body);
    }
}
