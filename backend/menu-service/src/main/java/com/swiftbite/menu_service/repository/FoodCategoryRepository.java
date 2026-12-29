
package com.swiftbite.menu_service.repository;

import com.swiftbite.menu_service.entity.FoodCategory;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodCategoryRepository
        extends MongoRepository<FoodCategory, String> {

    List<FoodCategory> findByRestaurantId(Long restaurantId);

    List<FoodCategory> findByRestaurantIdAndIsActiveTrue(
            Long restaurantId);

    Optional<FoodCategory> findByIdAndRestaurantId(
            String id,
            Long restaurantId);

    boolean existsByRestaurantIdAndCategoryNameIgnoreCase(
            Long restaurantId,
            String categoryName);
}
