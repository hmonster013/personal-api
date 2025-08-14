package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new blog post")
public class BlogCreateRequest {

    @NotBlank(message = "Blog title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    @Schema(description = "Title of the blog post", example = "Getting Started with Spring Boot")
    private String title;

    @Size(max = 500, message = "Summary must not exceed 500 characters")
    @Schema(description = "Brief summary of the blog post", example = "A comprehensive guide to building REST APIs with Spring Boot")
    private String summary;

    @NotBlank(message = "Blog content is required")
    @Schema(description = "Full content of the blog post")
    private String content;

    @Size(max = 100, message = "Category must not exceed 100 characters")
    @Schema(description = "Blog category", example = "Technology")
    private String category;

    @Size(max = 500, message = "Tags must not exceed 500 characters")
    @Schema(description = "Comma-separated tags", example = "spring-boot,java,rest-api")
    private String tags;

    @Size(max = 200, message = "Featured image URL must not exceed 200 characters")
    @Schema(description = "URL of the featured image", example = "https://example.com/image.jpg")
    private String featuredImage;

    @Schema(description = "Whether the blog post is published", example = "true")
    private Boolean isPublished = false;
}
