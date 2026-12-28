package com.eventhubindia.booking.service;

import com.eventhubindia.booking.dto.BookingResponseDto;
import com.eventhubindia.booking.dto.CreateBookingRequest;
import com.eventhubindia.booking.entity.Booking;
import com.eventhubindia.booking.entity.Booking.BookingStatus;
import com.eventhubindia.booking.entity.BookingItem;
import com.eventhubindia.booking.repository.BookingItemRepository;
import com.eventhubindia.booking.repository.BookingRepository;
import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.catalog.repository.CityRepository;
import com.eventhubindia.catalog.repository.EventCategoryRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.notification.entity.Notification;
import com.eventhubindia.notification.service.NotificationService;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import com.eventhubindia.vendor.entity.VendorListing;
import com.eventhubindia.vendor.entity.VendorPackage;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorListingRepository;
import com.eventhubindia.vendor.repository.VendorPackageRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import com.eventhubindia.vendor.service.VendorAvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final UserRepository userRepository;
    private final VendorProfileRepository vendorProfileRepository;
    private final VendorListingRepository vendorListingRepository;
    private final VendorPackageRepository vendorPackageRepository;
    private final EventCategoryRepository eventCategoryRepository;
    private final CityRepository cityRepository;
    private final VendorAvailabilityService vendorAvailabilityService;
    private final BookingStateMachine stateMachine;
    private final NotificationService notificationService;

    @Value("${app.booking.default-commission-percent}")
    private BigDecimal defaultCommissionPercent;

    @Transactional
    public BookingResponseDto create(UUID customerUserId, CreateBookingRequest request) {
        User customer = userRepository.findById(customerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        VendorProfile vendor = vendorProfileRepository.findById(request.getVendorId())
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        if (vendor.getVerificationStatus() != VendorProfile.VerificationStatus.VERIFIED) {
            throw new BusinessRuleException("This vendor is not yet verified and cannot accept bookings");
        }

        if (!vendorAvailabilityService.isAvailableOn(vendor.getId(), request.getEventDate())) {
            throw new BusinessRuleException("Vendor is not available on " + request.getEventDate());
        }

        EventCategory eventCategory = null;
        if (request.getEventCategoryId() != null) {
            eventCategory = eventCategoryRepository.findById(request.getEventCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Event category not found"));
        }

        City city = null;
        if (request.getCityId() != null) {
            city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found"));
        }

        Booking booking = Booking.builder()
                .customer(customer)
                .vendor(vendor)
                .eventCategory(eventCategory)
                .eventDate(request.getEventDate())
                .city(city)
                .status(BookingStatus.REQUESTED)
                .totalAmount(BigDecimal.ZERO)
                .commissionPercent(defaultCommissionPercent)
                .notes(request.getNotes())
                .build();
        booking = bookingRepository.save(booking);

        BigDecimal total = BigDecimal.ZERO;
        for (CreateBookingRequest.ItemRequest itemRequest : request.getItems()) {
            total = total.add(createBookingItem(booking, vendor, itemRequest));
        }

        BigDecimal commissionAmount = total.multiply(booking.getCommissionPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        booking.setTotalAmount(total);
        booking.setCommissionAmount(commissionAmount);
        booking.setVendorPayoutAmount(total.subtract(commissionAmount));
        booking = bookingRepository.save(booking);

        notificationService.notify(
                vendor.getUser().getId(),
                "BOOKING_REQUESTED",
                "New booking request",
                customer.getFullName() + " requested a booking for " + booking.getEventDate() + ". Please accept or decline.",
                Notification.Channel.EMAIL
        );

        return toDto(booking);
    }

    private BigDecimal createBookingItem(Booking booking, VendorProfile vendor, CreateBookingRequest.ItemRequest itemRequest) {
        int quantity = Math.max(1, itemRequest.getQuantity());

        if (itemRequest.getVendorListingId() != null && itemRequest.getVendorPackageId() != null) {
            throw new BusinessRuleException("An item cannot reference both a listing and a package - choose one");
        }

        BigDecimal unitPrice;
        BookingItem.BookingItemBuilder itemBuilder = BookingItem.builder().booking(booking).quantity(quantity);

        if (itemRequest.getVendorListingId() != null) {
            VendorListing listing = vendorListingRepository.findById(itemRequest.getVendorListingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Listing not found: " + itemRequest.getVendorListingId()));
            if (!listing.getVendorService().getVendor().getId().equals(vendor.getId())) {
                throw new BusinessRuleException("Listing " + listing.getId() + " does not belong to the selected vendor");
            }
            unitPrice = listing.getBasePrice();
            itemBuilder.vendorListing(listing);
        } else if (itemRequest.getVendorPackageId() != null) {
            VendorPackage vendorPackage = vendorPackageRepository.findById(itemRequest.getVendorPackageId())
                    .orElseThrow(() -> new ResourceNotFoundException("Package not found: " + itemRequest.getVendorPackageId()));
            if (!vendorPackage.getVendor().getId().equals(vendor.getId())) {
                throw new BusinessRuleException("Package " + vendorPackage.getId() + " does not belong to the selected vendor");
            }
            unitPrice = vendorPackage.getTotalPrice();
            itemBuilder.vendorPackage(vendorPackage);
        } else {
            throw new BusinessRuleException("Each item must reference either a vendorListingId or a vendorPackageId");
        }

        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BookingItem item = itemBuilder.unitPrice(unitPrice).subtotal(subtotal).build();
        bookingItemRepository.save(item);

        return subtotal;
    }

    @Transactional(readOnly = true)
    public BookingResponseDto getById(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toDto(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponseDto> getForCustomer(UUID customerUserId, Pageable pageable) {
        return bookingRepository.findByCustomerId(customerUserId, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponseDto> getForVendor(UUID vendorUserId, Pageable pageable) {
        VendorProfile vendor = vendorProfileRepository.findByUserId(vendorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));
        return bookingRepository.findByVendorId(vendor.getId(), pageable).map(this::toDto);
    }

    @Transactional
    public BookingResponseDto accept(UUID vendorUserId, UUID bookingId) {
        Booking booking = requireVendorOwnedBooking(vendorUserId, bookingId);
        stateMachine.assertTransitionAllowed(booking.getStatus(), BookingStatus.ACCEPTED);
        booking.setStatus(BookingStatus.ACCEPTED);
        Booking saved = bookingRepository.save(booking);

        notificationService.notify(
                booking.getCustomer().getId(),
                "BOOKING_ACCEPTED",
                "Your booking was accepted!",
                booking.getVendor().getBusinessName() + " accepted your booking for " + booking.getEventDate() + ". Proceed to payment to confirm.",
                Notification.Channel.EMAIL
        );

        return toDto(saved);
    }

    @Transactional
    public BookingResponseDto reject(UUID vendorUserId, UUID bookingId, String reason) {
        Booking booking = requireVendorOwnedBooking(vendorUserId, bookingId);
        stateMachine.assertTransitionAllowed(booking.getStatus(), BookingStatus.REJECTED);
        booking.setStatus(BookingStatus.REJECTED);
        if (reason != null && !reason.isBlank()) {
            booking.setNotes((booking.getNotes() == null ? "" : booking.getNotes() + " | ") + "Rejected: " + reason);
        }
        Booking saved = bookingRepository.save(booking);

        notificationService.notify(
                booking.getCustomer().getId(),
                "BOOKING_REJECTED",
                "Your booking request was declined",
                booking.getVendor().getBusinessName() + " could not accept your booking for " + booking.getEventDate()
                        + (reason != null && !reason.isBlank() ? (". Reason: " + reason) : "."),
                Notification.Channel.EMAIL
        );

        return toDto(saved);
    }

    @Transactional
    public BookingResponseDto confirm(UUID vendorUserId, UUID bookingId) {
        Booking booking = requireVendorOwnedBooking(vendorUserId, bookingId);
        stateMachine.assertTransitionAllowed(booking.getStatus(), BookingStatus.CONFIRMED);
        booking.setStatus(BookingStatus.CONFIRMED);
        return toDto(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponseDto complete(UUID vendorUserId, UUID bookingId) {
        Booking booking = requireVendorOwnedBooking(vendorUserId, bookingId);
        stateMachine.assertTransitionAllowed(booking.getStatus(), BookingStatus.COMPLETED);
        booking.setStatus(BookingStatus.COMPLETED);
        return toDto(bookingRepository.save(booking));
    }

    @Transactional
    public BookingResponseDto cancelByCustomer(UUID customerUserId, UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getCustomer().getId().equals(customerUserId)) {
            throw new BusinessRuleException("This booking does not belong to you");
        }

        stateMachine.assertTransitionAllowed(booking.getStatus(), BookingStatus.CANCELLED);
        booking.setStatus(BookingStatus.CANCELLED);
        return toDto(bookingRepository.save(booking));
    }

    private Booking requireVendorOwnedBooking(UUID vendorUserId, UUID bookingId) {
        VendorProfile vendor = vendorProfileRepository.findByUserId(vendorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        if (!booking.getVendor().getId().equals(vendor.getId())) {
            throw new BusinessRuleException("This booking does not belong to your vendor account");
        }
        return booking;
    }

    private BookingResponseDto toDto(Booking booking) {
        List<BookingResponseDto.ItemDto> items = bookingItemRepository.findByBookingId(booking.getId()).stream()
                .map(item -> BookingResponseDto.ItemDto.builder()
                        .vendorListingId(item.getVendorListing() != null ? item.getVendorListing().getId() : null)
                        .vendorPackageId(item.getVendorPackage() != null ? item.getVendorPackage().getId() : null)
                        .title(item.getVendorListing() != null ? item.getVendorListing().getTitle()
                                : item.getVendorPackage() != null ? item.getVendorPackage().getName() : null)
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        return BookingResponseDto.builder()
                .id(booking.getId())
                .customerId(booking.getCustomer().getId())
                .customerName(booking.getCustomer().getFullName())
                .vendorId(booking.getVendor().getId())
                .vendorBusinessName(booking.getVendor().getBusinessName())
                .eventCategoryName(booking.getEventCategory() != null ? booking.getEventCategory().getName() : null)
                .eventDate(booking.getEventDate())
                .cityName(booking.getCity() != null ? booking.getCity().getName() : null)
                .status(booking.getStatus().name())
                .totalAmount(booking.getTotalAmount())
                .advanceAmount(booking.getAdvanceAmount())
                .commissionPercent(booking.getCommissionPercent())
                .commissionAmount(booking.getCommissionAmount())
                .vendorPayoutAmount(booking.getVendorPayoutAmount())
                .notes(booking.getNotes())
                .items(items)
                .build();
    }
}
