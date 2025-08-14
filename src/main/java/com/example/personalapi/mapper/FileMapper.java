package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.File;
import org.springframework.stereotype.Component;

@Component
public class FileMapper {
    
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
        // TODO: Implement CloudinaryService integration
        // For now, return publicId as placeholder
        return file.getPublicId();
    }
}
