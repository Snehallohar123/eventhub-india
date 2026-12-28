package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorListing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorListingRepository extends JpaRepository<VendorListing, UUID> {

    List<VendorListing> findByVendorServiceIdAndActiveTrue(UUID vendorServiceId);

    List<VendorListing> findByVendorServiceVendorId(UUID vendorId);
}
