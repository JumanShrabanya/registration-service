package com.versityweek.registration_service.security;

import com.nimbusds.jwt.JWTClaimsSet;

import java.text.ParseException;
import java.util.List;
import java.util.UUID;

import com.versityweek.registration_service.exception.InvalidJwtTokenException;

public record AuthenticatedUser(
        String subject,
        List<String> roles,
        UUID participantId,
        UUID collegeId
) {

    public static AuthenticatedUser from(JWTClaimsSet claims) {
        try {
            return new AuthenticatedUser(
                    claims.getSubject(),
                    claims.getStringListClaim("roles"),
                    parseUuid(claims.getStringClaim("participantId")),
                    parseUuid(claims.getStringClaim("collegeId"))
            );
        } catch (ParseException e) {
            throw new InvalidJwtTokenException("Token claims could not be parsed");
        }
    }

    private static UUID parseUuid(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
