package com.kartify.api.security.ratelimit;

import java.time.Duration;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;

@Component
public class RateLimiter {

  private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
    .maximumSize(100_000).expireAfterAccess(Duration.ofHours(1))
    .build();

  public void check(String key, int capacity, Duration refillDuration) {

    Bucket bucket = buckets.get(key, ignored -> Bucket.builder()
      .addLimit(limit -> limit
        .capacity(capacity)
        .refillGreedy(capacity, refillDuration)
      ).build()
    );

    ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);

    if (!probe.isConsumed()) {
      throw new RateLimitExceededException(Duration.ofNanos(probe.getNanosToWaitForRefill()));
    }
  }

}
