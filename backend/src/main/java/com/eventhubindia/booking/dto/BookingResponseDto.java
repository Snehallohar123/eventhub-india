package com.eventhubindia.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {

    private UUID id;
    private UUID customerId;
    private String customerName;
    private UUID vendorId;
    private String vendorBusinessName;
    private String eventCategoryName;
    private LocalDate eventDate;
    private String cityName;
    private String status;
    private BigDecimal totalAmount;
    private BigDecimal advanceAmount;
    private BigDecimal commissionPercent;
    private BigDecimal commissionAmount;
    private BigDecimal vendorPayoutAmount;
    private String notes;
    private List<ItemDto> items;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemDto {
        private UUID vendorListingId;
        private UUID vendorPackageId;
        private String title;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }
}
