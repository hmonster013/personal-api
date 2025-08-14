package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Request DTO for creating a new experience")
public class ExperienceCreateRequest {

    @NotBlank(message = "Company name is required")
    @Size(max = 100, message = "Company name must not exceed 100 characters")
    @Schema(description = "Name of the company", example = "Tech Solutions Inc.")
    private String companyName;

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position must not exceed 100 characters")
    @Schema(description = "Job position/title", example = "Senior Software Developer")
    private String position;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    @Schema(description = "Job description and responsibilities", example = "Developed and maintained web applications using Spring Boot and React")
    private String description;

    @NotNull(message = "Start date is required")
    @Schema(description = "Start date of employment", example = "2022-01-15")
    private LocalDate startDate;

    @Schema(description = "End date of employment (null if current job)", example = "2023-12-31")
    private LocalDate endDate;

    @Size(max = 100, message = "Location must not exceed 100 characters")
    @Schema(description = "Work location", example = "San Francisco, CA")
    private String location;

    @Size(max = 500, message = "Technologies must not exceed 500 characters")
    @Schema(description = "Technologies used", example = "Java, Spring Boot, React, PostgreSQL")
    private String technologies;

    @Schema(description = "Whether this is the current job", example = "false")
    private Boolean isCurrent = false;

    @Schema(description = "Whether this experience is visible", example = "true")
    private Boolean isVisible = true;
}
