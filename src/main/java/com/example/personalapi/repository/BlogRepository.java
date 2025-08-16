package com.example.personalapi.repository;

import com.example.personalapi.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    
    Page<Blog> findByStatus(Blog.Status status, Pageable pageable);
    
    @Query("SELECT b FROM Blog b WHERE b.title LIKE %:keyword% OR b.description LIKE %:keyword% OR b.content LIKE %:keyword%")
    Page<Blog> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT DISTINCT b FROM Blog b JOIN b.skills s WHERE s.id IN :skillIds " +
           "GROUP BY b.id HAVING COUNT(DISTINCT s.id) = :skillCount")
    Page<Blog> findBySkillIds(@Param("skillIds") List<Long> skillIds, @Param("skillCount") long skillCount, Pageable pageable);
    
    long countByStatus(Blog.Status status);
}
