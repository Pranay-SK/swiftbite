
package com.swiftbite.menu_service.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "menu_items")
public class MenuItem {

    @Id
    private String id;

    private Long restaurantId;

    private String categoryId;

    private String foodName;

    private String description;

    private BigDecimal price;

    private String imageUrl;

    private String foodType; // VEG, NON_VEG, VEGAN

    private Boolean isAvailable = true;

    private Integer preparationTime;

    private List<FoodVariant> variants = new ArrayList<>();

    private List<FoodAddOn> addOns = new ArrayList<>();

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public MenuItem() {
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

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

    public Boolean getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(Boolean available) {
        isAvailable = available;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public List<FoodVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<FoodVariant> variants) {
        this.variants = variants;
    }

    public List<FoodAddOn> getAddOns() {
        return addOns;
    }

    public void setAddOns(List<FoodAddOn> addOns) {
        this.addOns = addOns;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
