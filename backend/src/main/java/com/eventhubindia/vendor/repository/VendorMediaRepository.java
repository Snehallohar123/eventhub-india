package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorMediaRepository extends JpaRepository<VendorMedia, UUID> {

    List<VendorMedia> findByVendorIdOrderBySortOrderAsc(UUID vendorId);
}
