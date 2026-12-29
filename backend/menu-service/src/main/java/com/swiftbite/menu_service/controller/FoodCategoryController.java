
package com.swiftbite.menu_service.controller;

import com.swiftbite.menu_service.dto.FoodCategoryRequest;
import com.swiftbite.menu_service.dto.FoodCategoryResponse;
import com.swiftbite.menu_service.security.AuthenticatedUser;
import com.swiftbite.menu_service.service.FoodCategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu/categories")
public class FoodCategoryController {

    private final FoodCategoryService foodCategoryService;

    public FoodCategoryController(FoodCategoryService foodCategoryService) {
        this.foodCategoryService = foodCategoryService;
    }

    // CREATE CATEGORY - RESTAURANT_OWNER
    @PostMapping
    public ResponseEntity<FoodCategoryResponse> createCategory(
            @Valid @RequestBody FoodCategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        FoodCategoryResponse response =
                foodCategoryService.createCategory(
                        request,
                        user.getUserId()
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ACTIVE CATEGORIES BY RESTAURANT - PUBLIC
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<FoodCategoryResponse>> getCategoriesByRestaurant(
            @PathVariable Long restaurantId
    ) {
        return ResponseEntity.ok(
                foodCategoryService.getCategoriesByRestaurant(restaurantId)
        );
    }

    // GET ALL CATEGORIES BY RESTAURANT (INCLUDING INACTIVE) - RESTAURANT_OWNER
    @GetMapping("/restaurant/{restaurantId}/all")
    public ResponseEntity<List<FoodCategoryResponse>> getAllCategoriesForOwner(
            @PathVariable Long restaurantId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                foodCategoryService.getAllCategoriesByRestaurantForOwner(
                        restaurantId,
                        user.getUserId()
                )
        );
    }

    // GET CATEGORY BY ID - AUTHENTICATED USERS
    @GetMapping("/{categoryId}")
    public ResponseEntity<FoodCategoryResponse> getCategoryById(
            @PathVariable String categoryId
    ) {
        return ResponseEntity.ok(
                foodCategoryService.getCategoryById(categoryId)
        );
    }

    // UPDATE CATEGORY - RESTAURANT_OWNER
    @PutMapping("/{categoryId}")
    public ResponseEntity<FoodCategoryResponse> updateCategory(
            @PathVariable String categoryId,
            @Valid @RequestBody FoodCategoryRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                foodCategoryService.updateCategory(
                        categoryId,
                        request,
                        user.getUserId()
                )
        );
    }

    // ACTIVATE / DEACTIVATE CATEGORY - RESTAURANT_OWNER
    @PatchMapping("/{categoryId}/status")
    public ResponseEntity<FoodCategoryResponse> updateCategoryStatus(
            @PathVariable String categoryId,
            @RequestParam Long restaurantId,
            @RequestParam Boolean isActive,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                foodCategoryService.updateCategoryStatus(
                        categoryId,
                        restaurantId,
                        isActive,
                        user.getUserId()
                )
        );
    }
}
