
package com.hospital.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hospital.dto.DashboardResponse;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.DashboardService;

@WebMvcTest(
    controllers = DashboardController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DashboardService dashboardService;

    // Test 1: Get dashboard statistics
    @Test
    void testGetDashboardStatistics() throws Exception {

        DashboardResponse response = new DashboardResponse(
            100L,
            20L,
            150L,
            80L,
            60L,
            250000.0,
            10L
        );

        when(dashboardService.getDashboardStatistics())
            .thenReturn(response);

        mockMvc.perform(get("/api/dashboard"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalPatients").value(100))
            .andExpect(jsonPath("$.totalDoctors").value(20))
            .andExpect(jsonPath("$.totalAppointments").value(150))
            .andExpect(jsonPath("$.totalPrescriptions").value(80))
            .andExpect(jsonPath("$.totalMedicalRecords").value(60))
            .andExpect(jsonPath("$.totalRevenue").value(250000.0))
            .andExpect(jsonPath("$.pendingBills").value(10));

        verify(dashboardService).getDashboardStatistics();
    }
}
