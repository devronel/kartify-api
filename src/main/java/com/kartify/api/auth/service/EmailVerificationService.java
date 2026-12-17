package com.kartify.api.auth.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.kartify.api.service.EmailService;
import com.kartify.api.shared.helper.HashUtils;
import com.kartify.api.shared.helper.TokenUtils;
import com.kartify.api.user.entity.EmailVerificationToken;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.EmailVerificationTokenRepository;

@Service
public class EmailVerificationService {

  private final EmailVerificationTokenRepository emailVerificationTokenRepository;
  private final EmailService emailService;
  private final TemplateEngine templateEngine;

  @Value("${app.base-url}")
  private String baseUrl;

  public EmailVerificationService(
    EmailVerificationTokenRepository emailVerificationTokenRepository,
    EmailService emailService,
    TemplateEngine templateEngine
  ){
    this.emailVerificationTokenRepository = emailVerificationTokenRepository;
    this.emailService = emailService;
    this.templateEngine = templateEngine;
  }


  @Transactional
  public String createToken(User user){
    
    String rawToken = TokenUtils.generateRandomTokem(32);

    String hashToken = HashUtils.hashWithSha256(rawToken);

    EmailVerificationToken emailVerificationToken = new EmailVerificationToken();
    emailVerificationToken.setUser(user);
    emailVerificationToken.setTokenHash(hashToken);
    emailVerificationToken.setExpiresAt(Instant.now().plus(Duration.ofMinutes(5)));

    emailVerificationTokenRepository.save(emailVerificationToken);

    return rawToken;
  }


  public void sendToEmail(String email, String name, String rawToken){
    
    Context context = new Context();
    context.setVariable("name", name);
    context.setVariable("verificationLink", baseUrl + "/verify-email?token=" + rawToken);
    String htmlContent = templateEngine.process("email-verification", context);

    emailService.sendHtmlEmail(email, "Email Verification", htmlContent);
  }

}
