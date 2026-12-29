
package com.swiftbite.menu_service.entity;

import java.math.BigDecimal;

public class FoodAddOn {

    private String addOnName;

    private BigDecimal additionalPrice;

    private Boolean isAvailable = true;

    public FoodAddOn() {
    }

    public FoodAddOn(String addOnName, BigDecimal additionalPrice) {
        this.addOnName = addOnName;
        this.additionalPrice = additionalPrice;
        this.isAvailable = true;
    }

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

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean available) {
        isAvailable = available;
    }
}
