package com.kartify.api.payment.dto;

import java.math.BigDecimal;
import java.util.Map;

public record PaymentLinkRequest(
  String idempotencyKey,
  BigDecimal amount,
  String description,
  String remarks,
  Map<String, String> options
){}
