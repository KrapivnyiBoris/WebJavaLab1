package com.cosmocats.market.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Used only by the {@code no-auth} profile: puts an already authenticated mock user into the
 * {@link SecurityContextHolder}, so that requests need no headers while {@code @PreAuthorize} on the services
 * keeps working with the roles configured in {@code application-no-auth.yml}.
 *
 * <p>Not a Spring bean on purpose (see {@link ApiKeyAuthenticationFilter}): it is created by
 * {@link NoAuthSecurityConfig} and exists only inside the security filter chain.
 */
public class MockUserAuthenticationFilter extends OncePerRequestFilter {

    private static final String ROLE_PREFIX = "ROLE_";

    private final Authentication authentication;

    public MockUserAuthenticationFilter(String username, List<String> roles) {
        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
                .toList();
        this.authentication = UsernamePasswordAuthenticationToken.authenticated(username, null, authorities);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
