package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.ExperienceCreateRequest;
import com.example.personalapi.dto.request.ExperienceUpdateRequest;
import com.example.personalapi.dto.response.ExperienceDto;
import com.example.personalapi.service.ExperienceService;
import com.example.personalapi.utils.MessageConstants;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.EXPERIENCES)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Experience", description = "Experience management endpoints")
public class ExperienceController {

    private final ExperienceService experienceService;

    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all experiences with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<ExperienceDto>>> getExperiencesList(
            @Parameter(description = "Keyword to search in company name or job title")
            @RequestParam(required = false) String kw,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by("id").descending() : 
                       Sort.by("id").ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<ExperienceDto> experiences = experienceService.searchExperiences(kw, pageable);
            
            log.info("Retrieved experiences list - page: {}, size: {}, keyword: {}", page, size, kw);
            return ResponseUtil.success(experiences);
            
        } catch (Exception ex) {
            log.error("Error retrieving experiences list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving experiences");
        }
    }
    
    @GetMapping(ApiPaths.VIEW + "/{id}")
    @Operation(summary = "Get experience details by ID")
    public ResponseEntity<ApiResponse<ExperienceDto>> getExperienceDetail(@PathVariable Long id) {
        try {
            log.info("Retrieving experience detail for ID: [{}]", id);
            
            return experienceService.getExperienceById(id)
                    .map(experience -> {
                        log.info("Successfully retrieved experience: [{}]", id);
                        return ResponseUtil.success(experience);
                    })
                    .orElse(ResponseUtil.notFound(MessageConstants.format("Experience ID [%s] not found", id)));
                    
        } catch (Exception ex) {
            log.error("Error retrieving experience detail for ID: [{}]", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving experience details");
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get experience by ID (alternative endpoint)")
    public ResponseEntity<ApiResponse<ExperienceDto>> getExperience(@PathVariable Long id) {
        try {
            return experienceService.getExperienceById(id)
                    .map(experience -> {
                        log.info("Retrieved experience with ID: {}", id);
                        return ResponseUtil.success(experience);
                    })
                    .orElse(ResponseUtil.notFound("Experience with ID [" + id + "] not found"));
                    
        } catch (Exception ex) {
            log.error("Error retrieving experience with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving experience");
        }
    }

    @PostMapping(value = ApiPaths.CREATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new experience with optional company image", description = "Create a new experience with optional company image upload (Admin only)")
    public ResponseEntity<ApiResponse<ExperienceDto>> createExperience(
            @Valid @RequestPart("experience") ExperienceCreateRequest request,
            @RequestPart(value = "companyImage", required = false) MultipartFile companyImage) {
        try {
            ExperienceDto createdExperience = experienceService.createExperience(request, companyImage);
            log.info("Created new experience with ID: {}", createdExperience.getId());
            return ResponseUtil.created(createdExperience, "Experience created successfully");

        } catch (Exception ex) {
            log.error("Error creating experience", ex);
            return ResponseUtil.internalServerError("An error occurred while creating experience");
        }
    }

    @PutMapping(value = "/{id}" + ApiPaths.UPDATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update experience with optional company image", description = "Update an existing experience with optional company image upload (Admin only)")
    public ResponseEntity<ApiResponse<ExperienceDto>> updateExperience(
            @PathVariable Long id,
            @Valid @RequestPart("experience") ExperienceUpdateRequest request,
            @RequestPart(value = "companyImage", required = false) MultipartFile companyImage) {
        try {
            return experienceService.updateExperience(id, request, companyImage)
                    .map(updatedExperience -> {
                        log.info("Updated experience with ID: {}", id);
                        return ResponseUtil.success(updatedExperience, "Experience updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Experience with ID [" + id + "] not found"));

        } catch (Exception ex) {
            log.error("Error updating experience with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating experience");
        }
    }

    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete experience", description = "Delete an experience (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(@PathVariable Long id) {
        try {
            boolean deleted = experienceService.deleteExperience(id);
            if (deleted) {
                log.info("Deleted experience with ID: {}", id);
                return ResponseUtil.success(null, "Experience deleted successfully");
            } else {
                return ResponseUtil.notFound("Experience with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting experience with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting experience");
        }
    }
}
