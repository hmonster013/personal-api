package com.example.personalapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExperienceDto {
    private Long id;
    private FileDto companyImg;
    private String companyName;
    private String jobTitle;
    private String description;
    private String workingPeriod;
    private LocalDate joinDate;
    private LocalDate leaveDate;
}
