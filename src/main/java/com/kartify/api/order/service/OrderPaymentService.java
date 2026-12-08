package com.kartify.api.order.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.order.dto.OrderCreateRequest;
import com.kartify.api.order.dto.OrderCreateResponse;
import com.kartify.api.order.dto.OrderPaymentResponse;
import com.kartify.api.order.dto.PaymentAttemptResponse;
import com.kartify.api.order.entity.Order;
import com.kartify.api.order.entity.Payment;
import com.kartify.api.order.enums.PaymentStatus;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.order.repository.PaymentRepository;

@Service
public class OrderPaymentService {

  private final OrderService orderService;
  private final PaymentService paymentService;
  private final PaymentRepository paymentRepository;
  private final OrderRepository orderRepository;

  public OrderPaymentService(
    OrderService orderService, 
    PaymentService paymentService,
    PaymentRepository paymentRepository,
    OrderRepository orderRepository
  ){
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.paymentRepository = paymentRepository;
    this.orderRepository = orderRepository;
  }


  /**
   * Create order and payment at the same time
   * 
   * Use transaction for creation of new order and new payment, if one is fail it will rollback
   * 
   * @param userId
   * @param payload
   * @return order payment details like the order id, payment id, total amount and etc.
   */
  @Transactional
  public OrderPaymentResponse create(Long userId,  OrderCreateRequest payload){
    
    OrderCreateResponse order = orderService.create(userId, payload);
    
    Payment payment = paymentService.create(order.orderId());

    return new OrderPaymentResponse(
      order.orderId(),
      payment.getId(),
      order.orderNumber(),
      order.totalAmount(),
      payment.getIdempotencyKey()
    );
    
  }


  /**
   * Retry the payment
   * 
   * It locks the order to prevent multiple transactions from changing 
   * the same data at the exact same time.
   * 
   * @param userId
   * @param orderNumber
   * @return the payment attempt data
   * @throws ResourceNotFoundException if order and payment not found
   * @throws IllegalStateException if the payment status already SUCCEDED, if the payment is currently
   *  CREATING and payment is cannot be retried if none of the condition is meet
   */
  @Transactional
  public PaymentAttemptResponse prepareRetry(Long userId, String orderNumber){

    Order order = orderRepository.findByOrderNumberAndUseridForUpdate(orderNumber, userId)
      .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

    Payment payment = paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId())
      .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));


    if(payment.getStatus() == PaymentStatus.SETUP_FAILED || payment.getStatus() == PaymentStatus.FAILED){

      String idempotencyKey = "idm_key_" + UUID.randomUUID().toString().replace("-", "");

      Payment newPayment = paymentService.createAttempt(order, idempotencyKey);

      return new PaymentAttemptResponse(
        order.getId(),
        newPayment.getId(),
        newPayment.getIdempotencyKey(),
        order.getTotal(),
        order.getOrderNumber()
      );

    } else if(payment.getStatus() == PaymentStatus.CREATION_UNKNOWN){

      return new PaymentAttemptResponse(
        order.getId(),
        payment.getId(),
        payment.getIdempotencyKey(),
        order.getTotal(),
        order.getOrderNumber()
      );

    } else if (payment.getStatus() == PaymentStatus.SUCCEEDED) {

      throw new IllegalStateException("Order has already been paid.");

    } else if (payment.getStatus() == PaymentStatus.CREATING) {

      throw new IllegalStateException("Payment creation is already in progress.");

    }

    throw new IllegalStateException("Payment cannot be retried.");

  }

}
