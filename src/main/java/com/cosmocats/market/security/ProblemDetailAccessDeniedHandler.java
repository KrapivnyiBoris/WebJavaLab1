package com.cosmocats.market.security;

import java.io.IOException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import com.cosmocats.market.controller.ProblemDetailsUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Responds with {@code 403 Forbidden} + {@code application/problem+json} when an authenticated caller lacks rights. */
@Slf4j
@RequiredArgsConstructor
public class ProblemDetailAccessDeniedHandler implements AccessDeniedHandler {

    static final String DETAIL = "You do not have permission to access this resource.";

    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        log.info("Access denied to {}: {}", request.getRequestURI(), accessDeniedException.getMessage());
        ProblemDetailResponseWriter.write(objectMapper, response,
                ProblemDetailsUtils.createForbiddenProblemDetail(DETAIL, request.getRequestURI()));
    }
}
