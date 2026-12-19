package com.kartify.api.auth.service;

import java.time.Duration;

import org.springframework.stereotype.Component;

import com.kartify.api.security.ratelimit.RateLimiter;
import com.kartify.api.shared.helper.HashUtils;

@Component
public class EmailVerificationRateLimiter {

  private final RateLimiter rateLimiter;

  public EmailVerificationRateLimiter(RateLimiter rateLimiter) {
    this.rateLimiter = rateLimiter;
  }

  public void check(String email, String ipAddress) {
    rateLimiter.check("email:" + HashUtils.hashWithSha256(email), 1, Duration.ofMinutes(1));
    rateLimiter.check("ip:" + ipAddress, 5, Duration.ofMinutes(1));
  }

}
