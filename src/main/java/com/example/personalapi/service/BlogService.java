package com.example.personalapi.service;

import com.example.personalapi.dto.request.BlogCreateRequest;
import com.example.personalapi.dto.request.BlogUpdateRequest;
import com.example.personalapi.dto.response.BlogDto;
import com.example.personalapi.entity.Blog;
import com.example.personalapi.mapper.BlogMapper;
import com.example.personalapi.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlogService {
    
    private final BlogRepository blogRepository;
    private final BlogMapper blogMapper;
    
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
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setContent(request.getContent());
        blog.setDescription(request.getSummary()); // Entity có field 'description'
        blog.setStatus(request.getIsPublished() ? Blog.Status.PUBLISHED : Blog.Status.DRAFT);

        Blog savedBlog = blogRepository.save(blog);
        log.info("Created blog with ID: {}", savedBlog.getId());
        return blogMapper.toDto(savedBlog);
    }

    @Transactional
    public Optional<BlogDto> updateBlog(Long id, BlogUpdateRequest request) {
        return blogRepository.findById(id)
                .map(blog -> {
                    if (request.getTitle() != null) {
                        blog.setTitle(request.getTitle());
                    }
                    if (request.getSummary() != null) {
                        blog.setDescription(request.getSummary()); // Entity có field 'description'
                    }
                    if (request.getContent() != null) {
                        blog.setContent(request.getContent());
                    }
                    if (request.getIsPublished() != null) {
                        blog.setStatus(request.getIsPublished() ? Blog.Status.PUBLISHED : Blog.Status.DRAFT);
                    }

                    Blog savedBlog = blogRepository.save(blog);
                    log.info("Updated blog with ID: {}", savedBlog.getId());
                    return blogMapper.toDto(savedBlog);
                });
    }

    @Transactional
    public boolean deleteBlog(Long id) {
        if (blogRepository.existsById(id)) {
            blogRepository.deleteById(id);
            log.info("Deleted blog with ID: {}", id);
            return true;
        }
        return false;
    }
}
