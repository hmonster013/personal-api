package com.example.personalapi.service;

import com.example.personalapi.dto.request.BlogCreateRequest;
import com.example.personalapi.dto.request.BlogUpdateRequest;
import com.example.personalapi.dto.response.BlogDto;
import com.example.personalapi.dto.response.FileDto;
import com.example.personalapi.entity.Blog;
import com.example.personalapi.entity.File;
import com.example.personalapi.entity.Skills;
import com.example.personalapi.mapper.BlogMapper;
import com.example.personalapi.repository.BlogRepository;
import com.example.personalapi.repository.SkillsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlogService {
    
    private final BlogRepository blogRepository;
    private final BlogMapper blogMapper;
    private final FileService fileService;
    private final SkillsRepository skillsRepository;
    
    public Page<BlogDto> searchBlogs(String keyword, Pageable pageable) {
        Page<Blog> blogs;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            blogs = blogRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            blogs = blogRepository.findAll(pageable);
        }
        
        return blogs.map(blogMapper::toDto);
    }
    
    public Optional<BlogDto> getBlogById(Long id) {
        return blogRepository.findById(id)
                .map(blogMapper::toDto);
    }
    
    public Page<BlogDto> searchBlogsAdvanced(String keyword, String skills, List<Long> skillIds, Pageable pageable) {
        Page<Blog> blogs;
        
        // If no search parameters, return published blogs
        if ((keyword == null || keyword.trim().isEmpty()) && 
            (skills == null || skills.trim().isEmpty()) && 
            (skillIds == null || skillIds.isEmpty())) {
            blogs = blogRepository.findByStatus(Blog.Status.PUBLISHED, pageable);
        } else if (skillIds != null && !skillIds.isEmpty()) {
            // Search by skill IDs - blog must contain ALL provided skill IDs
            blogs = blogRepository.findBySkillIds(skillIds, skillIds.size(), pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            // Search by keyword
            blogs = blogRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            // Default to published blogs
            blogs = blogRepository.findByStatus(Blog.Status.PUBLISHED, pageable);
        }
        
        return blogs.map(blogMapper::toDto);
    }
    
    public Page<BlogDto> getBlogsByStatus(Blog.Status status, Pageable pageable) {
        Page<Blog> blogs = blogRepository.findByStatus(status, pageable);
        return blogs.map(blogMapper::toDto);
    }
    
    public Page<BlogDto> getBlogsBySkills(List<Long> skillIds, Pageable pageable) {
        Page<Blog> blogs = blogRepository.findBySkillIds(skillIds, skillIds.size(), pageable);
        return blogs.map(blogMapper::toDto);
    }
    
    public long countBlogsByStatus(Blog.Status status) {
        return blogRepository.countByStatus(status);
    }

    @Transactional
    public BlogDto createBlog(BlogCreateRequest request) {
        return createBlog(request, null);
    }

    @Transactional
    public BlogDto createBlog(BlogCreateRequest request, MultipartFile coverImage) {
        // Validate required fields
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Content is required");
        }

        Blog blog = new Blog();
        blog.setTitle(request.getTitle().trim());
        blog.setContent(request.getContent().trim());

        // Set description
        if (request.getDescription() != null && !request.getDescription().trim().isEmpty()) {
            blog.setDescription(request.getDescription().trim());
        }

        // Set status
        if (request.getStatus() != null) {
            blog.setStatus(request.getStatus());
        } else {
            blog.setStatus(Blog.Status.DRAFT); // Default status
        }

        // Handle skills
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            Set<Skills> skills = new HashSet<>();
            for (Long skillId : request.getSkillIds()) {
                skillsRepository.findById(skillId).ifPresent(skills::add);
            }
            blog.setSkills(skills);
            log.info("Associated {} skills with blog", skills.size());
        }

        // Handle cover image upload
        if (coverImage != null && !coverImage.isEmpty()) {
            try {
                FileDto uploadedFile = fileService.uploadFile(
                    coverImage,
                    File.FileType.BLOG,
                    File.ResourceType.IMAGE
                );

                File coverImgFile = new File();
                coverImgFile.setId(uploadedFile.getId());
                blog.setCoverImg(coverImgFile);

                log.info("Uploaded cover image for blog with file ID: {}", uploadedFile.getId());
            } catch (Exception e) {
                log.error("Failed to upload cover image for blog", e);
                throw new RuntimeException("Failed to upload cover image: " + e.getMessage());
            }
        }

        Blog savedBlog = blogRepository.save(blog);
        log.info("Created blog with ID: {} and title: {}", savedBlog.getId(), savedBlog.getTitle());
        return blogMapper.toDto(savedBlog);
    }

    @Transactional
    public Optional<BlogDto> updateBlog(Long id, BlogUpdateRequest request) {
        return updateBlog(id, request, null);
    }

    @Transactional
    public Optional<BlogDto> updateBlog(Long id, BlogUpdateRequest request, MultipartFile coverImage) {
        return blogRepository.findById(id)
                .map(blog -> {
                    boolean hasChanges = false;

                    // Update title
                    if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
                        blog.setTitle(request.getTitle().trim());
                        hasChanges = true;
                    }

                    // Update description
                    if (request.getDescription() != null) {
                        String description = request.getDescription().trim();
                        blog.setDescription(description.isEmpty() ? null : description);
                        hasChanges = true;
                    }

                    // Update content
                    if (request.getContent() != null && !request.getContent().trim().isEmpty()) {
                        blog.setContent(request.getContent().trim());
                        hasChanges = true;
                    }

                    // Update status
                    if (request.getStatus() != null) {
                        blog.setStatus(request.getStatus());
                        hasChanges = true;
                    }

                    // Update skills
                    if (request.getSkillIds() != null) {
                        Set<Skills> skills = new HashSet<>();
                        for (Long skillId : request.getSkillIds()) {
                            skillsRepository.findById(skillId).ifPresent(skills::add);
                        }
                        blog.setSkills(skills);
                        hasChanges = true;
                        log.info("Updated skills for blog ID: {} - {} skills associated", id, skills.size());
                    }

                    // Handle cover image update
                    if (coverImage != null && !coverImage.isEmpty()) {
                        try {
                            // Delete old cover image if exists
                            if (blog.getCoverImg() != null) {
                                fileService.deleteFile(blog.getCoverImg().getId());
                            }

                            // Upload new cover image
                            FileDto uploadedFile = fileService.uploadFile(
                                coverImage,
                                File.FileType.BLOG,
                                File.ResourceType.IMAGE
                            );

                            File coverImgFile = new File();
                            coverImgFile.setId(uploadedFile.getId());
                            blog.setCoverImg(coverImgFile);
                            hasChanges = true;

                            log.info("Updated cover image for blog ID: {} with file ID: {}", id, uploadedFile.getId());
                        } catch (Exception e) {
                            log.error("Failed to update cover image for blog ID: {}", id, e);
                            throw new RuntimeException("Failed to update cover image: " + e.getMessage());
                        }
                    }

                    if (!hasChanges) {
                        log.info("No changes detected for blog with ID: {}", id);
                    }

                    Blog savedBlog = blogRepository.save(blog);
                    log.info("Updated blog with ID: {} and title: {}", savedBlog.getId(), savedBlog.getTitle());
                    return blogMapper.toDto(savedBlog);
                });
    }

    @Transactional
    public boolean deleteBlog(Long id) {
        return blogRepository.findById(id)
                .map(blog -> {
                    // Delete cover image if exists
                    if (blog.getCoverImg() != null) {
                        try {
                            fileService.deleteFile(blog.getCoverImg().getId());
                            log.info("Deleted cover image for blog ID: {}", id);
                        } catch (Exception e) {
                            log.error("Failed to delete cover image for blog ID: {}", id, e);
                        }
                    }

                    // Delete the blog
                    blogRepository.deleteById(id);
                    log.info("Deleted blog with ID: {} and its associated cover image", id);
                    return true;
                })
                .orElse(false);
    }
}
