
package com.swiftbite.menu_service.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder builder
    ) {
        this.restClient = builder
                .baseUrl("http://restaurant-service")
                .build();
    }

    public boolean isRestaurantApproved(Long restaurantId) {

        RestaurantInfo restaurant = getRestaurant(restaurantId);

        return restaurant != null
                && "APPROVED".equalsIgnoreCase(
                        restaurant.getApprovalStatus()
                );
    }

    public RestaurantInfo getRestaurant(Long restaurantId) {

        try {
            return restClient.get()
                    .uri("/api/restaurants/{id}", restaurantId)
                    .retrieve()
                    .body(RestaurantInfo.class);

        } catch (RestClientResponseException exception) {
            throw new IllegalArgumentException(
                    "Unable to retrieve restaurant. Restaurant Service returned: "
                            + exception.getStatusCode()
            );

        } catch (RestClientException exception) {
            throw new IllegalStateException(
                    "Restaurant Service is currently unavailable",
                    exception
            );
        }
    }

    public void verifyRestaurantOwner(
            Long restaurantId,
            Long ownerUserId
    ) {

        RestaurantInfo restaurant = getRestaurant(restaurantId);

        if (restaurant == null
                || restaurant.getOwnerUserId() == null
                || !restaurant.getOwnerUserId().equals(ownerUserId)) {

            throw new IllegalArgumentException(
                    "You are not the owner of this restaurant"
            );
        }
    }

    public void verifyRestaurantApproved(Long restaurantId) {

        RestaurantInfo restaurant = getRestaurant(restaurantId);

        if (restaurant == null
                || !"APPROVED".equalsIgnoreCase(
                        restaurant.getApprovalStatus()
                )) {

            throw new IllegalArgumentException(
                    "Restaurant is not approved"
            );
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RestaurantInfo {

        private Long id;
        private Long ownerUserId;
        private String approvalStatus;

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

        public String getApprovalStatus() {
            return approvalStatus;
        }

        public void setApprovalStatus(String approvalStatus) {
            this.approvalStatus = approvalStatus;
        }
    }
}
