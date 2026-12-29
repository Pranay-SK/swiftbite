package com.swiftbite.user_service.service;

import com.swiftbite.user_service.dto.AddressRequest;
import com.swiftbite.user_service.dto.AddressResponse;
import com.swiftbite.user_service.entity.Address;
import com.swiftbite.user_service.entity.UserProfile;
import com.swiftbite.user_service.repository.AddressRepository;
import com.swiftbite.user_service.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserProfileRepository userProfileRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserProfileRepository userProfileRepository) {

        this.addressRepository = addressRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Transactional
    public AddressResponse createAddress(
            Long userId, AddressRequest request) {

        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        Address address = new Address();

        address.setUserProfile(userProfile);
        address.setAddressType(request.getAddressType());
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        address.setIsDefault(request.getIsDefault());

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            List<Address> existingAddresses =
                    addressRepository.findByUserProfile(userProfile);

            existingAddresses.forEach(existing ->
                    existing.setIsDefault(false));
        }

        Address savedAddress = addressRepository.save(address);

        return mapToResponse(savedAddress);
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getUserAddresses(Long userId) {

        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        return addressRepository.findByUserProfile(userProfile)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddressById(
            Long userId, Long addressId) {

        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        Address address = addressRepository
                .findByIdAndUserProfile(addressId, userProfile)
                .orElseThrow(() ->
                        new RuntimeException("Address not found"));

        return mapToResponse(address);
    }

    @Transactional
    public AddressResponse updateAddress(
            Long userId,
            Long addressId,
            AddressRequest request) {

        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        Address address = addressRepository
                .findByIdAndUserProfile(addressId, userProfile)
                .orElseThrow(() ->
                        new RuntimeException("Address not found"));

        address.setAddressType(request.getAddressType());
        address.setReceiverName(request.getReceiverName());
        address.setReceiverPhone(request.getReceiverPhone());
        address.setAddressLine(request.getAddressLine());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());

        if (Boolean.TRUE.equals(request.getIsDefault())) {

            List<Address> existingAddresses =
                    addressRepository.findByUserProfile(userProfile);

            existingAddresses.forEach(existing ->
                    existing.setIsDefault(false));
        }

        address.setIsDefault(request.getIsDefault());

        Address updatedAddress = addressRepository.save(address);

        return mapToResponse(updatedAddress);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {

        UserProfile userProfile = userProfileRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User profile not found"));

        Address address = addressRepository
                .findByIdAndUserProfile(addressId, userProfile)
                .orElseThrow(() ->
                        new RuntimeException("Address not found"));

        addressRepository.delete(address);
    }

    private AddressResponse mapToResponse(Address address) {

        AddressResponse response = new AddressResponse();

        response.setId(address.getId());
        response.setAddressType(address.getAddressType());
        response.setReceiverName(address.getReceiverName());
        response.setReceiverPhone(address.getReceiverPhone());
        response.setAddressLine(address.getAddressLine());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setPincode(address.getPincode());
        response.setLatitude(address.getLatitude());
        response.setLongitude(address.getLongitude());
        response.setIsDefault(address.getIsDefault());

        return response;
    }
}
