
package com.swiftbite.restaurant_service.controller;

import com.swiftbite.restaurant_service.dto.RestaurantRequest;
import com.swiftbite.restaurant_service.dto.RestaurantResponse;
import com.swiftbite.restaurant_service.security.AuthenticatedUser;
import com.swiftbite.restaurant_service.service.RestaurantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    // Register restaurant
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(
            @Valid @RequestBody RestaurantRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        RestaurantResponse response =
                restaurantService.createRestaurant(
                        request, authenticatedUser.getUserId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all restaurants
    @GetMapping
    public ResponseEntity<List<RestaurantResponse>> getAllRestaurants() {

        return ResponseEntity.ok(
                restaurantService.getAllRestaurants());
    }

    // Get restaurant by ID
    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                restaurantService.getRestaurantById(id));
    }

    // Get restaurants belonging to logged-in owner
    @GetMapping("/my")
    public ResponseEntity<List<RestaurantResponse>> getMyRestaurants(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                restaurantService.getMyRestaurants(
                        authenticatedUser.getUserId()));
    }

    // Update restaurant owned by logged-in owner
@PutMapping("/{id}")
public ResponseEntity<RestaurantResponse> updateMyRestaurant(
        @PathVariable Long id,
        @Valid @RequestBody RestaurantRequest request,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

    RestaurantResponse response =
            restaurantService.updateMyRestaurant(
                    id, request, authenticatedUser.getUserId());

    return ResponseEntity.ok(response);
}


// Restaurant owner: Open or close restaurant
@PatchMapping("/{id}/availability")
public ResponseEntity<RestaurantResponse> updateAvailability(
        @PathVariable Long id,
        @RequestParam Boolean isOpen,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

    return ResponseEntity.ok(
            restaurantService.updateRestaurantAvailability(
                    id,
                    authenticatedUser.getUserId(),
                    isOpen
            )
    );
}



    // ADMIN: View pending restaurants
    @GetMapping("/admin/pending")
    public ResponseEntity<List<RestaurantResponse>> getPendingRestaurants() {

        return ResponseEntity.ok(
                restaurantService.getPendingRestaurants());
    }

    // ADMIN: Approve restaurant
    @PutMapping("/admin/{id}/approve")
    public ResponseEntity<RestaurantResponse> approveRestaurant(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                restaurantService.approveRestaurant(id));
    }

    // ADMIN: Reject restaurant
    @PutMapping("/admin/{id}/reject")
    public ResponseEntity<RestaurantResponse> rejectRestaurant(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                restaurantService.rejectRestaurant(id));
    }
}
