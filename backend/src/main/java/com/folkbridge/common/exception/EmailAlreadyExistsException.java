package com.folkbridge.common.exception;

/** Thrown when a registration email is already taken. Mapped to HTTP 409. */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
