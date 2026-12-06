package com.kartify.api.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderExpirationService {

  private final OrderService orderService;
  private final PaymentService paymentService;

  public OrderExpirationService(
    OrderService orderService,
    PaymentService paymentService
  ){
    this.orderService = orderService;
    this.paymentService = paymentService;
  }


  @Transactional
  public boolean expireOrder(Long orderId){
    
    boolean cancelled = orderService.cancelExpiredOrder(orderId);

    if(!cancelled){
      return false;
    }

    paymentService.expirePendingPayments(orderId);

    return true;

  }

}
