package com.kartify.api.shared.helper;

import java.security.SecureRandom;
import java.util.Base64;

public class TokenUtils {

  private static final SecureRandom SECURE_RANDOM = new SecureRandom();
  private static final Base64.Encoder BASE64_URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

  
  public static String generateRandomTokem(int length){
    byte[] randomBytes = new byte[length];
    SECURE_RANDOM.nextBytes(randomBytes);
    return BASE64_URL_ENCODER.encodeToString(randomBytes);
  }

}
