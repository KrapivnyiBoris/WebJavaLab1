package com.cosmocats.market.security;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.AuthenticationEntryPoint;

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class ApiKeyAuthenticationFilterTest {

    private static final String VALID_API_KEY = "valid-api-key";

    @Mock
    private AuthenticationEntryPoint authenticationEntryPoint;

    @Mock
    private FilterChain filterChain;

    private ApiKeyAuthenticationFilter filter;
    private MockHttpServletRequest request;
    private MockHttpServletResponse response;

    @BeforeEach
    void setUp() {
        filter = new ApiKeyAuthenticationFilter(VALID_API_KEY, authenticationEntryPoint);
        request = new MockHttpServletRequest("GET", "/api/v1/products");
        response = new MockHttpServletResponse();
    }

    @Test
    void shouldContinueFilterChainWhenApiKeyIsValid() throws Exception {
        request.addHeader(ApiKeyAuthenticationFilter.API_KEY_HEADER, VALID_API_KEY);

        filter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(authenticationEntryPoint);
    }

    @Test
    void shouldRejectRequestWhenApiKeyHeaderIsMissing() throws Exception {
        filter.doFilter(request, response, filterChain);

        verify(authenticationEntryPoint).commence(eq(request), eq(response), any(InvalidApiKeyException.class));
        verifyNoInteractions(filterChain);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "wrong-key", "VALID-API-KEY", "valid-api-key-extra"})
    void shouldRejectRequestWhenApiKeyIsInvalid(String invalidKey) throws Exception {
        request.addHeader(ApiKeyAuthenticationFilter.API_KEY_HEADER, invalidKey);

        filter.doFilter(request, response, filterChain);

        verify(authenticationEntryPoint).commence(eq(request), eq(response), any(InvalidApiKeyException.class));
        verifyNoInteractions(filterChain);
    }
}
