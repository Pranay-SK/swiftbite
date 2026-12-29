
package com.swiftbite.menu_service.controller;

import com.swiftbite.menu_service.dto.MenuItemRequest;
import com.swiftbite.menu_service.dto.MenuItemResponse;
import com.swiftbite.menu_service.security.AuthenticatedUser;
import com.swiftbite.menu_service.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu/items")
public class MenuItemController {

    private final MenuItemService menuItemService;

    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

    // CREATE MENU ITEM - RESTAURANT_OWNER
    @PostMapping
    public ResponseEntity<MenuItemResponse> createMenuItem(
            @Valid @RequestBody MenuItemRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        MenuItemResponse response = menuItemService.createMenuItem(
                request,
                user.getUserId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET AVAILABLE MENU ITEMS BY RESTAURANT
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<MenuItemResponse>> getMenuItemsByRestaurant(
            @PathVariable Long restaurantId
    ) {
        return ResponseEntity.ok(
                menuItemService.getMenuItemsByRestaurant(restaurantId)
        );
    }

    // GET ALL MENU ITEMS BY RESTAURANT (INCLUDING UNAVAILABLE) - RESTAURANT_OWNER
    @GetMapping("/restaurant/{restaurantId}/all")
    public ResponseEntity<List<MenuItemResponse>> getAllMenuItemsForOwner(
            @PathVariable Long restaurantId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                menuItemService.getAllMenuItemsByRestaurantForOwner(
                        restaurantId,
                        user.getUserId()
                )
        );
    }

    // GET AVAILABLE MENU ITEMS BY CATEGORY
    @GetMapping("/restaurant/{restaurantId}/category/{categoryId}")
    public ResponseEntity<List<MenuItemResponse>> getMenuItemsByCategory(
            @PathVariable Long restaurantId,
            @PathVariable String categoryId
    ) {
        return ResponseEntity.ok(
                menuItemService.getMenuItemsByCategory(
                        restaurantId,
                        categoryId
                )
        );
    }

    // GET MENU ITEM BY ID
    @GetMapping("/{itemId}")
    public ResponseEntity<MenuItemResponse> getMenuItemById(
            @PathVariable String itemId
    ) {
        return ResponseEntity.ok(
                menuItemService.getMenuItemById(itemId)
        );
    }

    // UPDATE MENU ITEM - RESTAURANT_OWNER
    @PutMapping("/{itemId}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable String itemId,
            @Valid @RequestBody MenuItemRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                menuItemService.updateMenuItem(
                        itemId,
                        request,
                        user.getUserId()
                )
        );
    }

    // CHANGE FOOD AVAILABILITY - RESTAURANT_OWNER
    @PatchMapping("/{itemId}/availability")
    public ResponseEntity<MenuItemResponse> updateAvailability(
            @PathVariable String itemId,
            @RequestParam Long restaurantId,
            @RequestParam Boolean isAvailable,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                menuItemService.updateAvailability(
                        itemId,
                        restaurantId,
                        isAvailable,
                        user.getUserId()
                )
        );
    }

    // DELETE MENU ITEM - RESTAURANT_OWNER
    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable String itemId,
            @RequestParam Long restaurantId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        menuItemService.deleteMenuItem(
                itemId,
                restaurantId,
                user.getUserId()
        );

        return ResponseEntity.noContent().build();
    }
}
