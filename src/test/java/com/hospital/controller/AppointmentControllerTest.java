
package com.hospital.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.Appointment;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.AppointmentService;

@WebMvcTest(
    controllers = AppointmentController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @MockitoBean
    private AppointmentService appointmentService;

    private static final String PATIENT_EMAIL = "patient2@hospital.com";

    private UsernamePasswordAuthenticationToken patientAuthentication() {
        return new UsernamePasswordAuthenticationToken(
            PATIENT_EMAIL,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
        );
    }

    private Appointment createAppointment() {
        Appointment appointment = new Appointment();

        appointment.setId(1L);
        appointment.setAppointmentDate("2026-12-10");
        appointment.setAppointmentTime("11:30");
        appointment.setReason("General Checkup");
        appointment.setStatus("BOOKED");

        return appointment;
    }

    // Test 1: Book appointment
    @Test
    void testBookAppointment() throws Exception {

        AppointmentRequest request = new AppointmentRequest();

        request.setDoctorId(2L);
        request.setAppointmentDate("2026-12-10");
        request.setAppointmentTime("11:30");
        request.setReason("General Checkup");
        request.setStatus("BOOKED");

        Appointment appointment = createAppointment();

        when(appointmentService.bookAppointment(
            any(AppointmentRequest.class),
            eq(PATIENT_EMAIL)
        )).thenReturn(appointment);

        mockMvc.perform(post("/api/appointments")
                .principal(patientAuthentication())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("BOOKED"));

        verify(appointmentService).bookAppointment(
            any(AppointmentRequest.class),
            eq(PATIENT_EMAIL)
        );
    }

    // Test 2: Get all appointments
    @Test
    void testGetAllAppointments() throws Exception {

        Appointment appointment = createAppointment();

        when(appointmentService.getAllAppointments())
            .thenReturn(List.of(appointment));

        mockMvc.perform(get("/api/appointments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].status").value("BOOKED"));
    }

    // Test 3: Get appointment by ID
    @Test
    void testGetAppointmentById() throws Exception {

        Appointment appointment = createAppointment();

        when(appointmentService.getAppointmentById(1L))
            .thenReturn(appointment);

        mockMvc.perform(get("/api/appointments/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.reason").value("General Checkup"));
    }

    // Test 4: Update appointment
    @Test
    void testUpdateAppointment() throws Exception {

        Appointment appointment = createAppointment();

        when(appointmentService.updateAppointment(
            eq(1L),
            any(Appointment.class)
        )).thenReturn(appointment);

        mockMvc.perform(put("/api/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(appointment)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.status").value("BOOKED"));
    }

    // Test 5: Delete appointment
    @Test
    void testDeleteAppointment() throws Exception {

        mockMvc.perform(delete("/api/appointments/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$")
                .value("Appointment deleted successfully"));

        verify(appointmentService).deleteAppointment(1L);
    }

    // Test 6: Search appointments by status
    @Test
    void testGetAppointmentsByStatus() throws Exception {

        Appointment appointment = createAppointment();

        when(appointmentService.getAppointmentsByStatus("BOOKED"))
            .thenReturn(List.of(appointment));

        mockMvc.perform(get("/api/appointments/search")
                .param("status", "BOOKED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].status").value("BOOKED"));
    }

    // Test 7: Get appointments with pagination
    @Test
    void testGetAppointmentsWithPagination() throws Exception {

        Appointment appointment = createAppointment();

        Pageable pageable = PageRequest.of(
            0,
            5,
            Sort.by("id").ascending()
        );

        Page<Appointment> page = new PageImpl<>(
            List.of(appointment),
            pageable,
            1
        );

        when(appointmentService.getAllAppointments(any(Pageable.class)))
            .thenReturn(page);

        mockMvc.perform(get("/api/appointments/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    // Test 8: Get logged-in patient's appointments
    @Test
    void testGetMyAppointments() throws Exception {

        Appointment appointment = createAppointment();

        when(appointmentService.getMyAppointments(PATIENT_EMAIL))
            .thenReturn(List.of(appointment));

        mockMvc.perform(get("/api/appointments/my-appointments")
                .principal(patientAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].status").value("BOOKED"));

        verify(appointmentService).getMyAppointments(PATIENT_EMAIL);
    }
}
