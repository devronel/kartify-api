package com.kartify.api.order.listener;

import java.text.DecimalFormat;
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
import com.kartify.api.order.entity.Payment;
import com.kartify.api.order.event.OrderPaidEvent;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.order.repository.PaymentRepository;
import com.kartify.api.service.EmailService;

@Component
public class OrderPaidEventListener {

  private final EmailService emailService;
  private final OrderRepository orderRepository;
  private final PaymentRepository paymentRepository;
  private final FileStorage fileStorage;
  private final TemplateEngine templateEngine;
  private final String storefrontUrl;

  public OrderPaidEventListener(
    EmailService emailService, 
    OrderRepository orderRepository,
    PaymentRepository paymentRepository,
    FileStorage fileStorage,
    TemplateEngine templateEngine,
    @Value("${app.url-storefront}") String storefrontUrl
  ){
    this.emailService = emailService;
    this.orderRepository = orderRepository;
    this.fileStorage = fileStorage;
    this.paymentRepository = paymentRepository;
    this.templateEngine = templateEngine;
    this.storefrontUrl = storefrontUrl;
  }


  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void handleOrderPaid(OrderPaidEvent event){
    
    DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

    Order order = orderRepository.findById(event.orderId())
      .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
    
    List<Map<String, Object>> orderItems = order.getOrderItems().stream()
      .map(orderItem -> {
        Map<String, Object> map = new HashMap<>();
        map.put("productName", orderItem.getProductName());
        map.put("productLink", storefrontUrl + "/shop/" + orderItem.getProduct().getSlug());
        map.put("variantLabel", orderItem.getVariantLabel());
        map.put("productImage", fileStorage.getUrl("files/public/product/images/" + orderItem.getProductImage()));
        map.put("quantity", orderItem.getQuantity());
        map.put("price", moneyFormat.format(orderItem.getPrice()));
        map.put("lineTotal", moneyFormat.format(orderItem.getLineTotal()));
        return map;
      }).toList();

    Payment payment = paymentRepository.findFirstByOrderIdOrderByCreatedAtDesc(order.getId())
      .orElseThrow(() -> new ResourceNotFoundException("Payment not found."));

    Context context = new Context();
    context.setVariable("customerName", order.getUser().getFullName());
    context.setVariable("orderNumber", order.getOrderNumber());
    context.setVariable("orderDate", order.getCreatedAt());
    context.setVariable("status", order.getStatus());

    context.setVariable("orderItems", orderItems);

    // Order summary
    context.setVariable("subtotal", moneyFormat.format(order.getSubtotal()));
    context.setVariable("shippingFee", moneyFormat.format(order.getShippingFee()));
    context.setVariable("discount", moneyFormat.format(order.getDiscountAmount()));
    context.setVariable("total", moneyFormat.format(order.getTotal()));

    // Payment information
    context.setVariable("paymentMethod", payment.getPaymentMethod());
    context.setVariable("referenceNumber", payment.getProviderPaymentId());
    context.setVariable("paymentStatus", payment.getStatus());
    context.setVariable("paymentCreated", payment.getCreatedAt());

    // Shipping address
    context.setVariable("shippingRecipientName", order.getShippingRecipientName());
    context.setVariable("shippingPhone", order.getShippingPhone());
    context.setVariable("shippingAddressLine1", order.getShippingAddressLine1());
    context.setVariable("shippingBarangay", order.getShippingBarangay());
    context.setVariable("shippingCity", order.getShippingCity());
    context.setVariable("shippingProvince", order.getShippingProvince());
    context.setVariable("shippingPostalCode", order.getShippingPostalCode());
    context.setVariable("shippingCountry", order.getShippingCountry());

    String htmlContent = templateEngine.process("order-confirmation-email", context);

    emailService.sendHtmlEmail(
      event.customerEmail(),
      "Kartify | Order Confirmed - " + order.getOrderNumber(), 
      htmlContent
    );
    
  }

}
