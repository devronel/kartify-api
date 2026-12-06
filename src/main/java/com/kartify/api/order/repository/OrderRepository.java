package com.kartify.api.order.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.kartify.api.order.entity.Order;
import com.kartify.api.order.enums.OrderStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

  // Get order by id
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT order FROM Order order WHERE order.id = :id")
  Optional<Order> findByIdForUpdate(@Param("id") Long id); 


  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT order FROM Order order WHERE order.id = :id AND order.user.id = :userId")
  Optional<Order> findByIdAndUseridForUpdate(@Param("id") Long id, @Param("userId") Long userId); 


  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT order FROM Order order WHERE order.orderNumber = :orderNumber AND order.user.id = :userId")
  Optional<Order> findByOrderNumberAndUseridForUpdate(@Param("orderNumber") String orderNumber, @Param("userId") Long userId); 


  // Get all order by userId
  @Query("""
    SELECT order FROM Order order
    WHERE order.user.id = :userId
    AND (:status IS NULL OR order.status = :status) 
  """)
  Page<Order> findByUserId(
    @Param("userId") Long userId, 
    @Param("status") OrderStatus status,
    Pageable pageable
  );


  Optional<Order> findByIdAndUserId(Long id, Long userId);


  @Query("""
    SELECT order FROM Order order
    WHERE order.orderNumber = :orderNumber AND order.user.id = :userId
  """)
  Optional<Order> findByOrderNumberAndUserId(@Param("orderNumber") String orderNumber, @Param("userId") Long userId);


  Optional<Order> findByOrderNumber(String orderNumber);


  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT order FROM Order order WHERE order.orderNumber = :orderNumber LIMIT 1")
  Optional<Order> findByOrderNumberForUpdate(@Param("orderNumber") String orderNumber);


  @Query("SELECT order.id FROM Order order WHERE order.status IN :statuses AND order.paymentDeadline <= :now")
  List<Long> findExpiredOrderIds(@Param("statuses") Collection<OrderStatus> statuses, @Param("now") Instant now, Pageable page);


  @Modifying(clearAutomatically = true)
  @Query("""
    UPDATE Order order
      SET order.status = :newStatus
    WHERE order.id = :id 
      AND order.status IN :oldStatuses 
      AND order.paymentDeadline <= :now
  """)
  int cancelExpiredOrder(
    @Param("newStatus") OrderStatus newStatus,
    @Param("id") Long id,
    @Param("oldStatuses") List<OrderStatus> oldStatuses,
    @Param("now") Instant now
  );

}
