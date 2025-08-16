package com.example.personalapi.service;

import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.File;
import com.example.personalapi.mapper.FileMapper;
import com.example.personalapi.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {
    
    private final FileRepository fileRepository;
    private final FileMapper fileMapper;
    private final CloudinaryService cloudinaryService;
    
    @Transactional
    public FileDto uploadFile(MultipartFile multipartFile, File.FileType fileType, File.ResourceType resourceType) {
        try {
            // Generate unique public ID
            String publicId = generatePublicId(fileType);
            
            // Upload to Cloudinary
            String folder = getFolderByFileType(fileType);
            Map<String, Object> uploadResult = cloudinaryService.uploadImage(multipartFile, folder, publicId, null);
            
            if (uploadResult == null) {
                throw new RuntimeException("Failed to upload file to Cloudinary");
            }
            
            // Create File entity
            File file = new File();
            file.setPublicId((String) uploadResult.get("public_id"));
            file.setFileVersion((String) uploadResult.get("version"));
            file.setFormat((String) uploadResult.get("format"));
            file.setResourceType(resourceType);
            file.setFileType(fileType);
            file.setUploadedAt(LocalDateTime.now());
            file.setMetadata(uploadResult);
            
            File savedFile = fileRepository.save(file);
            log.info("Successfully uploaded and saved file with ID: {} and public_id: {}", 
                    savedFile.getId(), savedFile.getPublicId());
            
            return fileMapper.toDto(savedFile);
            
        } catch (Exception e) {
            log.error("Error uploading file", e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }
    
    @Transactional
    public FileDto updateFile(Long fileId, MultipartFile multipartFile) {
        try {
            File existingFile = fileRepository.findById(fileId)
                    .orElseThrow(() -> new RuntimeException("File not found with ID: " + fileId));
            
            // Delete old file from Cloudinary
            cloudinaryService.deleteImage(existingFile.getPublicId());
            
            // Upload new file
            String folder = getFolderByFileType(existingFile.getFileType());
            String publicId = generatePublicId(existingFile.getFileType());
            Map<String, Object> uploadResult = cloudinaryService.uploadImage(multipartFile, folder, publicId, null);
            
            if (uploadResult == null) {
                throw new RuntimeException("Failed to upload new file to Cloudinary");
            }
            
            // Update File entity
            existingFile.setPublicId((String) uploadResult.get("public_id"));
            existingFile.setFileVersion((String) uploadResult.get("version"));
            existingFile.setFormat((String) uploadResult.get("format"));
            existingFile.setUploadedAt(LocalDateTime.now());
            existingFile.setMetadata(uploadResult);
            
            File savedFile = fileRepository.save(existingFile);
            log.info("Successfully updated file with ID: {} and new public_id: {}", 
                    savedFile.getId(), savedFile.getPublicId());
            
            return fileMapper.toDto(savedFile);
            
        } catch (Exception e) {
            log.error("Error updating file with ID: {}", fileId, e);
            throw new RuntimeException("Failed to update file: " + e.getMessage(), e);
        }
    }
    
    public Optional<FileDto> getFileById(Long id) {
        return fileRepository.findById(id)
                .map(fileMapper::toDto);
    }
    
    public Optional<FileDto> getFileByPublicId(String publicId) {
        return fileRepository.findByPublicId(publicId)
                .map(fileMapper::toDto);
    }
    
    public List<FileDto> getFilesByType(File.FileType fileType) {
        return fileRepository.findByFileType(fileType)
                .stream()
                .map(fileMapper::toDto)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public boolean deleteFile(Long fileId) {
        try {
            File file = fileRepository.findById(fileId)
                    .orElseThrow(() -> new RuntimeException("File not found with ID: " + fileId));
            
            // Delete from Cloudinary
            boolean cloudinaryDeleted = cloudinaryService.deleteImage(file.getPublicId());
            if (!cloudinaryDeleted) {
                log.warn("Failed to delete file from Cloudinary: {}", file.getPublicId());
            }
            
            // Delete from database
            fileRepository.deleteById(fileId);
            log.info("Successfully deleted file with ID: {} and public_id: {}", fileId, file.getPublicId());
            
            return true;
            
        } catch (Exception e) {
            log.error("Error deleting file with ID: {}", fileId, e);
            return false;
        }
    }
    
    private String generatePublicId(File.FileType fileType) {
        String prefix = switch (fileType) {
            case EXPERIENCE -> "company_image";
            case PROJECT -> "project_image";
            case BLOG -> "blog_image";
            case SYSTEM -> "system_image";
            case OTHER -> "other_image";
        };
        
        return String.format("personal-bucket/development/%s/%d/%d/%s", 
                prefix, 
                LocalDateTime.now().getYear(),
                LocalDateTime.now().getMonthValue(),
                UUID.randomUUID().toString());
    }
    
    private String getFolderByFileType(File.FileType fileType) {
        return switch (fileType) {
            case EXPERIENCE -> "personal-bucket/development/company_image";
            case PROJECT -> "personal-bucket/development/project_image";
            case BLOG -> "personal-bucket/development/blog_image";
            case SYSTEM -> "personal-bucket/development/system_image";
            case OTHER -> "personal-bucket/development/other_image";
        };
    }
}
