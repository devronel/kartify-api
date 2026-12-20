package com.kartify.api.user.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "email_verification_tokens")
public class EmailVerificationToken {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(name = "token_hash", nullable = false, unique = true, length = 64)
  private String tokenHash;

  @Column(name = "expires_at", nullable = false)
  private Instant expiresAt;

  @Column(name = "consumed_at")
  private Instant consumedAt;

  @Column(name = "revoked_at")
  private Instant revokedAt;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  // Constructor
  public EmailVerificationToken(){}

  // Getter & Setter
  public Long getId(){ return id; }

  public User getUser(){ return user; }
  public void setUser(User user){ this.user = user; }

  public String getTokenHash(){ return tokenHash; }
  public void setTokenHash(String tokenHash){ this.tokenHash = tokenHash; }

  public Instant getExpiresAt(){ return expiresAt; }
  public void setExpiresAt(Instant expiresAt){ this.expiresAt = expiresAt; }

  public Instant getConsumedAt(){ return consumedAt; }
  public void setConsumedAt(Instant consumedAt){ this.consumedAt = consumedAt; }

  public Instant getRevokedAt(){ return revokedAt; }
  public void setRevokedAt(Instant revokedAt){ this.revokedAt = revokedAt; }

  // Helper
  public boolean isExpired(){
    return Instant.now().isAfter(expiresAt);
  }

  public boolean isConsumed(){
    return consumedAt != null;
  }

  public boolean isRevoked(){
    return revokedAt != null;
  }

}
