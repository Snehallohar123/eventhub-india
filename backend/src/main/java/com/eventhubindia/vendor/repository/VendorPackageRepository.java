package com.eventhubindia.vendor.repository;

import com.eventhubindia.vendor.entity.VendorPackage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface VendorPackageRepository extends JpaRepository<VendorPackage, UUID> {

    List<VendorPackage> findByVendorIdAndActiveTrue(UUID vendorId);

    /**
     * Added for the Planner module's "Package Recommendation" AI feature:
     * active packages within a price band, optionally scoped to a city,
     * closest-priced first so the caller can re-rank by budget fit.
     * (New method on an existing repository — no changes to prior methods.)
     */
    @Query("""
            SELECT p FROM VendorPackage p
            WHERE p.active = true
              AND (:cityId IS NULL OR p.vendor.city.id = :cityId)
              AND (:minPrice IS NULL OR p.totalPrice >= :minPrice)
              AND (:maxPrice IS NULL OR p.totalPrice <= :maxPrice)
            ORDER BY p.totalPrice ASC
            """)
    List<VendorPackage> findRecommendable(
            @Param("cityId") UUID cityId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
}
