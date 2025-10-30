package com.bivgroup.config;

import com.bivgroup.exception.FeedbackNotFoundException;
import com.bivgroup.exception.ValidationException;
import com.bivgroup.model.dto.ApiResponse;
import com.bivgroup.model.dto.ErrorDetails;
import com.bivgroup.model.dto.FieldError;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    private static final Map<Class<? extends Exception>, HttpStatus> EXCEPTION_STATUS_MAP = Map.of(
            ValidationException.class, HttpStatus.BAD_REQUEST,
            FeedbackNotFoundException.class, HttpStatus.NOT_FOUND,
            MethodArgumentNotValidException.class, HttpStatus.BAD_REQUEST,
            ConstraintViolationException.class, HttpStatus.BAD_REQUEST
    );

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleException(
            Exception ex,
            WebRequest request,
            HttpServletRequest httpRequest) {

        HttpStatus status = EXCEPTION_STATUS_MAP.getOrDefault(ex.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
        ErrorDetails errorDetails = createErrorDetailsBuilder(ex, status, httpRequest).build();

        logErrorBasedOnSeverity(ex, status);

        return ResponseEntity.status(status)
                .body(ApiResponse.error(errorDetails.getMessage(), errorDetails));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest httpRequest) {

        List<FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldError(
                        error.getField(),
                        error.getRejectedValue(),
                        error.getDefaultMessage()
                ))
                .toList();

        String message = "Validation failed for " + fieldErrors.size() + " field(s)";

        ErrorDetails errorDetails = ErrorDetails.builder()
                .message(message)
                .errorCode("VALIDATION_FAILED")
                .status(HttpStatus.BAD_REQUEST.value())
                .path(httpRequest.getRequestURI())
                .timestamp(LocalDateTime.now())
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Validation error: {} - Fields: {}", message,
                fieldErrors.stream().map(FieldError::getField).toList());

        return ResponseEntity.badRequest()
                .body(ApiResponse.error(message, errorDetails));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest httpRequest) {

        List<FieldError> fieldErrors = ex.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String fieldName = extractFieldName(violation.getPropertyPath().toString());
                    return new FieldError(fieldName, null, violation.getMessage());
                })
                .toList();

        ErrorDetails errorDetails = ErrorDetails.builder()
                .message("Constraint violation")
                .errorCode("CONSTRAINT_VIOLATION")
                .status(HttpStatus.BAD_REQUEST.value())
                .path(httpRequest.getRequestURI())
                .timestamp(LocalDateTime.now())
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Constraint violation: {}", fieldErrors);

        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Constraint violation", errorDetails));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ErrorDetails>> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest httpRequest) {

        String message = "Invalid JSON format in request body";
        if (ex.getCause() instanceof InvalidFormatException) {
            message = "Invalid format for one of the fields";
        }

        ErrorDetails errorDetails = createErrorDetailsBuilder(ex, HttpStatus.BAD_REQUEST, httpRequest)
                .message(message)
                .errorCode("INVALID_JSON")
                .build();

        log.warn("JSON parsing error: {}", ex.getMessage());

        return ResponseEntity.badRequest()
                .body(ApiResponse.error(message, errorDetails));
    }

    // ========== PRIVATE METHODS ==========

    private ErrorDetails.ErrorDetailsBuilder createErrorDetailsBuilder(
            Exception ex, HttpStatus status, HttpServletRequest request) {
        return ErrorDetails.builder()
                .message(getUserFriendlyMessage(ex, status))
                .errorCode(generateErrorCode(ex))
                .status(status.value())
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .debugMessage(status.is5xxServerError() ? null : ex.getMessage());
    }

    private String getUserFriendlyMessage(Exception ex, HttpStatus status) {
        if (ex instanceof ValidationException) return ex.getMessage();
        if (ex instanceof FeedbackNotFoundException) return ex.getMessage();

        return switch (status) {
            case BAD_REQUEST -> "Invalid request parameters";
            case NOT_FOUND -> "Requested resource not found";
            case INTERNAL_SERVER_ERROR -> "An unexpected error occurred";
            default -> "An error occurred";
        };
    }

    private String generateErrorCode(Exception ex) {
        return ex.getClass().getSimpleName()
                .replace("Exception", "")
                .toUpperCase();
    }

    private String extractFieldName(String propertyPath) {
        // Из "create.arg0.userEmail" извлекаем "userEmail"
        String[] parts = propertyPath.split("\\.");
        return parts.length > 0 ? parts[parts.length - 1] : propertyPath;
    }

    private void logErrorBasedOnSeverity(Exception ex, HttpStatus status) {
        if (status.is5xxServerError()) {
            log.error("Server error [{}]: {}", status.value(), ex.getMessage(), ex);
        } else {
            log.warn("Client error [{}]: {}", status.value(), ex.getMessage());
        }
    }
}
