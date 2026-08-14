package com.versityweek.registration_service.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(
        name = "registrations",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_event_participant",
                        columnNames = {"event_id", "participant_id"}
                )
        }
)
@Getter
public class Registration {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(name = "participant_id", nullable = false, updatable = false)
    private UUID participantId;

    @Column(name = "event_id", nullable = false, updatable = false)
    private UUID eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RegistrationStatus status;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private LocalDateTime registeredAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Registration() {
    }

    public Registration(UUID participantId, UUID eventId) {
        this.participantId = participantId;
        this.eventId = eventId;
        this.status = RegistrationStatus.REGISTERED;
        this.registeredAt = LocalDateTime.now(ZoneOffset.UTC);
        this.updatedAt = this.registeredAt;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public void cancel() {
        this.status = RegistrationStatus.CANCELLED;
    }
}
