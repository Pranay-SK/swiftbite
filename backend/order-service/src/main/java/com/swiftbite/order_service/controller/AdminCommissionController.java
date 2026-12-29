
package com.swiftbite.order_service.controller;

import com.swiftbite.order_service.dto.CommissionUpdateRequest;
import com.swiftbite.order_service.entity.CommissionSetting;
import com.swiftbite.order_service.service.CommissionService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/commission")
public class AdminCommissionController {

    private final CommissionService commissionService;

    public AdminCommissionController(
            CommissionService commissionService
    ) {
        this.commissionService = commissionService;
    }

    // View current commission configuration
    @GetMapping
    public ResponseEntity<CommissionSetting> getCommission() {

        commissionService.getCurrentCommissionRate();

        return ResponseEntity.ok(
                commissionService.getSettings()
        );
    }

    // Update commission percentage
    @PutMapping
    public ResponseEntity<?> updateCommission(
            @Valid @RequestBody CommissionUpdateRequest request
    ) {

        CommissionSetting updated =
                commissionService.updateCommissionRate(
                        request.getCommissionRate()
                );

        return ResponseEntity.ok(
                Map.of(
                        "message", "Commission updated successfully",
                        "commissionRate", updated.getCommissionRate(),
                        "updatedAt", updated.getUpdatedAt()
                )
        );
    }
}
