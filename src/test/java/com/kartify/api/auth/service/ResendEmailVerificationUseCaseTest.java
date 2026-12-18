package com.kartify.api.auth.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kartify.api.exception.EmailAlreadyVerifiedException;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class ResendEmailVerificationUseCaseTest {

  @Mock
  private EmailVerificationService emailVerificationService;

  @Mock
  private UserRepository userRepository;

  @InjectMocks
  private ResendEmailVerificationUseCase resendEmailVerificationUseCase;

  @Test
  void shouldThrow_ResourceNotFoundException_WhenUserDoesNotExist() {
    
    // Prepare
    String email = "user@example.com";

    when(userRepository.findByEmail(email))
      .thenReturn(Optional.empty());

    // Assert
    assertThrows(ResourceNotFoundException.class, () -> resendEmailVerificationUseCase.execute(email));

    verify(userRepository).findByEmail(email);
    verifyNoInteractions(emailVerificationService);
  }

  @Test
  void shouldThrow_EmailAlreadyVerifiedException_WhenEmailIsAlreadyVerified() {
    
    // Prepare
    String email = "user@example.com";

    User user = mock(User.class);

    when(userRepository.findByEmail(email))
      .thenReturn(Optional.of(user));

    when(user.isEmailVerified()).thenReturn(true);

    // Assert
    assertThrows(EmailAlreadyVerifiedException.class, () -> resendEmailVerificationUseCase.execute(email));

    verify(userRepository).findByEmail(email);
    verify(user).isEmailVerified();
    verifyNoInteractions(emailVerificationService);
  }

  @Test
  void shouldGenerateToken_AndSendVerificationEmail_WhenEmailIsNotVerified() {
    
    // Prepare
    String email = "user@example.com";
    String firstName = "Ronel";
    String rawToken = "verification-token";

    User user = mock(User.class);

    when(userRepository.findByEmail(email))
      .thenReturn(Optional.of(user));

    when(user.isEmailVerified()).thenReturn(false);
    when(user.getEmail()).thenReturn(email);
    when(user.getFirstName()).thenReturn(firstName);

    when(emailVerificationService.createToken(user))
      .thenReturn(rawToken);

    // Act  
    resendEmailVerificationUseCase.execute(email);

    // Assert
    verify(emailVerificationService).createToken(user);
    verify(emailVerificationService).sendToEmail(email, firstName, rawToken);
  }

}
