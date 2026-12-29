package com.swiftbite.menu_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

public class MenuItemRequest {

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;

    @NotBlank(message = "Category ID is required")
    private String categoryId;

    @NotBlank(message = "Food name is required")
    private String foodName;

    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Price must be greater than zero")
    private BigDecimal price;

    private String imageUrl;

    @NotBlank(message = "Food type is required")
    private String foodType;

    @Positive(message = "Preparation time must be positive")
    private Integer preparationTime;

    @Valid
    private List<FoodVariantRequest> variants;

    @Valid
    private List<FoodAddOnRequest> addOns;

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public List<FoodVariantRequest> getVariants() {
        return variants;
    }

    public void setVariants(List<FoodVariantRequest> variants) {
        this.variants = variants;
    }

    public List<FoodAddOnRequest> getAddOns() {
        return addOns;
    }

    public void setAddOns(List<FoodAddOnRequest> addOns) {
        this.addOns = addOns;
    }
}
