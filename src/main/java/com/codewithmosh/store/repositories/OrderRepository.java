package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items.product")
    @Query("SELECT o FROM Order o WHERE o.customer.id = :userId")
    List<Order> getOrdersByCustomer(@Param("userId") Long userId);

    @EntityGraph(attributePaths = "items.product")
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> getOrderWithItems(@Param("id") Long orderId);

    @Modifying
    @Query("""
            UPDATE Order o
            SET o.status = com.codewithmosh.store.entities.OrderStatus.PAID
            WHERE o.razorpayOrderId = :razorpayOrderId AND o.status = com.codewithmosh.store.entities.OrderStatus.PENDING
    """)
    int updateOrderToPaid(@Param("razorpayOrderId") String razorpayOrderId);
}