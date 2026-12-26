package com.kartify.api.order.event;

public record OrderDeliveredEvent(
  String customerEmail,
  Long orderId
) {}
