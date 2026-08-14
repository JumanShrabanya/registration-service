package com.versityweek.registration_service.client;

import com.versityweek.registration_service.dto.client.EventRegistrationInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@FeignClient(
        name = "event-service",
        url = "${app.client.event-service.base-url}",
        configuration = FeignClientConfig.class
)
public interface EventClient {

    @GetMapping("/api/v1/events/{eventId}/registration-info")
    EventRegistrationInfo getRegistrationInfo(@PathVariable("eventId") UUID eventId);
}
