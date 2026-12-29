
package com.swiftbite.user_service.service;

import com.swiftbite.user_service.dto.UserProfileRequest;
import com.swiftbite.user_service.dto.UserProfileResponse;
import com.swiftbite.user_service.entity.UserProfile;
import com.swiftbite.user_service.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    // Create profile using authenticated user's identity
    @Transactional
    public UserProfileResponse createProfile(
            Long authUserId,
            String email,
            UserProfileRequest request) {

        String normalizedEmail = email.trim().toLowerCase();

        String authUserIdString = authUserId.toString();

        if (userProfileRepository.existsByEmail(normalizedEmail)) {
            throw new RuntimeException("Email already exists");
        }

        if (userProfileRepository.existsByAuthUserId(authUserIdString)) {
            throw new RuntimeException("User profile already exists");
        }

        UserProfile userProfile = new UserProfile();

        userProfile.setAuthUserId(authUserIdString);
        userProfile.setEmail(normalizedEmail);
        userProfile.setFullName(request.getFullName());
        userProfile.setPhoneNumber(request.getPhoneNumber());
        userProfile.setProfileImageUrl(request.getProfileImageUrl());

        UserProfile savedUser = userProfileRepository.save(userProfile);

        return mapToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileById(Long id) {

        UserProfile userProfile = userProfileRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        return mapToResponse(userProfile);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByEmail(String email) {

        UserProfile userProfile = userProfileRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        return mapToResponse(userProfile);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfileByAuthUserId(Long authUserId) {

        UserProfile userProfile =
                userProfileRepository.findByAuthUserId(authUserId.toString())
                        .orElseThrow(() ->
                                new RuntimeException("User profile not found"));

        return mapToResponse(userProfile);
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllProfiles() {

        return userProfileRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update only editable fields
    @Transactional
    public UserProfileResponse updateProfile(
            Long id,
            UserProfileRequest request) {

        UserProfile userProfile = userProfileRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        userProfile.setFullName(request.getFullName());
        userProfile.setPhoneNumber(request.getPhoneNumber());
        userProfile.setProfileImageUrl(request.getProfileImageUrl());

        UserProfile updatedUser = userProfileRepository.save(userProfile);

        return mapToResponse(updatedUser);
    }

    @Transactional
    public void deleteProfile(Long id) {

        UserProfile userProfile = userProfileRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        userProfileRepository.delete(userProfile);
    }

    private UserProfileResponse mapToResponse(UserProfile userProfile) {

        UserProfileResponse response = new UserProfileResponse();

        response.setId(userProfile.getId());
        response.setAuthUserId(userProfile.getAuthUserId());
        response.setFullName(userProfile.getFullName());
        response.setEmail(userProfile.getEmail());
        response.setPhoneNumber(userProfile.getPhoneNumber());
        response.setProfileImageUrl(userProfile.getProfileImageUrl());
        response.setCreatedAt(userProfile.getCreatedAt());
        response.setUpdatedAt(userProfile.getUpdatedAt());

        return response;
    }
}
