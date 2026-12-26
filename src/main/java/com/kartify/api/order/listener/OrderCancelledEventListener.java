package com.kartify.api.order.listener;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.kartify.api.contract.FileStorage;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.order.entity.Order;
import com.kartify.api.order.entity.OrderStatusHistory;
import com.kartify.api.order.entity.Payment;
import com.kartify.api.order.enums.PaymentStatus;
import com.kartify.api.order.event.OrderCancelledEvent;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.order.repository.OrderStatusHistoryRepository;
import com.kartify.api.order.repository.PaymentRepository;
import com.kartify.api.service.EmailService;

@Component
public class OrderCancelledEventListener {

  private final OrderRepository orderRepository;
  private final OrderStatusHistoryRepository orderStatusHistoryRepository;
  private final PaymentRepository paymentRepository;
  private final String storefrontUrl;
  private final FileStorage fileStorage;
  private final TemplateEngine templateEngine;
  private final EmailService emailService;

  public OrderCancelledEventListener(
    OrderRepository orderRepository,
    OrderStatusHistoryRepository orderStatusHistoryRepository,
    PaymentRepository paymentRepository,
    FileStorage fileStorage,
    TemplateEngine templateEngine,
    EmailService emailService,
    @Value("${app.url-storefront}") String storefrontUrl
  ){
    this.orderRepository = orderRepository;
    this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    this.paymentRepository = paymentRepository;
    this.storefrontUrl = storefrontUrl;
    this.fileStorage = fileStorage;
    this.templateEngine = templateEngine;
    this.emailService = emailService;
  }

  
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handleCancelledOrder(OrderCancelledEvent event){

    DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

    Order order = orderRepository.findById(event.orderId())
      .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

    OrderStatusHistory orderStatusHistory = orderStatusHistoryRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId())
      .orElseThrow(() -> new ResourceNotFoundException("Latest order status history not found."));

    Optional<Payment> payment = paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId());
    
    List<Map<String, Object>> orderItems = order.getOrderItems().stream()
      .map(orderItem -> {
        Map<String, Object> map = new HashMap<>();
        map.put("productName", orderItem.getProductName());
        map.put("productLink", storefrontUrl + "/shop/" + orderItem.getProduct().getSlug());
        map.put("variantLabel", orderItem.getVariantLabel());
        map.put("productImage", fileStorage.getUrl("files/public/product/images/" + orderItem.getProductImage()));
        map.put("quantity", orderItem.getQuantity());
        map.put("price", moneyFormat.format(orderItem.getPrice()));
        return map;
      }).toList();

    Context context = new Context();
    context.setVariable("name", order.getUser().getFirstName());
    context.setVariable("notes", orderStatusHistory.getNotes());
    context.setVariable("cancelledBy", event.cancelledBy());
    context.setVariable("orderNumber", order.getOrderNumber());
    context.setVariable("orderDate", order.getCreatedAt());
    context.setVariable("orderCancellationDate", orderStatusHistory.getCreatedAt());
    context.setVariable("orderStatus", orderStatusHistory.getStatus());
    context.setVariable("totalPrice", moneyFormat.format(order.getTotal()));

    context.setVariable("orderItems", orderItems);

    // Payment information
    payment.ifPresent(value -> {
      if(value.getStatus() == PaymentStatus.SUCCEEDED){
        context.setVariable("paymentMethod", value.getPaymentMethod());
        context.setVariable("referenceNumber", value.getProviderPaymentId());
        context.setVariable("paymentStatus", value.getStatus());
        context.setVariable("paymentCreated", value.getCreatedAt());
      }
    });
    
    String htmlContent = templateEngine.process("order-cancellation-email", context);

    emailService.sendHtmlEmail(
      event.customerEmail(), 
      "Kartify | Order Cancellation Notice - " + order.getOrderNumber(), 
      htmlContent
    );
    
  }

}
