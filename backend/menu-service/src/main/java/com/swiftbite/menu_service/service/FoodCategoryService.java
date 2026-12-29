
package com.swiftbite.menu_service.service;

import com.swiftbite.menu_service.config.RestaurantClient;
import com.swiftbite.menu_service.dto.FoodCategoryRequest;
import com.swiftbite.menu_service.dto.FoodCategoryResponse;
import com.swiftbite.menu_service.entity.FoodCategory;
import com.swiftbite.menu_service.repository.FoodCategoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import com.swiftbite.menu_service.exception.ResourceNotFoundException;

@Service
public class FoodCategoryService {

    private final FoodCategoryRepository foodCategoryRepository;
    private final RestaurantClient restaurantClient;

    public FoodCategoryService(
            FoodCategoryRepository foodCategoryRepository,
            RestaurantClient restaurantClient
    ) {
        this.foodCategoryRepository = foodCategoryRepository;
        this.restaurantClient = restaurantClient;
    }

    // CREATE CATEGORY
    public FoodCategoryResponse createCategory(
            FoodCategoryRequest request,
            Long ownerUserId
    ) {

        restaurantClient.verifyRestaurantOwner(
                request.getRestaurantId(),
                ownerUserId
        );

        if (foodCategoryRepository
                .existsByRestaurantIdAndCategoryNameIgnoreCase(
                        request.getRestaurantId(),
                        request.getCategoryName()
                )) {
            throw new IllegalArgumentException(
                    "Category already exists for this restaurant"
            );
        }

        FoodCategory category = new FoodCategory(
                request.getRestaurantId(),
                request.getCategoryName(),
                request.getDescription(),
                request.getImageUrl()
        );

        LocalDateTime now = LocalDateTime.now();

        category.setCreatedAt(now);
        category.setUpdatedAt(now);

        return mapToResponse(
                foodCategoryRepository.save(category)
        );
    }

    // GET ACTIVE CATEGORIES
public List<FoodCategoryResponse> getCategoriesByRestaurant(
        Long restaurantId
) {
    restaurantClient.verifyRestaurantApproved(restaurantId);

    return foodCategoryRepository
            .findByRestaurantIdAndIsActiveTrue(restaurantId)
            .stream()
            .map(this::mapToResponse)
            .toList();
}

    // GET ALL CATEGORIES (INCLUDING INACTIVE) FOR RESTAURANT OWNER
    public List<FoodCategoryResponse> getAllCategoriesByRestaurantForOwner(
            Long restaurantId,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(restaurantId, ownerUserId);

        return foodCategoryRepository
                .findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET CATEGORY BY ID
public FoodCategoryResponse getCategoryById(String categoryId) {

    FoodCategory category = foodCategoryRepository
            .findById(categoryId)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Food category not found"
            ));

    restaurantClient.verifyRestaurantApproved(
            category.getRestaurantId()
    );

    if (!Boolean.TRUE.equals(category.getIsActive())) {
        throw new IllegalArgumentException(
                "Food category is currently inactive"
        );
    }

    return mapToResponse(category);
}

    // UPDATE CATEGORY
    public FoodCategoryResponse updateCategory(
            String categoryId,
            FoodCategoryRequest request,
            Long ownerUserId
    ) {

        restaurantClient.verifyRestaurantOwner(
                request.getRestaurantId(),
                ownerUserId
        );

        FoodCategory category = foodCategoryRepository
                .findByIdAndRestaurantId(
                        categoryId,
                        request.getRestaurantId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found for this restaurant"
                ));

        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
        category.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(
                foodCategoryRepository.save(category)
        );
    }

    // ACTIVATE / DEACTIVATE CATEGORY
    public FoodCategoryResponse updateCategoryStatus(
            String categoryId,
            Long restaurantId,
            Boolean isActive,
            Long ownerUserId
    ) {

        restaurantClient.verifyRestaurantOwner(
                restaurantId,
                ownerUserId
        );

        FoodCategory category = foodCategoryRepository
                .findByIdAndRestaurantId(categoryId, restaurantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found for this restaurant"
                ));

        category.setIsActive(isActive);
        category.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(
                foodCategoryRepository.save(category)
        );
    }

    // ENTITY TO RESPONSE DTO
    private FoodCategoryResponse mapToResponse(FoodCategory category) {

        FoodCategoryResponse response = new FoodCategoryResponse();

        response.setId(category.getId());
        response.setRestaurantId(category.getRestaurantId());
        response.setCategoryName(category.getCategoryName());
        response.setDescription(category.getDescription());
        response.setImageUrl(category.getImageUrl());
        response.setIsActive(category.getIsActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }
}
