package com.cosmocats.market.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import com.cosmocats.market.controller.ProblemDetailsUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Responds with {@code 401 Unauthorized} + {@code application/problem+json} when authentication is missing or invalid. */
@Slf4j
@RequiredArgsConstructor
public class ProblemDetailAuthenticationEntryPoint implements AuthenticationEntryPoint {

    static final String DETAIL = "Full authentication is required to access this resource.";

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.info("Unauthorized request to {}: {}", request.getRequestURI(), authException.getMessage());
        String detail = DETAIL;
        if (authException instanceof InvalidApiKeyException) {
            detail = authException.getMessage();
        } else {
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        ProblemDetailResponseWriter.write(objectMapper, response,
                ProblemDetailsUtils.createUnauthorizedProblemDetail(detail, request.getRequestURI()));
    }
}