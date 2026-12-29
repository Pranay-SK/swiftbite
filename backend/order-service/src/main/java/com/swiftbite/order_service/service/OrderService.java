
package com.swiftbite.order_service.service;

import com.swiftbite.order_service.dto.OrderItemRequest;
import com.swiftbite.order_service.dto.OrderRequest;
import com.swiftbite.order_service.dto.OrderResponse;
import com.swiftbite.order_service.entity.Order;
import com.swiftbite.order_service.entity.OrderItem;
import com.swiftbite.order_service.enums.OrderStatus;
import com.swiftbite.order_service.enums.PaymentStatus;
import com.swiftbite.order_service.mapper.OrderMapper;
import com.swiftbite.order_service.repository.OrderRepository;
import com.swiftbite.order_service.security.AuthenticatedUser;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final MenuClient menuClient;
    private final CommissionService commissionService;

    public OrderService(
            OrderRepository orderRepository,
            RestaurantClient restaurantClient,
            MenuClient menuClient,
            CommissionService commissionService
    ) {
        this.orderRepository = orderRepository;
        this.restaurantClient = restaurantClient;
        this.menuClient = menuClient;
        this.commissionService = commissionService;
    }

    // ==========================================
    // 1. CREATE ORDER
    // ==========================================

    @Transactional
    public Order createOrder(
            OrderRequest request,
            AuthenticatedUser authenticatedUser
    ) {

        // Validate restaurant
        RestaurantClient.RestaurantResponse restaurant =
                restaurantClient.getRestaurant(
                        request.getRestaurantId()
                );

        if (!"APPROVED".equalsIgnoreCase(
                restaurant.getApprovalStatus())) {

            throw new IllegalArgumentException(
                    "Restaurant is not approved"
            );
        }

        if (!Boolean.TRUE.equals(restaurant.getIsOpen())) {
            throw new IllegalArgumentException(
                    "Restaurant is currently closed"
            );
        }

        // Create order
        Order order = new Order();

        order.setCustomerId(authenticatedUser.getUserId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setSpecialInstructions(request.getSpecialInstructions());
        order.setPaymentMethod(request.getPaymentMethod());

        order.setOrderStatus(OrderStatus.PLACED);
        order.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Validate and add menu items
        for (OrderItemRequest itemRequest : request.getItems()) {

            MenuClient.MenuItemResponse menuItem =
                    menuClient.getMenuItem(
                            itemRequest.getMenuItemId()
                    );

            // Check restaurant ownership of menu item
            if (!request.getRestaurantId().equals(
                    menuItem.getRestaurantId())) {

                throw new IllegalArgumentException(
                        "Menu item does not belong to this restaurant: "
                                + itemRequest.getMenuItemId()
                );
            }

            // Check item availability
            if (!Boolean.TRUE.equals(menuItem.getIsAvailable())) {

                throw new IllegalArgumentException(
                        "Menu item is currently unavailable: "
                                + menuItem.getFoodName()
                );
            }

            // Validate price
            if (menuItem.getPrice() == null ||
                    menuItem.getPrice().compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Invalid price for menu item: "
                                + menuItem.getFoodName()
                );
            }

            // Calculate subtotal
            BigDecimal subtotal = menuItem.getPrice()
                    .multiply(
                            BigDecimal.valueOf(
                                    itemRequest.getQuantity()
                            )
                    );

            // Create order item
            OrderItem orderItem = new OrderItem();

            orderItem.setMenuItemId(menuItem.getId());
            orderItem.setFoodName(menuItem.getFoodName());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(menuItem.getPrice());
            orderItem.setSubtotal(subtotal);

            order.addOrderItem(orderItem);

            totalAmount = totalAmount.add(subtotal);
        }

        // ==========================================
        // COMMISSION CALCULATION
        // ==========================================

        order.setTotalAmount(totalAmount);

        // Get current admin commission rate
        BigDecimal commissionRate =
                commissionService.getCurrentCommissionRate();

        // Calculate platform commission
        BigDecimal commissionAmount = totalAmount
                .multiply(commissionRate)
                .divide(
                        new BigDecimal("100"),
                        2,
                        RoundingMode.HALF_UP
                );

        // Calculate restaurant earnings
        BigDecimal restaurantEarnings = totalAmount
                .subtract(commissionAmount);

        // Save commission snapshot
        order.setCommissionRate(commissionRate);
        order.setCommissionAmount(commissionAmount);
        order.setRestaurantEarnings(restaurantEarnings);

        // Save order and order items
        return orderRepository.save(order);
    }

    // ==========================================
    // 2. GET CUSTOMER ORDERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(
            AuthenticatedUser user
    ) {

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(
                        user.getUserId()
                )
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    // ==========================================
    // 3. GET ORDER BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(
            Long orderId,
            AuthenticatedUser user
    ) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found"
                        )
                );

        // Customer can access only their own orders
        if ("CUSTOMER".equals(user.getRole())
                && !order.getCustomerId().equals(user.getUserId())) {

            throw new AccessDeniedException(
                    "You cannot access this order"
            );
        }

        // Restaurant owner can access only their restaurant's orders
        if ("RESTAURANT_OWNER".equals(user.getRole())) {

            RestaurantClient.RestaurantResponse restaurant =
                    restaurantClient.getRestaurant(
                            order.getRestaurantId()
                    );

            if (!restaurant.getOwnerUserId().equals(
                    user.getUserId())) {

                throw new AccessDeniedException(
                        "You cannot access this order"
                );
            }
        }

        return OrderMapper.toResponse(order);
    }

    // ==========================================
    // 4. GET RESTAURANT ORDERS
    // ==========================================

    @Transactional(readOnly = true)
    public List<OrderResponse> getRestaurantOrders(
            Long restaurantId,
            AuthenticatedUser user
    ) {

        RestaurantClient.RestaurantResponse restaurant =
                restaurantClient.getRestaurant(restaurantId);

        if (!restaurant.getOwnerUserId().equals(
                user.getUserId())) {

            throw new AccessDeniedException(
                    "You cannot access this restaurant's orders"
            );
        }

        return orderRepository
                .findByRestaurantIdOrderByCreatedAtDesc(
                        restaurantId
                )
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository
                .findByOrderStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }


@Transactional
public OrderResponse updateOrderStatus(
        Long orderId,
        OrderStatus newStatus,
        AuthenticatedUser user
) {

    // Only restaurant owners and admins can update status
    if (!"RESTAURANT_OWNER".equals(user.getRole())
            && !"ADMIN".equals(user.getRole())) {

        throw new AccessDeniedException(
                "You are not authorized to update order status"
        );
    }

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Order not found")
            );

    // Verify restaurant ownership for restaurant owners
    if ("RESTAURANT_OWNER".equals(user.getRole())) {

        RestaurantClient.RestaurantResponse restaurant =
                restaurantClient.getRestaurant(order.getRestaurantId());

        if (!restaurant.getOwnerUserId().equals(user.getUserId())) {
            throw new AccessDeniedException(
                    "You cannot update this restaurant's order"
            );
        }
    }

    OrderStatus currentStatus = order.getOrderStatus();

    // Validate allowed transitions
    boolean validTransition = switch (currentStatus) {

        case PLACED ->
                newStatus == OrderStatus.CONFIRMED
                || newStatus == OrderStatus.CANCELLED;

        case CONFIRMED ->
                newStatus == OrderStatus.PREPARING
                || newStatus == OrderStatus.CANCELLED;

        case PREPARING ->
                newStatus == OrderStatus.READY_FOR_PICKUP;

        case READY_FOR_PICKUP ->
                newStatus == OrderStatus.OUT_FOR_DELIVERY;

        case OUT_FOR_DELIVERY ->
                newStatus == OrderStatus.DELIVERED;

        case DELIVERED, CANCELLED -> false;
    };

    if (!validTransition) {
        throw new IllegalArgumentException(
                "Invalid order status transition from "
                        + currentStatus + " to " + newStatus
        );
    }

    order.setOrderStatus(newStatus);

    Order savedOrder = orderRepository.save(order);

    return OrderMapper.toResponse(savedOrder);
}


@Transactional
public OrderResponse cancelOrder(
        Long orderId,
        String reason,
        AuthenticatedUser user
) {

    String role = user.getRole();

    if (!"CUSTOMER".equals(role)
            && !"RESTAURANT_OWNER".equals(role)) {

        throw new AccessDeniedException(
                "You are not authorized to cancel orders"
        );
    }

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                    new IllegalArgumentException("Order not found")
            );

    // Customer can cancel only their own order
    if ("CUSTOMER".equals(role)
            && !order.getCustomerId().equals(user.getUserId())) {

        throw new AccessDeniedException(
                "You cannot cancel another customer's order"
        );
    }

    // Restaurant owner can cancel only their restaurant's order
    if ("RESTAURANT_OWNER".equals(role)) {

        RestaurantClient.RestaurantResponse restaurant =
                restaurantClient.getRestaurant(
                        order.getRestaurantId()
                );

        if (!restaurant.getOwnerUserId().equals(user.getUserId())) {
            throw new AccessDeniedException(
                    "You cannot cancel another restaurant's order"
            );
        }
    }

    // Validate cancellation status
    OrderStatus currentStatus = order.getOrderStatus();

    boolean allowed;

    if ("CUSTOMER".equals(role)) {

        allowed = currentStatus == OrderStatus.PLACED
                || currentStatus == OrderStatus.CONFIRMED;

    } else {

        allowed = currentStatus == OrderStatus.PLACED
                || currentStatus == OrderStatus.CONFIRMED
                || currentStatus == OrderStatus.PREPARING;
    }

    if (!allowed) {
        throw new IllegalArgumentException(
                "Order cannot be cancelled at its current status: "
                        + currentStatus
        );
    }

    order.setOrderStatus(OrderStatus.CANCELLED);
    order.setCancellationReason(reason);
    order.setCancelledAt(LocalDateTime.now());

    return OrderMapper.toResponse(
            orderRepository.save(order)
    );
}




@Transactional
public OrderResponse updateDeliveryStatus(
        Long orderId,
        OrderStatus newStatus) {

    Order order = orderRepository.findById(orderId)
            .orElseThrow(() ->
                    new RuntimeException("Order not found"));

    if (newStatus == OrderStatus.OUT_FOR_DELIVERY) {

        if (order.getOrderStatus()
                != OrderStatus.READY_FOR_PICKUP) {
            throw new RuntimeException(
                    "Order must be READY_FOR_PICKUP");
        }

    } else if (newStatus == OrderStatus.DELIVERED) {

        if (order.getOrderStatus()
                != OrderStatus.OUT_FOR_DELIVERY) {
            throw new RuntimeException(
                    "Order must be OUT_FOR_DELIVERY");
        }

    } else {
        throw new RuntimeException(
                "Invalid delivery status");
    }

    order.setOrderStatus(newStatus);

    return OrderMapper.toResponse(
            orderRepository.save(order));
}



}
