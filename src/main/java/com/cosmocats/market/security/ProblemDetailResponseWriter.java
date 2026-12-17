package com.cosmocats.market.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.experimental.UtilityClass;

/**
 * Writes an RFC 9457 {@link ProblemDetail} straight into the servlet response. Needed because security filters run
 * before Spring MVC, so {@code GlobalExceptionHandler} cannot handle their errors.
 */
@UtilityClass
class ProblemDetailResponseWriter {

    void write(ObjectMapper objectMapper, HttpServletResponse response, ProblemDetail problemDetail)
            throws IOException {
        response.setStatus(problemDetail.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), problemDetail);
    }
}
