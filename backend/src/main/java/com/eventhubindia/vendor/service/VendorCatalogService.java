package com.eventhubindia.vendor.service;

import com.eventhubindia.catalog.entity.ServiceEntity;
import com.eventhubindia.catalog.repository.ServiceRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.vendor.dto.VendorListingDtos;
import com.eventhubindia.vendor.dto.VendorPackageDtos;
import com.eventhubindia.vendor.dto.VendorServiceOfferingDtos;
import com.eventhubindia.vendor.entity.VendorListing;
import com.eventhubindia.vendor.entity.VendorPackage;
import com.eventhubindia.vendor.entity.VendorPackageItem;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.entity.VendorServiceOffering;
import com.eventhubindia.vendor.repository.VendorListingRepository;
import com.eventhubindia.vendor.repository.VendorPackageItemRepository;
import com.eventhubindia.vendor.repository.VendorPackageRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import com.eventhubindia.vendor.repository.VendorServiceOfferingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Manages the "what a vendor sells" hierarchy:
 * VendorProfile -> VendorServiceOffering (which catalog Services they offer)
 *               -> VendorListing (priced line items within a service)
 *               -> VendorPackage (bundles of listings, sold as one unit)
 */
@Service
@RequiredArgsConstructor
public class VendorCatalogService {

    private final VendorProfileRepository vendorProfileRepository;
    private final VendorServiceOfferingRepository vendorServiceOfferingRepository;
    private final VendorListingRepository vendorListingRepository;
    private final VendorPackageRepository vendorPackageRepository;
    private final VendorPackageItemRepository vendorPackageItemRepository;
    private final ServiceRepository serviceRepository;

    // ---------- Service offerings ----------

    @Transactional
    public VendorServiceOfferingDtos.Response addServiceOffering(UUID userId, VendorServiceOfferingDtos.CreateRequest request) {
        VendorProfile vendor = requireVendorProfile(userId);

        ServiceEntity service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));

        VendorServiceOffering offering = VendorServiceOffering.builder()
                .vendor(vendor)
                .service(service)
                .description(request.getDescription())
                .active(true)
                .build();

        offering = vendorServiceOfferingRepository.save(offering);
        return toOfferingDto(offering);
    }

    @Transactional(readOnly = true)
    public List<VendorServiceOfferingDtos.Response> getServiceOfferings(UUID vendorId) {
        return vendorServiceOfferingRepository.findByVendorIdAndActiveTrue(vendorId).stream()
                .map(this::toOfferingDto)
                .toList();
    }

    // ---------- Listings ----------

    @Transactional
    public VendorListingDtos.Response addListing(UUID userId, VendorListingDtos.CreateRequest request) {
        VendorProfile vendor = requireVendorProfile(userId);

        VendorServiceOffering offering = vendorServiceOfferingRepository.findById(request.getVendorServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor service offering not found"));

        if (!offering.getVendor().getId().equals(vendor.getId())) {
            throw new BusinessRuleException("This service offering does not belong to your vendor account");
        }

        VendorListing.PriceUnit priceUnit;
        try {
            priceUnit = VendorListing.PriceUnit.valueOf(request.getPriceUnit().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Invalid priceUnit: " + request.getPriceUnit());
        }

        VendorListing listing = VendorListing.builder()
                .vendorService(offering)
                .title(request.getTitle())
                .description(request.getDescription())
                .basePrice(request.getBasePrice())
                .priceUnit(priceUnit)
                .minPrice(request.getMinPrice())
                .maxPrice(request.getMaxPrice())
                .active(true)
                .build();

        listing = vendorListingRepository.save(listing);
        return toListingDto(listing);
    }

    @Transactional(readOnly = true)
    public List<VendorListingDtos.Response> getListingsForVendor(UUID vendorId) {
        return vendorListingRepository.findByVendorServiceVendorId(vendorId).stream()
                .map(this::toListingDto)
                .toList();
    }

    // ---------- Packages ----------

    @Transactional
    public VendorPackageDtos.Response createPackage(UUID userId, VendorPackageDtos.CreateRequest request) {
        VendorProfile vendor = requireVendorProfile(userId);

        VendorPackage vendorPackage = VendorPackage.builder()
                .vendor(vendor)
                .name(request.getName())
                .description(request.getDescription())
                .totalPrice(BigDecimal.ZERO)
                .active(true)
                .build();
        vendorPackage = vendorPackageRepository.save(vendorPackage);

        BigDecimal total = BigDecimal.ZERO;
        for (VendorPackageDtos.ItemRequest itemRequest : request.getItems()) {
            VendorListing listing = vendorListingRepository.findById(itemRequest.getVendorListingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + itemRequest.getVendorListingId()));

            if (!listing.getVendorService().getVendor().getId().equals(vendor.getId())) {
                throw new BusinessRuleException("Listing " + listing.getId() + " does not belong to your vendor account");
            }

            int quantity = Math.max(1, itemRequest.getQuantity());
            VendorPackageItem item = VendorPackageItem.builder()
                    .vendorPackage(vendorPackage)
                    .vendorListing(listing)
                    .quantity(quantity)
                    .build();
            vendorPackageItemRepository.save(item);

            total = total.add(listing.getBasePrice().multiply(BigDecimal.valueOf(quantity)));
        }

        vendorPackage.setTotalPrice(total);
        vendorPackage = vendorPackageRepository.save(vendorPackage);

        return toPackageDto(vendorPackage);
    }

    @Transactional(readOnly = true)
    public List<VendorPackageDtos.Response> getPackagesForVendor(UUID vendorId) {
        return vendorPackageRepository.findByVendorIdAndActiveTrue(vendorId).stream()
                .map(this::toPackageDto)
                .toList();
    }

    // ---------- helpers ----------

    private VendorProfile requireVendorProfile(UUID userId) {
        return vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found. Register as a vendor first."));
    }

    private VendorServiceOfferingDtos.Response toOfferingDto(VendorServiceOffering offering) {
        return VendorServiceOfferingDtos.Response.builder()
                .id(offering.getId())
                .serviceId(offering.getService().getId())
                .serviceName(offering.getService().getName())
                .description(offering.getDescription())
                .active(offering.isActive())
                .build();
    }

    private VendorListingDtos.Response toListingDto(VendorListing listing) {
        return VendorListingDtos.Response.builder()
                .id(listing.getId())
                .vendorServiceId(listing.getVendorService().getId())
                .title(listing.getTitle())
                .description(listing.getDescription())
                .basePrice(listing.getBasePrice())
                .priceUnit(listing.getPriceUnit().name())
                .minPrice(listing.getMinPrice())
                .maxPrice(listing.getMaxPrice())
                .active(listing.isActive())
                .build();
    }

    private VendorPackageDtos.Response toPackageDto(VendorPackage vendorPackage) {
        List<VendorPackageDtos.ItemResponse> items = vendorPackageItemRepository
                .findByVendorPackageId(vendorPackage.getId()).stream()
                .map(item -> VendorPackageDtos.ItemResponse.builder()
                        .vendorListingId(item.getVendorListing().getId())
                        .listingTitle(item.getVendorListing().getTitle())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getVendorListing().getBasePrice())
                        .build())
                .toList();

        return VendorPackageDtos.Response.builder()
                .id(vendorPackage.getId())
                .name(vendorPackage.getName())
                .description(vendorPackage.getDescription())
                .totalPrice(vendorPackage.getTotalPrice())
                .active(vendorPackage.isActive())
                .items(items)
                .build();
    }
}
