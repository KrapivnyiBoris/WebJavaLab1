package com.cosmocats.market.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.cosmocats.market.controller.ProductController;
import com.cosmocats.market.mapper.ProductDtoMapper;
import com.cosmocats.market.service.PageResult;
import com.cosmocats.market.service.ProductService;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

/**
 * Bearer token validation against a JWKS endpoint: an in-process WireMock plays the authorization server and serves
 * the public RS256 key, tokens are signed with the matching private key held in memory by {@link TestJwtFactory}.
 * No Docker is needed (the {@code docker-compose.yml} stub is for running the application locally).
 */
@WebMvcTest(ProductController.class)
@Import({SecurityConfig.class, JwtResourceServerWireMockTest.JwtDecoderConfig.class})
@TestPropertySource(properties = "app.security.api-key=" + JwtResourceServerWireMockTest.API_KEY)
class JwtResourceServerWireMockTest {

    static final String API_KEY = "test-api-key";
    private static final String JWKS_PATH = "/.well-known/jwks.json";
    private static final String PRODUCTS_URL = "/api/v1/products";

    private static final TestJwtFactory TRUSTED_ISSUER = new TestJwtFactory("trusted-key");
    private static final TestJwtFactory UNKNOWN_ISSUER = new TestJwtFactory("unknown-key");

    @RegisterExtension
    static WireMockExtension jwksServer = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig().dynamicPort())
            .build();

    @DynamicPropertySource
    static void registerJwkSetUri(DynamicPropertyRegistry registry) {
        registry.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri", () -> jwksServer.baseUrl() + JWKS_PATH);
    }

    /** Decoder that downloads the signing keys from the configured {@code jwk-set-uri} (i.e. from WireMock). */
    @TestConfiguration
    static class JwtDecoderConfig {

        @Bean
        JwtDecoder jwtDecoder(@Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri) {
            return NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtAuthenticationConverter jwtAuthenticationConverter;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductDtoMapper productMapper;

    @BeforeEach
    void stubJwksEndpoint() {
        jwksServer.stubFor(WireMock.get(WireMock.urlEqualTo(JWKS_PATH))
                .willReturn(WireMock.okJson(TRUSTED_ISSUER.jwksJson())));
    }

    @Test
    void shouldReturn200WhenJwtIsSignedByKeyPublishedInJwksAndApiKeyIsValid() throws Exception {
        when(productService.getAllProducts(0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));
        String token = TRUSTED_ISSUER.token("space-cat", List.of("COSMO_CAT"));

        mockMvc.perform(get(PRODUCTS_URL)
                        .header(ApiKeyAuthenticationFilter.API_KEY_HEADER, API_KEY)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn401WhenJwtIsValidButApiKeyIsMissing() throws Exception {
        String token = TRUSTED_ISSUER.token("space-cat", List.of("COSMO_CAT"));

        mockMvc.perform(get(PRODUCTS_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value(ApiKeyAuthenticationFilter.INVALID_API_KEY_MESSAGE));

        verifyNoInteractions(productService);
    }

    @Test
    void shouldReturn401WhenJwtIsSignedByUnknownKey() throws Exception {
        String token = UNKNOWN_ISSUER.token("intruder", List.of("COSMO_ADMIN"));

        assertUnauthorized(token);
    }

    @Test
    void shouldReturn401WhenJwtIsExpired() throws Exception {
        String token = TRUSTED_ISSUER.token("space-cat", List.of("COSMO_CAT"), Instant.now().minusSeconds(600));

        assertUnauthorized(token);
    }

    @Test
    void shouldReturn401WhenBearerTokenIsMalformed() throws Exception {
        assertUnauthorized("not-a-jwt");
    }

    @Test
    void shouldMapRolesClaimToRoleAuthorities() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("space-cat")
                .claim(TestJwtFactory.ROLES_CLAIM, List.of("COSMO_CAT", "COSMO_ADMIN"))
                .build();

        AbstractAuthenticationToken authentication = jwtAuthenticationConverter.convert(jwt);

        assertThat(authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .containsExactlyInAnyOrder("ROLE_COSMO_CAT", "ROLE_COSMO_ADMIN");
    }

    @Test
    void shouldGrantNoAuthoritiesWhenRolesClaimIsAbsent() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "RS256").subject("space-cat").build();

        AbstractAuthenticationToken authentication = jwtAuthenticationConverter.convert(jwt);

        assertThat(authentication.getAuthorities()).isEmpty();
    }

    private void assertUnauthorized(String bearerToken) throws Exception {
        mockMvc.perform(get(PRODUCTS_URL)
                        .header(ApiKeyAuthenticationFilter.API_KEY_HEADER, API_KEY)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));

        verifyNoInteractions(productService);
    }
}
