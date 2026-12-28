package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VendorAvailabilityRepository extends JpaRepository<VendorAvailability, UUID> {

    List<VendorAvailability> findByVendorIdAndDateBetween(UUID vendorId, LocalDate start, LocalDate end);

    Optional<VendorAvailability> findByVendorIdAndDate(UUID vendorId, LocalDate date);
}
