package com.eventhubindia.wishlist.repository;

import com.eventhubindia.wishlist.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {

    List<Wishlist> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    Optional<Wishlist> findByCustomerIdAndVendorId(UUID customerId, UUID vendorId);

    boolean existsByCustomerIdAndVendorId(UUID customerId, UUID vendorId);
}
