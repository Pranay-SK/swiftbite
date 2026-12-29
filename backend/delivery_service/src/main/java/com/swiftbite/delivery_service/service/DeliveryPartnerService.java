
package com.swiftbite.delivery_service.service;

import com.swiftbite.delivery_service.dto.DeliveryPartnerRequest;
import com.swiftbite.delivery_service.dto.DeliveryPartnerResponse;
import com.swiftbite.delivery_service.entity.DeliveryPartner;
import com.swiftbite.delivery_service.enums.PartnerAvailability;
import com.swiftbite.delivery_service.repository.DeliveryPartnerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeliveryPartnerService {

    private final DeliveryPartnerRepository deliveryPartnerRepository;

    public DeliveryPartnerService(
            DeliveryPartnerRepository deliveryPartnerRepository) {
        this.deliveryPartnerRepository = deliveryPartnerRepository;
    }

    @Transactional
    public DeliveryPartnerResponse registerPartner(
            Long userId,
            String email,
            DeliveryPartnerRequest request) {

        if (deliveryPartnerRepository.existsByUserId(userId)) {
            throw new RuntimeException(
                    "Delivery partner profile already exists");
        }

        if (deliveryPartnerRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException(
                    "Email is already registered");
        }

        if (deliveryPartnerRepository
                .existsByVehicleNumber(request.getVehicleNumber())) {
            throw new RuntimeException(
                    "Vehicle number is already registered");
        }

        DeliveryPartner partner = new DeliveryPartner();

        partner.setUserId(userId);
        partner.setEmail(email);
        partner.setFullName(request.getFullName());
        partner.setPhoneNumber(request.getPhoneNumber());
        partner.setVehicleType(request.getVehicleType());
        partner.setVehicleNumber(
                request.getVehicleNumber().toUpperCase());
        partner.setAvailabilityStatus(PartnerAvailability.OFFLINE);
        partner.setIsVerified(false);

        DeliveryPartner savedPartner =
                deliveryPartnerRepository.save(partner);

        return mapToResponse(savedPartner);
    }

    @Transactional(readOnly = true)
    public DeliveryPartnerResponse getMyProfile(Long userId) {

        DeliveryPartner partner = deliveryPartnerRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Delivery partner profile not found"));

        return mapToResponse(partner);
    }



    @Transactional(readOnly = true)
    public List<DeliveryPartnerResponse> getPendingPartners() {
        return deliveryPartnerRepository.findByIsVerifiedFalse()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeliveryPartnerResponse> getAllPartners() {
        return deliveryPartnerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

@Transactional
public DeliveryPartnerResponse verifyPartner(Long partnerId) {

    DeliveryPartner partner = deliveryPartnerRepository
            .findById(partnerId)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Delivery partner not found"));

    partner.setIsVerified(true);

    return mapToResponse(
            deliveryPartnerRepository.save(partner));
}





    @Transactional
    public DeliveryPartnerResponse updateAvailability(
            Long userId,
            PartnerAvailability availabilityStatus) {

        DeliveryPartner partner = deliveryPartnerRepository
                .findByUserId(userId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Delivery partner profile not found"));

        if (!Boolean.TRUE.equals(partner.getIsVerified())
                && availabilityStatus == PartnerAvailability.AVAILABLE) {
            throw new RuntimeException(
                    "Only verified delivery partners can become available");
        }

        partner.setAvailabilityStatus(availabilityStatus);

        return mapToResponse(
                deliveryPartnerRepository.save(partner));
    }

    private DeliveryPartnerResponse mapToResponse(
            DeliveryPartner partner) {

        DeliveryPartnerResponse response =
                new DeliveryPartnerResponse();

        response.setId(partner.getId());
        response.setUserId(partner.getUserId());
        response.setFullName(partner.getFullName());
        response.setEmail(partner.getEmail());
        response.setPhoneNumber(partner.getPhoneNumber());
        response.setVehicleType(partner.getVehicleType());
        response.setVehicleNumber(partner.getVehicleNumber());
        response.setAvailabilityStatus(
                partner.getAvailabilityStatus());
        response.setIsVerified(partner.getIsVerified());
        response.setCreatedAt(partner.getCreatedAt());

        return response;
    }
}
