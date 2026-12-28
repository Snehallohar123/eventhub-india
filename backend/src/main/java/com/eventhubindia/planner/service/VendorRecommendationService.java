package com.eventhubindia.planner.service;

import com.eventhubindia.planner.dto.AiDtos;
import com.eventhubindia.vendor.dto.VendorSearchResultDto;
import com.eventhubindia.vendor.entity.VendorPackage;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorPackageRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import com.eventhubindia.vendor.service.VendorSearchService;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * "Vendor Recommendation", "Package Recommendation" and "Smart Search" AI
 * features.
 *
 * These are deterministic ranking engines built on top of the existing
 * vendor search infrastructure (VendorSearchService / VendorProfileRepository)
 * — not calls to an external model. See AiDtos' class-level note.
 */
@Service
@RequiredArgsConstructor
public class VendorRecommendationService {

    private final VendorSearchService vendorSearchService;
    private final VendorProfileRepository vendorProfileRepository;
    private final VendorPackageRepository vendorPackageRepository;

    @Transactional(readOnly = true)
    public List<AiDtos.RecommendedVendor> recommendVendors(AiDtos.VendorRecommendationRequest request) {
        int maxResults = request.getMaxResults() != null ? request.getMaxResults() : 10;

        // Cast a wide net (no hard budget/rating cutoff) then re-rank by a
        // composite score, so a 4.6-star vendor slightly over budget can
        // still surface above a 3.0-star vendor that's technically cheaper.
        var page = vendorSearchService.search(
                request.getCityId(), request.getServiceId(),
                null, null, null, null,
                PageRequest.of(0, Math.max(maxResults * 3, 30))
        );

        return page.getContent().stream()
                .map(this::toRecommendation)
                .sorted(Comparator.comparingInt(AiDtos.RecommendedVendor::getMatchScore).reversed())
                .limit(maxResults)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AiDtos.RecommendedVendor> smartSearch(AiDtos.SmartSearchRequest request) {
        int maxResults = request.getMaxResults() != null ? request.getMaxResults() : 10;

        Specification<VendorProfile> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (request.getCityId() != null) {
                predicates.add(cb.equal(root.get("city").get("id"), request.getCityId()));
            }
            if (request.getServiceId() != null) {
                var offerings = root.join("vendorServices", JoinType.INNER);
                predicates.add(cb.equal(offerings.get("service").get("id"), request.getServiceId()));
            }
            if (request.getMinBudget() != null || request.getMaxBudget() != null) {
                var offerings = root.join("vendorServices", JoinType.INNER);
                var listings = offerings.join("listings", JoinType.INNER);
                if (request.getMinBudget() != null) {
                    predicates.add(cb.greaterThanOrEqualTo(listings.get("basePrice"), request.getMinBudget()));
                }
                if (request.getMaxBudget() != null) {
                    predicates.add(cb.lessThanOrEqualTo(listings.get("basePrice"), request.getMaxBudget()));
                }
            }
            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                String like = "%" + request.getKeyword().trim().toLowerCase() + "%";
                var offerings = root.join("vendorServices", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("businessName")), like),
                        cb.like(cb.lower(offerings.get("service").get("name")), like)
                ));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return vendorProfileRepository.findAll(spec, PageRequest.of(0, Math.max(maxResults * 3, 30)))
                .getContent().stream()
                .map(this::toRecommendation)
                .sorted(Comparator.comparingInt(AiDtos.RecommendedVendor::getMatchScore).reversed())
                .limit(maxResults)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AiDtos.RecommendedPackage> recommendPackages(AiDtos.PackageRecommendationRequest request) {
        int maxResults = request.getMaxResults() != null ? request.getMaxResults() : 10;
        BigDecimal budget = request.getBudgetTotal();

        // Widen the price band around the target budget rather than a hard
        // cutoff, then rank by closeness — a package 5% over budget is
        // usually still worth showing the customer.
        BigDecimal minPrice = budget.multiply(BigDecimal.valueOf(0.5));
        BigDecimal maxPrice = budget.multiply(BigDecimal.valueOf(1.2));

        List<VendorPackage> candidates = vendorPackageRepository.findRecommendable(
                request.getCityId(), minPrice, maxPrice, Pageable.ofSize(Math.max(maxResults * 3, 30))
        );

        return candidates.stream()
                .map(p -> toPackageRecommendation(p, budget))
                .sorted(Comparator.comparingInt(AiDtos.RecommendedPackage::getBudgetFitPercent).reversed())
                .limit(maxResults)
                .toList();
    }

    private AiDtos.RecommendedVendor toRecommendation(VendorSearchResultDto v) {
        return AiDtos.RecommendedVendor.builder()
                .vendorId(v.getId())
                .businessName(v.getBusinessName())
                .cityName(v.getCityName())
                .avgRating(v.getAvgRating())
                .totalReviews(v.getTotalReviews())
                .verified("VERIFIED".equals(v.getVerificationStatus()))
                .matchScore(computeMatchScore(v.getAvgRating(), v.getTotalReviews(), v.getVerificationStatus()))
                .build();
    }

    private AiDtos.RecommendedVendor toRecommendation(VendorProfile v) {
        return AiDtos.RecommendedVendor.builder()
                .vendorId(v.getId())
                .businessName(v.getBusinessName())
                .cityName(v.getCity() != null ? v.getCity().getName() : null)
                .avgRating(v.getAvgRating())
                .totalReviews(v.getTotalReviews())
                .verified(v.getVerificationStatus() == VendorProfile.VerificationStatus.VERIFIED)
                .matchScore(computeMatchScore(v.getAvgRating(), v.getTotalReviews(), v.getVerificationStatus().name()))
                .build();
    }

    /**
     * 0-100 composite: 60% normalized rating, 20% verification bonus,
     * 20% review-volume confidence (log-scaled so 200 reviews doesn't
     * dominate 20 reviews by 10x — it's evidence, not the whole story).
     */
    private int computeMatchScore(BigDecimal avgRating, int totalReviews, String verificationStatus) {
        double rating = avgRating != null ? avgRating.doubleValue() : 0.0;
        double ratingScore = (rating / 5.0) * 60.0;

        double verifiedScore = "VERIFIED".equals(verificationStatus) ? 20.0 : 0.0;

        double volumeScore = Math.min(20.0, Math.log10(totalReviews + 1) * 12.0);

        return (int) Math.round(ratingScore + verifiedScore + volumeScore);
    }

    private AiDtos.RecommendedPackage toPackageRecommendation(VendorPackage p, BigDecimal budget) {
        BigDecimal diff = p.getTotalPrice().subtract(budget).abs();
        BigDecimal fitRatio = BigDecimal.ONE.subtract(
                diff.divide(budget, 4, RoundingMode.HALF_UP)
        );
        int fitPercent = (int) Math.round(Math.max(0, Math.min(1, fitRatio.doubleValue())) * 100);

        return AiDtos.RecommendedPackage.builder()
                .packageId(p.getId())
                .packageName(p.getName())
                .vendorId(p.getVendor().getId())
                .vendorBusinessName(p.getVendor().getBusinessName())
                .totalPrice(p.getTotalPrice())
                .vendorAvgRating(p.getVendor().getAvgRating())
                .budgetFitPercent(fitPercent)
                .build();
    }
}
