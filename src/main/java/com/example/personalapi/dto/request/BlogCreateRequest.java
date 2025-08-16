package com.example.personalapi.dto.request;

import com.example.personalapi.entity.Blog;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Request DTO for creating a new blog post")
public class BlogCreateRequest {

    @NotBlank(message = "Blog title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Schema(description = "Title of the blog post", example = "Getting Started with Spring Boot")
    private String title;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Brief description of the blog post", example = "A comprehensive guide to building REST APIs with Spring Boot")
    private String description;

    @NotBlank(message = "Blog content is required")
    @Schema(description = "Full content of the blog post")
    private String content;

    @Schema(description = "List of skill IDs associated with this blog post", example = "[1, 2, 3]")
    private List<Long> skillIds;

    @Schema(description = "Status of the blog post", example = "DRAFT")
    private Blog.Status status = Blog.Status.DRAFT;
}
