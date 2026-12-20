package com.kartify.api.auth.service;

import org.springframework.stereotype.Service;

import com.kartify.api.auth.dto.AuthResponse;
import com.kartify.api.auth.dto.RegisterRequest;
import com.kartify.api.auth.dto.RegisterResponse;

@Service
public class RegisterUserUseCase {

  private final AuthService authService;
  private final EmailVerificationService emailVerificationService;

  public RegisterUserUseCase(
    AuthService authService,
    EmailVerificationService emailVerificationService
  ){
    this.authService = authService;
    this.emailVerificationService = emailVerificationService;
  }


  public AuthResponse execute(RegisterRequest request){

    RegisterResponse user = authService.register(request);

    emailVerificationService.sendToEmail(user.email(), user.firstName(), user.emailVerificationToken());

    return new AuthResponse(
      user.id(),
      user.email(),
      user.fullName(),
      user.profilePictureUrl(),
      user.role(),
      user.isEmailVerified()
    );
  }

}
