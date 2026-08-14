package com.versityweek.registration_service.client;

import com.versityweek.registration_service.dto.client.EventRegistrationInfo;
import com.versityweek.registration_service.exception.EventServiceUnavailableException;
import feign.FeignException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EventServiceClient {

    private final EventClient eventClient;

    public EventServiceClient(EventClient eventClient) {
        this.eventClient = eventClient;
    }

    public EventRegistrationInfo getRegistrationInfo(UUID eventId) {
        try {
            return eventClient.getRegistrationInfo(eventId);
        } catch (FeignException e) {
            throw new EventServiceUnavailableException("Unable to reach event service", e);
        }
    }
}
