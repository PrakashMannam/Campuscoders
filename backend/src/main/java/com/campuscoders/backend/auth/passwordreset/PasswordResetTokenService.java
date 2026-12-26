package com.campuscoders.backend.auth.passwordreset;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.campuscoders.backend.user.User;

/**
 * Persists hashed password reset tokens in their own transaction so the DB connection
 * is released back to Hikari before the outbound email HTTP call runs.
 */
@Service
public class PasswordResetTokenService {

  private static final long RESET_TOKEN_EXPIRY_MINUTES = 15;

  private final PasswordResetTokenRepository passwordResetTokenRepository;

  public PasswordResetTokenService(PasswordResetTokenRepository passwordResetTokenRepository) {
    this.passwordResetTokenRepository = passwordResetTokenRepository;
  }

  /**
   * Invalidates prior unused reset tokens, persists a new SHA-256 hashed token,
   * and returns the raw token to be emailed to the user.
   */
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public String issueResetToken(User user) {
    passwordResetTokenRepository.findByUserIdAndUsedFalse(user.getId())
        .forEach(token -> {
          token.setUsed(true);
          passwordResetTokenRepository.save(token);
        });

    String rawToken = UUID.randomUUID().toString();

    PasswordResetToken passwordResetToken = new PasswordResetToken();
    passwordResetToken.setUser(user);
    passwordResetToken.setToken(hashToken(rawToken));
    passwordResetToken.setExpiresAt(Instant.now().plus(RESET_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
    passwordResetToken.setUsed(false);

    passwordResetTokenRepository.save(passwordResetToken);
    return rawToken;
  }

  public static String hashToken(String rawToken) {
    try {
      byte[] digest = MessageDigest.getInstance("SHA-256")
          .digest(rawToken.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
  }
}
