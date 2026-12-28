package com.eventhubindia.booking.repository;

import com.eventhubindia.booking.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Page<Booking> findByCustomerId(UUID customerId, Pageable pageable);

    Page<Booking> findByVendorId(UUID vendorId, Pageable pageable);

    Page<Booking> findByVendorIdAndStatus(UUID vendorId, Booking.BookingStatus status, Pageable pageable);
}
