package com.example.personalapi.service;

import com.example.personalapi.entity.BaseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

/**
 * Base service interface that provides common CRUD operations
 * All service interfaces should extend this interface
 */
public interface BaseService<T extends BaseEntity> {
    
    /**
     * Save an entity
     */
    T save(T entity);
    
    /**
     * Save multiple entities
     */
    List<T> saveAll(List<T> entities);
    
    /**
     * Find entity by ID
     */
    Optional<T> findById(Long id);
    
    /**
     * Find all entities
     */
    List<T> findAll();
    
    /**
     * Find all entities with pagination
     */
    Page<T> findAll(Pageable pageable);
    
    /**
     * Find entities by specification
     */
    List<T> findAll(Specification<T> spec);
    
    /**
     * Find entities by specification with pagination
     */
    Page<T> findAll(Specification<T> spec, Pageable pageable);
    
    /**
     * Check if entity exists by ID
     */
    boolean existsById(Long id);
    
    /**
     * Count all entities
     */
    long count();
    
    /**
     * Count entities by specification
     */
    long count(Specification<T> spec);
    
    /**
     * Delete entity by ID
     */
    void deleteById(Long id);
    
    /**
     * Delete entity
     */
    void delete(T entity);
    
    /**
     * Delete multiple entities
     */
    void deleteAll(List<T> entities);
    
    /**
     * Delete all entities
     */
    void deleteAll();
}
