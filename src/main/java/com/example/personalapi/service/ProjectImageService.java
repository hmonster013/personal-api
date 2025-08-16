package com.example.personalapi.service;

import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.File;
import com.example.personalapi.entity.Project;
import com.example.personalapi.entity.ProjectImage;
import com.example.personalapi.repository.ProjectImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectImageService {
    
    private final ProjectImageRepository projectImageRepository;
    private final FileService fileService;
    
    @Transactional
    public List<ProjectImage> uploadProjectImages(Project project, List<MultipartFile> imageFiles) {
        List<ProjectImage> projectImages = new ArrayList<>();
        
        if (imageFiles != null && !imageFiles.isEmpty()) {
            for (MultipartFile imageFile : imageFiles) {
                try {
                    // Upload file using FileService
                    FileDto uploadedFile = fileService.uploadFile(
                        imageFile, 
                        File.FileType.PROJECT, 
                        File.ResourceType.IMAGE
                    );
                    
                    // Create ProjectImage entity
                    ProjectImage projectImage = new ProjectImage();
                    projectImage.setProject(project);
                    
                    // Get File entity by ID (since FileService returns DTO but we need entity)
                    File file = new File();
                    file.setId(uploadedFile.getId());
                    projectImage.setImage(file);
                    
                    ProjectImage savedProjectImage = projectImageRepository.save(projectImage);
                    projectImages.add(savedProjectImage);
                    
                    log.info("Successfully uploaded image for project ID: {} with file ID: {}", 
                            project.getId(), uploadedFile.getId());
                    
                } catch (Exception e) {
                    log.error("Failed to upload image for project ID: {}", project.getId(), e);
                    // Continue with other images even if one fails
                }
            }
        }
        
        return projectImages;
    }
    
    @Transactional
    public void deleteProjectImages(Project project) {
        List<ProjectImage> existingImages = projectImageRepository.findByProject(project);
        
        for (ProjectImage projectImage : existingImages) {
            try {
                // Delete file from storage and database
                if (projectImage.getImage() != null) {
                    fileService.deleteFile(projectImage.getImage().getId());
                }
                
                // Delete ProjectImage entity
                projectImageRepository.delete(projectImage);
                
                log.info("Successfully deleted image for project ID: {}", project.getId());
                
            } catch (Exception e) {
                log.error("Failed to delete image for project ID: {}", project.getId(), e);
            }
        }
    }
    
    @Transactional
    public List<ProjectImage> updateProjectImages(Project project, List<MultipartFile> newImageFiles) {
        // Delete existing images
        deleteProjectImages(project);
        
        // Upload new images
        return uploadProjectImages(project, newImageFiles);
    }
    
    public List<ProjectImage> getProjectImages(Project project) {
        return projectImageRepository.findByProject(project);
    }
}
