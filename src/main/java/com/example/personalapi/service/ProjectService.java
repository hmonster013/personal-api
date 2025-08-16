package com.example.personalapi.service;

import com.example.personalapi.dto.request.ProjectCreateRequest;
import com.example.personalapi.dto.request.ProjectUpdateRequest;
import com.example.personalapi.dto.response.ProjectDto;
import com.example.personalapi.entity.Links;
import com.example.personalapi.entity.Project;
import com.example.personalapi.entity.ProjectImage;
import com.example.personalapi.mapper.ProjectMapper;
import com.example.personalapi.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final ProjectImageService projectImageService;
    
    public Page<ProjectDto> getAllProjects(Pageable pageable) {
        Page<Project> projects = projectRepository.findAll(pageable);
        return projects.map(projectMapper::toDto);
    }
    
    public Optional<ProjectDto> getProjectById(Long id) {
        return projectRepository.findById(id)
                .map(projectMapper::toDto);
    }
    
    public Page<ProjectDto> searchProjects(String keyword, Pageable pageable) {
        Page<Project> projects;
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            projects = projectRepository.findByKeyword(keyword.trim(), pageable);
        } else {
            projects = projectRepository.findAll(pageable);
        }
        
        return projects.map(projectMapper::toDto);
    }
    
    public Page<ProjectDto> getProjectsBySkills(List<Long> skillIds, Pageable pageable) {
        Page<Project> projects = projectRepository.findBySkillIds(skillIds, pageable);
        return projects.map(projectMapper::toDto);
    }
    
    public List<ProjectDto> getProjectsWithGithub() {
        List<Project> projects = projectRepository.findProjectsWithGithubLink();
        return projects.stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }
    
    public List<ProjectDto> getProjectsWithWebsite() {
        List<Project> projects = projectRepository.findProjectsWithWebsiteLink();
        return projects.stream()
                .map(projectMapper::toDto)
                .collect(Collectors.toList());
    }



    @Transactional
    public ProjectDto createProject(ProjectCreateRequest request, List<MultipartFile> imageFiles) {
        Project project = new Project();
        project.setName(request.getName());
        project.setDescriptions(request.getDescription()); // Entity có field 'descriptions'

        // Tạo Links cho GitHub nếu có
        if (request.getGithubUrl() != null) {
            Links githubLink = new Links();
            githubLink.setName("GitHub");
            githubLink.setTitle("GitHub Repository");
            githubLink.setUrl(request.getGithubUrl());
            project.setLinkGithub(githubLink);
        }

        // Tạo Links cho Website nếu có
        if (request.getLiveUrl() != null) {
            Links websiteLink = new Links();
            websiteLink.setName("Website");
            websiteLink.setTitle("Live Demo");
            websiteLink.setUrl(request.getLiveUrl());
            project.setLinkWebsite(websiteLink);
        }

        Project savedProject = projectRepository.save(project);
        log.info("Created project with ID: {}", savedProject.getId());

        // Upload images if provided
        if (imageFiles != null && !imageFiles.isEmpty()) {
            List<ProjectImage> projectImages = projectImageService.uploadProjectImages(savedProject, imageFiles);
            savedProject.setImages(projectImages);
            log.info("Uploaded {} images for project ID: {}", projectImages.size(), savedProject.getId());
        }

        return projectMapper.toDto(savedProject);
    }



    @Transactional
    public Optional<ProjectDto> updateProject(Long id, ProjectUpdateRequest request, List<MultipartFile> imageFiles) {
        return projectRepository.findById(id)
                .map(project -> {
                    if (request.getName() != null) {
                        project.setName(request.getName());
                    }
                    if (request.getDescription() != null) {
                        project.setDescriptions(request.getDescription()); // Entity có field 'descriptions'
                    }

                    // Update GitHub link
                    if (request.getGithubUrl() != null) {
                        if (project.getLinkGithub() == null) {
                            Links githubLink = new Links();
                            githubLink.setName("GitHub");
                            githubLink.setTitle("GitHub Repository");
                            project.setLinkGithub(githubLink);
                        }
                        project.getLinkGithub().setUrl(request.getGithubUrl());
                    }

                    // Update Website link
                    if (request.getLiveUrl() != null) {
                        if (project.getLinkWebsite() == null) {
                            Links websiteLink = new Links();
                            websiteLink.setName("Website");
                            websiteLink.setTitle("Live Demo");
                            project.setLinkWebsite(websiteLink);
                        }
                        project.getLinkWebsite().setUrl(request.getLiveUrl());
                    }

                    Project savedProject = projectRepository.save(project);
                    log.info("Updated project with ID: {}", savedProject.getId());

                    // Update images if provided
                    if (imageFiles != null && !imageFiles.isEmpty()) {
                        List<ProjectImage> projectImages = projectImageService.updateProjectImages(savedProject, imageFiles);
                        savedProject.setImages(projectImages);
                        log.info("Updated {} images for project ID: {}", projectImages.size(), savedProject.getId());
                    }

                    return projectMapper.toDto(savedProject);
                });
    }

    @Transactional
    public boolean deleteProject(Long id) {
        return projectRepository.findById(id)
                .map(project -> {
                    // Delete associated images first
                    projectImageService.deleteProjectImages(project);

                    // Delete the project
                    projectRepository.deleteById(id);
                    log.info("Deleted project with ID: {} and its associated images", id);
                    return true;
                })
                .orElse(false);
    }


}
