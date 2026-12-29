package com.swiftbite.user_service.repository;

import com.swiftbite.user_service.entity.Address;
import com.swiftbite.user_service.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUserProfile(UserProfile userProfile);

    Optional<Address> findByIdAndUserProfile(Long id, UserProfile userProfile);

    List<Address> findByUserProfileAndIsDefaultTrue(UserProfile userProfile);

    long countByUserProfile(UserProfile userProfile);
}
