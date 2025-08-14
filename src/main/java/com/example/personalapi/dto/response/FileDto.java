package com.example.personalapi.dto.response;

import com.example.personalapi.entity.File;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDto {
    private Long id;
    private String publicId;
    private File.ResourceType resourceType;
    private File.FileType fileType;
    private String fullUrl;
    private LocalDateTime uploadedAt;
}
