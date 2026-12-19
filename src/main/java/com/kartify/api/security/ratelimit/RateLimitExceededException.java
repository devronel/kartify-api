package com.kartify.api.security.ratelimit;

import java.time.Duration;

public class RateLimitExceededException extends RuntimeException {
  
  private final Duration retryAfter;

  public RateLimitExceededException(Duration retryAfter) {
    super("Too many requests. Please try again later.");
    this.retryAfter = retryAfter;
  }

  public Duration getRetryAfter() {
    return retryAfter;
  }

}
