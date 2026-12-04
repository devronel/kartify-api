package com.kartify.api.payment.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PSPSimWebhookVerifier {

  private static final Logger log = LoggerFactory.getLogger(PSPSimWebhookVerifier.class);

  @Value("${pspsim.webhook-secret-key}")
  private String secret;


  public boolean isValid(String rawBody, String signature) {
    String expected = signature;
    String computed = hmacSha256Hex(secret, rawBody);
    return MessageDigest.isEqual(computed.getBytes(StandardCharsets.UTF_8), expected.getBytes(StandardCharsets.UTF_8));
  }


  private String hmacSha256Hex(String key, String data) {
    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    } catch (GeneralSecurityException e) {
      log.error("Error decrypting signature {]", e);
      throw new IllegalStateException(e);
    }
  }

}
