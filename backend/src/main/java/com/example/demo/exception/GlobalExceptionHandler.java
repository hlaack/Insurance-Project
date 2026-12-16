package com.example.demo.exception;

import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleEntityNotFound(EntityNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Entity Not Found Error");

        return problem;
    }

    @ExceptionHandler(BlankOrNullParameterException.class)
    public ProblemDetail handleBlankOrNullParameter(BlankOrNullParameterException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Blank or Null Parameter Error");

        return problem;
    }

    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail handlePropertyReference(PropertyReferenceException exception) {
        String badProperty = exception.getPropertyName();
        String entityName = exception.getType().getType().getSimpleName();

        String message = String.format("Invalid field '%s'. Please check fields for %s.", badProperty, entityName);

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                message);
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Invalid Property Error");

        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "One or more fields failed validation");
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Validation Error");

        List<Map<String, String>> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value"
                )).toList();

        problem.setProperty("errors", errors);

        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "The request conflicts with existing data");
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Data Integrity Violation Error");

        log.warn("Data integrity violation", exception);

        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred");
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Generic Error");

        log.error("Unhandled exception", exception);

        return problem;
    }

    @ExceptionHandler(InvalidStatusTransitionException.class)
    public ProblemDetail handleInvalidStatusTransition(InvalidStatusTransitionException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problem.setProperty("originalStatus", exception.getOriginalStatus());
        problem.setProperty("transitionToStatus", exception.getTransitionToStatus());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Invalid Status Transition Error");

        return problem;
    }

    @ExceptionHandler(ClaimNotReadyException.class)
    public ProblemDetail handleClaimNotReady(ClaimNotReadyException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problem.setProperty("issues", exception.getIssues());
        problem.setProperty("transitionToStatus", exception.getTransitionToStatus());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Claim Not Ready To Transition");

        return problem;
    }

    @ExceptionHandler(ClaimLockedException.class)
    public ProblemDetail handleClaimLocked(ClaimLockedException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
        problem.setProperty("attemptedChanges", exception.getAttemptedChanges());
        problem.setProperty("currentStatus", exception.getCurrentStatus());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Claim Locked");

        return problem;
    }

    @ExceptionHandler(InvalidSearchCriteriaException.class)
    public ProblemDetail handleInvalidSearchCriteria(InvalidSearchCriteriaException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
        problem.setProperty("contradictions", exception.getInvalidCriteria());
        problem.setProperty("timestamp", Instant.now());
        problem.setTitle("Invalid Search Criteria");

        return problem;
    }

}
