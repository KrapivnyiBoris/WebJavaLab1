package com.cosmocats.market.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Local-development security ({@code --spring.profiles.active=no-auth}): no OAuth 2.0 server and no API key are
 * needed. Every request runs as a mock user whose roles come from {@code application-no-auth.yml}, so method
 * security still works. The perimeter stays closed: only {@code /api/v1/**} is reachable.
 */
@Slf4j
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(NoAuthProperties.class)
@Profile("no-auth")
public class NoAuthSecurityConfig {

    @Bean
    public SecurityFilterChain noAuthSecurityFilterChain(HttpSecurity http, NoAuthProperties properties,
            ObjectMapper objectMapper) throws Exception {
        log.warn("Profile 'no-auth' is active: authentication is DISABLED, every request runs as '{}' with roles {}. "
                + "Never use this profile in production.", properties.username(), properties.roles());
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new MockUserAuthenticationFilter(properties.username(), properties.roles()),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new ProblemDetailAuthenticationEntryPoint(objectMapper))
                        .accessDeniedHandler(new ProblemDetailAccessDeniedHandler(objectMapper)))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/**").authenticated()
                        .anyRequest().denyAll());
        return http.build();
    }
}
