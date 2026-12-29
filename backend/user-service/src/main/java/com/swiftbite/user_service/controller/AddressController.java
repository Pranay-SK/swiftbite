
package com.swiftbite.user_service.controller;

import com.swiftbite.user_service.dto.AddressRequest;
import com.swiftbite.user_service.dto.AddressResponse;
import com.swiftbite.user_service.dto.UserProfileResponse;
import com.swiftbite.user_service.security.AuthenticatedUser;
import com.swiftbite.user_service.service.AddressService;
import com.swiftbite.user_service.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserProfileService userProfileService;

    public AddressController(
            AddressService addressService,
            UserProfileService userProfileService) {

        this.addressService = addressService;
        this.userProfileService = userProfileService;
    }

    // Get authenticated customer's User Service profile ID
    private Long getCurrentProfileId(Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        UserProfileResponse profile =
                userProfileService.getProfileByAuthUserId(
                        user.getUserId()
                );

        return profile.getId();
    }

    // Add delivery address
    @PostMapping
    public ResponseEntity<AddressResponse> createAddress(
            Authentication authentication,
            @Valid @RequestBody AddressRequest request) {

        Long profileId = getCurrentProfileId(authentication);

        AddressResponse response =
                addressService.createAddress(profileId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all addresses of logged-in customer
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getUserAddresses(
            Authentication authentication) {

        Long profileId = getCurrentProfileId(authentication);

        return ResponseEntity.ok(
                addressService.getUserAddresses(profileId)
        );
    }

    // Get specific address of logged-in customer
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddressById(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long profileId = getCurrentProfileId(authentication);

        return ResponseEntity.ok(
                addressService.getAddressById(profileId, addressId)
        );
    }

    // Update logged-in customer's address
    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            Authentication authentication,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {

        Long profileId = getCurrentProfileId(authentication);

        return ResponseEntity.ok(
                addressService.updateAddress(
                        profileId,
                        addressId,
                        request
                )
        );
    }

    // Delete logged-in customer's address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long profileId = getCurrentProfileId(authentication);

        addressService.deleteAddress(profileId, addressId);

        return ResponseEntity.noContent().build();
    }
}
 