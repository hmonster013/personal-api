package com.example.personalapi.repository;

import com.example.personalapi.entity.Role;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends BaseRepository<Role> {
    
    Optional<Role> findByName(String name);
    
    boolean existsByName(String name);
}
