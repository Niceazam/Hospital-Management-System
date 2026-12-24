
package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.entity.Patient;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.PatientService;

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

@WebMvcTest(controllers = PatientController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
@AutoConfigureMockMvc(addFilters = false)

class PatientControllerTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = JsonMapper.builder().build();

	@MockitoBean
	private PatientService patientService;

	// Test 1: Save patient
	@Test
	void testSavePatient() throws Exception {

		Patient patient = new Patient();

		patient.setName("Test Patient");
		patient.setAge(25);
		patient.setGender("Male");
		patient.setEmail("test@gmail.com");
		patient.setPhoneNumber("9876543210");
		patient.setAddress("Hyderabad");

		when(patientService.savePatient(any(Patient.class))).thenAnswer(invocation -> {
			Patient saved = invocation.getArgument(0);
			saved.setId(1L);
			return saved;
		});

		mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(patient)))

				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Test Patient"));

		verify(patientService).savePatient(any(Patient.class));
	}

	// Test 2: Get all patients
	@Test
	void testGetAllPatients() throws Exception {

		Patient patient = new Patient();

		patient.setId(1L);
		patient.setName("Test Patient");

		when(patientService.getAllPatients()).thenReturn(List.of(patient));

		mockMvc.perform(get("/api/patients"))

				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Test Patient"));

		verify(patientService).getAllPatients();
	}

	// Test 3: Get patient by ID
	@Test
	void testGetPatientById() throws Exception {

		Patient patient = new Patient();

		patient.setId(1L);
		patient.setName("Test Patient");

		when(patientService.getPatientById(1L)).thenReturn(patient);

		mockMvc.perform(get("/api/patients/1"))

				.andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Test Patient"));

		verify(patientService).getPatientById(1L);
	}

	// Test 4: Search patients by name
	@Test
	void testSearchPatientsByName() throws Exception {

		Patient patient = new Patient();

		patient.setId(1L);
		patient.setName("Amit Kumar");

		when(patientService.searchPatientsByName("Amit")).thenReturn(List.of(patient));

		mockMvc.perform(get("/api/patients/search").param("name", "Amit"))

				.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("Amit Kumar"));

		verify(patientService).searchPatientsByName("Amit");
	}

	// Test 5: Delete patient
	@Test
	void testDeletePatient() throws Exception {

		doNothing().when(patientService).deletePatient(1L);

		mockMvc.perform(delete("/api/patients/1"))

				.andExpect(status().isOk()).andExpect(content().string("Patient deleted successfully"));

		verify(patientService).deletePatient(1L);
	}

	// Test 6: Get patients with pagination
	@Test
	void testGetPatientsWithPagination() throws Exception {

		Patient patient = new Patient();

		patient.setId(1L);
		patient.setName("Test Patient");

		when(patientService.getAllPatients(any()))
				.thenReturn(new PageImpl<>(List.of(patient), PageRequest.of(0, 5), 1));

		mockMvc.perform(get("/api/patients/page").param("page", "0").param("size", "5").param("sortBy", "id"))

				.andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].name").value("Test Patient"));

		verify(patientService).getAllPatients(any());
	}

}
