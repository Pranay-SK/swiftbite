package com.swiftbite.menu_service.service;

import com.swiftbite.menu_service.config.RestaurantClient;
import com.swiftbite.menu_service.dto.FoodAddOnRequest;
import com.swiftbite.menu_service.dto.FoodVariantRequest;
import com.swiftbite.menu_service.dto.MenuItemRequest;
import com.swiftbite.menu_service.dto.MenuItemResponse;
import com.swiftbite.menu_service.entity.FoodAddOn;
import com.swiftbite.menu_service.entity.FoodCategory;
import com.swiftbite.menu_service.entity.FoodVariant;
import com.swiftbite.menu_service.entity.MenuItem;
import com.swiftbite.menu_service.repository.FoodCategoryRepository;
import com.swiftbite.menu_service.repository.MenuItemRepository;

import com.swiftbite.menu_service.exception.ResourceNotFoundException;

// import main.java.com.swiftbite.menu_service.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final FoodCategoryRepository foodCategoryRepository;
    private final RestaurantClient restaurantClient;

    public MenuItemService(
            MenuItemRepository menuItemRepository,
            FoodCategoryRepository foodCategoryRepository,
            RestaurantClient restaurantClient
    ) {
        this.menuItemRepository = menuItemRepository;
        this.foodCategoryRepository = foodCategoryRepository;
        this.restaurantClient = restaurantClient;
    }

    // CREATE MENU ITEM
    public MenuItemResponse createMenuItem(
            MenuItemRequest request,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(
                request.getRestaurantId(),
                ownerUserId
        );

        FoodCategory category = foodCategoryRepository
                .findByIdAndRestaurantId(
                        request.getCategoryId(),
                        request.getRestaurantId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Food category not found"
                ));

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new IllegalArgumentException(
                    "Cannot add food item to an inactive category"
            );
        }

        if (menuItemRepository.existsByRestaurantIdAndFoodNameIgnoreCase(
                request.getRestaurantId(),
                request.getFoodName()
        )) {
            throw new IllegalArgumentException(
                    "Food item already exists for this restaurant"
            );
        }

        MenuItem item = new MenuItem();

        item.setRestaurantId(request.getRestaurantId());
        item.setCategoryId(request.getCategoryId());
        item.setFoodName(request.getFoodName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setFoodType(request.getFoodType());
        item.setPreparationTime(request.getPreparationTime());
        item.setIsAvailable(true);

        item.setVariants(
                request.getVariants() == null ? List.of() :
                        request.getVariants().stream()
                                .map(this::mapToVariant)
                                .toList()
        );

        item.setAddOns(
                request.getAddOns() == null ? List.of() :
                        request.getAddOns().stream()
                                .map(this::mapToAddOn)
                                .toList()
        );

        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);

        return mapToResponse(menuItemRepository.save(item));
    }

    // GET AVAILABLE MENU ITEMS FOR A RESTAURANT
    public List<MenuItemResponse> getMenuItemsByRestaurant(
            Long restaurantId
    ) {
        restaurantClient.verifyRestaurantApproved(restaurantId);

        return menuItemRepository
                .findByRestaurantIdAndIsAvailableTrue(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET ALL MENU ITEMS (INCLUDING UNAVAILABLE) FOR RESTAURANT OWNER
    public List<MenuItemResponse> getAllMenuItemsByRestaurantForOwner(
            Long restaurantId,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(restaurantId, ownerUserId);

        return menuItemRepository
                .findByRestaurantId(restaurantId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET AVAILABLE MENU ITEMS BY CATEGORY
    public List<MenuItemResponse> getMenuItemsByCategory(
            Long restaurantId,
            String categoryId
    ) {
        restaurantClient.verifyRestaurantApproved(restaurantId);

        return menuItemRepository
                .findByRestaurantIdAndCategoryId(restaurantId, categoryId)
                .stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsAvailable()))
                .map(this::mapToResponse)
                .toList();
    }

    // GET MENU ITEM BY ID
public MenuItemResponse getMenuItemById(String itemId) {

    MenuItem item = menuItemRepository
            .findById(itemId)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Menu item not found"
            ));

    restaurantClient.verifyRestaurantApproved(item.getRestaurantId());

    if (!Boolean.TRUE.equals(item.getIsAvailable())) {
        throw new IllegalArgumentException(
                "Menu item is currently unavailable"
        );
    }

    return mapToResponse(item);
}

    // UPDATE MENU ITEM
    public MenuItemResponse updateMenuItem(
            String itemId,
            MenuItemRequest request,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(
                request.getRestaurantId(),
                ownerUserId
        );

        MenuItem item = menuItemRepository
                .findByIdAndRestaurantId(
                        itemId,
                        request.getRestaurantId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Menu item not found for this restaurant"
                ));

        FoodCategory category = foodCategoryRepository
                .findByIdAndRestaurantId(
                        request.getCategoryId(),
                        request.getRestaurantId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Category not found for this restaurant"
                ));

        if (!Boolean.TRUE.equals(category.getIsActive())) {
            throw new IllegalArgumentException(
                    "Cannot use an inactive category"
            );
        }

        item.setCategoryId(request.getCategoryId());
        item.setFoodName(request.getFoodName());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setImageUrl(request.getImageUrl());
        item.setFoodType(request.getFoodType());
        item.setPreparationTime(request.getPreparationTime());

        item.setVariants(
                request.getVariants() == null ? List.of() :
                        request.getVariants().stream()
                                .map(this::mapToVariant)
                                .toList()
        );

        item.setAddOns(
                request.getAddOns() == null ? List.of() :
                        request.getAddOns().stream()
                                .map(this::mapToAddOn)
                                .toList()
        );

        item.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(menuItemRepository.save(item));
    }

    // CHANGE MENU ITEM AVAILABILITY
    public MenuItemResponse updateAvailability(
            String itemId,
            Long restaurantId,
            Boolean isAvailable,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(
                restaurantId,
                ownerUserId
        );

        MenuItem item = menuItemRepository
                .findByIdAndRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Menu item not found for this restaurant"
                ));

        item.setIsAvailable(isAvailable);
        item.setUpdatedAt(LocalDateTime.now());

        return mapToResponse(menuItemRepository.save(item));
    }

    // DELETE MENU ITEM
    public void deleteMenuItem(
            String itemId,
            Long restaurantId,
            Long ownerUserId
    ) {
        restaurantClient.verifyRestaurantOwner(
                restaurantId,
                ownerUserId
        );

        MenuItem item = menuItemRepository
                .findByIdAndRestaurantId(itemId, restaurantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Menu item not found for this restaurant"
                ));

        menuItemRepository.delete(item);
    }

    private FoodVariant mapToVariant(FoodVariantRequest request) {

        FoodVariant variant = new FoodVariant();

        variant.setVariantName(request.getVariantName());
        variant.setAdditionalPrice(request.getAdditionalPrice());
        variant.setIsAvailable(true);

        return variant;
    }

    private FoodAddOn mapToAddOn(FoodAddOnRequest request) {

        FoodAddOn addOn = new FoodAddOn();

        addOn.setAddOnName(request.getAddOnName());
        addOn.setAdditionalPrice(request.getAdditionalPrice());
        addOn.setIsAvailable(true);

        return addOn;
    }

    private MenuItemResponse mapToResponse(MenuItem item) {

        MenuItemResponse response = new MenuItemResponse();

        response.setId(item.getId());
        response.setRestaurantId(item.getRestaurantId());
        response.setCategoryId(item.getCategoryId());
        response.setFoodName(item.getFoodName());
        response.setDescription(item.getDescription());
        response.setPrice(item.getPrice());
        response.setImageUrl(item.getImageUrl());
        response.setFoodType(item.getFoodType());
        response.setIsAvailable(item.getIsAvailable());
        response.setPreparationTime(item.getPreparationTime());

        response.setVariants(
                item.getVariants() == null ? List.of() :
                        item.getVariants().stream()
                                .map(v -> {
                                    FoodVariantRequest dto =
                                            new FoodVariantRequest();
                                    dto.setVariantName(v.getVariantName());
                                    dto.setAdditionalPrice(v.getAdditionalPrice());
                                    return dto;
                                })
                                .toList()
        );

        response.setAddOns(
                item.getAddOns() == null ? List.of() :
                        item.getAddOns().stream()
                                .map(a -> {
                                    FoodAddOnRequest dto =
                                            new FoodAddOnRequest();
                                    dto.setAddOnName(a.getAddOnName());
                                    dto.setAdditionalPrice(a.getAdditionalPrice());
                                    return dto;
                                })
                                .toList()
        );

        response.setCreatedAt(item.getCreatedAt());
        response.setUpdatedAt(item.getUpdatedAt());

        return response;
    }
}
