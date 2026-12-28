package com.eventhubindia.vendor.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.vendor.dto.VendorProfileDto;
import com.eventhubindia.vendor.dto.VendorSearchResultDto;
import com.eventhubindia.vendor.service.VendorSearchService;
import com.eventhubindia.vendor.service.VendorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor - Search", description = "Public vendor search, filtering, and comparison")
public class VendorSearchController {

    private final VendorSearchService vendorSearchService;
    private final VendorService vendorService;

    @GetMapping("/search")
    @Operation(summary = "Search vendors with filters (city, service, budget range, min rating, verified-only)")
    public ResponseEntity<ApiResponse<Page<VendorSearchResultDto>>> search(
            @RequestParam(required = false) UUID cityId,
            @RequestParam(required = false) UUID serviceId,
            @RequestParam(required = false) BigDecimal minBudget,
            @RequestParam(required = false) BigDecimal maxBudget,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) Boolean verifiedOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "avgRating") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDirection
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<VendorSearchResultDto> results = vendorSearchService.search(
                cityId, serviceId, minBudget, maxBudget, minRating, verifiedOnly, pageable
        );
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/compare")
    @Operation(summary = "Get side-by-side profiles for up to 4 vendors by id")
    public ResponseEntity<ApiResponse<List<VendorProfileDto>>> compare(@RequestParam List<UUID> ids) {
        List<UUID> limited = ids.size() > 4 ? ids.subList(0, 4) : ids;
        List<VendorProfileDto> profiles = limited.stream().map(vendorService::getById).toList();
        return ResponseEntity.ok(ApiResponse.success(profiles));
    }
}
