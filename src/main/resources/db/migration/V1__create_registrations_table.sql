CREATE TABLE registrations (
    id UUID PRIMARY KEY,
    participant_id UUID NOT NULL,
    event_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,
    registered_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_event_participant UNIQUE (event_id, participant_id)
);

CREATE INDEX idx_registrations_participant_id ON registrations (participant_id);
