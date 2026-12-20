package com.kartify.api.auth.dto;

import com.kartify.api.user.enums.Role;

public record RegisterResponse(
  Long id,
  String email,
  String fullName,
  String firstName,
  String profilePictureUrl,
  Role role,
  String emailVerificationToken,
  boolean isEmailVerified
) {}
