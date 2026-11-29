package com.ecommerce.order_service.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalControllerAdvice {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handle(ResourceNotFoundException e, WebRequest webRequest) {
        log.warn("Resource not found. Path: {}, Message: {}",
                webRequest.getDescription(false),
                e.getMessage()
        );
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());

        problemDetail.setTitle("Not Found");
        problemDetail.setProperty("resource", e.getResourceName());
        problemDetail.setProperty("field", e.getFieldName());
        problemDetail.setProperty("value", e.getFieldValue());
        setTimestampProperty(problemDetail);

        return problemDetail;
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ProblemDetail handle(ResourceAlreadyExistsException e, WebRequest webRequest) {
        log.warn("Resource already exists. Path: {}, Message: {}",
                webRequest.getDescription(false),
                e.getMessage()
        );
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());

        problemDetail.setTitle("Already Exists");
        problemDetail.setProperty("resource", e.getResourceName());
        problemDetail.setProperty("field", e.getFieldName());
        problemDetail.setProperty("value", e.getFieldValue());
        setTimestampProperty(problemDetail);

        return problemDetail;
    }

    @ExceptionHandler(ResourceNotAvailableException.class)
    public ProblemDetail handle(ResourceNotAvailableException e, WebRequest webRequest) {
        log.warn("Resource not available. Path: {}, Message: {}",
                webRequest.getDescription(false),
                e.getMessage()
        );
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());

        problemDetail.setTitle("Not Available");
        if (Objects.nonNull(e.getResourceName())) problemDetail.setProperty("resource", e.getResourceName());
        if (Objects.nonNull(e.getFieldName())) problemDetail.setProperty("field", e.getFieldName());
        if (Objects.nonNull(e.getFieldValue()))problemDetail.setProperty("value", e.getFieldValue());
        if (Objects.nonNull(e.getAction())) problemDetail.setProperty("action", e.getAction());
        setTimestampProperty(problemDetail);

        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handle(MethodArgumentNotValidException e, WebRequest webRequest) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Validation failed for one or more fields"
        );

        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors().forEach(fieldError ->
                errors.put(fieldError.getField(), fieldError.getDefaultMessage())
        );

        problemDetail.setTitle("Not Valid");
        problemDetail.setProperty("errors", errors);
        setTimestampProperty(problemDetail);

        return problemDetail;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handle(Exception e, WebRequest webRequest) {
        log.error("Unexpected error occurred. Path: {}, Message: {}",
                webRequest.getDescription(false),
                e.getMessage(),
                e
        );
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred"
        );

        problemDetail.setTitle("Internal Server Error");
        problemDetail.setProperty("timestamp", Instant.now());
        setTimestampProperty(problemDetail);

        return problemDetail;
    }

    private static void setTimestampProperty(ProblemDetail problemDetail) {
        problemDetail.setProperty("timestamp", Instant.now());
    }
}
