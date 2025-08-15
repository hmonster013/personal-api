package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.File;
import com.example.personalapi.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FileMapper {

    private final CloudinaryService cloudinaryService;

    public FileDto toDto(File file) {
        if (file == null) {
            return null;
        }

        return FileDto.builder()
                .id(file.getId())
                .publicId(file.getPublicId())
                .resourceType(file.getResourceType())
                .fileType(file.getFileType())
                .fullUrl(getFullUrl(file))
                .uploadedAt(file.getCreatedAt())
                .build();
    }

    private String getFullUrl(File file) {
        try {
            CloudinaryService.CloudinaryUrlResult result = cloudinaryService.getUrlFromPublicId(file.getPublicId());
            return result != null ? result.getUrl() : file.getPublicId();
        } catch (Exception e) {
            // Fallback to publicId if URL generation fails
            return file.getPublicId();
        }
    }
}
