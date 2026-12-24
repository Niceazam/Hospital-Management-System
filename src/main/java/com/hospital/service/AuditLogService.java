
package com.hospital.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hospital.entity.AuditLog;
import com.hospital.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void saveAuditLog(
            String username,
            String action,
            String httpMethod,
            String requestPath,
            String status,
            String details) {

        AuditLog auditLog = new AuditLog();

        auditLog.setUsername(username);
        auditLog.setAction(action);
        auditLog.setHttpMethod(httpMethod);
        auditLog.setRequestPath(requestPath);
        auditLog.setStatus(status);
        auditLog.setDetails(details);

        auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getRecentAuditLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }
}
