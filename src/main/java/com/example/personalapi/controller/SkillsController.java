package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.SkillCreateRequest;
import com.example.personalapi.dto.request.SkillUpdateRequest;
import com.example.personalapi.dto.response.SkillsDto;
import com.example.personalapi.service.SkillsService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.SKILLS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Skills", description = "Skills management endpoints")
public class SkillsController {

    private final SkillsService skillsService;

    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all skills with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<SkillsDto>>> getSkillsList(
            @Parameter(description = "Keyword to search in skill name")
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
            Page<SkillsDto> skills = skillsService.searchSkills(kw, pageable);
            
            log.info("Retrieved skills list - page: {}, size: {}, keyword: {}", page, size, kw);
            return ResponseUtil.success(skills);
            
        } catch (Exception ex) {
            log.error("Error retrieving skills list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving skills");
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get skill by ID")
    public ResponseEntity<ApiResponse<SkillsDto>> getSkill(@PathVariable Long id) {
        try {
            return skillsService.getSkillById(id)
                    .map(skill -> {
                        log.info("Retrieved skill with ID: {}", id);
                        return ResponseUtil.success(skill);
                    })
                    .orElse(ResponseUtil.notFound("Skill with ID [" + id + "] not found"));

        } catch (Exception ex) {
            log.error("Error retrieving skill with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving skill");
        }
    }

    @PostMapping(ApiPaths.CREATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new skill", description = "Create a new skill (Admin only)")
    public ResponseEntity<ApiResponse<SkillsDto>> createSkill(@Valid @RequestBody SkillCreateRequest request) {
        try {
            SkillsDto createdSkill = skillsService.createSkill(request);
            log.info("Created new skill with ID: {}", createdSkill.getId());
            return ResponseUtil.created(createdSkill, "Skill created successfully");

        } catch (Exception ex) {
            log.error("Error creating skill", ex);
            return ResponseUtil.internalServerError("An error occurred while creating skill");
        }
    }

    @PutMapping("/{id}" + ApiPaths.UPDATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update skill", description = "Update an existing skill (Admin only)")
    public ResponseEntity<ApiResponse<SkillsDto>> updateSkill(
            @PathVariable Long id,
            @Valid @RequestBody SkillUpdateRequest request) {
        try {
            return skillsService.updateSkill(id, request)
                    .map(updatedSkill -> {
                        log.info("Updated skill with ID: {}", id);
                        return ResponseUtil.success(updatedSkill, "Skill updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Skill with ID [" + id + "] not found"));

        } catch (Exception ex) {
            log.error("Error updating skill with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating skill");
        }
    }

    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete skill", description = "Delete a skill (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(@PathVariable Long id) {
        try {
            boolean deleted = skillsService.deleteSkill(id);
            if (deleted) {
                log.info("Deleted skill with ID: {}", id);
                return ResponseUtil.success(null, "Skill deleted successfully");
            } else {
                return ResponseUtil.notFound("Skill with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting skill with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting skill");
        }
    }
}
