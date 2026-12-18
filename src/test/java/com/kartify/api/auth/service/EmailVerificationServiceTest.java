package com.kartify.api.auth.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.kartify.api.service.EmailService;
import com.kartify.api.shared.helper.HashUtils;
import com.kartify.api.user.entity.EmailVerificationToken;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.EmailVerificationTokenRepository;

@ExtendWith(MockitoExtension.class)
public class EmailVerificationServiceTest {

  @Mock
  private EmailVerificationTokenRepository emailVerificationTokenRepository;

  @Mock 
  private TemplateEngine templateEngine;

  @Mock 
  private EmailService emailService;

  @InjectMocks
  private EmailVerificationService emailVerificationService;

  @BeforeEach
  void setUp(){
    emailVerificationService = new EmailVerificationService(
      "https://example.com", 
      emailVerificationTokenRepository, 
      emailService, 
      templateEngine
    );
  }

  @Test
  void createToken_ShouldReturnToken_IfSuccess(){

    // Prepare
    User user = new User();

    EmailVerificationToken emailVerificationToken = new EmailVerificationToken();
    emailVerificationToken.setUser(user);

    when(emailVerificationTokenRepository.save(any(EmailVerificationToken.class)))
      .thenAnswer(invocation -> invocation.getArgument(0));

    // Act
    String rawKey = emailVerificationService.createToken(user);

    
    // Assert
    ArgumentCaptor<EmailVerificationToken> emailVerificationTokenCaptor = ArgumentCaptor.forClass(EmailVerificationToken.class);
    verify(emailVerificationTokenRepository).save(emailVerificationTokenCaptor.capture());

    EmailVerificationToken val = emailVerificationTokenCaptor.getValue();

    Assertions.assertNotNull(rawKey);
    Assertions.assertEquals(HashUtils.hashWithSha256(rawKey), val.getTokenHash());

  }


  @Test
    void sendToEmail_shouldProcessTemplateAndSendHtmlEmail() {
      
      // Prepare
      String email = "user@example.com";
      String name = "John";
      String rawToken = "abc123-token";
      String expectedLink = "https://example.com/verify-email?token=abc123-token";
      String expectedHtml = "<html>verification email</html>";

      when(templateEngine.process(eq("email-verification"), any(Context.class)))
        .thenReturn(expectedHtml);

      // Act
      emailVerificationService.sendToEmail(email, name, rawToken);

      // Assert
      ArgumentCaptor<Context> contextCaptor = ArgumentCaptor.forClass(Context.class);
      verify(templateEngine).process(eq("email-verification"), contextCaptor.capture());
      
      Context capturedContext = contextCaptor.getValue();
      Assertions.assertEquals(name, capturedContext.getVariable("name"));
      Assertions.assertEquals(expectedLink, capturedContext.getVariable("verificationLink"));

      verify(emailService).sendHtmlEmail(
        eq(email),
        eq("Email Verification"),
        eq(expectedHtml)
      );
    }


  @Test
  void validateToken_whenTokenIsValid_shouldNotThrowException() {
    String token = "valid-token";
    String tokenHash = HashUtils.hashWithSha256(token);

    EmailVerificationToken verificationToken = mock(EmailVerificationToken.class);

    when(emailVerificationTokenRepository.findByTokenHash(tokenHash))
      .thenReturn(Optional.of(verificationToken));

    when(verificationToken.isExpired()).thenReturn(false);
    when(verificationToken.isConsumed()).thenReturn(false);

    assertDoesNotThrow(() -> emailVerificationService.verifyToken(token));
  }
}
