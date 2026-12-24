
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

import java.time.LocalDate;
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

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hospital.entity.Prescription;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.PrescriptionService;

@WebMvcTest(
    controllers = PrescriptionController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class PrescriptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PrescriptionService prescriptionService;

    private static final String PATIENT_EMAIL =
            "amit@gmail.com";

    private static final String ADMIN_EMAIL =
            "admin@hospital.com";

    // Admin authentication
    private Authentication adminAuthentication() {

        return new UsernamePasswordAuthenticationToken(
            ADMIN_EMAIL,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    // Patient authentication
    private Authentication patientAuthentication() {

        return new UsernamePasswordAuthenticationToken(
            PATIENT_EMAIL,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
        );
    }

    // Sample prescription
    private Prescription createPrescription() {

        Prescription prescription = new Prescription();

        prescription.setId(2L);
        prescription.setMedicineName("Paracetamol");
        prescription.setDosage("500mg");
        prescription.setFrequency("Twice a day");
        prescription.setDuration("5 days");
        prescription.setPrescriptionDate(
            LocalDate.of(2026, 11, 27)
        );

        return prescription;
    }

    // Test 1: Create prescription
    @Test
    void testCreatePrescription() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.createPrescription(
            any(),
            any(Authentication.class)
        )).thenReturn(prescription);

        String requestJson =
            "{"
            + "\"patientId\":3,"
            + "\"doctorId\":2,"
            + "\"medicineName\":\"Paracetamol\","
            + "\"dosage\":\"500mg\","
            + "\"frequency\":\"Twice a day\","
            + "\"duration\":\"5 days\","
            + "\"prescriptionDate\":\"2026-11-27\""
            + "}";

        mockMvc.perform(post("/api/prescriptions")
                .principal(adminAuthentication())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.medicineName")
                .value("Paracetamol"))
            .andExpect(jsonPath("$.dosage").value("500mg"));

        verify(prescriptionService).createPrescription(
            any(),
            any(Authentication.class)
        );
    }

    // Test 2: Get all prescriptions
    @Test
    void testGetAllPrescriptions() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.getAllPrescriptions())
            .thenReturn(List.of(prescription));

        mockMvc.perform(get("/api/prescriptions")
                .principal(adminAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(2))
            .andExpect(jsonPath("$[0].medicineName")
                .value("Paracetamol"));
    }

    // Test 3: Get prescription by ID as ADMIN
    @Test
    void testGetPrescriptionById() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.getPrescriptionByIdForUser(
            eq(2L),
            any(Authentication.class)
        )).thenReturn(prescription);

        mockMvc.perform(get("/api/prescriptions/2")
                .principal(adminAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.medicineName")
                .value("Paracetamol"));
    }

    // Test 4: Patient gets own prescription by ID
    @Test
    void testPatientGetOwnPrescription() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.getPrescriptionByIdForUser(
            eq(2L),
            any(Authentication.class)
        )).thenReturn(prescription);

        mockMvc.perform(get("/api/prescriptions/2")
                .principal(patientAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.medicineName")
                .value("Paracetamol"));

        verify(prescriptionService).getPrescriptionByIdForUser(
            eq(2L),
            any(Authentication.class)
        );
    }

    // Test 5: Update prescription
    @Test
    void testUpdatePrescription() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.updatePrescription(
            eq(2L),
            any(Prescription.class),
            any(Authentication.class)
        )).thenReturn(prescription);

        String prescriptionJson =
            "{"
            + "\"id\":2,"
            + "\"medicineName\":\"Paracetamol\","
            + "\"dosage\":\"500mg\","
            + "\"frequency\":\"Twice a day\","
            + "\"duration\":\"5 days\","
            + "\"prescriptionDate\":\"2026-11-27\""
            + "}";

        mockMvc.perform(put("/api/prescriptions/2")
                .principal(adminAuthentication())
                .contentType(MediaType.APPLICATION_JSON)
                .content(prescriptionJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.medicineName")
                .value("Paracetamol"));
    }

    // Test 6: Delete prescription
    @Test
    void testDeletePrescription() throws Exception {

        mockMvc.perform(delete("/api/prescriptions/2")
                .principal(adminAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$")
                .value("Prescription deleted successfully"));

        verify(prescriptionService).deletePrescription(2L);
    }

    // Test 7: Get prescriptions by patient ID
    @Test
    void testGetPrescriptionsByPatientId() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.getPrescriptionsByPatientId(
            eq(3L),
            any(Authentication.class)
        )).thenReturn(List.of(prescription));

        mockMvc.perform(get("/api/prescriptions/patient/3")
                .principal(adminAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(2))
            .andExpect(jsonPath("$[0].medicineName")
                .value("Paracetamol"));
    }

    // Test 8: Get prescriptions with pagination
    @Test
    void testGetPrescriptionsWithPagination() throws Exception {

        Prescription prescription = createPrescription();

        Pageable pageable = PageRequest.of(
            0,
            5,
            Sort.by("id").ascending()
        );

        Page<Prescription> page = new PageImpl<>(
            List.of(prescription),
            pageable,
            1
        );

        when(prescriptionService.getAllPrescriptions(
            any(Pageable.class)
        )).thenReturn(page);

        mockMvc.perform(get("/api/prescriptions/page")
                .principal(adminAuthentication())
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(2))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    // Test 9: Get logged-in patient's prescriptions
    @Test
    void testGetMyPrescriptions() throws Exception {

        Prescription prescription = createPrescription();

        when(prescriptionService.getMyPrescriptions(PATIENT_EMAIL))
            .thenReturn(List.of(prescription));

        mockMvc.perform(get("/api/prescriptions/my-prescriptions")
                .principal(patientAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(2))
            .andExpect(jsonPath("$[0].medicineName")
                .value("Paracetamol"));

        verify(prescriptionService)
            .getMyPrescriptions(PATIENT_EMAIL);
    }
}
