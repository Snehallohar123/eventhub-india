package com.eventhubindia.vendor.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.eventhubindia.common.exception.BusinessRuleException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Thin wrapper around the Cloudinary SDK. Reads credentials from
 * app.cloudinary.* in application-dev.yml — fill those in with real
 * values from your Cloudinary dashboard (cloudinary.com) to make
 * uploads actually work. Until then, upload calls will fail with a
 * clear error rather than silently doing nothing.
 */
@Service
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;
    private final boolean configured;

    public CloudinaryService(
            @Value("${app.cloudinary.cloud-name:}") String cloudName,
            @Value("${app.cloudinary.api-key:}") String apiKey,
            @Value("${app.cloudinary.api-secret:}") String apiSecret
    ) {
        this.configured = !cloudName.isBlank() && !apiKey.isBlank() && !apiSecret.isBlank();

        if (configured) {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", cloudName);
            config.put("api_key", apiKey);
            config.put("api_secret", apiSecret);
            config.put("secure", "true");
            this.cloudinary = new Cloudinary(config);
        } else {
            this.cloudinary = null;
            log.warn("Cloudinary is not configured (app.cloudinary.* is empty). "
                    + "Media upload endpoints will reject requests until real credentials are added to application-dev.yml.");
        }
    }

    public UploadResult upload(MultipartFile file, String folder) {
        if (!configured) {
            throw new BusinessRuleException(
                    "Media upload is not configured yet. Add your Cloudinary cloud-name/api-key/api-secret "
                            + "to application-dev.yml (see app.cloudinary.* placeholders).");
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", folder, "resource_type", "auto")
            );
            return new UploadResult(
                    (String) result.get("secure_url"),
                    (String) result.get("public_id")
            );
        } catch (IOException e) {
            throw new BusinessRuleException("Failed to upload file: " + e.getMessage());
        }
    }

    public void delete(String publicId) {
        if (!configured || publicId == null) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            log.error("Failed to delete Cloudinary asset {}: {}", publicId, e.getMessage());
        }
    }

    public record UploadResult(String url, String publicId) {
    }
}
