package com.kartify.api.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kartify.api.auth.dto.ChangePasswordRequest;
import com.kartify.api.exception.FieldValidationException;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.user.entity.User;
import com.kartify.api.user.repository.UserRepository;

@Service
public class ChangePasswordService {

  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;

  public ChangePasswordService(PasswordEncoder passwordEncoder, UserRepository userRepository){
    this.passwordEncoder = passwordEncoder;
    this.userRepository = userRepository;
  }


  @Transactional
  public void changePassword(Long userId, ChangePasswordRequest payload){

    if(!payload.password().equals(payload.confirmPassword())){
      throw new FieldValidationException("password", "Passwords do not match.");
    }

    User user = userRepository.findById(userId)
      .orElseThrow(() -> new ResourceNotFoundException("User not found."));

    if(!passwordEncoder.matches(payload.currentPassword(), user.getPassword())){
      throw new FieldValidationException("currentPassword", "Current password is incorrect.");
    }

    if(passwordEncoder.matches(payload.password(), user.getPassword())){
      throw new FieldValidationException("password", "Your new password must be different from your current password.");
    }

    user.setPassword(passwordEncoder.encode(payload.password()));

  }

}
