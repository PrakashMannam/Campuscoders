package com.campuscoders.backend.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.campuscoders.backend.user.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

  private final String secretKey;
  private final long expirationMs;

  public JwtService(
      @Value("${jwt.secret}") String secretKey,
      @Value("${jwt.expiration-ms}") long expirationMs) {
    this.secretKey = secretKey;
    this.expirationMs = expirationMs;
  }

  // Generates a signed JWT with user email as subject, user role claim, and a 24-hour expiration window.
  public String generateToken(User user) {
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", user.getRole().name());

    return Jwts.builder()
        .claims(claims)
        .subject(user.getEmail())
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(getSigningKey())
        .compact();
  }

  // Parses and verifies JWT once so callers can inspect subject and expiration without re-verifying.
  public Claims parseClaims(String token) {
    Claims claims = extractAllClaims(token);
    if (claims.getSubject() == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token subject");
    }
    if (claims.getExpiration() == null) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid token expiration");
    }
    return claims;
  }

  public boolean isValidForUser(Claims claims, User user) {
    Date expiration = claims.getExpiration();
    return claims.getSubject() != null
        && expiration != null
        && claims.getSubject().equals(user.getEmail())
        && !expiration.before(new Date());
  }

  // Parses JWT payload to extract user email subject stored during login.
  public String extractEmail(String token) {
    return parseClaims(token).getSubject();
  }

  // Validation: Verifies that token email matches target user and token expiration timestamp is in the future.
  public boolean validateToken(String token, User user) {
    return isValidForUser(parseClaims(token), user);
  }

  // Parses cryptographic signature using secret key; throws JwtException if token has been tampered with.
  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith(getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
  }
}