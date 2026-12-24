
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hospital.entity.Appointment;
import com.hospital.entity.Patient;
import com.hospital.entity.Doctor;
import com.hospital.repository.AppointmentRepository;

@ExtendWith(MockitoExtension.class)
class AppointmentReminderServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AppointmentReminderService reminderService;

    private String getTomorrowDate() {
        return LocalDate.now(ZoneId.of("Asia/Kolkata"))
                .plusDays(1)
                .toString();
    }

    private Appointment createAppointment() {

        Patient patient = new Patient();
        patient.setName("Test Patient");
        patient.setEmail("patient@gmail.com");

        Doctor doctor = new Doctor();
        doctor.setName("Dr. Rahul Sharma");

        Appointment appointment = new Appointment();
        appointment.setId(1L);
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentDate(getTomorrowDate());
        appointment.setAppointmentTime("11:30");
        appointment.setReminderSent(false);

        return appointment;
    }

    // Test 1: No appointments due for reminders
    @Test
    void testNoAppointmentsForReminder() {

        when(appointmentRepository.findAppointmentsForReminder(anyString()))
                .thenReturn(List.of());

        reminderService.sendAppointmentReminders();

        verify(appointmentRepository)
                .findAppointmentsForReminder(getTomorrowDate());

        verify(emailService, never())
                .sendAppointmentReminder(
                        anyString(), anyString(), anyString(),
                        anyString(), anyString()
                );

        verify(appointmentRepository, never())
                .save(any(Appointment.class));
    }

    // Test 2: Reminder email sent successfully
    @Test
    void testSendAppointmentReminderSuccessfully() {

        Appointment appointment = createAppointment();

        when(appointmentRepository.findAppointmentsForReminder(anyString()))
                .thenReturn(List.of(appointment));

        reminderService.sendAppointmentReminders();

        verify(emailService).sendAppointmentReminder(
                "patient@gmail.com",
                "Test Patient",
                "Dr. Rahul Sharma",
                getTomorrowDate(),
                "11:30"
        );

        assertTrue(appointment.isReminderSent());

        verify(appointmentRepository).save(appointment);
    }

    // Test 3: Patient email is missing
    @Test
    void testReminderWhenPatientEmailIsMissing() {

        Appointment appointment = createAppointment();

        appointment.getPatient().setEmail(null);

        when(appointmentRepository.findAppointmentsForReminder(anyString()))
                .thenReturn(List.of(appointment));

        reminderService.sendAppointmentReminders();

        verify(emailService, never())
                .sendAppointmentReminder(
                        anyString(), anyString(), anyString(),
                        anyString(), anyString()
                );

        assertFalse(appointment.isReminderSent());

        verify(appointmentRepository, never())
                .save(any(Appointment.class));
    }

    // Test 4: Email sending fails
    @Test
    void testReminderWhenEmailSendingFails() {

        Appointment appointment = createAppointment();

        when(appointmentRepository.findAppointmentsForReminder(anyString()))
                .thenReturn(List.of(appointment));

        doThrow(new RuntimeException("Email sending failed"))
                .when(emailService)
                .sendAppointmentReminder(
                        anyString(), anyString(), anyString(),
                        anyString(), anyString()
                );

        reminderService.sendAppointmentReminders();

        assertFalse(appointment.isReminderSent());

        verify(emailService).sendAppointmentReminder(
                anyString(), anyString(), anyString(),
                anyString(), anyString()
        );

        verify(appointmentRepository, never())
                .save(any(Appointment.class));
    }

    // Test 5: Processing continues after one email fails
    @Test
    void testReminderContinuesAfterOneEmailFails() {

        Appointment firstAppointment = createAppointment();

        Appointment secondAppointment = createAppointment();
        secondAppointment.setId(2L);
        secondAppointment.getPatient().setEmail("second@gmail.com");

        when(appointmentRepository.findAppointmentsForReminder(anyString()))
                .thenReturn(List.of(firstAppointment, secondAppointment));

        doThrow(new RuntimeException("Email sending failed"))
                .doNothing()
                .when(emailService)
                .sendAppointmentReminder(
                        anyString(), anyString(), anyString(),
                        anyString(), anyString()
                );

        reminderService.sendAppointmentReminders();

        assertFalse(firstAppointment.isReminderSent());
        assertTrue(secondAppointment.isReminderSent());

        verify(emailService, times(2))
                .sendAppointmentReminder(
                        anyString(), anyString(), anyString(),
                        anyString(), anyString()
                );

        verify(appointmentRepository, times(1))
                .save(secondAppointment);
    }
}
