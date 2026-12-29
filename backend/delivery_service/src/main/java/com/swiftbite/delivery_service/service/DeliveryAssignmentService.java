
package com.swiftbite.delivery_service.service;

import com.swiftbite.delivery_service.client.OrderClient;
import com.swiftbite.delivery_service.dto.DeliveryAssignmentRequest;
import com.swiftbite.delivery_service.dto.DeliveryAssignmentResponse;
import com.swiftbite.delivery_service.entity.DeliveryAssignment;
import com.swiftbite.delivery_service.entity.DeliveryPartner;
import com.swiftbite.delivery_service.enums.DeliveryStatus;
import com.swiftbite.delivery_service.enums.PartnerAvailability;
import com.swiftbite.delivery_service.repository.DeliveryAssignmentRepository;
import com.swiftbite.delivery_service.repository.DeliveryPartnerRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeliveryAssignmentService {

    private final DeliveryAssignmentRepository assignmentRepository;
    private final DeliveryPartnerRepository partnerRepository;
    private final OrderClient orderClient;

    public DeliveryAssignmentService(
            DeliveryAssignmentRepository assignmentRepository,
            DeliveryPartnerRepository partnerRepository,
            OrderClient orderClient) {

        this.assignmentRepository = assignmentRepository;
        this.partnerRepository = partnerRepository;
        this.orderClient = orderClient;
    }

    // Admin assigns order to delivery partner
    @Transactional
    public DeliveryAssignmentResponse assignOrder(
            DeliveryAssignmentRequest request,
            String authorizationHeader) {

        OrderClient.OrderResponse order =
                orderClient.getOrder(
                        request.getOrderId(),
                        authorizationHeader
                );

        if (!"READY_FOR_PICKUP".equals(order.getOrderStatus())) {
            throw new RuntimeException(
                    "Only READY_FOR_PICKUP orders can be assigned");
        }

        if (assignmentRepository.existsByOrderId(request.getOrderId())) {
            throw new RuntimeException(
                    "Order already has a delivery assignment");
        }

        DeliveryPartner partner = partnerRepository
                .findById(request.getDeliveryPartnerId())
                .orElseThrow(() ->
                        new RuntimeException("Delivery partner not found"));

        if (!Boolean.TRUE.equals(partner.getIsVerified())) {
            throw new RuntimeException(
                    "Delivery partner is not verified");
        }

        if (partner.getAvailabilityStatus()
                != PartnerAvailability.AVAILABLE) {
            throw new RuntimeException(
                    "Delivery partner is not available");
        }

        List<DeliveryStatus> activeStatuses = List.of(
                DeliveryStatus.ASSIGNED,
                DeliveryStatus.ACCEPTED,
                DeliveryStatus.PICKED_UP,
                DeliveryStatus.OUT_FOR_DELIVERY
        );

        if (assignmentRepository
                .existsByDeliveryPartnerIdAndDeliveryStatusIn(
                        partner.getId(), activeStatuses)) {

            throw new RuntimeException(
                    "Delivery partner already has an active assignment");
        }

        DeliveryAssignment assignment = new DeliveryAssignment();

        assignment.setOrderId(order.getId());
        assignment.setCustomerId(order.getCustomerId());
        assignment.setRestaurantId(order.getRestaurantId());
        assignment.setDeliveryPartner(partner);
        assignment.setDeliveryStatus(DeliveryStatus.ASSIGNED);
        assignment.setDeliveryFee(new BigDecimal("40.00"));

        return mapToResponse(
                assignmentRepository.save(assignment));
    }

    // Delivery partner accepts assignment
    @Transactional
    public DeliveryAssignmentResponse acceptAssignment(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                getAssignmentForPartner(assignmentId, userId);

        if (assignment.getDeliveryStatus() != DeliveryStatus.ASSIGNED) {
            throw new RuntimeException(
                    "Only assigned deliveries can be accepted");
        }

        assignment.setDeliveryStatus(DeliveryStatus.ACCEPTED);
        assignment.setAcceptedAt(LocalDateTime.now());

        assignment.getDeliveryPartner()
                .setAvailabilityStatus(PartnerAvailability.BUSY);

        return mapToResponse(assignmentRepository.save(assignment));
    }

    // Delivery partner rejects assignment
    @Transactional
    public DeliveryAssignmentResponse rejectAssignment(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                getAssignmentForPartner(assignmentId, userId);

        if (assignment.getDeliveryStatus() != DeliveryStatus.ASSIGNED) {
            throw new RuntimeException(
                    "Only assigned deliveries can be rejected");
        }

        assignment.setDeliveryStatus(DeliveryStatus.REJECTED);

        assignment.getDeliveryPartner()
                .setAvailabilityStatus(PartnerAvailability.AVAILABLE);

        return mapToResponse(assignmentRepository.save(assignment));
    }

    // Get assignment and verify partner ownership
    private DeliveryAssignment getAssignmentForPartner(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Delivery assignment not found"));

        if (!assignment.getDeliveryPartner()
                .getUserId().equals(userId)) {
            throw new RuntimeException(
                    "You are not authorized to access this assignment");
        }

        return assignment;
    }

    // Map entity to response DTO
    private DeliveryAssignmentResponse mapToResponse(
            DeliveryAssignment assignment) {

        DeliveryAssignmentResponse response =
                new DeliveryAssignmentResponse();

        response.setId(assignment.getId());
        response.setOrderId(assignment.getOrderId());

        response.setCustomerId(assignment.getCustomerId());
        response.setRestaurantId(assignment.getRestaurantId());

        response.setDeliveryPartnerId(
                assignment.getDeliveryPartner().getId());

        response.setPartnerName(
                assignment.getDeliveryPartner().getFullName());

        response.setDeliveryStatus(assignment.getDeliveryStatus());
        response.setDeliveryFee(assignment.getDeliveryFee());

        response.setAssignedAt(assignment.getAssignedAt());
        response.setAcceptedAt(assignment.getAcceptedAt());
        response.setPickedUpAt(assignment.getPickedUpAt());
        response.setDeliveredAt(assignment.getDeliveredAt());

        return response;
    }

    // Partner picks up order
    @Transactional
    public DeliveryAssignmentResponse markPickedUp(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                getAssignmentForPartner(assignmentId, userId);

        if (assignment.getDeliveryStatus() != DeliveryStatus.ACCEPTED) {
            throw new RuntimeException(
                    "Only accepted deliveries can be picked up");
        }

        assignment.setDeliveryStatus(DeliveryStatus.PICKED_UP);
        assignment.setPickedUpAt(LocalDateTime.now());

        return mapToResponse(assignmentRepository.save(assignment));
    }


// Get assignment details
@Transactional(readOnly = true)
public DeliveryAssignmentResponse getAssignmentDetails(
        Long assignmentId,
        Long userId) {

    DeliveryAssignment assignment =
            getAssignmentForPartner(assignmentId, userId);

    return mapToResponse(assignment);
}

    // Get all assignments for logged-in delivery partner
    @Transactional(readOnly = true)
    public List<DeliveryAssignmentResponse> getMyAssignments(Long userId) {
        DeliveryPartner partner = partnerRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException("Delivery partner profile not found"));

        return assignmentRepository
                .findByDeliveryPartnerIdOrderByCreatedAtDesc(partner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: list all assignments (newest first)
    @Transactional(readOnly = true)
    public List<DeliveryAssignmentResponse> getAllAssignments() {
        return assignmentRepository
                .findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::mapToResponse)
                .toList();
    }



    // Partner starts delivery
    @Transactional
    public DeliveryAssignmentResponse markOutForDelivery(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                getAssignmentForPartner(assignmentId, userId);

        if (assignment.getDeliveryStatus() != DeliveryStatus.PICKED_UP) {
            throw new RuntimeException(
                    "Order must be picked up first");
        }

        // Update Order Service first
        orderClient.updateOrderStatus(
                assignment.getOrderId(),
                "OUT_FOR_DELIVERY"
        );

        assignment.setDeliveryStatus(DeliveryStatus.OUT_FOR_DELIVERY);

        return mapToResponse(assignmentRepository.save(assignment));
    }

    // Partner completes delivery
    @Transactional
    public DeliveryAssignmentResponse markDelivered(
            Long assignmentId, Long userId) {

        DeliveryAssignment assignment =
                getAssignmentForPartner(assignmentId, userId);

        if (assignment.getDeliveryStatus()
                != DeliveryStatus.OUT_FOR_DELIVERY) {
            throw new RuntimeException(
                    "Order must be out for delivery first");
        }

        // Update Order Service first
        orderClient.updateOrderStatus(
                assignment.getOrderId(),
                "DELIVERED"
        );

        assignment.setDeliveryStatus(DeliveryStatus.DELIVERED);
        assignment.setDeliveredAt(LocalDateTime.now());

        assignment.getDeliveryPartner()
                .setAvailabilityStatus(PartnerAvailability.AVAILABLE);

        return mapToResponse(assignmentRepository.save(assignment));
    }
}
