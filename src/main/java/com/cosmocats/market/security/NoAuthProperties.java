package com.cosmocats.market.security;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Identity of the mock user used by the {@code no-auth} profile ({@code app.security.no-auth.*}).
 *
 * @param username name of the mock user
 * @param roles    roles WITHOUT the {@code ROLE_} prefix, e.g. {@code COSMO_ADMIN}
 */
@ConfigurationProperties(prefix = "app.security.no-auth")
public record NoAuthProperties(
        @DefaultValue("local-dev-user") String username,
        @DefaultValue("COSMO_ADMIN") List<String> roles) {
}
