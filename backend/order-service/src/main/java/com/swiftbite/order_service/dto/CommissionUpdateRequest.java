
package com.swiftbite.order_service.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CommissionUpdateRequest {

    @NotNull(message = "Commission rate is required")
    @DecimalMin(value = "0.00", message = "Commission cannot be negative")
    @DecimalMax(value = "100.00", message = "Commission cannot exceed 100%")
    private BigDecimal commissionRate;

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }
}
