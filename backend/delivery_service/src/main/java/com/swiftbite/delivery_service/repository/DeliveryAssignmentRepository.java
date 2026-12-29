
package com.swiftbite.delivery_service.repository;

import com.swiftbite.delivery_service.entity.DeliveryAssignment;
import com.swiftbite.delivery_service.enums.DeliveryStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryAssignmentRepository
        extends JpaRepository<DeliveryAssignment, Long> {

    Optional<DeliveryAssignment> findByOrderId(Long orderId);

    List<DeliveryAssignment>
    findByDeliveryPartnerIdOrderByCreatedAtDesc(Long partnerId);

    List<DeliveryAssignment>
    findByDeliveryPartnerIdAndDeliveryStatus(
            Long partnerId,
            DeliveryStatus deliveryStatus
    );

    boolean existsByOrderId(Long orderId);

boolean existsByDeliveryPartnerIdAndDeliveryStatusIn(
        Long partnerId,
        java.util.Collection<DeliveryStatus> statuses
);


}
