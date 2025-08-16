package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new link")
public class LinksCreateRequest {

    @NotBlank(message = "Link name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    @Schema(description = "Name of the link", example = "Github")
    private String name;

    @NotBlank(message = "Link title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    @Schema(description = "Title of the link", example = "Code Hosting")
    private String title;

    @NotBlank(message = "URL is required")
    @Size(max = 500, message = "URL must not exceed 500 characters")
    @Schema(description = "URL of the link", example = "https://github.com/hmonster013")
    private String url;

    @Size(max = 200, message = "Icon URL must not exceed 200 characters")
    @Schema(description = "URL of the icon", example = "github-icon.png")
    private String icon;
}
