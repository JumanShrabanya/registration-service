package com.versityweek.registration_service.controller;

import com.versityweek.registration_service.config.SecurityConfig;
import com.versityweek.registration_service.config.WebMvcConfig;
import com.versityweek.registration_service.model.RegistrationStatus;
import com.versityweek.registration_service.dto.request.CreateRegistrationRequest;
import com.versityweek.registration_service.dto.response.RegistrationResponse;
import com.versityweek.registration_service.security.AuthenticatedUser;
import com.versityweek.registration_service.security.CurrentParticipantArgumentResolver;
import com.versityweek.registration_service.security.JwtTokenValidator;
import com.versityweek.registration_service.security.RestAccessDeniedHandler;
import com.versityweek.registration_service.security.RestAuthenticationEntryPoint;
import com.versityweek.registration_service.service.RegistrationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = RegistrationController.class,
        properties = "app.jwt.secret=registration-test-secret-at-least-32-bytes"
)
@Import({
        SecurityConfig.class,
        RestAuthenticationEntryPoint.class,
        RestAccessDeniedHandler.class,
        CurrentParticipantArgumentResolver.class,
        JwtTokenValidator.class,
        WebMvcConfig.class
})
class RegistrationControllerTest {

    private static final UUID PARTICIPANT_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    private static final UUID EVENT_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");
    private static final UUID REGISTRATION_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000003");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RegistrationService registrationService;

    private static RequestPostProcessor participantAuth() {
        AuthenticatedUser user =
                new AuthenticatedUser("U123", List.of("PARTICIPANT"), PARTICIPANT_ID, null);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_PARTICIPANT"))));
    }

    private static RequestPostProcessor organizerAuth() {
        AuthenticatedUser user =
                new AuthenticatedUser("U999", List.of("ORGANIZER"), null, null);
        return authentication(new UsernamePasswordAuthenticationToken(
                user, null, List.of(new SimpleGrantedAuthority("ROLE_ORGANIZER"))));
    }

    private static RegistrationResponse sampleResponse(RegistrationStatus status) {
        return new RegistrationResponse(
                REGISTRATION_ID,
                PARTICIPANT_ID,
                EVENT_ID,
                status,
                LocalDateTime.of(2026, 8, 12, 10, 0),
                LocalDateTime.of(2026, 8, 12, 10, 0)
        );
    }

    @Test
    void create_returnsCreatedRegistration() throws Exception {
        RegistrationResponse response = sampleResponse(RegistrationStatus.REGISTERED);
        when(registrationService.create(eq(PARTICIPANT_ID), any(CreateRegistrationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"" + EVENT_ID + "\"}")
                        .with(participantAuth()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(REGISTRATION_ID.toString()))
                .andExpect(jsonPath("$.participantId").value(PARTICIPANT_ID.toString()))
                .andExpect(jsonPath("$.eventId").value(EVENT_ID.toString()))
                .andExpect(jsonPath("$.status").value("REGISTERED"));
    }

    @Test
    void create_returnsBadRequestWhenEventIdMissing() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .with(participantAuth()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void create_returnsUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"" + EVENT_ID + "\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void create_returnsForbiddenForNonParticipantRole() throws Exception {
        mockMvc.perform(post("/api/v1/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":\"" + EVENT_ID + "\"}")
                        .with(organizerAuth()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void getMine_returnsParticipantsRegistrations() throws Exception {
        when(registrationService.getMine(PARTICIPANT_ID))
                .thenReturn(List.of(sampleResponse(RegistrationStatus.REGISTERED)));

        mockMvc.perform(get("/api/v1/registrations/me").with(participantAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("REGISTERED"));
    }

    @Test
    void getById_returnsRegistration() throws Exception {
        when(registrationService.getById(PARTICIPANT_ID, REGISTRATION_ID))
                .thenReturn(sampleResponse(RegistrationStatus.REGISTERED));

        mockMvc.perform(get("/api/v1/registrations/" + REGISTRATION_ID).with(participantAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(REGISTRATION_ID.toString()));
    }

    @Test
    void getByEvent_returnsRegistration() throws Exception {
        when(registrationService.getByEvent(PARTICIPANT_ID, EVENT_ID))
                .thenReturn(sampleResponse(RegistrationStatus.REGISTERED));

        mockMvc.perform(get("/api/v1/registrations/event/" + EVENT_ID).with(participantAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventId").value(EVENT_ID.toString()));
    }

    @Test
    void cancel_cancelsOwnRegistration() throws Exception {
        when(registrationService.cancel(PARTICIPANT_ID, REGISTRATION_ID))
                .thenReturn(sampleResponse(RegistrationStatus.CANCELLED));

        mockMvc.perform(patch("/api/v1/registrations/" + REGISTRATION_ID + "/cancel")
                        .with(participantAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
