package com.example.personalapi.service.impl;

import com.example.personalapi.entity.BaseEntity;
import com.example.personalapi.repository.BaseRepository;
import com.example.personalapi.service.BaseService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

/**
 * Base service implementation that provides common CRUD operations
 * All service implementations should extend this class
 */
public abstract class BaseServiceImpl<T extends BaseEntity> implements BaseService<T> {
    
    protected final BaseRepository<T> repository;
    
    protected BaseServiceImpl(BaseRepository<T> repository) {
        this.repository = repository;
    }
    
    @Override
    public T save(T entity) {
        return repository.save(entity);
    }
    
    @Override
    public List<T> saveAll(List<T> entities) {
        return repository.saveAll(entities);
    }
    
    @Override
    public Optional<T> findById(Long id) {
        return repository.findById(id);
    }
    
    @Override
    public List<T> findAll() {
        return repository.findAll();
    }
    
    @Override
    public Page<T> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }
    
    @Override
    public List<T> findAll(Specification<T> spec) {
        return repository.findAll(spec);
    }
    
    @Override
    public Page<T> findAll(Specification<T> spec, Pageable pageable) {
        return repository.findAll(spec, pageable);
    }
    
    @Override
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
    
    @Override
    public long count() {
        return repository.count();
    }
    
    @Override
    public long count(Specification<T> spec) {
        return repository.count(spec);
    }
    
    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
    
    @Override
    public void delete(T entity) {
        repository.delete(entity);
    }
    
    @Override
    public void deleteAll(List<T> entities) {
        repository.deleteAll(entities);
    }
    
    @Override
    public void deleteAll() {
        repository.deleteAll();
    }
}
