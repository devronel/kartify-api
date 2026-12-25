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
import com.kartify.api.order.entity.OrderStatusHistory;
import com.kartify.api.order.event.OrderShippedEvent;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.order.repository.OrderStatusHistoryRepository;
import com.kartify.api.service.EmailService;

@Component
public class OrderShippedEventListener {

  private final OrderRepository orderRepository;
  private final OrderStatusHistoryRepository orderStatusHistoryRepository;
  private final String storefrontUrl;
  private final FileStorage fileStorage;
  private final TemplateEngine templateEngine;
  private final EmailService emailService;

  public OrderShippedEventListener(
    OrderRepository orderRepository,
    OrderStatusHistoryRepository orderStatusHistoryRepository,
    FileStorage fileStorage,
    TemplateEngine templateEngine,
    EmailService emailService,
    @Value("${app.url-storefront}") String storefrontUrl
  ){
    this.orderRepository = orderRepository;
    this.orderStatusHistoryRepository = orderStatusHistoryRepository;
    this.storefrontUrl = storefrontUrl;
    this.fileStorage = fileStorage;
    this.templateEngine = templateEngine;
    this.emailService = emailService;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handleShippedOrder(OrderShippedEvent event){

    Order order = orderRepository.findById(event.orderId())
      .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

    OrderStatusHistory orderStatusHistory = orderStatusHistoryRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId())
      .orElseThrow(() -> new ResourceNotFoundException("Latest order status history not found."));
    
    List<Map<String, Object>> orderItems = order.getOrderItems().stream()
      .map(orderItem -> {
        Map<String, Object> map = new HashMap<>();
        map.put("productName", orderItem.getProductName());
        map.put("productLink", storefrontUrl + "/shop/" + orderItem.getProduct().getSlug());
        map.put("variantLabel", orderItem.getVariantLabel());
        map.put("productImage", fileStorage.getUrl("files/public/product/images/" + orderItem.getProductImage()));
        map.put("quantity", orderItem.getQuantity());
        return map;
      }).toList();

    Context context = new Context();
    context.setVariable("name", order.getUser().getFirstName());
    context.setVariable("notes", orderStatusHistory.getNotes());
    context.setVariable("orderNumber", order.getOrderNumber());
    context.setVariable("orderItems", orderItems);

    // Delivery address
    context.setVariable("shippingRecipientName", order.getShippingRecipientName());
    context.setVariable("shippingPhone", order.getShippingPhone());
    context.setVariable("shippingAddressLine1", order.getShippingAddressLine1());
    context.setVariable("shippingBarangay", order.getShippingBarangay());
    context.setVariable("shippingCity", order.getShippingCity());
    context.setVariable("shippingProvince", order.getShippingProvince());
    context.setVariable("shippingPostalCode", order.getShippingPostalCode());
    context.setVariable("shippingCountry", order.getShippingCountry());
    
    String htmlContent = templateEngine.process("order-shipped-email", context);

    emailService.sendHtmlEmail(
      event.customerEmail(), 
      "Kartify | Your Order Is On Its Way! - " + order.getOrderNumber(), 
      htmlContent
    );

  }

}
