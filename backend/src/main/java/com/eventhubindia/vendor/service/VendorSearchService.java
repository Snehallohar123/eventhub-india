package com.eventhubindia.vendor.service;

import com.eventhubindia.vendor.dto.VendorSearchResultDto;
import com.eventhubindia.vendor.entity.VendorMedia;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorMediaRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorSearchService {

    private final VendorProfileRepository vendorProfileRepository;
    private final VendorMediaRepository vendorMediaRepository;

    @Transactional(readOnly = true)
    public Page<VendorSearchResultDto> search(
            UUID cityId,
            UUID serviceId,
            BigDecimal minBudget,
            BigDecimal maxBudget,
            BigDecimal minRating,
            Boolean verifiedOnly,
            Pageable pageable
    ) {
        Specification<VendorProfile> spec = buildSpecification(cityId, serviceId, minBudget, maxBudget, minRating, verifiedOnly);

        Page<VendorProfile> page = vendorProfileRepository.findAll(spec, pageable);
        List<VendorSearchResultDto> results = page.getContent().stream()
                .map(this::toResultDto)
                .toList();

        return new PageImpl<>(results, pageable, page.getTotalElements());
    }

    private Specification<VendorProfile> buildSpecification(
            UUID cityId, UUID serviceId, BigDecimal minBudget, BigDecimal maxBudget,
            BigDecimal minRating, Boolean verifiedOnly
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (cityId != null) {
                predicates.add(cb.equal(root.get("city").get("id"), cityId));
            }

            if (Boolean.TRUE.equals(verifiedOnly)) {
                predicates.add(cb.equal(root.get("verificationStatus"), VendorProfile.VerificationStatus.VERIFIED));
            }

            if (minRating != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("avgRating"), minRating));
            }

            if (serviceId != null) {
                Join<Object, Object> serviceOfferings = root.join("vendorServices", jakarta.persistence.criteria.JoinType.INNER);
                predicates.add(cb.equal(serviceOfferings.get("service").get("id"), serviceId));
            }

            if (minBudget != null || maxBudget != null) {
                Join<Object, Object> serviceOfferings = root.join("vendorServices", jakarta.persistence.criteria.JoinType.INNER);
                Join<Object, Object> listings = serviceOfferings.join("listings", jakarta.persistence.criteria.JoinType.INNER);
                if (minBudget != null) {
                    predicates.add(cb.greaterThanOrEqualTo(listings.get("basePrice"), minBudget));
                }
                if (maxBudget != null) {
                    predicates.add(cb.lessThanOrEqualTo(listings.get("basePrice"), maxBudget));
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private VendorSearchResultDto toResultDto(VendorProfile vendor) {
        Optional<VendorMedia> cover = vendorMediaRepository.findByVendorIdOrderBySortOrderAsc(vendor.getId())
                .stream().filter(VendorMedia::isCover).findFirst();

        return VendorSearchResultDto.builder()
                .id(vendor.getId())
                .businessName(vendor.getBusinessName())
                .cityName(vendor.getCity() != null ? vendor.getCity().getName() : null)
                .avgRating(vendor.getAvgRating())
                .totalReviews(vendor.getTotalReviews())
                .verificationStatus(vendor.getVerificationStatus().name())
                .coverImageUrl(cover.map(VendorMedia::getCloudinaryUrl).orElse(null))
                .startingPrice(null)
                .build();
    }
}
