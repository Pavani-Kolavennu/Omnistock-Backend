package com.omnistock.auth;

import static org.junit.jupiter.api.Assertions.*;

import com.omnistock.auth.security.JWTUtil;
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
}
