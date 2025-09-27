package com.minipay.auth.util;

import com.minipay.auth.domain.Role;
import com.minipay.auth.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JwtUtilTest {

    @InjectMocks
    private JwtUtil jwtUtil;

    private String secret = "test-secret-key-for-jwt-token-generation-and-validation";
    private Long expiration = 1800000L; // 30 minutes
    private Long refreshExpiration = 86400000L; // 24 hours

    @BeforeEach
    void setUp() {

        ReflectionTestUtils.setField(jwtUtil, "secret", secret);
        ReflectionTestUtils.setField(jwtUtil, "expiration", expiration);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", refreshExpiration);
    }

    private UserDetails createTestUserDetails(String username) {
        return new org.springframework.security.core.userdetails.User(
                username,
                "password",
                Collections.emptyList()
        );
    }

    @Test
    void generateToken_ShouldGenerateValidToken() {

        UserDetails userDetails = createTestUserDetails("testuser");


        String token = jwtUtil.generateToken(userDetails);


        assertNotNull(token);
        assertFalse(token.isEmpty());
        

        String extractedUsername = jwtUtil.extractUsername(token);
        assertEquals("testuser", extractedUsername);
    }

    @Test
    void generateRefreshToken_ShouldGenerateValidRefreshToken() {

        UserDetails userDetails = createTestUserDetails("testuser");


        String token = jwtUtil.generateRefreshToken(userDetails);


        assertNotNull(token);
        assertFalse(token.isEmpty());
        

        String extractedUsername = jwtUtil.extractUsername(token);
        assertEquals("testuser", extractedUsername);
    }

    @Test
    void extractUsername_ShouldExtractCorrectUsername() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String token = jwtUtil.generateToken(userDetails);


        String username = jwtUtil.extractUsername(token);


        assertEquals("testuser", username);
    }

    @Test
    void extractExpiration_ShouldExtractCorrectExpiration() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String token = jwtUtil.generateToken(userDetails);


        Date expiration = jwtUtil.extractExpiration(token);


        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void validateToken_ShouldReturnTrue_ForValidToken() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String token = jwtUtil.generateToken(userDetails);


        boolean isValid = jwtUtil.validateToken(token, userDetails);


        assertTrue(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_ForInvalidToken() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String invalidToken = "not-a-jwt-token";


        boolean isValid = jwtUtil.validateToken(invalidToken, userDetails);


        assertFalse(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_ForExpiredToken() {

        UserDetails userDetails = createTestUserDetails("testuser");

        ReflectionTestUtils.setField(jwtUtil, "expiration", 1L);
        String token = jwtUtil.generateToken(userDetails);
        

        try {
            Thread.sleep(2000); // Wait 2 seconds to ensure token expires
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


        boolean isValid = jwtUtil.validateToken(token, userDetails);


        assertFalse(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_ForWrongUser() {

        UserDetails userDetails1 = createTestUserDetails("user1");
        UserDetails userDetails2 = createTestUserDetails("user2");
        String token = jwtUtil.generateToken(userDetails1);


        boolean isValid = jwtUtil.validateToken(token, userDetails2);


        assertFalse(isValid);
    }

    @Test
    void getTokenType_ShouldReturnCorrectType() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String accessToken = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);


        String accessTokenType = jwtUtil.getTokenType(accessToken);
        String refreshTokenType = jwtUtil.getTokenType(refreshToken);


        assertNull(accessTokenType); // Access token doesn't have type claim
        assertEquals("refresh", refreshTokenType);
    }

    @Test
    void validateToken_ShouldReturnTrue_ForValidTokenWithoutUserDetails() {

        UserDetails userDetails = createTestUserDetails("testuser");
        String token = jwtUtil.generateToken(userDetails);


        boolean isValid = jwtUtil.validateToken(token);


        assertTrue(isValid);
    }

    @Test
    void validateToken_ShouldReturnFalse_ForInvalidTokenWithoutUserDetails() {

        String invalidToken = "invalid.token.here";


        boolean isValid = jwtUtil.validateToken(invalidToken);


        assertFalse(isValid);
    }
}