package com.kartify.api.order.service;

import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kartify.api.order.entity.Order;
import com.kartify.api.order.event.OrderCancelledEvent;
import com.kartify.api.order.repository.OrderRepository;

@Service
public class OrderExpirationService {

  private final OrderRepository orderRepository;
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final ApplicationEventPublisher applicationEventPublisher;

  public OrderExpirationService(
    OrderRepository orderRepository,
    OrderService orderService,
    PaymentService paymentService,
    ApplicationEventPublisher applicationEventPublisher
  ){
    this.orderRepository = orderRepository;
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.applicationEventPublisher = applicationEventPublisher;
  }


  @Transactional
  public boolean expireOrder(Long orderId){
    
    boolean cancelled = orderService.cancelExpiredOrder(orderId);

    if(!cancelled){
      return false;
    }

    paymentService.expirePendingPayments(orderId);

    // Event to dispatch an email to the customer
    Optional<Order> order = orderRepository.findById(orderId);
    order.ifPresent(value -> {
      applicationEventPublisher.publishEvent(
        new OrderCancelledEvent(
          value.getUser().getEmail(), 
          value.getId(), 
          "SYSTEM"
        )
      );
    });

    return true;

  }

}
