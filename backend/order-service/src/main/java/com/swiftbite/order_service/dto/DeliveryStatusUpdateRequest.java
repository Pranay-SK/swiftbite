
package com.swiftbite.order_service.dto;

import jakarta.validation.constraints.NotNull;

import com.swiftbite.order_service.enums.OrderStatus;

public class DeliveryStatusUpdateRequest {

    @NotNull(message = "Order status is required")
    private OrderStatus orderStatus;

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }
}
