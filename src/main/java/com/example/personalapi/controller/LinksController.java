package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.LinksCreateRequest;
import com.example.personalapi.dto.request.LinksUpdateRequest;
import com.example.personalapi.dto.response.LinksDto;
import com.example.personalapi.service.LinksService;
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
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.LINKS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Links", description = "Links management endpoints")
public class LinksController {

    private final LinksService linksService;

    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all links with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<LinksDto>>> getLinksList(
            @Parameter(description = "Keyword to search in link name")
            @RequestParam(required = false) String kw,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "1") int size,
            
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                       Sort.by("id").descending() : 
                       Sort.by("id").ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<LinksDto> links = linksService.searchLinks(kw, pageable);
            
            log.info("Retrieved links list - page: {}, size: {}, keyword: {}", page, size, kw);
            return ResponseUtil.success(links);
            
        } catch (Exception ex) {
            log.error("Error retrieving links list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving links");
        }
    }
    
    @GetMapping(ApiPaths.VIEW + "/{name}")
    @Operation(summary = "Get link details by name")
    public ResponseEntity<ApiResponse<LinksDto>> getLinkDetail(@PathVariable String name) {
        try {
            log.info("Retrieving link detail for name: [{}]", name);
            
            return linksService.getLinkByName(name)
                    .map(link -> {
                        log.info("Successfully retrieved link: [{}]", name);
                        return ResponseUtil.success(link);
                    })
                    .orElse(ResponseUtil.notFound("Link with name [" + name + "] not found"));
                    
        } catch (Exception ex) {
            log.error("Error retrieving link detail for name: [{}]", name, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving link details");
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get link by ID")
    public ResponseEntity<ApiResponse<LinksDto>> getLink(@PathVariable Long id) {
        try {
            return linksService.getLinkById(id)
                    .map(link -> {
                        log.info("Retrieved link with ID: {}", id);
                        return ResponseUtil.success(link);
                    })
                    .orElse(ResponseUtil.notFound("Link with ID [" + id + "] not found"));
                    
        } catch (Exception ex) {
            log.error("Error retrieving link with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving link");
        }
    }

    @PostMapping(ApiPaths.CREATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new link", description = "Create a new link (Admin only)")
    public ResponseEntity<ApiResponse<LinksDto>> createLink(@Valid @RequestBody LinksCreateRequest request) {
        try {
            LinksDto createdLink = linksService.createLink(request);
            log.info("Created new link with ID: {} and title: {}", createdLink.getId(), createdLink.getTitle());
            return ResponseUtil.created(createdLink, "Link created successfully");

        } catch (IllegalArgumentException ex) {
            log.error("Invalid data for creating link: {}", ex.getMessage());
            return ResponseUtil.badRequest("Invalid data: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Error creating link", ex);
            return ResponseUtil.internalServerError("An error occurred while creating link");
        }
    }

    @PutMapping("/{id}" + ApiPaths.UPDATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update link", description = "Update an existing link (Admin only)")
    public ResponseEntity<ApiResponse<LinksDto>> updateLink(
            @PathVariable Long id,
            @Valid @RequestBody LinksUpdateRequest request) {
        try {
            return linksService.updateLink(id, request)
                    .map(updatedLink -> {
                        log.info("Updated link with ID: {} and title: {}", id, updatedLink.getTitle());
                        return ResponseUtil.success(updatedLink, "Link updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Link with ID [" + id + "] not found"));

        } catch (IllegalArgumentException ex) {
            log.error("Invalid data for updating link with ID {}: {}", id, ex.getMessage());
            return ResponseUtil.badRequest("Invalid data: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Error updating link with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating link");
        }
    }

    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete link", description = "Delete a link (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteLink(@PathVariable Long id) {
        try {
            boolean deleted = linksService.deleteLink(id);
            if (deleted) {
                log.info("Deleted link with ID: {}", id);
                return ResponseUtil.success(null, "Link deleted successfully");
            } else {
                return ResponseUtil.notFound("Link with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting link with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting link");
        }
    }
}
