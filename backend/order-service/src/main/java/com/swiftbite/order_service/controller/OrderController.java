
package com.swiftbite.order_service.controller;

import com.swiftbite.order_service.dto.OrderRequest;
import com.swiftbite.order_service.dto.OrderResponse;
import com.swiftbite.order_service.enums.OrderStatus;
import com.swiftbite.order_service.mapper.OrderMapper;
import com.swiftbite.order_service.security.AuthenticatedUser;
import com.swiftbite.order_service.service.OrderService;

import jakarta.validation.Valid;

import com.swiftbite.order_service.dto.OrderCancellationRequest;
import jakarta.validation.Valid;

import com.swiftbite.order_service.dto.OrderStatusUpdateRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Create customer order
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {

        var order = orderService.createOrder(request, user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(OrderMapper.toResponse(order));
    }

    // Get logged-in customer's orders
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {

        return ResponseEntity.ok(
                orderService.getMyOrders(user)
        );
    }

    // Admin: list orders ready for pickup / delivery assignment
    @GetMapping("/admin/ready")
    public ResponseEntity<List<OrderResponse>> getReadyOrders() {
        return ResponseEntity.ok(
                orderService.getOrdersByStatus(OrderStatus.READY_FOR_PICKUP)
        );
    }

    // Get a particular order
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long orderId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {

        return ResponseEntity.ok(
                orderService.getOrderById(orderId, user)
        );
    }

    // Get restaurant orders
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OrderResponse>> getRestaurantOrders(
            @PathVariable Long restaurantId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {

        return ResponseEntity.ok(
                orderService.getRestaurantOrders(restaurantId, user)
        );
    }



@PatchMapping("/{orderId}/status")
public ResponseEntity<OrderResponse> updateOrderStatus(
        @PathVariable Long orderId,
        @Valid @RequestBody OrderStatusUpdateRequest request,
        @AuthenticationPrincipal AuthenticatedUser user
) {

    return ResponseEntity.ok(
            orderService.updateOrderStatus(
                    orderId,
                    request.getOrderStatus(),
                    user
            )
    );
}




@PatchMapping("/{orderId}/cancel")
public ResponseEntity<OrderResponse> cancelOrder(
        @PathVariable Long orderId,
        @Valid @RequestBody OrderCancellationRequest request,
        @AuthenticationPrincipal AuthenticatedUser user
) {

    return ResponseEntity.ok(
            orderService.cancelOrder(
                    orderId,
                    request.getReason(),
                    user
            )
    );
}


}
