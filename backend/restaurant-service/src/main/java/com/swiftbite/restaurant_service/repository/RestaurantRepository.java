
package com.swiftbite.restaurant_service.repository;

import com.swiftbite.restaurant_service.entity.Restaurant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByOwnerUserId(Long ownerUserId);

    List<Restaurant> findByApprovalStatus(String approvalStatus);

    Optional<Restaurant> findByIdAndApprovalStatus(
            Long id,
            String approvalStatus
    );

    List<Restaurant> findByCityIgnoreCase(String city);

    Optional<Restaurant> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Restaurant> findByIdAndOwnerUserId(
            Long id,
            Long ownerUserId
    );
}
