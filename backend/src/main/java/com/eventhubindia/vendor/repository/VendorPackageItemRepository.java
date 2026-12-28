package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorPackageItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorPackageItemRepository extends JpaRepository<VendorPackageItem, UUID> {

    List<VendorPackageItem> findByVendorPackageId(UUID packageId);
}
