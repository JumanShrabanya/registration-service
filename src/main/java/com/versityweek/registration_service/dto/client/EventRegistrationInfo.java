package com.versityweek.registration_service.dto.client;

import java.util.UUID;

public record EventRegistrationInfo(
        UUID eventId,
        String status,
        boolean registrationOpen,
        boolean capacityAvailable
) {

    public boolean isPublished() {
        return "PUBLISHED".equalsIgnoreCase(status);
    }
}
