
package com.hospital.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.Appointment;
import com.hospital.service.AppointmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // PATIENT: Book an appointment
    @PreAuthorize("hasRole('PATIENT')")
    @PostMapping
    public Appointment bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        return appointmentService.bookAppointment(
                request, authentication.getName());
    }

    // ADMIN: View all appointments
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    // ADMIN: View appointment by ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public Appointment getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    // ADMIN: Update appointment
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Appointment updateAppointment(
            @PathVariable Long id,
            @RequestBody Appointment appointment) {

        return appointmentService.updateAppointment(id, appointment);
    }

    // ADMIN: Delete appointment
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteAppointment(@PathVariable Long id) {

        appointmentService.deleteAppointment(id);

        return "Appointment deleted successfully";
    }

    // ADMIN: Search by status
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public List<Appointment> getAppointmentsByStatus(
            @RequestParam String status) {

        return appointmentService.getAppointmentsByStatus(status);
    }

    // ADMIN: Paginated appointment list
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/page")
    public Page<Appointment> getAppointmentsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortBy).ascending());

        return appointmentService.getAllAppointments(pageable);
    }

    // PATIENT: View only their own appointments
    @PreAuthorize("hasRole('PATIENT')")
    @GetMapping("/my-appointments")
    public List<Appointment> getMyAppointments(
            Authentication authentication) {

        return appointmentService.getMyAppointments(
                authentication.getName());
    }

    // DOCTOR: View only appointments assigned to them
    @PreAuthorize("hasRole('DOCTOR')")
    @GetMapping("/my-doctor-appointments")
    public List<Appointment> getMyDoctorAppointments(
            Authentication authentication) {

        return appointmentService.getMyDoctorAppointments(
                authentication.getName());
    }
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('PATIENT')")
    public Appointment cancelMyAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        return appointmentService.cancelMyAppointment(
                id,
                authentication.getName()
        );
    }
}
