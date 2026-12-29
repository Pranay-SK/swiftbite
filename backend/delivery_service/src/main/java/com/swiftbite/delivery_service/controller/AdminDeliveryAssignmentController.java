
package com.swiftbite.delivery_service.controller;

import com.swiftbite.delivery_service.dto.DeliveryAssignmentRequest;
import com.swiftbite.delivery_service.dto.DeliveryAssignmentResponse;
import com.swiftbite.delivery_service.service.DeliveryAssignmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/delivery-assignments")
public class AdminDeliveryAssignmentController {

    private final DeliveryAssignmentService assignmentService;

    public AdminDeliveryAssignmentController(
            DeliveryAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryAssignmentResponse>> getAllAssignments() {
        return ResponseEntity.ok(assignmentService.getAllAssignments());
    }

    @PostMapping
    public ResponseEntity<DeliveryAssignmentResponse> assignOrder(
            @Valid @RequestBody DeliveryAssignmentRequest request,
            @RequestHeader("Authorization") String authorizationHeader) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assignmentService.assignOrder(
                        request,
                        authorizationHeader
                ));
    }
}
