
package com.swiftbite.user_service.controller;

import com.swiftbite.user_service.dto.UserProfileRequest;
import com.swiftbite.user_service.dto.UserProfileResponse;
import com.swiftbite.user_service.security.AuthenticatedUser;
import com.swiftbite.user_service.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    // Create logged-in customer's profile
    @PostMapping
    public ResponseEntity<UserProfileResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileRequest request) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        UserProfileResponse response =
                userProfileService.createProfile(
                        user.getUserId(),
                        user.getEmail(),
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get logged-in customer's profile
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        return ResponseEntity.ok(
                userProfileService.getProfileByAuthUserId(
                        user.getUserId()
                )
        );
    }

    // Update logged-in customer's profile
    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileRequest request) {

        AuthenticatedUser user =
                (AuthenticatedUser) authentication.getPrincipal();

        UserProfileResponse existingProfile =
                userProfileService.getProfileByAuthUserId(
                        user.getUserId()
                );

        return ResponseEntity.ok(
                userProfileService.updateProfile(
                        existingProfile.getId(),
                        request
                )
        );
    }

    // Admin: get all profiles
    @GetMapping
    public ResponseEntity<List<UserProfileResponse>> getAllProfiles() {

        return ResponseEntity.ok(
                userProfileService.getAllProfiles()
        );
    }

    // Admin: get profile by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getProfileById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                userProfileService.getProfileById(id)
        );
    }

    // Admin: update profile by ID
    @PutMapping("/{id}")
    public ResponseEntity<UserProfileResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody UserProfileRequest request) {

        return ResponseEntity.ok(
                userProfileService.updateProfile(id, request)
        );
    }

    // Admin: delete profile by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {

        userProfileService.deleteProfile(id);

        return ResponseEntity.noContent().build();
    }
}
