package com.cosmocats.market.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * First gate of the filter chain: every request must carry a valid {@code X-API-Key} header.
 * The filter only lets the request through, it does NOT authenticate anybody: the caller still has to present
 * a valid Bearer JWT. A missing or wrong key stops the chain and is answered by the
 * {@link AuthenticationEntryPoint} with {@code 401 Unauthorized} (RFC 9457 problem details).
 *
 * <p>Deliberately not a Spring bean: a {@code Filter} bean would also be registered by Spring Boot as a plain
 * servlet filter and executed twice. It is created in {@link SecurityConfig} instead.
 */
@Slf4j
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String INVALID_API_KEY_MESSAGE = "A valid " + API_KEY_HEADER + " header is required.";

    private final byte[] expectedApiKey;
    private final AuthenticationEntryPoint authenticationEntryPoint;

    public ApiKeyAuthenticationFilter(String expectedApiKey, AuthenticationEntryPoint authenticationEntryPoint) {
        this.expectedApiKey = expectedApiKey.getBytes(StandardCharsets.UTF_8);
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!isValid(request.getHeader(API_KEY_HEADER))) {
            log.warn("Rejected request {} {}: missing or invalid {} header", request.getMethod(),
                    request.getRequestURI(), API_KEY_HEADER);
            authenticationEntryPoint.commence(request, response, new InvalidApiKeyException(INVALID_API_KEY_MESSAGE));
            return;
        }
        filterChain.doFilter(request, response);
    }

    /** Constant-time comparison, so the key cannot be guessed by measuring response times. */
    private boolean isValid(String providedApiKey) {
        return providedApiKey != null
                && MessageDigest.isEqual(expectedApiKey, providedApiKey.getBytes(StandardCharsets.UTF_8));
    }
}
