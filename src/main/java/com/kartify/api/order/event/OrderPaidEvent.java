package com.kartify.api.order.event;

public record OrderPaidEvent(
  String customerEmail,
  Long orderId
) {}
