package com.kartify.api.order.listener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.kartify.api.contract.FileStorage;
import com.kartify.api.exception.ResourceNotFoundException;
import com.kartify.api.order.entity.Order;
import com.kartify.api.order.event.OrderDeliveredEvent;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.service.EmailService;

@Component
public class OrderDeliveredListener {

  private final EmailService emailService;
  private final OrderRepository orderRepository;
  private final FileStorage fileStorage;
  private final TemplateEngine templateEngine;
  private final String storefrontUrl;

  public OrderDeliveredListener(
    EmailService emailService, 
    OrderRepository orderRepository,
    FileStorage fileStorage,
    TemplateEngine templateEngine,
    @Value("${app.url-storefront}") String storefrontUrl
  ){
    this.emailService = emailService;
    this.orderRepository = orderRepository;
    this.fileStorage = fileStorage;
    this.templateEngine = templateEngine;
    this.storefrontUrl = storefrontUrl;
  }


  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handleOrderDelivered(OrderDeliveredEvent event){

    Order order = orderRepository.findById(event.orderId())
      .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
    
    List<Map<String, Object>> orderItems = order.getOrderItems().stream()
      .map(orderItem -> {
        Map<String, Object> map = new HashMap<>();
        map.put("productName", orderItem.getProductName());
        map.put("productLink", storefrontUrl + "/shop/" + orderItem.getProduct().getSlug());
        map.put("productImage", fileStorage.getUrl("files/public/product/images/" + orderItem.getProductImage()));
        map.put("quantity", orderItem.getQuantity());
        return map;
      }).toList();

    Context context = new Context();
    context.setVariable("customerName", order.getUser().getFullName());
    context.setVariable("orderNumber", order.getOrderNumber());
    context.setVariable("orderDate", order.getCreatedAt());
    context.setVariable("status", order.getStatus());

    context.setVariable("orderItems", orderItems);

    // Shipping address
    context.setVariable("shippingRecipientName", order.getShippingRecipientName());
    context.setVariable("shippingPhone", order.getShippingPhone());
    context.setVariable("shippingAddressLine1", order.getShippingAddressLine1());
    context.setVariable("shippingBarangay", order.getShippingBarangay());
    context.setVariable("shippingCity", order.getShippingCity());
    context.setVariable("shippingProvince", order.getShippingProvince());
    context.setVariable("shippingPostalCode", order.getShippingPostalCode());
    context.setVariable("shippingCountry", order.getShippingCountry());

    String htmlContent = templateEngine.process("order-delivered-email", context);

    emailService.sendHtmlEmail(
      event.customerEmail(),
      "Kartify | Your Order Has Been Delivered - " + order.getOrderNumber(), 
      htmlContent
    );
    
  }

}
