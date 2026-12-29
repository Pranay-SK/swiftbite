
package com.swiftbite.restaurant_service.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.boot.web.servlet.FilterRegistrationBean;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Public health and error endpoints
                .requestMatchers("/actuator/health", "/error").permitAll()

                // Restaurant owners can register restaurants
                .requestMatchers(HttpMethod.POST, "/api/restaurants")
                    .hasRole("RESTAURANT_OWNER")

                // Admin can approve or reject restaurants
                .requestMatchers("/api/restaurants/admin/**")
                    .hasRole("ADMIN")

                // Restaurant owners can access their own restaurants
                .requestMatchers(HttpMethod.GET, "/api/restaurants/my")
                    .hasRole("RESTAURANT_OWNER")

                // Restaurant owners can update availability
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/restaurants/*/availability"
                )
                    .hasRole("RESTAURANT_OWNER")

                // Restaurant owners can update restaurant details
                .requestMatchers(HttpMethod.PUT, "/api/restaurants/**")
                    .hasRole("RESTAURANT_OWNER")

                // Anyone can browse approved restaurants
                .requestMatchers(HttpMethod.GET, "/api/restaurants", "/api/restaurants/*")
                    .permitAll()

                // All remaining requests require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    // Prevent duplicate servlet filter execution
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter>
    jwtFilterRegistration(JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
