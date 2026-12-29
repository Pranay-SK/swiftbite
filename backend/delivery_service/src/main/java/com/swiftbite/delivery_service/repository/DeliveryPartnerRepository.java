
package com.swiftbite.delivery_service.repository;

import com.swiftbite.delivery_service.entity.DeliveryPartner;
import com.swiftbite.delivery_service.enums.PartnerAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryPartnerRepository
        extends JpaRepository<DeliveryPartner, Long> {

    Optional<DeliveryPartner> findByUserId(Long userId);

    Optional<DeliveryPartner> findByEmail(String email);

    boolean existsByUserId(Long userId);

    boolean existsByVehicleNumber(String vehicleNumber);

    List<DeliveryPartner> findByAvailabilityStatus(
            PartnerAvailability availabilityStatus
    );


    List<DeliveryPartner> findByIsVerifiedFalse();
}
