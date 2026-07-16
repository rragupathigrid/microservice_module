package com.example.application.exception;

public class AuthServiceCommunicationException
        extends RuntimeException {

    public AuthServiceCommunicationException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}