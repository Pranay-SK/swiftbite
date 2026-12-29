
package com.swiftbite.order_service.repository;

import com.swiftbite.order_service.entity.Order;
import com.swiftbite.order_service.enums.OrderStatus;
import com.swiftbite.order_service.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);

    List<Order> findByRestaurantIdAndOrderStatusOrderByCreatedAtDesc(
            Long restaurantId,
            OrderStatus orderStatus
    );

    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    Optional<Order> findByIdAndRestaurantId(Long id, Long restaurantId);

    List<Order> findByPaymentStatus(PaymentStatus paymentStatus);

    List<Order> findByOrderStatusOrderByCreatedAtDesc(OrderStatus orderStatus);
}
