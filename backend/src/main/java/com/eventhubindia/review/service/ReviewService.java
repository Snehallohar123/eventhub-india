package com.eventhubindia.review.service;

import com.eventhubindia.booking.entity.Booking;
import com.eventhubindia.booking.repository.BookingRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.review.dto.ReviewDtos;
import com.eventhubindia.review.entity.Review;
import com.eventhubindia.review.repository.ReviewRepository;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final VendorProfileRepository vendorProfileRepository;

    @Transactional
    public ReviewDtos.Response create(UUID customerUserId, ReviewDtos.CreateRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customerUserId)) {
            throw new BusinessRuleException("This booking does not belong to you");
        }

        if (booking.getStatus() != Booking.BookingStatus.COMPLETED) {
            throw new BusinessRuleException("You can only review a booking after it is COMPLETED "
                    + "(current status: " + booking.getStatus() + ")");
        }

        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new BusinessRuleException("This booking has already been reviewed");
        }

        Review review = Review.builder()
                .booking(booking)
                .customer(booking.getCustomer())
                .vendor(booking.getVendor())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        review = reviewRepository.save(review);

        recalculateVendorRating(booking.getVendor().getId());

        return toDto(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewDtos.Response> getForVendor(UUID vendorId, Pageable pageable) {
        return reviewRepository.findByVendorId(vendorId, pageable).map(this::toDto);
    }

    /**
     * Recomputes avgRating/totalReviews from scratch after each new review.
     * Simple and always-correct; if review volume ever gets large enough for
     * this full recompute to matter for performance, switch to an incremental
     * running-average update instead.
     */
    private void recalculateVendorRating(UUID vendorId) {
        VendorProfile vendor = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        Page<Review> allReviews = reviewRepository.findByVendorId(vendorId, Pageable.unpaged());
        var reviews = allReviews.getContent();

        int count = reviews.size();
        BigDecimal avg = count == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(reviews.stream().mapToInt(Review::getRating).sum())
                        .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);

        vendor.setAvgRating(avg);
        vendor.setTotalReviews(count);
        vendorProfileRepository.save(vendor);
    }

    private ReviewDtos.Response toDto(Review review) {
        return ReviewDtos.Response.builder()
                .id(review.getId())
                .bookingId(review.getBooking().getId())
                .vendorId(review.getVendor().getId())
                .customerName(review.getCustomer().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
