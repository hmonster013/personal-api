package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new link")
public class LinksCreateRequest {

    @NotBlank(message = "Link title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    @Schema(description = "Title of the link", example = "My GitHub Profile")
    private String title;

    @NotBlank(message = "URL is required")
    @Size(max = 500, message = "URL must not exceed 500 characters")
    @Schema(description = "URL of the link", example = "https://github.com/username")
    private String url;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Description of the link", example = "My personal GitHub repository with various projects")
    private String description;

    @Size(max = 50, message = "Category must not exceed 50 characters")
    @Schema(description = "Category of the link", example = "Social Media")
    private String category;

    @Size(max = 200, message = "Icon URL must not exceed 200 characters")
    @Schema(description = "URL of the icon", example = "https://github.com/favicon.ico")
    private String iconUrl;

    @Schema(description = "Display order", example = "1")
    private Integer displayOrder = 0;

    @Schema(description = "Whether the link is active", example = "true")
    private Boolean isActive = true;

    @Schema(description = "Whether to open link in new tab", example = "true")
    private Boolean openInNewTab = true;
}
