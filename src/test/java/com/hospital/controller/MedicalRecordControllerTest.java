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

import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.MedicalRecord;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.MedicalRecordService;

@WebMvcTest(
    controllers = MedicalRecordController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class MedicalRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MedicalRecordService medicalRecordService;

    private static final String PATIENT_EMAIL = "patient2@hospital.com";
    private static final String ADMIN_EMAIL = "admin@hospital.com";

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

    // Create sample medical record
    private MedicalRecord createMedicalRecord() {

        MedicalRecord record = new MedicalRecord();

        record.setId(1L);
        record.setDiagnosis("Fever");
        record.setTreatment("Paracetamol");
        record.setPrescription("Take medicine twice daily");
        record.setRecordDate(LocalDate.of(2026, 12, 10));

        return record;
    }

    // Test 1: Create medical record
    @Test
    void testCreateMedicalRecord() throws Exception {

        MedicalRecord record = createMedicalRecord();
        Authentication authentication = adminAuthentication();

        when(medicalRecordService.createMedicalRecord(
            any(MedicalRecordRequest.class),
            any(Authentication.class)
        )).thenReturn(record);

        String requestJson =
            "{"
            + "\"patientId\":3,"
            + "\"diagnosis\":\"Fever\","
            + "\"treatment\":\"Paracetamol\","
            + "\"prescription\":\"Take medicine twice daily\","
            + "\"recordDate\":\"2026-12-10\""
            + "}";

        mockMvc.perform(post("/api/medical-records")
                .principal(authentication)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.diagnosis").value("Fever"))
            .andExpect(jsonPath("$.treatment").value("Paracetamol"));

        verify(medicalRecordService).createMedicalRecord(
            any(MedicalRecordRequest.class),
            any(Authentication.class)
        );
    }

    // Test 2: Get all medical records
    @Test
    void testGetAllMedicalRecords() throws Exception {

        MedicalRecord record = createMedicalRecord();

        when(medicalRecordService.getAllMedicalRecords())
            .thenReturn(List.of(record));

        mockMvc.perform(get("/api/medical-records"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].diagnosis").value("Fever"));
    }

    // Test 3: Get medical record by ID
    @Test
    void testGetMedicalRecordById() throws Exception {

        MedicalRecord record = createMedicalRecord();
        Authentication authentication = adminAuthentication();

        when(medicalRecordService.getMedicalRecordByIdForUser(
            eq(1L),
            any(Authentication.class)
        )).thenReturn(record);

        mockMvc.perform(get("/api/medical-records/1")
                .principal(authentication))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.diagnosis").value("Fever"));
    }

    // Test 4: Update medical record
    @Test
    void testUpdateMedicalRecord() throws Exception {

        MedicalRecord record = createMedicalRecord();
        Authentication authentication = adminAuthentication();

        when(medicalRecordService.updateMedicalRecord(
            eq(1L),
            any(MedicalRecord.class),
            any(Authentication.class)
        )).thenReturn(record);

        String recordJson =
            "{"
            + "\"id\":1,"
            + "\"diagnosis\":\"Fever\","
            + "\"treatment\":\"Paracetamol\","
            + "\"prescription\":\"Take medicine twice daily\","
            + "\"recordDate\":\"2026-12-10\""
            + "}";

        mockMvc.perform(put("/api/medical-records/1")
                .principal(authentication)
                .contentType(MediaType.APPLICATION_JSON)
                .content(recordJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.diagnosis").value("Fever"));
    }

    // Test 5: Delete medical record
    @Test
    void testDeleteMedicalRecord() throws Exception {

        mockMvc.perform(delete("/api/medical-records/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$")
                .value("Medical record deleted successfully"));

        verify(medicalRecordService).deleteMedicalRecord(1L);
    }

    // Test 6: Get medical records by patient ID
    @Test
    void testGetMedicalRecordsByPatientId() throws Exception {

        MedicalRecord record = createMedicalRecord();
        Authentication authentication = adminAuthentication();

        when(medicalRecordService.getMedicalRecordsByPatientId(
            eq(3L),
            any(Authentication.class)
        )).thenReturn(List.of(record));

        mockMvc.perform(get("/api/medical-records/patient/3")
                .principal(authentication))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].diagnosis").value("Fever"));
    }

    // Test 7: Get medical records with pagination
    @Test
    void testGetMedicalRecordsWithPagination() throws Exception {

        MedicalRecord record = createMedicalRecord();

        Pageable pageable = PageRequest.of(
            0,
            5,
            Sort.by("id").ascending()
        );

        Page<MedicalRecord> page = new PageImpl<>(
            List.of(record),
            pageable,
            1
        );

        when(medicalRecordService.getAllMedicalRecords(any(Pageable.class)))
            .thenReturn(page);

        mockMvc.perform(get("/api/medical-records/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    // Test 8: Get logged-in patient's medical records
    @Test
    void testGetMyMedicalRecords() throws Exception {

        MedicalRecord record = createMedicalRecord();

        when(medicalRecordService.getMyMedicalRecords(PATIENT_EMAIL))
            .thenReturn(List.of(record));

        mockMvc.perform(get("/api/medical-records/my-records")
                .principal(patientAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].diagnosis").value("Fever"));

        verify(medicalRecordService).getMyMedicalRecords(PATIENT_EMAIL);
    }
}