package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Request DTO for creating a new project")
public class ProjectCreateRequest {

    @NotBlank(message = "Project name is required")
    @Size(max = 100, message = "Project name must not exceed 100 characters")
    @Schema(description = "Name of the project", example = "E-commerce Platform")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Brief description of the project", example = "A full-stack e-commerce platform built with Spring Boot and React")
    private String description;

    @Schema(description = "Detailed content about the project")
    private String content;

    @Size(max = 500, message = "Technologies must not exceed 500 characters")
    @Schema(description = "Technologies used in the project", example = "Java, Spring Boot, React, PostgreSQL, Docker")
    private String technologies;

    @Size(max = 200, message = "GitHub URL must not exceed 200 characters")
    @Schema(description = "GitHub repository URL", example = "https://github.com/username/ecommerce-platform")
    private String githubUrl;

    @Size(max = 200, message = "Live URL must not exceed 200 characters")
    @Schema(description = "Live demo URL", example = "https://ecommerce-demo.example.com")
    private String liveUrl;

    @Size(max = 200, message = "Featured image URL must not exceed 200 characters")
    @Schema(description = "URL of the project featured image", example = "https://example.com/project-image.jpg")
    private String featuredImage;

    @Schema(description = "Start date of the project", example = "2023-01-15")
    private LocalDate startDate;

    @Schema(description = "End date of the project", example = "2023-06-30")
    private LocalDate endDate;

    @Size(max = 100, message = "Status must not exceed 100 characters")
    @Schema(description = "Current status of the project", example = "Completed")
    private String status;

    @Schema(description = "Display order", example = "1")
    private Integer displayOrder = 0;

    @Schema(description = "Whether the project is featured", example = "true")
    private Boolean isFeatured = false;

    @Schema(description = "Whether the project is visible", example = "true")
    private Boolean isVisible = true;
}
