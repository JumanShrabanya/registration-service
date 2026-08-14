package com.versityweek.registration_service.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.versityweek.registration_service.exception.InvalidJwtTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenValidatorTest {

    private static final String SECRET = "registration-test-secret-at-least-32-bytes";
    private static final UUID PARTICIPANT_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000001");
    private static final UUID COLLEGE_ID = UUID.fromString("aaaaaaaa-0000-0000-0000-000000000002");

    private JwtTokenValidator validator;

    @BeforeEach
    void setUp() {
        validator = new JwtTokenValidator(SECRET);
    }

    private String sign(JWTClaimsSet claims) throws Exception {
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        signedJWT.sign(new MACSigner(SECRET));
        return signedJWT.serialize();
    }

    private JWTClaimsSet validClaims() {
        return new JWTClaimsSet.Builder()
                .subject("U123")
                .claim("roles", List.of("PARTICIPANT"))
                .claim("participantId", PARTICIPANT_ID.toString())
                .claim("collegeId", COLLEGE_ID.toString())
                .expirationTime(new Date(System.currentTimeMillis() + 60_000))
                .build();
    }

    @Test
    void validateAndParse_returnsAuthenticatedUserForValidToken() throws Exception {
        AuthenticatedUser user = validator.validateAndParse(sign(validClaims()));

        assertThat(user.subject()).isEqualTo("U123");
        assertThat(user.roles()).containsExactly("PARTICIPANT");
        assertThat(user.participantId()).isEqualTo(PARTICIPANT_ID);
        assertThat(user.collegeId()).isEqualTo(COLLEGE_ID);
    }

    @Test
    void validateAndParse_throwsForExpiredToken() throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .expirationTime(new Date(System.currentTimeMillis() - 60_000))
                .build();

        assertThatThrownBy(() -> validator.validateAndParse(sign(claims)))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void validateAndParse_throwsForTamperedSignature() throws Exception {
        String token = sign(validClaims());
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertThatThrownBy(() -> validator.validateAndParse(tampered))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void validateAndParse_throwsForMalformedToken() {
        assertThatThrownBy(() -> validator.validateAndParse("not-a-jwt"))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void validateAndParse_throwsForSignatureWithWrongSecret() throws Exception {
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), validClaims());
        signedJWT.sign(new MACSigner("a-different-secret-that-is-also-long-enough!!"));
        String token = signedJWT.serialize();

        assertThatThrownBy(() -> validator.validateAndParse(token))
                .isInstanceOf(InvalidJwtTokenException.class);
    }

    @Test
    void validateAndParse_allowsMissingParticipantId() throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("U123")
                .claim("roles", List.of("PARTICIPANT"))
                .expirationTime(new Date(System.currentTimeMillis() + 60_000))
                .build();

        AuthenticatedUser user = validator.validateAndParse(sign(claims));

        assertThat(user.participantId()).isNull();
        assertThat(user.collegeId()).isNull();
    }
}
