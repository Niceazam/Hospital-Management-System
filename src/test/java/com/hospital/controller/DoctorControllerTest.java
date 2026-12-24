
package com.hospital.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.hospital.entity.Doctor;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.DoctorService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(
    controllers = DoctorController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)

class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @MockitoBean
    private DoctorService doctorService;


    // Test 1: Save doctor
    @Test
    void testSaveDoctor() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setName("Dr. Rahul Sharma");
        doctor.setSpecialization("Cardiology");
        doctor.setEmail("rahul@gmail.com");
        doctor.setPhoneNumber("9876543210");
        doctor.setQualification("MBBS, MD");

        when(doctorService.saveDoctor(any(Doctor.class)))
                .thenAnswer(invocation -> {
                    Doctor saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        mockMvc.perform(post("/api/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(doctor)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Rahul Sharma"))
                .andExpect(jsonPath("$.specialization").value("Cardiology"));

        verify(doctorService).saveDoctor(any(Doctor.class));
    }


    // Test 2: Get all doctors
    @Test
    void testGetAllDoctors() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setId(1L);
        doctor.setName("Dr. Rahul Sharma");
        doctor.setSpecialization("Cardiology");

        when(doctorService.getAllDoctors())
                .thenReturn(List.of(doctor));

        mockMvc.perform(get("/api/doctors"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Dr. Rahul Sharma"));

        verify(doctorService).getAllDoctors();
    }


    // Test 3: Get doctor by ID
    @Test
    void testGetDoctorById() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setId(1L);
        doctor.setName("Dr. Rahul Sharma");
        doctor.setSpecialization("Cardiology");

        when(doctorService.getDoctorById(1L))
                .thenReturn(doctor);

        mockMvc.perform(get("/api/doctors/1"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Rahul Sharma"));

        verify(doctorService).getDoctorById(1L);
    }


    // Test 4: Update doctor
    @Test
    void testUpdateDoctor() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setName("Dr. Rahul Sharma Updated");
        doctor.setSpecialization("Neurology");
        doctor.setEmail("rahul@gmail.com");
        doctor.setPhoneNumber("9876543210");
        doctor.setQualification("MBBS, MD");

        when(doctorService.updateDoctor(eq(1L), any(Doctor.class)))
                .thenAnswer(invocation -> {
                    Doctor updated = invocation.getArgument(1);
                    updated.setId(1L);
                    return updated;
                });

        mockMvc.perform(put("/api/doctors/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(doctor)))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Dr. Rahul Sharma Updated"))
                .andExpect(jsonPath("$.specialization").value("Neurology"));

        verify(doctorService).updateDoctor(eq(1L), any(Doctor.class));
    }


    // Test 5: Delete doctor
    @Test
    void testDeleteDoctor() throws Exception {

        doNothing().when(doctorService).deleteDoctor(1L);

        mockMvc.perform(delete("/api/doctors/1"))

                .andExpect(status().isOk())
                .andExpect(content().string("Doctor deleted successfully"));

        verify(doctorService).deleteDoctor(1L);
    }


    // Test 6: Search doctors by specialization
    @Test
    void testSearchDoctorsBySpecialization() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setId(1L);
        doctor.setName("Dr. Rahul Sharma");
        doctor.setSpecialization("Cardiology");

        when(doctorService.searchDoctorsBySpecialization("Cardiology"))
                .thenReturn(List.of(doctor));

        mockMvc.perform(get("/api/doctors/search")
                .param("specialization", "Cardiology"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].specialization").value("Cardiology"));

        verify(doctorService).searchDoctorsBySpecialization("Cardiology");
    }


    // Test 7: Get doctors with pagination
    @Test
    void testGetDoctorsWithPagination() throws Exception {

        Doctor doctor = new Doctor();

        doctor.setId(1L);
        doctor.setName("Dr. Rahul Sharma");
        doctor.setSpecialization("Cardiology");

        when(doctorService.getAllDoctors(any()))
                .thenReturn(new PageImpl<>(
                        List.of(doctor),
                        PageRequest.of(0, 5),
                        1
                ));

        mockMvc.perform(get("/api/doctors/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name")
                        .value("Dr. Rahul Sharma"));

        verify(doctorService).getAllDoctors(any());
    }

}
