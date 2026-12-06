package com.kartify.api.order.jobs;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.kartify.api.order.enums.OrderStatus;
import com.kartify.api.order.repository.OrderRepository;
import com.kartify.api.order.service.OrderExpirationService;

@Component
public class OrderExpirationJob {

  private static final Logger log = LoggerFactory.getLogger(OrderExpirationJob.class);

  private final OrderRepository orderRepository;
  private final OrderExpirationService orderExpirationService;

  public OrderExpirationJob(
    OrderRepository orderRepository,
    OrderExpirationService orderExpirationService
  ){
    this.orderRepository = orderRepository;
    this.orderExpirationService = orderExpirationService;
  }


  /**
   * Find all expired pending order
   * 
   * This runs every 60 seconds to find order that already expired
   * 
   */
  @Scheduled(fixedDelay = 60_000)
  public void expiredPendingOrder(){
    System.out.println("Expired Order worker is busy...");
    List<Long> orderIds = orderRepository.findExpiredOrderIds(List.of(OrderStatus.PENDING), Instant.now(), PageRequest.of(0, 50));
    for (Long orderId : orderIds) {
      boolean expired = orderExpirationService.expireOrder(orderId);
      if(!expired){
        log.warn("Order {} expired failed.", orderId);
      }
      log.info("Order {} expired successfully.", orderId);
    }
  }

}
