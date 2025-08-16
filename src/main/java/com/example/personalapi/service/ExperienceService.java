package com.example.personalapi.service;

import com.example.personalapi.dto.request.ExperienceCreateRequest;
import com.example.personalapi.dto.request.ExperienceUpdateRequest;
import com.example.personalapi.dto.response.ExperienceDto;
import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.Experience;
import com.example.personalapi.entity.File;
import com.example.personalapi.mapper.ExperienceMapper;
import com.example.personalapi.repository.ExperienceRepository;
import com.example.personalapi.repository.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final ExperienceMapper experienceMapper;
    private final FileService fileService;
    private final FileRepository fileRepository;
    
    public Page<ExperienceDto> searchExperiences(String keyword, Pageable pageable) {
        Page<Experience> experiences;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            experiences = experienceRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            experiences = experienceRepository.findAll(pageable);
        }
        
        return experiences.map(experienceMapper::toDto);
    }
    
    public Optional<ExperienceDto> getExperienceById(Long id) {
        return experienceRepository.findById(id)
                .map(experienceMapper::toDto);
    }
    
    public List<ExperienceDto> getAllExperiences() {
        List<Experience> experiences = experienceRepository.findAllOrderByJoinDateDesc();
        return experiences.stream()
                .map(experienceMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<ExperienceDto> getExperiencesByCompany(String companyName) {
        List<Experience> experiences = experienceRepository.findByCompanyNameContaining(companyName);
        return experiences.stream()
                .map(experienceMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public Page<ExperienceDto> getAllExperiences(Pageable pageable) {
        Page<Experience> experiences = experienceRepository.findAll(pageable);
        return experiences.map(experienceMapper::toDto);
    }

    @Transactional
    public ExperienceDto createExperience(ExperienceCreateRequest request, MultipartFile companyImage) {
        Experience experience = new Experience();
        experience.setCompanyName(request.getCompanyName());
        experience.setJobTitle(request.getPosition()); // Entity có field 'jobTitle'
        experience.setDescription(request.getDescription());
        experience.setJoinDate(request.getStartDate()); // Entity có field 'joinDate'
        experience.setLeaveDate(request.getEndDate()); // Entity có field 'leaveDate'
        experience.setWorkingPeriod(request.getLocation()); // Tạm map location vào workingPeriod

        // Handle company image upload if provided
        if (companyImage != null && !companyImage.isEmpty()) {
            try {
                FileDto uploadedFile = fileService.uploadFile(companyImage, File.FileType.EXPERIENCE, File.ResourceType.IMAGE);
                File file = fileRepository.findById(uploadedFile.getId())
                        .orElseThrow(() -> new RuntimeException("Failed to retrieve uploaded file"));
                experience.setCompanyImg(file);
                log.info("Uploaded company image for experience: {}", uploadedFile.getPublicId());
            } catch (Exception e) {
                log.error("Error uploading company image for experience", e);
                throw new RuntimeException("Failed to upload company image: " + e.getMessage(), e);
            }
        }

        Experience savedExperience = experienceRepository.save(experience);
        log.info("Created experience with ID: {}", savedExperience.getId());
        return experienceMapper.toDto(savedExperience);
    }

    @Transactional
    public Optional<ExperienceDto> updateExperience(Long id, ExperienceUpdateRequest request, MultipartFile companyImage) {
        return experienceRepository.findById(id)
                .map(experience -> {
                    if (request.getCompanyName() != null) {
                        experience.setCompanyName(request.getCompanyName());
                    }
                    if (request.getPosition() != null) {
                        experience.setJobTitle(request.getPosition()); // Entity có field 'jobTitle'
                    }
                    if (request.getDescription() != null) {
                        experience.setDescription(request.getDescription());
                    }
                    if (request.getStartDate() != null) {
                        experience.setJoinDate(request.getStartDate()); // Entity có field 'joinDate'
                    }
                    if (request.getEndDate() != null) {
                        experience.setLeaveDate(request.getEndDate()); // Entity có field 'leaveDate'
                    }
                    if (request.getLocation() != null) {
                        experience.setWorkingPeriod(request.getLocation()); // Tạm map location vào workingPeriod
                    }

                    // Handle company image update if provided
                    if (companyImage != null && !companyImage.isEmpty()) {
                        try {
                            if (experience.getCompanyImg() != null) {
                                // Update existing image
                                FileDto updatedFile = fileService.updateFile(experience.getCompanyImg().getId(), companyImage);
                                log.info("Updated company image for experience ID {}: {}", id, updatedFile.getPublicId());
                            } else {
                                // Upload new image
                                FileDto uploadedFile = fileService.uploadFile(companyImage, File.FileType.EXPERIENCE, File.ResourceType.IMAGE);
                                File file = fileRepository.findById(uploadedFile.getId())
                                        .orElseThrow(() -> new RuntimeException("Failed to retrieve uploaded file"));
                                experience.setCompanyImg(file);
                                log.info("Uploaded new company image for experience ID {}: {}", id, uploadedFile.getPublicId());
                            }
                        } catch (Exception e) {
                            log.error("Error updating company image for experience ID: {}", id, e);
                            throw new RuntimeException("Failed to update company image: " + e.getMessage(), e);
                        }
                    }

                    Experience savedExperience = experienceRepository.save(experience);
                    log.info("Updated experience with ID: {}", savedExperience.getId());
                    return experienceMapper.toDto(savedExperience);
                });
    }

    @Transactional
    public boolean deleteExperience(Long id) {
        try {
            Optional<Experience> experienceOpt = experienceRepository.findById(id);
            if (experienceOpt.isPresent()) {
                Experience experience = experienceOpt.get();

                // Delete associated company image if exists
                if (experience.getCompanyImg() != null) {
                    boolean imageDeleted = fileService.deleteFile(experience.getCompanyImg().getId());
                    if (imageDeleted) {
                        log.info("Deleted company image for experience ID: {}", id);
                    } else {
                        log.warn("Failed to delete company image for experience ID: {}", id);
                    }
                }

                experienceRepository.deleteById(id);
                log.info("Deleted experience with ID: {}", id);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("Error deleting experience with ID: {}", id, e);
            return false;
        }
    }
}
