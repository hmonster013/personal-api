package com.example.personalapi.mapper;

import com.example.personalapi.dto.response.ProjectDto;
import com.example.personalapi.entity.Project;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProjectMapper {
    
    private final LinksMapper linksMapper;
    private final SkillsMapper skillsMapper;
    private final ProjectImageMapper projectImageMapper;
    
    public ProjectDto toDto(Project project) {
        if (project == null) {
            return null;
        }
        
        return ProjectDto.builder()
                .id(project.getId())
                .name(project.getName())
                .descriptions(project.getDescriptions())
                .linkGithub(project.getLinkGithub() != null ? linksMapper.toDto(project.getLinkGithub()) : null)
                .linkWebsite(project.getLinkWebsite() != null ? linksMapper.toDto(project.getLinkWebsite()) : null)
                .skills(project.getSkills() != null ? 
                    project.getSkills().stream()
                        .map(skillsMapper::toDto)
                        .collect(Collectors.toList()) : null)
                .images(project.getImages() != null ? 
                    project.getImages().stream()
                        .map(projectImageMapper::toDto)
                        .collect(Collectors.toList()) : null)
                .build();
    }
}
