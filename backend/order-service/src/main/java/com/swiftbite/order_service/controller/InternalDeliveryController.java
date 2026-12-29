
package com.swiftbite.order_service.controller;

import com.swiftbite.order_service.dto.DeliveryStatusUpdateRequest;
import com.swiftbite.order_service.dto.OrderResponse;
import com.swiftbite.order_service.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/delivery/orders")
public class InternalDeliveryController {

    private final OrderService orderService;

    public InternalDeliveryController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateDeliveryStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody DeliveryStatusUpdateRequest request) {

        return ResponseEntity.ok(
                orderService.updateDeliveryStatus(
                        orderId,
                        request.getOrderStatus()
                )
        );
    }
}
