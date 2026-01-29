package com.cbam.backend.common.exceptions;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.MDC;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String TRACE_ID_KEY = "traceId";

    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        enrich(pd, request);
        pd.setProperty("code", ex.getCode());

        // 4xx are expected-ish → warn, no stack trace spam
        if (ex.getStatus().is4xxClientError()) {
            org.slf4j.LoggerFactory.getLogger(getClass())
                    .warn("API error: status={} code={} path={} msg={} traceId={}",
                            ex.getStatus().value(),
                            ex.getCode(),
                            request.getRequestURI(),
                            ex.getMessage(),
                            MDC.get(TRACE_ID_KEY));
        } else {
            org.slf4j.LoggerFactory.getLogger(getClass())
                    .error("API error: status={} code={} path={} traceId={}",
                            ex.getStatus().value(),
                            ex.getCode(),
                            request.getRequestURI(),
                            MDC.get(TRACE_ID_KEY),
                            ex);
        }

        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setDetail("Validation failed");
        enrich(pd, request);

        Map<String, String> errors = new HashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.put(fe.getField(), fe.getDefaultMessage());
        }
        pd.setProperty("code", "VALIDATION_ERROR");
        pd.setProperty("errors", errors);

        org.slf4j.LoggerFactory.getLogger(getClass())
                .warn("Validation failed: path={} errors={} traceId={}",
                        request.getRequestURI(),
                        errors.keySet(),
                        MDC.get(TRACE_ID_KEY));

        return pd;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        pd.setDetail("Forbidden");
        enrich(pd, request);
        pd.setProperty("code", "FORBIDDEN");
        org.slf4j.LoggerFactory.getLogger(getClass())
                .warn("Forbidden: path={} traceId={}", request.getRequestURI(), MDC.get(TRACE_ID_KEY));
        return pd;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        // Optional: keep DB errors stable to callers
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setDetail("Conflict");
        enrich(pd, request);
        pd.setProperty("code", "CONSTRAINT_VIOLATION");

        org.slf4j.LoggerFactory.getLogger(getClass())
                .warn("DB constraint violation: path={} traceId={}", request.getRequestURI(), MDC.get(TRACE_ID_KEY), ex);

        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnknown(Exception ex, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setDetail("Internal server error");
        enrich(pd, request);
        pd.setProperty("code", "INTERNAL_ERROR");

        org.slf4j.LoggerFactory.getLogger(getClass())
                .error("Unhandled error: path={} traceId={}", request.getRequestURI(), MDC.get(TRACE_ID_KEY), ex);

        return pd;
    }

    private void enrich(ProblemDetail pd, HttpServletRequest request) {
        pd.setTitle(pd.getStatus() >= 500 ? "Server Error" : "Request Error");
        pd.setInstance(java.net.URI.create(request.getRequestURI()));
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        pd.setProperty("traceId", MDC.get(TRACE_ID_KEY));
    }
}
