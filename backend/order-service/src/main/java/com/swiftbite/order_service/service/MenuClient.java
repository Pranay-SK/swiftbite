
package com.swiftbite.order_service.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class MenuClient {

    private final RestClient restClient;

    public MenuClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder builder
    ) {
        this.restClient = builder
                .baseUrl("http://MENU-SERVICE")
                .build();
    }

    public MenuItemResponse getMenuItem(String menuItemId) {

        MenuItemResponse response = restClient.get()
                .uri("/api/menu/items/{itemId}", menuItemId)
                .retrieve()
                .body(MenuItemResponse.class);

        if (response == null) {
            throw new IllegalArgumentException(
                    "Menu item not found: " + menuItemId
            );
        }

        return response;
    }

    public static class MenuItemResponse {

        private String id;
        private Long restaurantId;
        private String foodName;
        private BigDecimal price;
        private Boolean isAvailable;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public Long getRestaurantId() {
            return restaurantId;
        }

        public void setRestaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
        }

        public String getFoodName() {
            return foodName;
        }

        public void setFoodName(String foodName) {
            this.foodName = foodName;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public Boolean getIsAvailable() {
            return isAvailable;
        }

        public void setIsAvailable(Boolean isAvailable) {
            this.isAvailable = isAvailable;
        }
    }
}
