
package com.swiftbite.menu_service.entity;

import java.math.BigDecimal;

public class FoodVariant {

    private String variantName;

    private BigDecimal additionalPrice;

    private Boolean isAvailable = true;

    public FoodVariant() {
    }

    public FoodVariant(String variantName, BigDecimal additionalPrice) {
        this.variantName = variantName;
        this.additionalPrice = additionalPrice;
        this.isAvailable = true;
    }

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

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean available) {
        isAvailable = available;
    }
}
