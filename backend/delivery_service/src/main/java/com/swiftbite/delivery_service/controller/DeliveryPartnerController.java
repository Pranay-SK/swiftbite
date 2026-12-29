
package com.swiftbite.delivery_service.controller;

import com.swiftbite.delivery_service.dto.DeliveryPartnerRequest;
import com.swiftbite.delivery_service.dto.DeliveryPartnerResponse;
import com.swiftbite.delivery_service.enums.PartnerAvailability;
import com.swiftbite.delivery_service.security.AuthenticatedUser;
import com.swiftbite.delivery_service.service.DeliveryPartnerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery/partners")
public class DeliveryPartnerController {

    private final DeliveryPartnerService deliveryPartnerService;

    public DeliveryPartnerController(
            DeliveryPartnerService deliveryPartnerService) {
        this.deliveryPartnerService = deliveryPartnerService;
    }

    // Register delivery partner profile
    @PostMapping("/register")
    public ResponseEntity<DeliveryPartnerResponse> registerPartner(
            @Valid @RequestBody DeliveryPartnerRequest request,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        DeliveryPartnerResponse response =
                deliveryPartnerService.registerPartner(
                        authenticatedUser.getUserId(),
                        authenticatedUser.getEmail(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get logged-in delivery partner profile
    @GetMapping("/me")
    public ResponseEntity<DeliveryPartnerResponse> getMyProfile(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                deliveryPartnerService.getMyProfile(
                        authenticatedUser.getUserId()
                )
        );
    }

    // Update delivery partner availability
    @PatchMapping("/me/availability")
    public ResponseEntity<DeliveryPartnerResponse> updateAvailability(
            @RequestParam PartnerAvailability status,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                deliveryPartnerService.updateAvailability(
                        authenticatedUser.getUserId(),
                        status
                )
        );
    }
}
