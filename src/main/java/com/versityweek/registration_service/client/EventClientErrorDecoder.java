package com.versityweek.registration_service.client;

import com.versityweek.registration_service.exception.EventNotFoundException;
import com.versityweek.registration_service.exception.EventServiceUnavailableException;
import feign.Response;
import feign.codec.ErrorDecoder;

public class EventClientErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 404) {
            return new EventNotFoundException("Event not found");
        }
        if (response.status() >= 500) {
            return new EventServiceUnavailableException("Event service is unavailable, please try again later");
        }
        return new EventServiceUnavailableException("Unexpected response from event service (HTTP "
                + response.status() + ")");
    }
}
