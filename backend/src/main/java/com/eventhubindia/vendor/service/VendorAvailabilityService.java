package com.eventhubindia.vendor.service;

import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.vendor.dto.VendorAvailabilityDtos;
import com.eventhubindia.vendor.entity.VendorAvailability;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorAvailabilityRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorAvailabilityService {

    private final VendorProfileRepository vendorProfileRepository;
    private final VendorAvailabilityRepository vendorAvailabilityRepository;

    @Transactional
    public void setAvailability(UUID userId, VendorAvailabilityDtos.SetAvailabilityRequest request) {
        VendorProfile vendor = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found. Register as a vendor first."));

        for (VendorAvailabilityDtos.DateEntry entry : request.getDates()) {
            VendorAvailability availability = vendorAvailabilityRepository
                    .findByVendorIdAndDate(vendor.getId(), entry.getDate())
                    .orElse(VendorAvailability.builder()
                            .vendor(vendor)
                            .date(entry.getDate())
                            .build());

            availability.setAvailable(entry.isAvailable());
            vendorAvailabilityRepository.save(availability);
        }
    }

    @Transactional(readOnly = true)
    public List<VendorAvailabilityDtos.Response> getAvailability(UUID vendorId, LocalDate start, LocalDate end) {
        return vendorAvailabilityRepository.findByVendorIdAndDateBetween(vendorId, start, end).stream()
                .map(a -> VendorAvailabilityDtos.Response.builder()
                        .date(a.getDate())
                        .available(a.isAvailable())
                        .build())
                .toList();
    }

    /**
     * Whether the vendor is bookable on a given date. Absence of a record
     * means "not explicitly blocked" -> treated as available by default,
     * matching how most vendors won't pre-mark every open day.
     */
    @Transactional(readOnly = true)
    public boolean isAvailableOn(UUID vendorId, LocalDate date) {
        return vendorAvailabilityRepository.findByVendorIdAndDate(vendorId, date)
                .map(VendorAvailability::isAvailable)
                .orElse(true);
    }
}
