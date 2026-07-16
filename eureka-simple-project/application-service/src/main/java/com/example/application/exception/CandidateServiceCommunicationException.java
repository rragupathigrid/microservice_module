package com.example.application.exception;

public class CandidateServiceCommunicationException
        extends RuntimeException {

    public CandidateServiceCommunicationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}