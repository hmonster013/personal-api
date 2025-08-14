package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.ProjectImageDto;
import com.example.personalapi.entity.ProjectImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectImageMapper {
    
    private final FileMapper fileMapper;
    
    public ProjectImageDto toDto(ProjectImage projectImage) {
        if (projectImage == null) {
            return null;
        }
        
        return ProjectImageDto.builder()
                .id(projectImage.getId())
                .image(projectImage.getImage() != null ? fileMapper.toDto(projectImage.getImage()) : null)
                .build();
    }
}
