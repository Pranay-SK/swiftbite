
package com.swiftbite.order_service.config;

import com.swiftbite.order_service.security.InternalServiceFilter;
import com.swiftbite.order_service.security.JwtAuthenticationFilter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    // Prevent automatic servlet-container registration.
    // InternalServiceFilter will run only inside Spring Security.
    @Bean
    public FilterRegistrationBean<InternalServiceFilter>
            internalFilterRegistration(
                    InternalServiceFilter internalServiceFilter) {

        FilterRegistrationBean<InternalServiceFilter> registration =
                new FilterRegistrationBean<>(internalServiceFilter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            InternalServiceFilter internalServiceFilter
    ) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/info",
                                "/error"
                        ).permitAll()

                        // Internal filter validates the API key.
                        .requestMatchers("/internal/**").permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/admin/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/orders"
                        ).hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/my"
                        ).hasRole("CUSTOMER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/orders/*/cancel"
                        ).hasAnyRole("CUSTOMER", "RESTAURANT_OWNER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/orders/restaurant/**"
                        ).hasRole("RESTAURANT_OWNER")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/orders/*/status"
                        ).hasAnyRole("RESTAURANT_OWNER", "ADMIN")

                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/payments/**")
                        .authenticated()

                        .anyRequest().authenticated()
                )

                // Internal key validation runs before JWT processing.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .addFilterBefore(
                        internalServiceFilter,
                        JwtAuthenticationFilter.class
                )

                .build();
    }
}
