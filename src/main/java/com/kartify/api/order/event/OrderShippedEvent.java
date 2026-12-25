package com.kartify.api.order.event;

public record OrderShippedEvent(
  String customerEmail,
  Long orderId
) {}
