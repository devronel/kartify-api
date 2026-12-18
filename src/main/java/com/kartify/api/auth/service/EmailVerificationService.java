package com.kartify.api.auth.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.exception.TokenAlreadyConsumedException;
import com.kartify.api.exception.TokenExpiredException;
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

  private final String storefrontUrl;

  public EmailVerificationService(
    @Value("${app.url-storefront}") String storefrontUrl,
    EmailVerificationTokenRepository emailVerificationTokenRepository,
    EmailService emailService,
    TemplateEngine templateEngine
  ){
    this.storefrontUrl = storefrontUrl;
    this.emailVerificationTokenRepository = emailVerificationTokenRepository;
    this.emailService = emailService;
    this.templateEngine = templateEngine;
  }


  /**
   * Create new token
   * 
   * It includes generate and hash token using sha256
   * 
   * @param user
   * @return raw token
   */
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


  /**
   * Send verification link to user email
   * 
   * @param email of new register user
   * @param name of new register user
   * @param rawToken generated token
   */
  public void sendToEmail(String email, String name, String rawToken){
    
    Context context = new Context();
    context.setVariable("name", name);
    context.setVariable("verificationLink", storefrontUrl + "/verify-email?token=" + rawToken);
    String htmlContent = templateEngine.process("email-verification", context);

    emailService.sendHtmlEmail(email, "Email Verification", htmlContent);
  }


  /**
   * Verify email address
   * 
   * Hash the token and compare to the token hash in db.
   * Check token if expired and if already consumed and update the
   * user emailVerifiedAt if token is still valid.
   * 
   * @param token
   */
  @Transactional
  public void verifyEmail(String token){

    String tokenHash = HashUtils.hashWithSha256(token);

    EmailVerificationToken emailVerificationToken = emailVerificationTokenRepository.findByTokenHash(tokenHash)
      .orElseThrow(() -> new ResourceNotFoundException("Email verification token not found."));

    if(emailVerificationToken.isExpired()){
      throw new TokenExpiredException("Token is expired.");
    }

    if(emailVerificationToken.isConsumed()){
      throw new TokenAlreadyConsumedException("Token already used.");
    }

    Instant now = Instant.now();

    emailVerificationToken.setConsumedAt(now);
    User user = emailVerificationToken.getUser();
    user.setEmailVerifiedAt(now);

    emailVerificationTokenRepository.save(emailVerificationToken);

  }


  public void verifyToken(String token){

    String tokenHash = HashUtils.hashWithSha256(token);

    EmailVerificationToken emailVerificationToken = emailVerificationTokenRepository.findByTokenHash(tokenHash)
      .orElseThrow(() -> new ResourceNotFoundException("Email verification token not found."));

    if(emailVerificationToken.isConsumed()){
      throw new TokenAlreadyConsumedException("Token already used.");
    }

    if(emailVerificationToken.isExpired()){
      throw new TokenExpiredException("Token is expired.");
    }
    
  }

}
