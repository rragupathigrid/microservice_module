package com.example.application.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(
            DownstreamServiceUnavailableException.class
    )
    public ResponseEntity<ApiError> handleServiceUnavailable(
            DownstreamServiceUnavailableException exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ApiError> handleCandidateNotFound(
            HttpClientErrorException.NotFound exception,
            HttpServletRequest request
    ) {
        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Candidate was not found",
                request.getRequestURI()
        );
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ApiError> handleClientError(
            HttpClientErrorException exception,
            HttpServletRequest request
    ) {
        HttpStatus resolved =
                HttpStatus.resolve(
                        exception.getStatusCode().value()
                );

        HttpStatus status = resolved == null
                ? HttpStatus.BAD_GATEWAY
                : resolved;

        return buildResponse(
                status,
                "Downstream service rejected the request",
                request.getRequestURI()
        );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            String path
    ) {
        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );

        return ResponseEntity
                .status(status)
                .body(body);
    }
}