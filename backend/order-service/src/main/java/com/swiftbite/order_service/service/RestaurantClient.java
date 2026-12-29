
package com.swiftbite.order_service.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder builder
    ) {
        this.restClient = builder
                .baseUrl("http://RESTAURANT-SERVICE")
                .build();
    }

    public RestaurantResponse getRestaurant(Long restaurantId) {

        RestaurantResponse response = restClient.get()
                .uri("/api/restaurants/{id}", restaurantId)
                .retrieve()
                .body(RestaurantResponse.class);

        if (response == null) {
            throw new IllegalArgumentException(
                    "Restaurant details not found"
            );
        }

        return response;
    }

    public static class RestaurantResponse {

        private Long id;
        private Long ownerUserId;
        private String name;
        private String approvalStatus;
        private Boolean isOpen;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getOwnerUserId() {
            return ownerUserId;
        }

        public void setOwnerUserId(Long ownerUserId) {
            this.ownerUserId = ownerUserId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getApprovalStatus() {
            return approvalStatus;
        }

        public void setApprovalStatus(String approvalStatus) {
            this.approvalStatus = approvalStatus;
        }

        public Boolean getIsOpen() {
            return isOpen;
        }

        public void setIsOpen(Boolean isOpen) {
            this.isOpen = isOpen;
        }
    }
}
