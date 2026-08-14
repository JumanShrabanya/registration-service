package com.versityweek.registration_service.exception;

public class MissingParticipantIdException extends RuntimeException {

    public MissingParticipantIdException(String message) {
        super(message);
    }
}
