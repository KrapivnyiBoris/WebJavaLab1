package com.cosmocats.market.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

/**
 * Security settings bound from {@code app.security.*}. Secrets are never hard-coded: they come from environment
 * variables with local-development defaults declared in application.yml.
 *
 * @param apiKey expected value of the {@code X-API-Key} header (used by the API key filter)
 * @param jwt    JWT-related settings
 */
@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(@NotBlank String apiKey, @DefaultValue Jwt jwt) {

    /** @param rolesClaim name of the JWT claim that holds the roles, e.g. {@code ["COSMO_ADMIN"]} */
    public record Jwt(@DefaultValue("roles") String rolesClaim) {
    }

    /** Keeps the API key out of logs. */
    @Override
    public String toString() {
        return "SecurityProperties[apiKey=***, jwt=" + jwt + "]";
    }
}
