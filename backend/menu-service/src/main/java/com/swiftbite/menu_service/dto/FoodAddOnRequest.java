
package com.swiftbite.menu_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class FoodAddOnRequest {

    @NotBlank(message = "Add-on name is required")
    private String addOnName;

    @NotNull(message = "Additional price is required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal additionalPrice;

    public String getAddOnName() {
        return addOnName;
    }

    public void setAddOnName(String addOnName) {
        this.addOnName = addOnName;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }
}
