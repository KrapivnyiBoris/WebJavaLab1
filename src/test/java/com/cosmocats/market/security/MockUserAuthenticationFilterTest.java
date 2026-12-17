package com.cosmocats.market.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

class MockUserAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateRequestAsMockUserWithConfiguredRoles() throws Exception {
        MockUserAuthenticationFilter filter =
                new MockUserAuthenticationFilter("local-cat", List.of("COSMO_CAT", "COSMO_ADMIN"));
        AtomicReference<Authentication> authenticationSeenByChain = new AtomicReference<>();

        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/products"), new MockHttpServletResponse(),
                (request, response) -> authenticationSeenByChain
                        .set(SecurityContextHolder.getContext().getAuthentication()));

        Authentication authentication = authenticationSeenByChain.get();
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getName()).isEqualTo("local-cat");
        assertThat(authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList())
                .containsExactlyInAnyOrder("ROLE_COSMO_CAT", "ROLE_COSMO_ADMIN");
    }

    @Test
    void shouldClearSecurityContextAfterRequest() throws Exception {
        MockUserAuthenticationFilter filter = new MockUserAuthenticationFilter("local-cat", List.of("COSMO_CAT"));

        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/products"), new MockHttpServletResponse(),
                (request, response) -> { });

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
