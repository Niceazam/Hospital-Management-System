
package com.hospital.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hospital.entity.AuditLog;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.AuditLogService;

@WebMvcTest(
    controllers = AuditLogController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class AuditLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuditLogService auditLogService;

    // Create sample audit log
    private AuditLog createAuditLog() {

        AuditLog log = new AuditLog();

        log.setUsername("admin@hospital.com");
        log.setAction("GET");
        log.setHttpMethod("GET");
        log.setRequestPath("/api/patients");
        log.setStatus("SUCCESS");
        log.setDetails("Patient list retrieved successfully.");

        return log;
    }

    // Test 1: Get recent audit logs
    @Test
    void testGetRecentAuditLogs() throws Exception {

        AuditLog log = createAuditLog();

        when(auditLogService.getRecentAuditLogs())
            .thenReturn(List.of(log));

        mockMvc.perform(get("/api/audit-logs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].username")
                .value("admin@hospital.com"))
            .andExpect(jsonPath("$[0].action")
                .value("GET"))
            .andExpect(jsonPath("$[0].httpMethod")
                .value("GET"))
            .andExpect(jsonPath("$[0].requestPath")
                .value("/api/patients"))
            .andExpect(jsonPath("$[0].status")
                .value("SUCCESS"))
            .andExpect(jsonPath("$[0].details")
                .value("Patient list retrieved successfully."));

        verify(auditLogService).getRecentAuditLogs();
    }
}
