package com.example.personalapi.repository;

import com.example.personalapi.entity.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    
    Page<Contact> findByStatus(Contact.Status status, Pageable pageable);

    @Query("SELECT c FROM Contact c WHERE c.email = :email ORDER BY c.createdAt DESC")
    List<Contact> findByEmailOrderByCreatedAtDesc(@Param("email") String email);

    long countByStatus(Contact.Status status);

    // Simple method name queries that work reliably
    Page<Contact> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrSubjectContainingIgnoreCaseOrMessageContainingIgnoreCase(
            String fullName, String email, String subject, String message, Pageable pageable);

    // Find by date range
    Page<Contact> findByCreatedAtBetween(LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable);

    // Find by email containing
    Page<Contact> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    // Find by full name containing
    Page<Contact> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
}
