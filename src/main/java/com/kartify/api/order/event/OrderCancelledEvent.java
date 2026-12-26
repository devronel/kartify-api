package com.kartify.api.order.event;

public record OrderCancelledEvent(
  String customerEmail,
  Long orderId,
  String cancelledBy
) {}
