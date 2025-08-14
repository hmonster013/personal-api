package com.example.personalapi.repository;

import com.example.personalapi.entity.BaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Base repository interface that extends JpaRepository and JpaSpecificationExecutor
 * Provides common CRUD operations and specification support
 */
@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends 
        JpaRepository<T, Long>, 
        JpaSpecificationExecutor<T> {
}
