package com.example.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.example.user.User;

import io.jsonwebtoken.Claims;

public class JwtServiceTest {
    @Test
    public void generatedTokenExpiresInOneHour() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-27T12:00:00Z"), ZoneOffset.UTC);
        JwtService jwtService = new JwtService("test-secret-must-be-at-least-32-bytes", 3600, clock);
        User user = new User("alice", "password-hash", "USER");

        String token = jwtService.generateToken(user);
        Claims claims = jwtService.validateToken(token);

        long issuedAtSeconds = claims.getIssuedAt().toInstant().getEpochSecond();
        long expirationSeconds = claims.getExpiration().toInstant().getEpochSecond();

        assertEquals("alice", claims.getSubject());
        assertEquals("USER", claims.get("role"));
        assertEquals(3600, expirationSeconds - issuedAtSeconds);
    }
}
