package com.versityweek.registration_service.repository;

import com.versityweek.registration_service.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistrationRepository extends JpaRepository<Registration, UUID> {

    Optional<Registration> findByIdAndParticipantId(UUID id, UUID participantId);

    Optional<Registration> findByEventIdAndParticipantId(UUID eventId, UUID participantId);

    boolean existsByEventIdAndParticipantId(UUID eventId, UUID participantId);

    List<Registration> findAllByParticipantIdOrderByRegisteredAtDesc(UUID participantId);

    List<Registration> findAllByEventIdOrderByRegisteredAtDesc(UUID eventId);
}
