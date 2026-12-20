package com.kartify.api.user.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kartify.api.user.entity.EmailVerificationToken;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

  Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

  @Modifying(clearAutomatically = true)
  @Query("""
    UPDATE EmailVerificationToken evt
      SET evt.revokedAt = :revokedAt
    WHERE evt.user.id = :userId
      AND evt.consumedAt IS NULL
      AND evt.revokedAt IS NULL
      AND evt.expiresAt > :now
  """)
  int revokeActiveTokens(
    @Param("revokedAt") Instant revokedAt,
    @Param("userId") Long userId,
    @Param("now") Instant now
  );

}
