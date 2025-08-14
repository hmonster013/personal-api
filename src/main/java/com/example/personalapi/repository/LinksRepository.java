package com.example.personalapi.repository;

import com.example.personalapi.entity.Links;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LinksRepository extends JpaRepository<Links, Long> {
    
    Optional<Links> findByName(String name);
    
    @Query("SELECT l FROM Links l WHERE l.url IS NOT NULL AND l.url != ''")
    List<Links> findAllWithValidUrl();
    
    @Query("SELECT l FROM Links l WHERE l.name LIKE %:keyword% OR l.title LIKE %:keyword%")
    List<Links> findByKeyword(String keyword);
    
    @Query("SELECT l FROM Links l WHERE l.name LIKE %:keyword% OR l.title LIKE %:keyword%")
    Page<Links> findByKeyword(String keyword, Pageable pageable);
}
