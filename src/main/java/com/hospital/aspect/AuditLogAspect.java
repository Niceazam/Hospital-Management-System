
package com.hospital.aspect;

import jakarta.servlet.http.HttpServletRequest;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.hospital.service.AuditLogService;

@Aspect
@Component
public class AuditLogAspect {

	private final AuditLogService auditLogService;

	public AuditLogAspect(AuditLogService auditLogService) {
		this.auditLogService = auditLogService;
	}

	@Around("within(com.hospital.controller..*) && " + "!within(com.hospital.controller.AuditLogController)")
	public Object logApiActivity(ProceedingJoinPoint joinPoint) throws Throwable {

		String username = "ANONYMOUS";
		String httpMethod = "UNKNOWN";
		String requestPath = "UNKNOWN";

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication != null && authentication.isAuthenticated()) {

			username = authentication.getName();
		}

		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {

			HttpServletRequest request = attributes.getRequest();

			httpMethod = request.getMethod();
			requestPath = request.getRequestURI();
		}

		String action = joinPoint.getSignature().getDeclaringType().getSimpleName() + "."
				+ joinPoint.getSignature().getName();

		try {

			Object result = joinPoint.proceed();

			saveLog(username, action, httpMethod, requestPath, "SUCCESS", "Request completed");

			return result;

		} catch (Throwable exception) {

			saveLog(username, action, httpMethod, requestPath, "FAILED", exception.getClass().getSimpleName());

			throw exception;
		}
	}

	private void saveLog(String username, String action, String httpMethod, String requestPath, String status,
			String details) {

		try {
			auditLogService.saveAuditLog(username, action, httpMethod, requestPath, status, details);

		} catch (Exception exception) {

		}
	}
}
