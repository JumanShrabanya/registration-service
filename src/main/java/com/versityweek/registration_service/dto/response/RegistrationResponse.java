package com.versityweek.registration_service.dto.response;

import com.versityweek.registration_service.model.Registration;
import com.versityweek.registration_service.model.RegistrationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record RegistrationResponse(
        UUID id,
        UUID participantId,
        UUID eventId,
        RegistrationStatus status,
        LocalDateTime registeredAt,
        LocalDateTime updatedAt
) {

    public static RegistrationResponse from(Registration registration) {
        return new RegistrationResponse(
                registration.getId(),
                registration.getParticipantId(),
                registration.getEventId(),
                registration.getStatus(),
                registration.getRegisteredAt(),
                registration.getUpdatedAt()
        );
    }
}
