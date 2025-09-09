package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.dto.request.BlogCreateRequest;
import com.example.personalapi.dto.request.BlogUpdateRequest;
import com.example.personalapi.dto.response.BlogDto;
import com.example.personalapi.service.BlogService;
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
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.BLOGS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Blog", description = "Blog management endpoints")
public class BlogController {

    private final BlogService blogService;

    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all blogs with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<BlogDto>>> getBlogsList(
            @Parameter(description = "Keyword to search in blog content")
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
            Page<BlogDto> blogs = blogService.searchBlogs(kw, pageable);
            
            log.info("Retrieved blogs list - page: {}, size: {}, keyword: {}", page, size, kw);
            return ResponseUtil.success(blogs);
            
        } catch (Exception ex) {
            log.error("Error retrieving blogs list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving blogs");
        }
    }
    
    @GetMapping(ApiPaths.VIEW + "/{id}")
    @Operation(summary = "Get blog details by ID")
    public ResponseEntity<ApiResponse<BlogDto>> getBlogDetail(@PathVariable Long id) {
        try {
            log.info("Retrieving blog detail for ID: [{}]", id);
            
            return blogService.getBlogById(id)
                    .map(blog -> {
                        log.info("Successfully retrieved blog: [{}]", id);
                        return ResponseUtil.success(blog);
                    })
                    .orElse(ResponseUtil.notFound(MessageConstants.format("Blog ID [%s] not found", id)));
                    
        } catch (Exception ex) {
            log.error("Error retrieving blog detail for ID: [{}]", id, ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving blog details");
        }
    }
    
    @GetMapping(ApiPaths.SEARCH)
    @Operation(summary = "Search blogs by keyword and skills",
               description = "Search blogs with advanced filtering options")
    public ResponseEntity<ApiResponse<Page<BlogDto>>> searchBlogs(
            @Parameter(description = "Keyword to search in title, content, description")
            @RequestParam(required = false) String kw,
            
            @Parameter(description = "Skill names separated by comma (e.g., 'Python,Django,React')")
            @RequestParam(required = false) String skills,
            
            @Parameter(description = "Skill IDs separated by comma (e.g., '1,2,3')")
            @RequestParam(required = false) String skillIds,
            
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            log.info("Searching blogs with params - kw: '{}', skills: '{}', skillIds: '{}'", 
                    kw, skills, skillIds);
            
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
            
            // Parse skill IDs if provided
            List<Long> skillIdList = null;
            if (skillIds != null && !skillIds.trim().isEmpty()) {
                try {
                    skillIdList = List.of(skillIds.split(","))
                            .stream()
                            .map(String::trim)
                            .map(Long::parseLong)
                            .toList();
                } catch (NumberFormatException e) {
                    log.warn("Invalid skill IDs format: {}", skillIds);
                    return ResponseUtil.badRequest("Invalid skill IDs format");
                }
            }
            
            Page<BlogDto> blogs = blogService.searchBlogsAdvanced(kw, skills, skillIdList, pageable);
            
            log.info("Blog search completed - found {} results", blogs.getTotalElements());
            return ResponseUtil.success(blogs);
            
        } catch (Exception ex) {
            log.error("Error searching blogs", ex);
            return ResponseUtil.internalServerError("An error occurred while searching blogs");
        }
    }

    @PostMapping(value = ApiPaths.CREATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a new blog post", description = "Create a new blog post with optional cover image (Admin only)")
    public ResponseEntity<ApiResponse<BlogDto>> createBlog(
            @RequestPart("blog") @Valid BlogCreateRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        try {
            BlogDto createdBlog = blogService.createBlog(request, coverImage);
            log.info("Created new blog with ID: {} and title: {}", createdBlog.getId(), createdBlog.getTitle());
            return ResponseUtil.created(createdBlog, "Blog created successfully");

        } catch (IllegalArgumentException ex) {
            log.error("Invalid data for creating blog: {}", ex.getMessage());
            return ResponseUtil.badRequest("Invalid data: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Error creating blog", ex);
            return ResponseUtil.internalServerError("An error occurred while creating blog");
        }
    }

    @PutMapping(value = "/{id}" + ApiPaths.UPDATE, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update blog post", description = "Update an existing blog post with optional cover image (Admin only)")
    public ResponseEntity<ApiResponse<BlogDto>> updateBlog(
            @PathVariable Long id,
            @RequestPart("blog") @Valid BlogUpdateRequest request,
            @RequestPart(value = "coverImage", required = false) MultipartFile coverImage) {
        try {
            return blogService.updateBlog(id, request, coverImage)
                    .map(updatedBlog -> {
                        log.info("Updated blog with ID: {} and title: {}", id, updatedBlog.getTitle());
                        return ResponseUtil.success(updatedBlog, "Blog updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Blog with ID [" + id + "] not found"));

        } catch (IllegalArgumentException ex) {
            log.error("Invalid data for updating blog with ID {}: {}", id, ex.getMessage());
            return ResponseUtil.badRequest("Invalid data: " + ex.getMessage());
        } catch (Exception ex) {
            log.error("Error updating blog with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating blog");
        }
    }

    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete blog post", description = "Delete a blog post (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteBlog(@PathVariable Long id) {
        try {
            boolean deleted = blogService.deleteBlog(id);
            if (deleted) {
                log.info("Deleted blog with ID: {}", id);
                return ResponseUtil.success(null, "Blog deleted successfully");
            } else {
                return ResponseUtil.notFound("Blog with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting blog with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting blog");
        }
    }
}
