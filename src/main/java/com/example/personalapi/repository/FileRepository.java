package com.example.personalapi.repository;

import com.example.personalapi.entity.File;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<File, Long> {
    
    Optional<File> findByPublicId(String publicId);
    
    List<File> findByFileType(File.FileType fileType);
    
    List<File> findByResourceType(File.ResourceType resourceType);
    
    @Query("SELECT f FROM File f WHERE f.fileType = :fileType AND f.resourceType = :resourceType")
    List<File> findByFileTypeAndResourceType(@Param("fileType") File.FileType fileType, 
                                           @Param("resourceType") File.ResourceType resourceType);
    
    boolean existsByPublicId(String publicId);
    
    void deleteByPublicId(String publicId);
}
