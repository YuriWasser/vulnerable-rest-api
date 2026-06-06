package com.example.vulnerable_api.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Utility class for token generation and validation.
 * INTENTIONAL VULNERABILITIES:
 * - Hardcoded secret key
 * These vulnerabilities are intentional for educational/testing purposes.
 * 
 * FIXED VULNERABILITIES:
 * - Token expiration: now set to 30 minutes
 * - Token validation: now checks expiration date
 */
@Component
public class JwtUtil {

    // VULNERABILITY: Hardcoded secret key (base64 encoded) - should be externalized in production
    private static final String SECRET_KEY_BASE64 = "dmFsbG5lcmFibGUtc2VjcmV0LWtleS1mb3ItZGVtby1wdXJwb3Nlcy0xMjM0NTY3ODk=";
    
    // Decode the base64 key for use with HS256
    private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY_BASE64));

    /**
     * Generates a JWT token for the given username.
     * Token expires after 30 minutes.
     *
     * @param username the username to encode in the token
     * @return JWT token with 30-minute expiration
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 30 * 60 * 1000))
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the username from a JWT token.
     *
     * @param token the JWT token
     * @return the username (subject) from the token
     */
    public String extractUsername(String token) {
        return getClaim(token).getSubject();
    }

    /**
     * Validates if a token is valid.
     * Now checks expiration date.
     *
     * @param token the JWT token to validate
     * @return true if token is valid and not expired, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaim(token);
            // Check if token is expired
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Retrieves all claims from a JWT token.
     *
     * @param token the JWT token
     * @return Claims object containing all token claims
     */
    private Claims getClaim(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
