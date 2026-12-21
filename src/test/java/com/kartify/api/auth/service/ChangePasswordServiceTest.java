package com.kartify.api.auth.service;

import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.kartify.api.auth.dto.ChangePasswordRequest;
import com.kartify.api.exception.FieldValidationException;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class ChangePasswordServiceTest {

  private PasswordEncoder passwordEncoder;
  
  private ChangePasswordService changePasswordService;

  @Mock 
  private UserRepository userRepository;


  @BeforeEach
  void setup(){

    passwordEncoder = new BCryptPasswordEncoder();

    changePasswordService = new ChangePasswordService(
      passwordEncoder,
      userRepository
    );

  }

  @Test
  void changePassword_ShouldReturnException_IfPasswordAndConfirmPasswordNotMatch(){
    
    Long userId = 1L;
    ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
      "password", 
      "password", 
      "password1"
    );

    // Act
    FieldValidationException exception = Assertions.assertThrows(FieldValidationException.class, () -> {
      changePasswordService.changePassword(userId, changePasswordRequest);
    });

    // Assert
    Assertions.assertEquals("Passwords do not match.", exception.getMessage());

  }

  @Test
  void changePassword_ShouldReturnException_IfUserNotFound(){
    
    Long userId = 1L;
    ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
      "password", 
      "password", 
      "password"
    );

    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    // Act
    ResourceNotFoundException exception = Assertions.assertThrows(ResourceNotFoundException.class, () -> {
      changePasswordService.changePassword(userId, changePasswordRequest);
    });

    // Assert
    Assertions.assertEquals("User not found.", exception.getMessage());

  }

  @Test
  void changePassword_ShouldReturnException_IfCurrentPasswordIncorrent(){
    
    // Prepare
    Long userId = 1L;

    User user = new User();
    user.setPassword(passwordEncoder.encode("password"));

    ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
      "password1", 
      "password", 
      "password"
    );

    when(userRepository.findById(userId))
      .thenReturn(Optional.of(user));

    // Act
    FieldValidationException exception = Assertions.assertThrows(
      FieldValidationException.class, 
      () -> changePasswordService.changePassword(userId, changePasswordRequest)
    );

    // Assert
    Assertions.assertEquals("Current password is incorrect.", exception.getMessage());
    
  }

  @Test
  void changePassword_ShouldReturnException_IfNewPasswordSameFromPrevious(){
    
    // Prepare
    Long userId = 1L;

    User user = new User();
    user.setPassword(passwordEncoder.encode("password"));

    ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
      "password", 
      "password", 
      "password"
    );

    when(userRepository.findById(userId))
      .thenReturn(Optional.of(user));

    // Act
    FieldValidationException exception = Assertions.assertThrows(
      FieldValidationException.class, 
      () -> changePasswordService.changePassword(userId, changePasswordRequest)
    );

    // Assert
    Assertions.assertEquals(
      "Your new password must be different from your current password.", 
      exception.getMessage()
    );
    
  }


  @Test
  void changePassword_ShouldSaveUser_IfPasswordSavedSuccessfully(){
    
    // Prepare
    Long userId = 1L;

    User user = new User();
    user.setPassword(passwordEncoder.encode("oldPassword"));

    ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
      "oldPassword", 
      "newPassword", 
      "newPassword"
    );

    when(userRepository.findById(userId))
      .thenReturn(Optional.of(user));

    // Act
    changePasswordService.changePassword(userId, changePasswordRequest);

    // Assert
    Assertions.assertTrue(passwordEncoder.matches(changePasswordRequest.password(), user.getPassword()));
    
  }



}
