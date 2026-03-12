package com.software.auth_microservice.handler;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.software.auth_microservice.exception.ApiException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Agregas tu nuevo handler para ApiException
    @ExceptionHandler(ApiException.class)
    public ProblemDetail handleApiException(ApiException ex, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(ex.getStatus()); // ej. 400, 404, etc.
        problem.setTitle("Business Error");
        problem.setDetail(ex.getMessage());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validation Error");
        problem.setDetail(message);
        problem.setProperty("timestamp", java.time.Instant.now());

        return new ResponseEntity<>(problem, headers, status);
    }

    @ExceptionHandler({ RuntimeException.class })
    public ProblemDetail handleException(RuntimeException ex, HttpServletRequest request) {
        String errorId = UUID.randomUUID().toString();
        log.error("ErrorId: {} - Unexpected error", errorId, ex);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);

        problem.setTitle("Internal Server Error");
        problem.setDetail("Unexpected error occurred");
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("errorId", errorId);
        return problem;
    }

}
// public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
// private static final Logger log =
// LoggerFactory.getLogger(GlobalExceptionHandler.class);

// @ExceptionHandler(MethodArgumentNotValidException.class)
// public ProblemDetail handleValidationException(
// MethodArgumentNotValidException ex,
// HttpServletRequest request) {

// String message = ex.getBindingResult()
// .getFieldErrors()
// .stream()
// .map(error -> error.getDefaultMessage())
// .findFirst()
// .orElse("Validation error");

// ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

// problem.setTitle("Validation Error");
// problem.setDetail(message);
// problem.setProperty("timestamp", Instant.now());
// return problem;
// }

// @ExceptionHandler(ApiException.class)
// public ProblemDetail handleApiException(ApiException ex, HttpServletRequest
// request) {
// ProblemDetail problem = ProblemDetail.forStatus(ex.getStatus());

// problem.setTitle("Business Error");
// problem.setDetail(ex.getMessage());
// problem.setProperty("timestamp", Instant.now());

// return problem;
// }

// @ExceptionHandler(HttpMessageNotReadableException.class)
// public ProblemDetail handleBodyMissing(HttpMessageNotReadableException ex) {
// ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
// problem.setTitle("Bad Request");
// problem.setDetail("Request body is missing or invalid");

// return problem;
// }

// @ExceptionHandler({ RuntimeException.class })
// public ProblemDetail handleException(RuntimeException ex, HttpServletRequest
// request) {
// String errorId = UUID.randomUUID().toString();
// log.error("ErrorId: {} - Unexpected error", errorId, ex);
// ProblemDetail problem =
// ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);

// problem.setTitle("Internal Server Error");
// problem.setDetail("Unexpected error occurred");
// problem.setProperty("timestamp", Instant.now());
// problem.setProperty("errorId", errorId);
// return problem;
// }

// }