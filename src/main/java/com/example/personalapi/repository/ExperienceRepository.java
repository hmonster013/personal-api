package com.example.personalapi.repository;

import com.example.personalapi.entity.Experience;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExperienceRepository extends JpaRepository<Experience, Long> {
    
    @Query("SELECT e FROM Experience e ORDER BY e.joinDate DESC")
    List<Experience> findAllOrderByJoinDateDesc();
    
    @Query("SELECT e FROM Experience e WHERE e.companyName LIKE %:companyName%")
    List<Experience> findByCompanyNameContaining(String companyName);
    
    @Query("SELECT e FROM Experience e WHERE e.companyName LIKE %:keyword% OR e.jobTitle LIKE %:keyword%")
    Page<Experience> findByKeyword(String keyword, Pageable pageable);
}
