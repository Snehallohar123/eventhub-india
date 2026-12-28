package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorServiceOffering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorServiceOfferingRepository extends JpaRepository<VendorServiceOffering, UUID> {

    List<VendorServiceOffering> findByVendorIdAndActiveTrue(UUID vendorId);

    List<VendorServiceOffering> findByVendorId(UUID vendorId);
}
