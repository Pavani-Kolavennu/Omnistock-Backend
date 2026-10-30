package com.omnistock.auth;

import static org.junit.jupiter.api.Assertions.*;

import com.omnistock.auth.security.JWTUtil;
import com.omnistock.auth.security.JWTAuthenticationFilter;
import jakarta.servlet.FilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JWTUtilTest {

    private JWTUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JWTUtil("a-secret-key-that-is-at-least-32-bytes-long");
    }

    @Test
    void generatedTokenContainsUsernameAndRole() {
        String token = jwtUtil.generate("alice", "CUSTOMER");

        assertTrue(jwtUtil.validate(token));
        assertEquals("alice", jwtUtil.extractUsername(token));
        assertEquals("CUSTOMER", jwtUtil.extractRole(token));
    }

    @Test
    void tamperedTokenIsInvalid() {
        String token = jwtUtil.generate("alice", "CUSTOMER") + "tampered";

        assertFalse(jwtUtil.validate(token));
    }

    @Test
    void malformedTokenCannotExposeClaims() {
        assertFalse(jwtUtil.validate("not-a-jwt"));
        assertThrows(Exception.class, () -> jwtUtil.extractUsername("not-a-jwt"));
    }

    @Test
    void authenticationFilterPopulatesSecurityContextForValidToken() throws Exception {
        String token = jwtUtil.generate("alice", "CUSTOMER");
        JWTAuthenticationFilter filter = new JWTAuthenticationFilter(jwtUtil);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (requestValue, responseValue) -> {
        };

        SecurityContextHolder.clearContext();
        filter.doFilter(request, response, chain);

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("alice", SecurityContextHolder.getContext().getAuthentication().getName());
        assertTrue(SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_CUSTOMER")));
        SecurityContextHolder.clearContext();
    }

    @Test
    void authenticationFilterLeavesContextUnauthenticatedForInvalidToken() throws Exception {
        JWTAuthenticationFilter filter = new JWTAuthenticationFilter(jwtUtil);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid");
        MockHttpServletResponse response = new MockHttpServletResponse();

        SecurityContextHolder.clearContext();
        filter.doFilter(request, response, (requestValue, responseValue) -> {
        });

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        SecurityContextHolder.clearContext();
    }
}
