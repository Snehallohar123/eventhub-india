package com.eventhubindia.vendor.service;

import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.repository.CityRepository;
import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.user.entity.Role;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.user.repository.RoleRepository;
import com.eventhubindia.user.repository.UserRepository;
import com.eventhubindia.vendor.dto.VendorDocumentDto;
import com.eventhubindia.vendor.dto.VendorProfileDto;
import com.eventhubindia.vendor.dto.VendorProfileUpdateRequest;
import com.eventhubindia.vendor.dto.VendorRegisterRequest;
import com.eventhubindia.vendor.entity.VendorDocument;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorDocumentRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorProfileRepository vendorProfileRepository;
    private final VendorDocumentRepository vendorDocumentRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CityRepository cityRepository;
    private final CloudinaryService cloudinaryService;

    @Transactional
    public VendorProfileDto register(UUID userId, VendorRegisterRequest request) {
        if (vendorProfileRepository.existsByUserId(userId)) {
            throw new BusinessRuleException("A vendor profile already exists for this account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Ensure the user has the VENDOR role (they may have registered as CUSTOMER first).
        Role vendorRole = roleRepository.findByName(Role.VENDOR)
                .orElseThrow(() -> new IllegalStateException("VENDOR role not seeded"));
        if (user.getRoles().stream().noneMatch(r -> r.getName().equals(Role.VENDOR))) {
            user.getRoles().add(vendorRole);
            userRepository.save(user);
        }

        City city = null;
        if (request.getCityId() != null) {
            city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found"));
        }

        VendorProfile profile = VendorProfile.builder()
                .user(user)
                .businessName(request.getBusinessName())
                .gstNumber(request.getGstNumber())
                .panNumber(request.getPanNumber())
                .city(city)
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .verificationStatus(VendorProfile.VerificationStatus.PENDING)
                .build();

        profile = vendorProfileRepository.save(profile);
        return toDto(profile);
    }

    @Transactional(readOnly = true)
    public VendorProfileDto getMyProfile(UUID userId) {
        VendorProfile profile = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found. Register as a vendor first."));
        return toDto(profile);
    }

    @Transactional(readOnly = true)
    public VendorProfileDto getById(UUID vendorId) {
        VendorProfile profile = vendorProfileRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found"));
        return toDto(profile);
    }

    @Transactional
    public VendorProfileDto updateMyProfile(UUID userId, VendorProfileUpdateRequest request) {
        VendorProfile profile = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));

        if (request.getBusinessName() != null) profile.setBusinessName(request.getBusinessName());
        if (request.getGstNumber() != null) profile.setGstNumber(request.getGstNumber());
        if (request.getPanNumber() != null) profile.setPanNumber(request.getPanNumber());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getLatitude() != null) profile.setLatitude(request.getLatitude());
        if (request.getLongitude() != null) profile.setLongitude(request.getLongitude());
        if (request.getBankAccountNumber() != null) profile.setBankAccountNumber(request.getBankAccountNumber());
        if (request.getBankIfsc() != null) profile.setBankIfsc(request.getBankIfsc());

        if (request.getCityId() != null) {
            City city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found"));
            profile.setCity(city);
        }

        // Any profile edit after verification resets status to PENDING for admin re-review.
        if (profile.getVerificationStatus() == VendorProfile.VerificationStatus.VERIFIED) {
            profile.setVerificationStatus(VendorProfile.VerificationStatus.PENDING);
        }

        profile = vendorProfileRepository.save(profile);
        return toDto(profile);
    }

    @Transactional
    public VendorDocumentDto uploadDocument(UUID userId, String docType, MultipartFile file) {
        VendorProfile profile = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found. Register as a vendor first."));

        VendorDocument.DocType type;
        try {
            type = VendorDocument.DocType.valueOf(docType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Invalid document type: " + docType
                    + ". Must be one of GST, PAN, AADHAAR, SHOP_LICENSE");
        }

        CloudinaryService.UploadResult uploadResult = cloudinaryService.upload(file, "vendor-kyc/" + profile.getId());

        VendorDocument document = VendorDocument.builder()
                .vendor(profile)
                .docType(type)
                .fileUrlS3(uploadResult.url())
                .status(VendorDocument.DocStatus.PENDING)
                .build();

        document = vendorDocumentRepository.save(document);

        return VendorDocumentDto.builder()
                .id(document.getId())
                .docType(document.getDocType().name())
                .fileUrl(document.getFileUrlS3())
                .status(document.getStatus().name())
                .build();
    }

    @Transactional(readOnly = true)
    public List<VendorDocumentDto> getMyDocuments(UUID userId) {
        VendorProfile profile = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));

        return vendorDocumentRepository.findByVendorId(profile.getId()).stream()
                .map(doc -> VendorDocumentDto.builder()
                        .id(doc.getId())
                        .docType(doc.getDocType().name())
                        .fileUrl(doc.getFileUrlS3())
                        .status(doc.getStatus().name())
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public String getMyVerificationStatus(UUID userId) {
        VendorProfile profile = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));
        return profile.getVerificationStatus().name();
    }

    private VendorProfileDto toDto(VendorProfile profile) {
        return VendorProfileDto.builder()
                .id(profile.getId())
                .businessName(profile.getBusinessName())
                .gstNumber(profile.getGstNumber())
                .panNumber(profile.getPanNumber())
                .cityId(profile.getCity() != null ? profile.getCity().getId() : null)
                .cityName(profile.getCity() != null ? profile.getCity().getName() : null)
                .address(profile.getAddress())
                .latitude(profile.getLatitude())
                .longitude(profile.getLongitude())
                .verificationStatus(profile.getVerificationStatus().name())
                .avgRating(profile.getAvgRating())
                .totalReviews(profile.getTotalReviews())
                .build();
    }
}
