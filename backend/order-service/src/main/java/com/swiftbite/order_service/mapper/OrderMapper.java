
package com.swiftbite.order_service.mapper;

import com.swiftbite.order_service.dto.OrderItemResponse;
import com.swiftbite.order_service.dto.OrderResponse;
import com.swiftbite.order_service.entity.Order;
import com.swiftbite.order_service.entity.OrderItem;

import java.util.List;

public class OrderMapper {

    private OrderMapper() {
    }

    public static OrderResponse toResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setRestaurantId(order.getRestaurantId());

        response.setTotalAmount(order.getTotalAmount());

        // Commission snapshot
        response.setCommissionRate(order.getCommissionRate());
        response.setCommissionAmount(order.getCommissionAmount());
        response.setRestaurantEarnings(order.getRestaurantEarnings());

        response.setOrderStatus(order.getOrderStatus());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setPaymentStatus(order.getPaymentStatus());

        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setSpecialInstructions(order.getSpecialInstructions());

        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());


        response.setCancellationReason(order.getCancellationReason());
        response.setCancelledAt(order.getCancelledAt());

        List<OrderItemResponse> items = order.getOrderItems()
                .stream()
                .map(OrderMapper::toItemResponse)
                .toList();

        response.setItems(items);

        return response;
    }

    private static OrderItemResponse toItemResponse(OrderItem item) {

        OrderItemResponse response = new OrderItemResponse();

        response.setId(item.getId());
        response.setMenuItemId(item.getMenuItemId());
        response.setFoodName(item.getFoodName());
        response.setQuantity(item.getQuantity());
        response.setUnitPrice(item.getUnitPrice());
        response.setSubtotal(item.getSubtotal());

        return response;
    }
}
