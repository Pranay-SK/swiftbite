
package com.swiftbite.menu_service.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class RestClientConfig {

    // Normal HTTP client builder.
    // Eureka uses this builder to communicate with localhost:8761.
    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    // Load-balanced builder.
    // RestaurantClient uses this to discover RESTAURANT-SERVICE.
    @Bean
    @LoadBalanced
    @Qualifier("loadBalancedRestClientBuilder")
    public RestClient.Builder loadBalancedRestClientBuilder() {

        return RestClient.builder()
                .requestInterceptor((request, body, execution) -> {

                    ServletRequestAttributes attributes =
                            (ServletRequestAttributes)
                                    RequestContextHolder.getRequestAttributes();

                    if (attributes != null) {

                        HttpServletRequest servletRequest =
                                attributes.getRequest();

                        String authorization =
                                servletRequest.getHeader(
                                        HttpHeaders.AUTHORIZATION
                                );

                        if (authorization != null) {
                            request.getHeaders().set(
                                    HttpHeaders.AUTHORIZATION,
                                    authorization
                            );
                        }
                    }

                    return execution.execute(request, body);
                });
    }
}
