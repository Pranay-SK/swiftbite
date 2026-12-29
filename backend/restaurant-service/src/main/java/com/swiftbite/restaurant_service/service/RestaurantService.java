
package com.swiftbite.restaurant_service.service;

import com.swiftbite.restaurant_service.dto.RestaurantRequest;
import com.swiftbite.restaurant_service.dto.RestaurantResponse;
import com.swiftbite.restaurant_service.entity.Restaurant;
import com.swiftbite.restaurant_service.repository.RestaurantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantService(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    // Register a new restaurant
    @Transactional
    public RestaurantResponse createRestaurant(
            RestaurantRequest request,
            Long ownerUserId) {

        if (restaurantRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Restaurant email already exists");
        }

        Restaurant restaurant = new Restaurant();

        restaurant.setOwnerUserId(ownerUserId);
        restaurant.setRestaurantName(request.getRestaurantName());
        restaurant.setDescription(request.getDescription());
        restaurant.setEmail(request.getEmail());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setAddressLine(request.getAddressLine());
        restaurant.setCity(request.getCity());
        restaurant.setState(request.getState());
        restaurant.setPincode(request.getPincode());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        restaurant.setImageUrl(request.getImageUrl());

        restaurant.setApprovalStatus("PENDING");
        restaurant.setIsOpen(false);

        Restaurant savedRestaurant = restaurantRepository.save(restaurant);

        return mapToResponse(savedRestaurant);
    }

// Customers can see only approved restaurants
public List<RestaurantResponse> getAllRestaurants() {

    return restaurantRepository.findByApprovalStatus("APPROVED")
            .stream()
            .map(this::mapToResponse)
            .toList();
}

// Customers can view only approved restaurants by ID
public RestaurantResponse getRestaurantById(Long id) {

    Restaurant restaurant = restaurantRepository
            .findByIdAndApprovalStatus(id, "APPROVED")
            .orElseThrow(() ->
                    new RuntimeException(
                            "Approved restaurant not found"));

    return mapToResponse(restaurant);
}

    // Get restaurants owned by a user
    public List<RestaurantResponse> getMyRestaurants(Long ownerUserId) {
        return restaurantRepository.findByOwnerUserId(ownerUserId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update restaurant owned by authenticated user
    @Transactional
    public RestaurantResponse updateMyRestaurant(
            Long restaurantId,
            RestaurantRequest request,
            Long ownerUserId) {

        Restaurant restaurant = restaurantRepository
                .findByIdAndOwnerUserId(restaurantId, ownerUserId)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));

        restaurant.setRestaurantName(request.getRestaurantName());
        restaurant.setDescription(request.getDescription());
        restaurant.setEmail(request.getEmail());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setCuisineType(request.getCuisineType());
        restaurant.setAddressLine(request.getAddressLine());
        restaurant.setCity(request.getCity());
        restaurant.setState(request.getState());
        restaurant.setPincode(request.getPincode());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        restaurant.setImageUrl(request.getImageUrl());

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(updatedRestaurant);
    }


    // Get all restaurants awaiting admin approval
    public List<RestaurantResponse> getPendingRestaurants() {

        return restaurantRepository.findByApprovalStatus("PENDING")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Approve restaurant
    @Transactional
    public RestaurantResponse approveRestaurant(Long restaurantId) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));

        if ("REJECTED".equals(restaurant.getApprovalStatus())) {
            throw new RuntimeException(
                    "Rejected restaurant cannot be approved directly");
        }

        restaurant.setApprovalStatus("APPROVED");

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(updatedRestaurant);
    }



// Open or close restaurant
@Transactional
public RestaurantResponse updateRestaurantAvailability(
        Long restaurantId,
        Long ownerUserId,
        Boolean isOpen) {

    Restaurant restaurant = restaurantRepository
            .findByIdAndOwnerUserId(restaurantId, ownerUserId)
            .orElseThrow(() ->
                    new RuntimeException("Restaurant not found"));

    // Only approved restaurants can be opened
    if (Boolean.TRUE.equals(isOpen)
            && !"APPROVED".equals(restaurant.getApprovalStatus())) {
        throw new RuntimeException(
                "Only approved restaurants can be opened");
    }

    restaurant.setIsOpen(isOpen);

    Restaurant updatedRestaurant =
            restaurantRepository.save(restaurant);

    return mapToResponse(updatedRestaurant);
}




    // Reject restaurant
    @Transactional
    public RestaurantResponse rejectRestaurant(Long restaurantId) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() ->
                        new RuntimeException("Restaurant not found"));

        restaurant.setApprovalStatus("REJECTED");
        restaurant.setIsOpen(false);

        Restaurant updatedRestaurant =
                restaurantRepository.save(restaurant);

        return mapToResponse(updatedRestaurant);
    }


    // Convert Entity to Response DTO
    private RestaurantResponse mapToResponse(Restaurant restaurant) {

        RestaurantResponse response = new RestaurantResponse();

        response.setId(restaurant.getId());
        response.setOwnerUserId(restaurant.getOwnerUserId());
        response.setRestaurantName(restaurant.getRestaurantName());
        response.setDescription(restaurant.getDescription());
        response.setEmail(restaurant.getEmail());
        response.setPhoneNumber(restaurant.getPhoneNumber());
        response.setCuisineType(restaurant.getCuisineType());
        response.setAddressLine(restaurant.getAddressLine());
        response.setCity(restaurant.getCity());
        response.setState(restaurant.getState());
        response.setPincode(restaurant.getPincode());
        response.setLatitude(restaurant.getLatitude());
        response.setLongitude(restaurant.getLongitude());
        response.setImageUrl(restaurant.getImageUrl());
        response.setApprovalStatus(restaurant.getApprovalStatus());
        response.setIsOpen(restaurant.getIsOpen());
        response.setCreatedAt(restaurant.getCreatedAt());
        response.setUpdatedAt(restaurant.getUpdatedAt());

        return response;
    }
}
