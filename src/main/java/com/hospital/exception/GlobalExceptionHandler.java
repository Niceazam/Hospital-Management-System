
package com.hospital.exception;
import org.springframework.security.authentication.BadCredentialsException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Common error response
    private Map<String, Object> createErrorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        Map<String, Object> error = new LinkedHashMap<>();

        error.put("timestamp", Instant.now());
        error.put("status", status.value());
        error.put("error", status.getReasonPhrase());
        error.put("message", message);
        error.put("path", request.getRequestURI());

        return error;
    }

    // Common response helper
    private ResponseEntity<Map<String, Object>> createResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request) {

        return new ResponseEntity<>(
                createErrorResponse(status, message, request),
                status);
    }

    // Validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        });

        Map<String, Object> response = createErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request);

        response.put("fieldErrors", fieldErrors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    // Patient not found
    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePatientNotFound(
            PatientNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Doctor not found
    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleDoctorNotFound(
            DoctorNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Appointment not found
    @ExceptionHandler(AppointmentNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAppointmentNotFound(
            AppointmentNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Billing not found
    @ExceptionHandler(BillingNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBillingNotFound(
            BillingNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Medical record not found
    @ExceptionHandler(MedicalRecordNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleMedicalRecordNotFound(
            MedicalRecordNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Prescription not found
    @ExceptionHandler(PrescriptionNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handlePrescriptionNotFound(
            PrescriptionNotFoundException ex,
            HttpServletRequest request) {

        return createResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    // Appointment double-booking conflict
    @ExceptionHandler(AppointmentConflictException.class)
    public ResponseEntity<Map<String, Object>> handleAppointmentConflict(
            AppointmentConflictException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request);
    }

    // Constraint validation errors
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request);
    }

    // Invalid JSON request body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid or missing request body",
                request);
    }

    // Invalid parameter type
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid value for parameter: " + ex.getName(),
                request);
    }

    // Database constraint errors
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.CONFLICT,
                "Database constraint violation. Check your submitted data.",
                request);
    }
 // Access denied - user does not have required permission
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAuthorizationDenied(
            AuthorizationDeniedException ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.FORBIDDEN,
                "You do not have permission to access this resource.",
                request
        );
    }

 // General Spring Security access denied
 @ExceptionHandler(AccessDeniedException.class)
 public ResponseEntity<Map<String, Object>> handleAccessDenied(
         AccessDeniedException ex,
         HttpServletRequest request) {

     return createResponse(
             HttpStatus.FORBIDDEN,
             "You do not have permission to access this resource.",
             request
     );
 }

    // Unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(
            Exception ex,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                request);
    }
 // Invalid login credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(
            BadCredentialsException exception,
            HttpServletRequest request) {

        return createResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password",
                request
        );
    }
}
