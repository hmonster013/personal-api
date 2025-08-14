package com.example.personalapi.controller;

import com.example.personalapi.dto.response.ProjectDto;
import com.example.personalapi.dto.BaseResponse;
import com.example.personalapi.dto.request.ProjectCreateRequest;
import com.example.personalapi.dto.request.ProjectUpdateRequest;
import com.example.personalapi.service.ProjectService;
import com.example.personalapi.utils.MessageConstants;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.URI;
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

import java.util.List;

@RestController
@RequestMapping(URI.API + URI.V1 + URI.PROJECTS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Project", description = "Project management endpoints")
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping(URI.LIST)
    @Operation(summary = "Get all projects with pagination and filtering")
    public ResponseEntity<BaseResponse<Page<ProjectDto>>> getProjectsList(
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
    
    @GetMapping(URI.VIEW + "/{id}")
    @Operation(summary = "Get project details by ID")
    public ResponseEntity<BaseResponse<ProjectDto>> getProjectDetail(@PathVariable Long id) {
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
    public ResponseEntity<BaseResponse<ProjectDto>> getProject(@PathVariable Long id) {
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
    
    @GetMapping(URI.SEARCH)
    @Operation(summary = "Search projects by keyword")
    public ResponseEntity<BaseResponse<Page<ProjectDto>>> searchProjects(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProjectDto> projects = projectService.searchProjects(keyword, pageable);
        
        return ResponseUtil.success(projects);
    }
    
    @GetMapping("/by-skills")
    @Operation(summary = "Get projects by skill IDs")
    public ResponseEntity<BaseResponse<Page<ProjectDto>>> getProjectsBySkills(
            @RequestParam List<Long> skillIds,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ProjectDto> projects = projectService.getProjectsBySkills(skillIds, pageable);
        
        return ResponseUtil.success(projects);
    }
    
    @GetMapping("/with-github")
    @Operation(summary = "Get projects with GitHub links")
    public ResponseEntity<BaseResponse<List<ProjectDto>>> getProjectsWithGithub() {
        List<ProjectDto> projects = projectService.getProjectsWithGithub();
        return ResponseUtil.success(projects);
    }
    
    @GetMapping("/with-website")
    @Operation(summary = "Get projects with website links")
    public ResponseEntity<BaseResponse<List<ProjectDto>>> getProjectsWithWebsite() {
        List<ProjectDto> projects = projectService.getProjectsWithWebsite();
        return ResponseUtil.success(projects);
    }

    @PostMapping(URI.CREATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new project", description = "Create a new project (Admin only)")
    public ResponseEntity<BaseResponse<ProjectDto>> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        try {
            ProjectDto createdProject = projectService.createProject(request);
            log.info("Created new project with ID: {}", createdProject.getId());
            return ResponseUtil.created(createdProject, "Project created successfully");

        } catch (Exception ex) {
            log.error("Error creating project", ex);
            return ResponseUtil.internalServerError("An error occurred while creating project");
        }
    }

    @PutMapping("/{id}" + URI.UPDATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update project", description = "Update an existing project (Admin only)")
    public ResponseEntity<BaseResponse<ProjectDto>> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectUpdateRequest request) {
        try {
            return projectService.updateProject(id, request)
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

    @DeleteMapping("/{id}" + URI.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete project", description = "Delete a project (Admin only)")
    public ResponseEntity<BaseResponse<Void>> deleteProject(@PathVariable Long id) {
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
