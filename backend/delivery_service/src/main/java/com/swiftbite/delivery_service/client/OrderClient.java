
package com.swiftbite.delivery_service.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import org.springframework.beans.factory.annotation.Value;

@Component
public class OrderClient {

    private final RestClient restClient;

    @Value("${internal.service.secret}")
private String internalSecret;

    public OrderClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder builder) {

        this.restClient = builder
                .baseUrl("http://ORDER-SERVICE")
                .build();
    }

    public OrderResponse getOrder(
            Long orderId,
            String authorizationHeader) {

        return restClient.get()
                .uri("/api/orders/{orderId}", orderId)
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(OrderResponse.class);
    }


public void updateOrderStatus(Long orderId, String orderStatus) {

    restClient.patch()
            .uri("/internal/delivery/orders/{orderId}/status", orderId)
            .header("X-Internal-Service-Key", internalSecret)
            .body(java.util.Map.of("orderStatus", orderStatus))
            .retrieve()
            .toBodilessEntity();
}


    public static class OrderResponse {

        private Long id;
        private Long customerId;
        private Long restaurantId;
        private String orderStatus;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Long getCustomerId() {
            return customerId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public Long getRestaurantId() {
            return restaurantId;
        }

        public void setRestaurantId(Long restaurantId) {
            this.restaurantId = restaurantId;
        }

        public String getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(String orderStatus) {
            this.orderStatus = orderStatus;
        }
    }
}
