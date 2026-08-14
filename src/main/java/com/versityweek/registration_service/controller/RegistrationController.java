package com.versityweek.registration_service.controller;

import com.versityweek.registration_service.dto.request.CreateRegistrationRequest;
import com.versityweek.registration_service.dto.response.RegistrationResponse;
import com.versityweek.registration_service.security.CurrentParticipant;
import com.versityweek.registration_service.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistrationResponse create(@Valid @RequestBody CreateRegistrationRequest request,
                                       @CurrentParticipant UUID participantId) {
        return registrationService.create(participantId, request);
    }

    @GetMapping("/{registrationId}")
    public RegistrationResponse getById(@PathVariable UUID registrationId,
                                        @CurrentParticipant UUID participantId) {
        return registrationService.getById(participantId, registrationId);
    }

    @GetMapping("/me")
    public List<RegistrationResponse> getMine(@CurrentParticipant UUID participantId) {
        return registrationService.getMine(participantId);
    }

    @GetMapping("/event/{eventId}")
    public RegistrationResponse getByEvent(@PathVariable UUID eventId,
                                           @CurrentParticipant UUID participantId) {
        return registrationService.getByEvent(participantId, eventId);
    }

    @PatchMapping("/{registrationId}/cancel")
    public RegistrationResponse cancel(@PathVariable UUID registrationId,
                                       @CurrentParticipant UUID participantId) {
        return registrationService.cancel(participantId, registrationId);
    }
}
