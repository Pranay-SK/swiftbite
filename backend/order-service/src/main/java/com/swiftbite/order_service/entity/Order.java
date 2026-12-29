
package com.swiftbite.order_service.entity;

import com.swiftbite.order_service.enums.OrderStatus;
import com.swiftbite.order_service.enums.PaymentMethod;
import com.swiftbite.order_service.enums.PaymentStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Long restaurantId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;



@Column(precision = 5, scale = 2, nullable = false)
private BigDecimal commissionRate = new BigDecimal("10.00");

@Column(precision = 12, scale = 2, nullable = false)
private BigDecimal commissionAmount = BigDecimal.ZERO;

@Column(precision = 12, scale = 2, nullable = false)
private BigDecimal restaurantEarnings = BigDecimal.ZERO;

@Column(length = 500)
private String cancellationReason;

private LocalDateTime cancelledAt;



    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus = OrderStatus.PLACED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(nullable = false, length = 500)
    private String deliveryAddress;

    @Column(length = 500)
    private String specialInstructions;

    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderItem> orderItems = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void addOrderItem(OrderItem item) {
        orderItems.add(item);
        item.setOrder(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getSpecialInstructions() {
        return specialInstructions;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }


public BigDecimal getCommissionRate() {
    return commissionRate;
}

public void setCommissionRate(BigDecimal commissionRate) {
    this.commissionRate = commissionRate;
}

public BigDecimal getCommissionAmount() {
    return commissionAmount;
}

public void setCommissionAmount(BigDecimal commissionAmount) {
    this.commissionAmount = commissionAmount;
}

public BigDecimal getRestaurantEarnings() {
    return restaurantEarnings;
}

public void setRestaurantEarnings(BigDecimal restaurantEarnings) {
    this.restaurantEarnings = restaurantEarnings;
}

public String getCancellationReason() {
    return cancellationReason;
}

public void setCancellationReason(String cancellationReason) {
    this.cancellationReason = cancellationReason;
}

public LocalDateTime getCancelledAt() {
    return cancelledAt;
}

public void setCancelledAt(LocalDateTime cancelledAt) {
    this.cancelledAt = cancelledAt;
}

}
