
package com.swiftbite.menu_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class FoodVariantRequest {

    @NotBlank(message = "Variant name is required")
    private String variantName;

    @NotNull(message = "Additional price is required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private BigDecimal additionalPrice;

    public String getVariantName() {
        return variantName;
    }

    public void setVariantName(String variantName) {
        this.variantName = variantName;
    }

    public BigDecimal getAdditionalPrice() {
        return additionalPrice;
    }

    public void setAdditionalPrice(BigDecimal additionalPrice) {
        this.additionalPrice = additionalPrice;
    }
}
