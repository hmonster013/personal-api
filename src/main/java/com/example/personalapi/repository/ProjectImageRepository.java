package com.example.personalapi.repository;

import com.example.personalapi.entity.Project;
import com.example.personalapi.entity.ProjectImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectImageRepository extends JpaRepository<ProjectImage, Long> {
    
    List<ProjectImage> findByProject(Project project);
    
    List<ProjectImage> findByProjectId(Long projectId);
    
    void deleteByProject(Project project);
    
    void deleteByProjectId(Long projectId);
}
