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

    // Search by keyword in name, email, subject, or message using native query
    @Query(value = "SELECT * FROM contacts c WHERE " +
           "LOWER(c.full_name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.message) LIKE LOWER(CONCAT('%', :keyword, '%'))",
           nativeQuery = true)
    Page<Contact> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // Search with multiple filters using native query
    @Query(value = "SELECT * FROM contacts c WHERE " +
           "(:keyword IS NULL OR " +
           "LOWER(c.full_name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.message) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR c.status = :status) AND " +
           "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:fromDate IS NULL OR c.created_at >= :fromDate) AND " +
           "(:toDate IS NULL OR c.created_at <= :toDate)",
           nativeQuery = true)
    Page<Contact> findWithFilters(@Param("keyword") String keyword,
                                  @Param("status") String status,
                                  @Param("email") String email,
                                  @Param("fromDate") LocalDateTime fromDate,
                                  @Param("toDate") LocalDateTime toDate,
                                  Pageable pageable);

    // Find by date range
    Page<Contact> findByCreatedAtBetween(LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable);

    // Find by email containing
    Page<Contact> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    // Find by full name containing
    Page<Contact> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
}
