package com.campuscoders.backend.auth.passwordreset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.campuscoders.backend.user.User;

@ExtendWith(MockitoExtension.class)
class PasswordResetTokenServiceTest {

  @Mock
  private PasswordResetTokenRepository passwordResetTokenRepository;

  @InjectMocks
  private PasswordResetTokenService passwordResetTokenService;

  @Test
  void issueResetToken_invalidatesPriorTokensAndStoresSha256Hash() {
    User user = new User();
    user.setId(42L);
    PasswordResetToken oldToken = new PasswordResetToken();
    oldToken.setUsed(false);

    when(passwordResetTokenRepository.findByUserIdAndUsedFalse(42L)).thenReturn(List.of(oldToken));

    String rawToken = passwordResetTokenService.issueResetToken(user);

    assertTrue(Boolean.TRUE.equals(oldToken.getUsed()));
    verify(passwordResetTokenRepository).save(oldToken);

    ArgumentCaptor<PasswordResetToken> savedCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
    verify(passwordResetTokenRepository, org.mockito.Mockito.times(2)).save(savedCaptor.capture());

    PasswordResetToken savedNewToken = savedCaptor.getAllValues().get(1);
    assertNotEquals(rawToken, savedNewToken.getToken());
    assertEquals(PasswordResetTokenService.hashToken(rawToken), savedNewToken.getToken());
  }
}
