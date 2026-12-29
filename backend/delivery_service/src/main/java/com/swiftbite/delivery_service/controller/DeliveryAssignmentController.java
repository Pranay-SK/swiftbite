
package com.swiftbite.delivery_service.controller;

import com.swiftbite.delivery_service.dto.DeliveryAssignmentResponse;
import com.swiftbite.delivery_service.security.AuthenticatedUser;
import com.swiftbite.delivery_service.service.DeliveryAssignmentService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery/assignments")
public class DeliveryAssignmentController {

    private final DeliveryAssignmentService assignmentService;

    public DeliveryAssignmentController(
            DeliveryAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // Get all assignments for logged-in delivery partner
    @GetMapping("/my")
    public ResponseEntity<List<DeliveryAssignmentResponse>> getMyAssignments(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.getMyAssignments(
                        authenticatedUser.getUserId()
                )
        );
    }

    // Get assignment details for logged-in delivery partner
@GetMapping("/{assignmentId}")
public ResponseEntity<DeliveryAssignmentResponse> getAssignment(
        @PathVariable Long assignmentId,
        @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

    return ResponseEntity.ok(
            assignmentService.getAssignmentDetails(
                    assignmentId,
                    authenticatedUser.getUserId()
            )
    );
}

    // Accept assigned delivery
    @PatchMapping("/{assignmentId}/accept")
    public ResponseEntity<DeliveryAssignmentResponse> acceptAssignment(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.acceptAssignment(
                        assignmentId,
                        authenticatedUser.getUserId()
                )
        );
    }

    // Reject assigned delivery
    @PatchMapping("/{assignmentId}/reject")
    public ResponseEntity<DeliveryAssignmentResponse> rejectAssignment(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.rejectAssignment(
                        assignmentId,
                        authenticatedUser.getUserId()
                )
        );
    }

    // Mark food as picked up
    @PatchMapping("/{assignmentId}/pickup")
    public ResponseEntity<DeliveryAssignmentResponse> markPickedUp(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.markPickedUp(
                        assignmentId,
                        authenticatedUser.getUserId()
                )
        );
    }

    // Mark order as out for delivery
    @PatchMapping("/{assignmentId}/out-for-delivery")
    public ResponseEntity<DeliveryAssignmentResponse> markOutForDelivery(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.markOutForDelivery(
                        assignmentId,
                        authenticatedUser.getUserId()
                )
        );
    }

    // Mark order as delivered
    @PatchMapping("/{assignmentId}/delivered")
    public ResponseEntity<DeliveryAssignmentResponse> markDelivered(
            @PathVariable Long assignmentId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser) {

        return ResponseEntity.ok(
                assignmentService.markDelivered(
                        assignmentId,
                        authenticatedUser.getUserId()
                )
        );
    }
}
