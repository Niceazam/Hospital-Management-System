
package com.hospital.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.hospital.entity.AuditLog;
import com.hospital.repository.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    // Test 1: Save audit log successfully
    @Test
    void testSaveAuditLog() {

        auditLogService.saveAuditLog(
                "admin@hospital.com",
                "CREATE",
                "POST",
                "/api/patients",
                "SUCCESS",
                "Patient created successfully"
        );

        verify(auditLogRepository, times(1))
                .save(any(AuditLog.class));
    }

    // Test 2: Get recent audit logs
    @Test
    void testGetRecentAuditLogs() {

        AuditLog auditLog = new AuditLog();

        when(auditLogRepository.findTop100ByOrderByCreatedAtDesc())
                .thenReturn(List.of(auditLog));

        List<AuditLog> result =
                auditLogService.getRecentAuditLogs();

        assertNotNull(result);
        assertEquals(1, result.size());

        verify(auditLogRepository)
                .findTop100ByOrderByCreatedAtDesc();
    }

    // Test 3: Get recent audit logs when no records exist
    @Test
    void testGetRecentAuditLogsWhenEmpty() {

        when(auditLogRepository.findTop100ByOrderByCreatedAtDesc())
                .thenReturn(List.of());

        List<AuditLog> result =
                auditLogService.getRecentAuditLogs();

        assertNotNull(result);
        assertEquals(0, result.size());
    }
}
