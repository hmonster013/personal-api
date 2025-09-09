package com.example.personalapi.controller;

import com.example.personalapi.dto.response.ProjectDto;
import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.ProjectCreateRequest;
import com.example.personalapi.dto.request.ProjectUpdateRequest;
import com.example.personalapi.service.ProjectService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.PROJECTS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project", description = "Project management endpoints")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all projects with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<ProjectDto>>> getProjectsList(
            @Parameter(description = "Keyword to search in project name or description")
            @RequestParam(required = false) String kw,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "5") int size,
            
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by("id").descending() : 
                       Sort.by("id").ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<ProjectDto> projects = projectService.searchProjects(kw, pageable);
            
            log.info("Retrieved projects list - page: {}, size: {}, keyword: {}", page, size, kw);
            return ResponseUtil.success(projects);
            
        } catch (Exception ex) {
            log.error("Error retrieving projects list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving projects");
        }
    }
    
    @GetMapping(ApiPaths.VIEW + "/{id}")
    @Operation(summary = "Get project details by ID")
    public ResponseEntity<ApiResponse<ProjectDto>> getProjectDetail(@PathVariable Long id) {
        try {
            log.info("Retrieving project detail for ID: [{}]", id);
            
            return projectService.getProjectById(id)
                    .map(project -> {
                        log.info("Successfully retrieved project: [{}]", id);
                        return ResponseUtil.success(project);
                    })
                    .orElse(ResponseUtil.notFound(MessageConstants.format("Project ID [%s] not found", id)));
                    
        } catch (Exception ex) {
            log.error("Error retrieving project detail for ID: [{}]", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving project details");
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get project by ID (alternative endpoint)")
    public ResponseEntity<ApiResponse<ProjectDto>> getProject(@PathVariable Long id) {
        try {
            return projectService.getProjectById(id)
                    .map(project -> {
                        log.info("Retrieved project with ID: {}", id);
                        return ResponseUtil.success(project);
                    })
                    .orElse(ResponseUtil.notFound("Project with ID [" + id + "] not found"));
                    
        } catch (Exception ex) {
            log.error("Error retrieving project with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving project");
        }
    }
    
    @GetMapping(ApiPaths.SEARCH)
    @Operation(summary = "Search projects by keyword")
    public ResponseEntity<ApiResponse<Page<ProjectDto>>> searchProjects(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProjectDto> projects = projectService.searchProjects(keyword, pageable);
        
        return ResponseUtil.success(projects);
    }
    
    @GetMapping("/by-skills")
    @Operation(summary = "Get projects by skill IDs")
    public ResponseEntity<ApiResponse<Page<ProjectDto>>> getProjectsBySkills(
            @RequestParam List<Long> skillIds,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProjectDto> projects = projectService.getProjectsBySkills(skillIds, pageable);
        
        return ResponseUtil.success(projects);
    }
    


    @PostMapping(value = ApiPaths.CREATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new project", description = "Create a new project with optional images (Admin only)")
    public ResponseEntity<ApiResponse<ProjectDto>> createProject(
            @RequestPart("project") @Valid ProjectCreateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        try {
            ProjectDto createdProject = projectService.createProject(request, images);
            log.info("Created new project with ID: {}", createdProject.getId());
            return ResponseUtil.created(createdProject, "Project created successfully");

        } catch (Exception ex) {
            log.error("Error creating project", ex);
            return ResponseUtil.internalServerError("An error occurred while creating project");
        }
    }



    @PutMapping(value = "/{id}" + ApiPaths.UPDATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update project", description = "Update an existing project with optional images (Admin only)")
    public ResponseEntity<ApiResponse<ProjectDto>> updateProject(
            @PathVariable Long id,
            @RequestPart("project") @Valid ProjectUpdateRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        try {
            return projectService.updateProject(id, request, images)
                    .map(updatedProject -> {
                        log.info("Updated project with ID: {}", id);
                        return ResponseUtil.success(updatedProject, "Project updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Project with ID [" + id + "] not found"));

        } catch (Exception ex) {
            log.error("Error updating project with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating project");
        }
    }



    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete project", description = "Delete a project (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long id) {
        try {
            boolean deleted = projectService.deleteProject(id);
            if (deleted) {
                log.info("Deleted project with ID: {}", id);
                return ResponseUtil.success(null, "Project deleted successfully");
            } else {
                return ResponseUtil.notFound("Project with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting project with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting project");
        }
    }


}
