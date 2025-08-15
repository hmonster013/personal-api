package com.example.personalapi.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public Map<String, Object> uploadImage(MultipartFile file, String folder, String publicId, Map<String, Object> options) {
        try {
            Map<String, Object> uploadParams = ObjectUtils.asMap(
                    "folder", folder,
                    "public_id", publicId != null ? publicId : UUID.randomUUID().toString()
            );

            if (options != null) {
                uploadParams.putAll(options);
            }

            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), uploadParams);
            log.info("Successfully uploaded image to Cloudinary: {}", result.get("public_id"));
            return result;

        } catch (IOException e) {
            log.error("Error uploading image to Cloudinary", e);
            return null;
        }
    }

    public Map<String, Object> uploadImage(MultipartFile file, String folder) {
        return uploadImage(file, folder, null, null);
    }

    public boolean deleteImage(String publicId) {
        try {
            Map<String, Object> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            String resultStatus = (String) result.get("result");

            if (!"ok".equals(resultStatus)) {
                log.error("Cloudinary delete image failed: {}", result);
                return false;
            }

            log.info("Successfully deleted image from Cloudinary: {}", publicId);
            return true;

        } catch (IOException e) {
            log.error("Error deleting image from Cloudinary: {}", publicId, e);
            return false;
        }
    }

    @Cacheable(value = "cloudinary_urls", key = "#publicId + '_' + #optionsConfig.hashCode()")
    public CloudinaryUrlResult getUrlFromPublicId(String publicId, Map<String, Object> optionsConfig) {
        try {
            if (publicId == null || publicId.trim().isEmpty()) {
                return null;
            }

            if (optionsConfig == null) {
                optionsConfig = ObjectUtils.asMap("secure", true);
            } else {
                optionsConfig.put("secure", true);
            }

            // Generate URL with proper options
            String url = cloudinary.url()
                    .transformation(new Transformation())
                    .secure(true)
                    .generate(publicId);

            log.debug("Generated Cloudinary URL for public_id: {} -> {}", publicId, url);
            return new CloudinaryUrlResult(url, optionsConfig);

        } catch (Exception e) {
            log.error("Error generating Cloudinary URL for public_id: {}", publicId, e);
            return null;
        }
    }

    public CloudinaryUrlResult getUrlFromPublicId(String publicId) {
        return getUrlFromPublicId(publicId, ObjectUtils.asMap("secure", true));
    }

    public static class CloudinaryUrlResult {
        private final String url;
        private final Map<String, Object> options;

        public CloudinaryUrlResult(String url, Map<String, Object> options) {
            this.url = url;
            this.options = options;
        }

        public String getUrl() {
            return url;
        }

        public Map<String, Object> getOptions() {
            return options;
        }
    }
}