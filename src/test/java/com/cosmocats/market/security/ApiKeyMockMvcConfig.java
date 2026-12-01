package com.cosmocats.market.security;

import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Adds a valid {@code X-API-Key} header to every MockMvc request, so that controller tests only have to care about
 * the authentication they are really testing (e.g. {@code @WithMockUser}). A single request can still override
 * the header. Use together with
 * {@code @TestPropertySource(properties = "app.security.api-key=" + ApiKeyMockMvcConfig.TEST_API_KEY)}.
 */
@TestConfiguration
public class ApiKeyMockMvcConfig {

    public static final String TEST_API_KEY = "test-api-key";

    @Bean
    MockMvcBuilderCustomizer apiKeyHeaderCustomizer() {
        return builder -> builder.defaultRequest(
                MockMvcRequestBuilders.get("/").header(ApiKeyAuthenticationFilter.API_KEY_HEADER, TEST_API_KEY));
    }
}
