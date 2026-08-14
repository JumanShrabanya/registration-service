package com.versityweek.registration_service.exception;

public class InvalidRegistrationStateException extends RuntimeException {

    public InvalidRegistrationStateException(String message) {
        super(message);
    }
}
