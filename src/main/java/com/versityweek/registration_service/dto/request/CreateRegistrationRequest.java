package com.versityweek.registration_service.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateRegistrationRequest(
        @NotNull(message = "eventId is required")
        UUID eventId
) {
}
