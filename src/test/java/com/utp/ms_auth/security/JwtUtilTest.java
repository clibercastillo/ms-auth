package com.utp.ms_auth.security;

import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilTest {

    private static final String SECRET = "clave-secreta-super-segura-para-tests-jwt-256-bits";
    private JwtUtil jwtUtil;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", 60_000L);

        userDetails = User.withUsername("usuario@utp.edu.pe")
                .password("secret")
                .authorities("ROLE_USER")
                .build();
    }

    @Test
    void generateToken_shouldCreateValidTokenWithExpectedUsername() {
        String token = jwtUtil.generateToken(userDetails);

        assertThat(jwtUtil.extractUsername(token)).isEqualTo("usuario@utp.edu.pe");
        assertThat(jwtUtil.isTokenValid(token, userDetails)).isTrue();
    }

    @Test
    void isTokenValid_shouldReturnFalseForDifferentUser() {
        String token = jwtUtil.generateToken(userDetails);
        UserDetails other = User.withUsername("otro@utp.edu.pe")
                .password("secret")
                .authorities("ROLE_USER")
                .build();

        assertThat(jwtUtil.isTokenValid(token, other)).isFalse();
    }

    @Test
    void isTokenValid_shouldThrowForExpiredToken() {
        ReflectionTestUtils.setField(jwtUtil, "expiration", -10_000L);
        String expiredToken = jwtUtil.generateToken(userDetails);

        assertThatThrownBy(() -> jwtUtil.isTokenValid(expiredToken, userDetails))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
