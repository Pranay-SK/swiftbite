
package com.swiftbite.delivery_service.controller;

import com.swiftbite.delivery_service.dto.DeliveryPartnerResponse;
import com.swiftbite.delivery_service.service.DeliveryPartnerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/delivery-partners")
public class AdminDeliveryPartnerController {

    private final DeliveryPartnerService deliveryPartnerService;

    public AdminDeliveryPartnerController(
            DeliveryPartnerService deliveryPartnerService) {
        this.deliveryPartnerService = deliveryPartnerService;
    }

    @GetMapping
    public ResponseEntity<List<DeliveryPartnerResponse>> getAllPartners() {
        return ResponseEntity.ok(deliveryPartnerService.getAllPartners());
    }

    @GetMapping("/pending")
    public ResponseEntity<List<DeliveryPartnerResponse>> getPendingPartners() {
        return ResponseEntity.ok(deliveryPartnerService.getPendingPartners());
    }

    @PatchMapping("/{partnerId}/verify")
    public ResponseEntity<DeliveryPartnerResponse> verifyPartner(
            @PathVariable Long partnerId) {

        return ResponseEntity.ok(
                deliveryPartnerService.verifyPartner(partnerId));
    }
}
