package com.versityweek.registration_service.service;

import com.versityweek.registration_service.client.EventServiceClient;
import com.versityweek.registration_service.model.Registration;
import com.versityweek.registration_service.model.RegistrationStatus;
import com.versityweek.registration_service.dto.client.EventRegistrationInfo;
import com.versityweek.registration_service.dto.request.CreateRegistrationRequest;
import com.versityweek.registration_service.dto.response.RegistrationResponse;
import com.versityweek.registration_service.exception.DuplicateRegistrationException;
import com.versityweek.registration_service.exception.EventNotFoundException;
import com.versityweek.registration_service.exception.EventNotRegisterableException;
import com.versityweek.registration_service.exception.InvalidRegistrationStateException;
import com.versityweek.registration_service.exception.RegistrationNotFoundException;
import com.versityweek.registration_service.repository.RegistrationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private EventServiceClient eventServiceClient;

    @InjectMocks
    private RegistrationService registrationService;

    private UUID participantId;
    private UUID eventId;
    private EventRegistrationInfo registerableInfo;

    @BeforeEach
    void setUp() {
        participantId = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
        eventId = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
        registerableInfo = new EventRegistrationInfo(eventId, "PUBLISHED", true, true);
    }

    @Test
    void create_savesRegistrationWhenEventIsRegisterable() {
        when(eventServiceClient.getRegistrationInfo(eventId)).thenReturn(registerableInfo);
        when(registrationRepository.existsByEventIdAndParticipantId(eventId, participantId)).thenReturn(false);
        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RegistrationResponse response =
                registrationService.create(participantId, new CreateRegistrationRequest(eventId));

        assertThat(response.participantId()).isEqualTo(participantId);
        assertThat(response.eventId()).isEqualTo(eventId);
        assertThat(response.status()).isEqualTo(RegistrationStatus.REGISTERED);
        assertThat(response.registeredAt()).isNotNull();
        assertThat(response.updatedAt()).isNotNull();
        verify(registrationRepository).save(any(Registration.class));
    }

    @Test
    void create_rejectsDuplicateRegistration() {
        when(eventServiceClient.getRegistrationInfo(eventId)).thenReturn(registerableInfo);
        when(registrationRepository.existsByEventIdAndParticipantId(eventId, participantId)).thenReturn(true);

        assertThatThrownBy(() -> registrationService.create(participantId, new CreateRegistrationRequest(eventId)))
                .isInstanceOf(DuplicateRegistrationException.class);

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void create_rejectsEventThatIsNotPublished() {
        EventRegistrationInfo draftInfo = new EventRegistrationInfo(eventId, "DRAFT", true, true);
        when(eventServiceClient.getRegistrationInfo(eventId)).thenReturn(draftInfo);

        assertThatThrownBy(() -> registrationService.create(participantId, new CreateRegistrationRequest(eventId)))
                .isInstanceOf(EventNotRegisterableException.class);

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void create_rejectsEventWhenRegistrationIsClosed() {
        EventRegistrationInfo closedInfo = new EventRegistrationInfo(eventId, "PUBLISHED", false, true);
        when(eventServiceClient.getRegistrationInfo(eventId)).thenReturn(closedInfo);

        assertThatThrownBy(() -> registrationService.create(participantId, new CreateRegistrationRequest(eventId)))
                .isInstanceOf(EventNotRegisterableException.class);

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void create_rejectsEventWhenCapacityIsFull() {
        EventRegistrationInfo fullInfo = new EventRegistrationInfo(eventId, "PUBLISHED", true, false);
        when(eventServiceClient.getRegistrationInfo(eventId)).thenReturn(fullInfo);

        assertThatThrownBy(() -> registrationService.create(participantId, new CreateRegistrationRequest(eventId)))
                .isInstanceOf(EventNotRegisterableException.class);

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void create_propagatesEventNotFound() {
        when(eventServiceClient.getRegistrationInfo(eventId))
                .thenThrow(new EventNotFoundException("Event not found"));

        assertThatThrownBy(() -> registrationService.create(participantId, new CreateRegistrationRequest(eventId)))
                .isInstanceOf(EventNotFoundException.class);

        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void cancel_cancelsOwnRegisteredRegistration() {
        Registration registration = new Registration(participantId, eventId);
        when(registrationRepository.findByIdAndParticipantId(any(UUID.class), any(UUID.class)))
                .thenReturn(Optional.of(registration));

        RegistrationResponse response = registrationService.cancel(participantId, UUID.randomUUID());

        assertThat(response.status()).isEqualTo(RegistrationStatus.CANCELLED);
    }

    @Test
    void cancel_throwsWhenRegistrationDoesNotBelongToParticipant() {
        when(registrationRepository.findByIdAndParticipantId(any(UUID.class), any(UUID.class)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.cancel(participantId, UUID.randomUUID()))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void cancel_rejectsNonRegisteredStatus() {
        Registration registration = new Registration(participantId, eventId);
        registration.cancel();
        when(registrationRepository.findByIdAndParticipantId(any(UUID.class), any(UUID.class)))
                .thenReturn(Optional.of(registration));

        assertThatThrownBy(() -> registrationService.cancel(participantId, UUID.randomUUID()))
                .isInstanceOf(InvalidRegistrationStateException.class);
    }

    @Test
    void getById_returnsRegistrationForOwner() {
        Registration registration = new Registration(participantId, eventId);
        when(registrationRepository.findByIdAndParticipantId(any(UUID.class), any(UUID.class)))
                .thenReturn(Optional.of(registration));

        RegistrationResponse response = registrationService.getById(participantId, UUID.randomUUID());

        assertThat(response.participantId()).isEqualTo(participantId);
        assertThat(response.eventId()).isEqualTo(eventId);
    }

    @Test
    void getById_throwsWhenRegistrationDoesNotBelongToParticipant() {
        when(registrationRepository.findByIdAndParticipantId(any(UUID.class), any(UUID.class)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.getById(participantId, UUID.randomUUID()))
                .isInstanceOf(RegistrationNotFoundException.class);
    }

    @Test
    void getMine_returnsAllRegistrationsForParticipant() {
        Registration first = new Registration(participantId, eventId);
        Registration second = new Registration(participantId, UUID.randomUUID());
        when(registrationRepository.findAllByParticipantIdOrderByRegisteredAtDesc(participantId))
                .thenReturn(List.of(first, second));

        List<RegistrationResponse> responses = registrationService.getMine(participantId);

        assertThat(responses).hasSize(2);
    }

    @Test
    void getByEvent_returnsRegistrationForParticipant() {
        Registration registration = new Registration(participantId, eventId);
        when(registrationRepository.findByEventIdAndParticipantId(eventId, participantId))
                .thenReturn(Optional.of(registration));

        RegistrationResponse response = registrationService.getByEvent(participantId, eventId);

        assertThat(response.eventId()).isEqualTo(eventId);
    }

    @Test
    void getByEvent_throwsWhenNotRegistered() {
        when(registrationRepository.findByEventIdAndParticipantId(eventId, participantId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> registrationService.getByEvent(participantId, eventId))
                .isInstanceOf(RegistrationNotFoundException.class);
    }
}
