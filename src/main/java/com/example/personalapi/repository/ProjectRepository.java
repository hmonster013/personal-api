package com.example.personalapi.repository;

import com.example.personalapi.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    @Query("SELECT p FROM Project p WHERE p.name LIKE %:keyword% OR p.descriptions LIKE %:keyword%")
    Page<Project> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT p FROM Project p JOIN p.skills s WHERE s.id IN :skillIds")
    Page<Project> findBySkillIds(@Param("skillIds") List<Long> skillIds, Pageable pageable);
    
    @Query("SELECT p FROM Project p WHERE p.linkGithub IS NOT NULL")
    List<Project> findProjectsWithGithubLink();
    
    @Query("SELECT p FROM Project p WHERE p.linkWebsite IS NOT NULL")
    List<Project> findProjectsWithWebsiteLink();
}
