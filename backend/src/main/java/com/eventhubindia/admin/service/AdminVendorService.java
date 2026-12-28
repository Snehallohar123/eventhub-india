package com.eventhubindia.admin.service;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.entity.AuditLog;
import com.eventhubindia.admin.repository.AuditLogRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.notification.entity.Notification;
import com.eventhubindia.notification.service.NotificationService;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.UserRepository;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminVendorService {

    private final VendorProfileRepository vendorProfileRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public Page<AdminDtos.PendingVendorDto> getPendingVendors(Pageable pageable) {
        var all = vendorProfileRepository.findAll(pageable);
        var pendingContent = all.getContent().stream()
                .filter(v -> v.getVerificationStatus() == VendorProfile.VerificationStatus.PENDING)
                .map(this::toPendingDto)
                .toList();
        return new PageImpl<>(pendingContent, pageable, pendingContent.size());
    }

    @Transactional
    public void approve(UUID adminUserId, UUID vendorId) {
        VendorProfile vendor = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        String oldStatus = vendor.getVerificationStatus().name();
        vendor.setVerificationStatus(VendorProfile.VerificationStatus.VERIFIED);
        vendor.setVerificationNotes(null);
        vendorProfileRepository.save(vendor);

        logAction(adminUserId, "VENDOR_APPROVED", "VendorProfile", vendor.getId().toString(), oldStatus, "VERIFIED");

        notificationService.notify(
                vendor.getUser().getId(),
                "VENDOR_APPROVED",
                "Your vendor profile has been approved!",
                "Congratulations - " + vendor.getBusinessName() + " is now verified and visible to customers.",
                Notification.Channel.EMAIL
        );
    }

    @Transactional
    public void reject(UUID adminUserId, UUID vendorId, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new BusinessRuleException("A rejection reason is required");
        }

        VendorProfile vendor = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));

        String oldStatus = vendor.getVerificationStatus().name();
        vendor.setVerificationStatus(VendorProfile.VerificationStatus.REJECTED);
        vendor.setVerificationNotes(reason);
        vendorProfileRepository.save(vendor);

        logAction(adminUserId, "VENDOR_REJECTED", "VendorProfile", vendor.getId().toString(), oldStatus, "REJECTED: " + reason);

        notificationService.notify(
                vendor.getUser().getId(),
                "VENDOR_REJECTED",
                "Your vendor application needs changes",
                "Your submission for " + vendor.getBusinessName() + " was not approved. Reason: " + reason,
                Notification.Channel.EMAIL
        );
    }

    private void logAction(UUID adminUserId, String action, String entityType, String entityId, String oldValue, String newValue) {
        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        AuditLog log = AuditLog.builder()
                .actor(admin)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValue(oldValue == null ? null : "\"" + oldValue + "\"")
                .newValue(newValue == null ? null : "\"" + newValue.replace("\"", "'") + "\"")
                .build();
        auditLogRepository.save(log);
    }

    private AdminDtos.PendingVendorDto toPendingDto(VendorProfile vendor) {
        return AdminDtos.PendingVendorDto.builder()
                .id(vendor.getId())
                .businessName(vendor.getBusinessName())
                .userEmail(vendor.getUser().getEmail())
                .cityName(vendor.getCity() != null ? vendor.getCity().getName() : null)
                .submittedAt(vendor.getCreatedAt())
                .build();
    }
}
