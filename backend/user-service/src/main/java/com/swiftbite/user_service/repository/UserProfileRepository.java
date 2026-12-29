package com.swiftbite.user_service.repository;

import com.swiftbite.user_service.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByEmail(String email);

    Optional<UserProfile> findByAuthUserId(String authUserId);

    boolean existsByEmail(String email);

    boolean existsByAuthUserId(String authUserId);
}
