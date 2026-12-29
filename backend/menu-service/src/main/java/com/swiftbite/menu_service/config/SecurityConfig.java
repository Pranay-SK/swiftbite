
package com.swiftbite.menu_service.config;

import com.swiftbite.menu_service.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/actuator/health", "/error").permitAll()

                // Only restaurant owners can create menu data
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/menu/categories/**",
                    "/api/menu/items/**"
                ).hasRole("RESTAURANT_OWNER")

                // Only restaurant owners can update menu data
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/menu/categories/**",
                    "/api/menu/items/**"
                ).hasRole("RESTAURANT_OWNER")

                // Only restaurant owners can change availability/status
                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/menu/categories/**",
                    "/api/menu/items/**"
                ).hasRole("RESTAURANT_OWNER")

                // Only restaurant owners can delete menu items
                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/menu/items/**"
                ).hasRole("RESTAURANT_OWNER")

                // Owners can view inactive categories and unavailable menu items
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/menu/categories/restaurant/*/all",
                    "/api/menu/items/restaurant/*/all"
                ).hasRole("RESTAURANT_OWNER")

                // Public read access for approved restaurant menus
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/menu/categories/restaurant/*",
                    "/api/menu/categories/*",
                    "/api/menu/items/restaurant/*",
                    "/api/menu/items/restaurant/*/category/*",
                    "/api/menu/items/*"
                ).permitAll()

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
