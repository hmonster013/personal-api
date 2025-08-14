package com.example.personalapi.repository;

import com.example.personalapi.entity.Skills;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillsRepository extends JpaRepository<Skills, Long> {
    
    Optional<Skills> findByName(String name);
    
    @Query("SELECT s FROM Skills s ORDER BY s.name ASC")
    List<Skills> findAllOrderByName();
    
    @Query("SELECT s FROM Skills s WHERE s.name LIKE %:keyword%")
    List<Skills> findByNameContaining(String keyword);
    
    @Query("SELECT s FROM Skills s WHERE s.name LIKE %:keyword%")
    Page<Skills> findByNameContaining(String keyword, Pageable pageable);
}
