package com.versityweek.registration_service.service;

import com.versityweek.registration_service.client.EventServiceClient;
import com.versityweek.registration_service.model.Registration;
import com.versityweek.registration_service.model.RegistrationStatus;
import com.versityweek.registration_service.dto.client.EventRegistrationInfo;
import com.versityweek.registration_service.dto.request.CreateRegistrationRequest;
import com.versityweek.registration_service.dto.response.RegistrationResponse;
import com.versityweek.registration_service.exception.DuplicateRegistrationException;
import com.versityweek.registration_service.exception.EventNotRegisterableException;
import com.versityweek.registration_service.exception.InvalidRegistrationStateException;
import com.versityweek.registration_service.exception.RegistrationNotFoundException;
import com.versityweek.registration_service.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventServiceClient eventServiceClient;

    public RegistrationService(RegistrationRepository registrationRepository,
                               EventServiceClient eventServiceClient) {
        this.registrationRepository = registrationRepository;
        this.eventServiceClient = eventServiceClient;
    }

    @Transactional
    public RegistrationResponse create(UUID participantId, CreateRegistrationRequest request) {
        UUID eventId = request.eventId();

        EventRegistrationInfo info = eventServiceClient.getRegistrationInfo(eventId);

        if (!info.isPublished()) {
            throw new EventNotRegisterableException("Event is not open for registration");
        }
        if (!info.registrationOpen()) {
            throw new EventNotRegisterableException("Registration for this event is closed");
        }
        if (!info.capacityAvailable()) {
            throw new EventNotRegisterableException("Event has reached full capacity");
        }

        if (registrationRepository.existsByEventIdAndParticipantId(eventId, participantId)) {
            throw new DuplicateRegistrationException("You are already registered for this event");
        }

        Registration registration = registrationRepository.save(new Registration(participantId, eventId));
        return RegistrationResponse.from(registration);
    }

    @Transactional
    public RegistrationResponse cancel(UUID participantId, UUID registrationId) {
        Registration registration = registrationRepository
                .findByIdAndParticipantId(registrationId, participantId)
                .orElseThrow(() -> new RegistrationNotFoundException("Registration not found"));

        if (registration.getStatus() != RegistrationStatus.REGISTERED) {
            throw new InvalidRegistrationStateException(
                    "Only REGISTERED registrations can be cancelled");
        }

        registration.cancel();
        return RegistrationResponse.from(registration);
    }

    public RegistrationResponse getById(UUID participantId, UUID registrationId) {
        return registrationRepository
                .findByIdAndParticipantId(registrationId, participantId)
                .map(RegistrationResponse::from)
                .orElseThrow(() -> new RegistrationNotFoundException("Registration not found"));
    }

    public List<RegistrationResponse> getMine(UUID participantId) {
        return registrationRepository
                .findAllByParticipantIdOrderByRegisteredAtDesc(participantId)
                .stream()
                .map(RegistrationResponse::from)
                .toList();
    }

    public RegistrationResponse getByEvent(UUID participantId, UUID eventId) {
        return registrationRepository
                .findByEventIdAndParticipantId(eventId, participantId)
                .map(RegistrationResponse::from)
                .orElseThrow(() -> new RegistrationNotFoundException(
                        "You are not registered for this event"));
    }
}
