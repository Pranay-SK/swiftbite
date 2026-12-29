package com.swiftbite.auth_service.controller;

import com.swiftbite.auth_service.dto.AuthResponse;
import com.swiftbite.auth_service.dto.LoginRequest;
import com.swiftbite.auth_service.dto.RegisterRequest;
import com.swiftbite.auth_service.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/register/restaurant-owner")
    public ResponseEntity<AuthResponse> registerRestaurantOwner(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response =
                authService.registerRestaurantOwner(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/register/delivery-partner")
    public ResponseEntity<AuthResponse> registerDeliveryPartner(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response =
                authService.registerDeliveryPartner(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


}
