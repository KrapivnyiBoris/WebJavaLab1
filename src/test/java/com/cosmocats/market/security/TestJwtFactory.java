package com.cosmocats.market.security;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * Test helper that plays the role of an OAuth 2.0 authorization server: it generates an RSA key pair in memory
 * (so no private key is ever stored in the repository), publishes the PUBLIC half as JWKS and signs RS256 JWTs.
 */
public final class TestJwtFactory {

    public static final String ROLES_CLAIM = "roles";

    private final RSAKey rsaKey;

    public TestJwtFactory(String keyId) {
        try {
            this.rsaKey = new RSAKeyGenerator(2048)
                    .keyID(keyId)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256)
                    .generate();
        } catch (JOSEException e) {
            throw new IllegalStateException("Cannot generate test RSA key", e);
        }
    }

    /** JSON of the JWKS endpoint; contains the public key only. */
    public String jwksJson() {
        return new JWKSet(rsaKey.toPublicJWK()).toString();
    }

    public String token(String subject, List<String> roles) {
        return token(subject, roles, Instant.now().plusSeconds(300));
    }

    public String token(String subject, List<String> roles, Instant expiresAt) {
        try {
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(subject)
                    .issueTime(Date.from(Instant.now().minusSeconds(10)))
                    .expirationTime(Date.from(expiresAt))
                    .claim(ROLES_CLAIM, roles)
                    .build();
            SignedJWT jwt = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256)
                            .keyID(rsaKey.getKeyID())
                            .type(JOSEObjectType.JWT)
                            .build(),
                    claims);
            jwt.sign(new RSASSASigner(rsaKey));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("Cannot sign test JWT", e);
        }
    }
}
