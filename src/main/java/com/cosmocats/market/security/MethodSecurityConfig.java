package com.cosmocats.market.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * Enables {@code @PreAuthorize} on the service layer. Kept separate from {@link SecurityConfig} because it is
 * profile-independent: method security must also work in the {@code no-auth} profile.
 */
@Configuration
@EnableMethodSecurity
public class MethodSecurityConfig {
}