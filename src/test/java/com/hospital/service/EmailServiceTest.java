
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() throws Exception {

        var field = EmailService.class.getDeclaredField("fromEmail");
        field.setAccessible(true);
        field.set(emailService, "noreply@hospital.com");
    }

    // Test 1: Send normal email
    @Test
    void testSendEmail() {

        emailService.sendEmail(
                "patient@gmail.com",
                "Test Subject",
                "Test Body"
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals("noreply@hospital.com", message.getFrom());
        assertEquals("patient@gmail.com", message.getTo()[0]);
        assertEquals("Test Subject", message.getSubject());
        assertEquals("Test Body", message.getText());
    }

    // Test 2: Send test email
    @Test
    void testSendTestEmail() {

        emailService.sendTestEmail("patient@gmail.com");

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(
                "Hospital Management System - Test Email",
                message.getSubject()
        );

        assertEquals("patient@gmail.com", message.getTo()[0]);
    }

    // Test 3: Send appointment confirmation
    @Test
    void testSendAppointmentConfirmation() {

        emailService.sendAppointmentConfirmation(
                "patient@gmail.com",
                "Test Patient",
                "Dr. Rahul Sharma",
                "2026-12-09",
                "11:30"
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(
                "Appointment Booking Confirmation",
                message.getSubject()
        );

        assertEquals("patient@gmail.com", message.getTo()[0]);

        org.junit.jupiter.api.Assertions.assertTrue(
                message.getText().contains("Test Patient")
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                message.getText().contains("Dr. Rahul Sharma")
        );
    }

    // Test 4: Send appointment cancellation
    @Test
    void testSendAppointmentCancellation() {

        emailService.sendAppointmentCancellation(
                "patient@gmail.com",
                "Test Patient",
                "Dr. Rahul Sharma",
                "2026-12-09",
                "11:30"
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(
                "Appointment Cancellation",
                message.getSubject()
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                message.getText().contains("Your appointment has been cancelled.")
        );
    }

    // Test 5: Send appointment reminder
    @Test
    void testSendAppointmentReminder() {

        emailService.sendAppointmentReminder(
                "patient@gmail.com",
                "Test Patient",
                "Dr. Rahul Sharma",
                "2026-12-09",
                "11:30"
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage message = captor.getValue();

        assertEquals(
                "Hospital Appointment Reminder",
                message.getSubject()
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                message.getText().contains("Please arrive on time.")
        );
    }
}
