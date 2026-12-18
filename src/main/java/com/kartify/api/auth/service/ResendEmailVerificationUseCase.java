package com.kartify.api.auth.service;

import org.springframework.stereotype.Service;

import com.kartify.api.exception.EmailAlreadyVerifiedException;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.UserRepository;

@Service
public class ResendEmailVerificationUseCase {

  private final EmailVerificationService emailVerificationService;
  private final UserRepository userRepository;

  public ResendEmailVerificationUseCase(
    EmailVerificationService emailVerificationService,
    UserRepository userRepository
  ){
    this.emailVerificationService = emailVerificationService;
    this.userRepository = userRepository;
  }


  public void execute(String email){

    User user = userRepository.findByEmail(email)
      .orElseThrow(() -> new ResourceNotFoundException("User not found."));

    if(user.isEmailVerified()){
      throw new EmailAlreadyVerifiedException("Email address is already verified.");
    }

    String rawToken = emailVerificationService.createToken(user);

    emailVerificationService.sendToEmail(user.getEmail(), user.getFirstName(), rawToken);

  }

}
