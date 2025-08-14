package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for creating a new skill")
public class SkillCreateRequest {

    @NotBlank(message = "Skill name is required")
    @Size(max = 100, message = "Skill name must not exceed 100 characters")
    @Schema(description = "Name of the skill", example = "Java Programming")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Schema(description = "Description of the skill", example = "Object-oriented programming language")
    private String description;

    @NotNull(message = "Proficiency level is required")
    @Schema(description = "Proficiency level (1-5)", example = "4", minimum = "1", maximum = "5")
    private Integer proficiencyLevel;

    @Size(max = 50, message = "Category must not exceed 50 characters")
    @Schema(description = "Skill category", example = "Programming Language")
    private String category;

    @Schema(description = "Whether the skill is currently active", example = "true")
    private Boolean isActive = true;
}
