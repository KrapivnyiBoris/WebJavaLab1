package com.cosmocats.market.security;

import org.springframework.security.core.AuthenticationException;

/** Raised by {@link ApiKeyAuthenticationFilter} when the {@code X-API-Key} header is missing or wrong. */
public class InvalidApiKeyException extends AuthenticationException {

    public InvalidApiKeyException(String message) {
        super(message);
    }
}
