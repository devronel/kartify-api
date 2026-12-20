package com.kartify.api.auth.service;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.kartify.api.auth.dto.AuthResponse;
import com.kartify.api.auth.dto.RegisterRequest;
import com.kartify.api.auth.dto.RegisterResponse;
import com.kartify.api.user.enums.Role;

@ExtendWith(MockitoExtension.class)
public class RegisterUserUseCaseTest {

  @Mock
  private AuthService authService;

  @Mock
  private EmailVerificationService emailVerificationService;

  @InjectMocks
  private RegisterUserUseCase registerUserUseCase;


  @Test
  void execute_ReturnAuthResponse_IfSuccess(){

    // Prepare
    RegisterRequest request = new RegisterRequest(
      "user001", 
      "Test", 
      "user001@email.com", 
      "Password", 
      "password"
    );

    RegisterResponse response = new RegisterResponse(
      1L, 
      "user001@email.com", 
      "user001 Test", 
      "user001",
      null, 
      Role.CUSTOMER, 
      "token",
      false
    );

    when(authService.register(request))
      .thenReturn(response);

    doNothing().when(emailVerificationService).sendToEmail(response.email(), response.firstName(), response.emailVerificationToken());

    // Act
    AuthResponse user = registerUserUseCase.execute(request);

    // Assert
    Assertions.assertEquals(request.email(), user.email());

  }
}
