package com.eventhubindia.vendor.service;

import com.eventhubindia.common.exception.BusinessRuleException;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.vendor.dto.VendorMediaDto;
import com.eventhubindia.vendor.entity.VendorMedia;
import com.eventhubindia.vendor.entity.VendorProfile;
import com.eventhubindia.vendor.repository.VendorMediaRepository;
import com.eventhubindia.vendor.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorMediaService {

    private final VendorProfileRepository vendorProfileRepository;
    private final VendorMediaRepository vendorMediaRepository;
    private final CloudinaryService cloudinaryService;

    @Transactional
    public VendorMediaDto upload(UUID userId, MultipartFile file, boolean setCover) {
        VendorProfile vendor = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found. Register as a vendor first."));

        String contentType = file.getContentType() == null ? "" : file.getContentType();
        VendorMedia.MediaType mediaType = contentType.startsWith("video") ? VendorMedia.MediaType.VIDEO : VendorMedia.MediaType.IMAGE;

        CloudinaryService.UploadResult result = cloudinaryService.upload(file, "vendor-gallery/" + vendor.getId());

        if (setCover) {
            // Only one cover image at a time — unset any existing cover.
            vendorMediaRepository.findByVendorIdOrderBySortOrderAsc(vendor.getId())
                    .forEach(m -> {
                        if (m.isCover()) {
                            m.setCover(false);
                            vendorMediaRepository.save(m);
                        }
                    });
        }

        int nextSortOrder = vendorMediaRepository.findByVendorIdOrderBySortOrderAsc(vendor.getId()).size();

        VendorMedia media = VendorMedia.builder()
                .vendor(vendor)
                .mediaType(mediaType)
                .cloudinaryUrl(result.url())
                .cloudinaryPublicId(result.publicId())
                .cover(setCover)
                .sortOrder(nextSortOrder)
                .build();

        media = vendorMediaRepository.save(media);
        return toDto(media);
    }

    @Transactional(readOnly = true)
    public List<VendorMediaDto> getGallery(UUID vendorId) {
        return vendorMediaRepository.findByVendorIdOrderBySortOrderAsc(vendorId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void delete(UUID userId, UUID mediaId) {
        VendorProfile vendor = vendorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor profile not found"));

        VendorMedia media = vendorMediaRepository.findById(mediaId)
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));

        if (!media.getVendor().getId().equals(vendor.getId())) {
            throw new BusinessRuleException("This media item does not belong to your vendor account");
        }

        cloudinaryService.delete(media.getCloudinaryPublicId());
        media.markDeleted();
        vendorMediaRepository.save(media);
    }

    private VendorMediaDto toDto(VendorMedia media) {
        return VendorMediaDto.builder()
                .id(media.getId())
                .mediaType(media.getMediaType().name())
                .url(media.getCloudinaryUrl())
                .cover(media.isCover())
                .sortOrder(media.getSortOrder())
                .build();
    }
}
