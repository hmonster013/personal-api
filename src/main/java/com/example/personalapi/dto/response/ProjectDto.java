package com.example.personalapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDto {
    private Long id;
    private String name;
    private String descriptions;
    private LinksDto linkGithub;
    private LinksDto linkWebsite;
    private List<SkillsDto> skills;
    private List<ProjectImageDto> images;
}
