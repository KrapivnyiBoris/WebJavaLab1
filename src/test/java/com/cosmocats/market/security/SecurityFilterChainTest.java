package com.cosmocats.market.security;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cosmocats.market.controller.ProblemDetailsUtils;
import com.cosmocats.market.controller.ProductController;
import com.cosmocats.market.mapper.ProductDtoMapper;
import com.cosmocats.market.service.PageResult;
import com.cosmocats.market.service.ProductService;

/** Verifies the production filter chain: API key gate + Bearer JWT + deny-by-default. */
@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.security.api-key=" + SecurityFilterChainTest.API_KEY)
class SecurityFilterChainTest {

    static final String API_KEY = "test-api-key";
    private static final String PRODUCTS_URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductDtoMapper productMapper;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void shouldReturn401WhenApiKeyHeaderIsMissing() throws Exception {
        mockMvc.perform(get(PRODUCTS_URL).with(jwt()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.type").value(ProblemDetailsUtils.UNAUTHORIZED_TYPE.toString()))
                .andExpect(jsonPath("$.detail").value(ApiKeyAuthenticationFilter.INVALID_API_KEY_MESSAGE))
                .andExpect(jsonPath("$.instance").value(PRODUCTS_URL));

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn401WhenApiKeyIsInvalid() throws Exception {
        mockMvc.perform(get(PRODUCTS_URL)
                        .header(ApiKeyAuthenticationFilter.API_KEY_HEADER, "wrong-key")
                        .with(jwt()))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiKeyAuthenticationFilter.INVALID_API_KEY_MESSAGE));

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn401WhenApiKeyIsValidButBearerTokenIsMissing() throws Exception {
        mockMvc.perform(get(PRODUCTS_URL).header(ApiKeyAuthenticationFilter.API_KEY_HEADER, API_KEY))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ProblemDetailAuthenticationEntryPoint.DETAIL));

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn200WhenApiKeyAndJwtAreValid() throws Exception {
        when(productService.getAllProducts(0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));

        mockMvc.perform(get(PRODUCTS_URL)
                        .header(ApiKeyAuthenticationFilter.API_KEY_HEADER, API_KEY)
                        .with(jwt()))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn403ProblemDetailForPathsThatAreNotExplicitlyAllowed() throws Exception {
        mockMvc.perform(get("/not-allowed")
                        .header(ApiKeyAuthenticationFilter.API_KEY_HEADER, API_KEY)
                        .with(jwt()))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.type").value(ProblemDetailsUtils.FORBIDDEN_TYPE.toString()))
                .andExpect(jsonPath("$.instance").value("/not-allowed"));
    }
}
