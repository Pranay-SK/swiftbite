
package com.swiftbite.menu_service.repository;

import com.swiftbite.menu_service.entity.MenuItem;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository
        extends MongoRepository<MenuItem, String> {

    List<MenuItem> findByRestaurantId(Long restaurantId);

    List<MenuItem> findByRestaurantIdAndIsAvailableTrue(
            Long restaurantId);

    List<MenuItem> findByCategoryId(String categoryId);

    List<MenuItem> findByRestaurantIdAndCategoryId(
            Long restaurantId,
            String categoryId);

    Optional<MenuItem> findByIdAndRestaurantId(
            String id,
            Long restaurantId);

    boolean existsByRestaurantIdAndFoodNameIgnoreCase(
            Long restaurantId,
            String foodName);
}
