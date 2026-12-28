package com.eventhubindia.wishlist.service;

import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import com.eventhubindia.wishlist.dto.WishlistDtos;
import com.eventhubindia.wishlist.entity.Wishlist;
import com.eventhubindia.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final VendorProfileRepository vendorProfileRepository;

    @Transactional
    public WishlistDtos.Response add(UUID customerUserId, UUID vendorId) {
        if (wishlistRepository.existsByCustomerIdAndVendorId(customerUserId, vendorId)) {
            throw new BusinessRuleException("This vendor is already in your wishlist");
        }

        User customer = userRepository.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        VendorProfile vendor = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        Wishlist wishlist = Wishlist.builder()
                .customer(customer)
                .vendor(vendor)
                .build();

        return toDto(wishlistRepository.save(wishlist));
    }

    @Transactional
    public void remove(UUID customerUserId, UUID vendorId) {
        Wishlist wishlist = wishlistRepository.findByCustomerIdAndVendorId(customerUserId, vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("This vendor is not in your wishlist"));
        wishlist.markDeleted();
        wishlistRepository.save(wishlist);
    }

    @Transactional(readOnly = true)
    public List<WishlistDtos.Response> list(UUID customerUserId) {
        return wishlistRepository.findByCustomerIdOrderByCreatedAtDesc(customerUserId).stream()
                .map(this::toDto)
                .toList();
    }

    private WishlistDtos.Response toDto(Wishlist wishlist) {
        VendorProfile vendor = wishlist.getVendor();
        return WishlistDtos.Response.builder()
                .id(wishlist.getId())
                .vendorId(vendor.getId())
                .vendorBusinessName(vendor.getBusinessName())
                .cityName(vendor.getCity() != null ? vendor.getCity().getName() : null)
                .avgRating(vendor.getAvgRating())
                .verified(vendor.getVerificationStatus() == VendorProfile.VerificationStatus.VERIFIED)
                .savedAt(wishlist.getCreatedAt())
                .build();
    }
}
