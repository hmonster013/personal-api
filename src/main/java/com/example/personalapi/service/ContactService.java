package com.example.personalapi.service;

import com.example.personalapi.dto.request.ContactCreateRequest;
import com.example.personalapi.dto.request.ContactUpdateRequest;
import com.example.personalapi.dto.response.ContactDto;
import com.example.personalapi.entity.Contact;
import com.example.personalapi.mapper.ContactMapper;
import com.example.personalapi.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContactService {
    
    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;
    
    public ContactDto createContact(ContactCreateRequest request, HttpServletRequest httpRequest) {
        Contact contact = contactMapper.toEntity(request);
        
        // Set IP address and User Agent like Django serializer
        contact.setIpAddress(getClientIp(httpRequest));
        contact.setUserAgent(httpRequest.getHeader("User-Agent"));
        
        Contact saved = contactRepository.save(contact);
        log.info("Contact created: {} from IP: {}", saved.getEmail(), saved.getIpAddress());
        
        return contactMapper.toDto(saved);
    }
    
    public Page<ContactDto> getAllContacts(Pageable pageable) {
        Page<Contact> contacts = contactRepository.findAll(pageable);
        return contacts.map(contactMapper::toDto);
    }

    public Page<ContactDto> searchContacts(String keyword, Contact.Status status, String email,
                                          LocalDate fromDate, LocalDate toDate, Pageable pageable) {

        // Convert LocalDate to LocalDateTime for database query
        LocalDateTime fromDateTime = fromDate != null ? fromDate.atStartOfDay() : null;
        LocalDateTime toDateTime = toDate != null ? toDate.atTime(LocalTime.MAX) : null;

        Page<Contact> contacts;

        // If no filters provided, return all contacts
        if ((keyword == null || keyword.trim().isEmpty()) &&
            status == null &&
            (email == null || email.trim().isEmpty()) &&
            fromDate == null &&
            toDate == null) {
            contacts = contactRepository.findAll(pageable);
        } else {
            // Use the comprehensive filter query
            contacts = contactRepository.findWithFilters(
                keyword != null && !keyword.trim().isEmpty() ? keyword.trim() : null,
                status != null ? status.name() : null,
                email != null && !email.trim().isEmpty() ? email.trim() : null,
                fromDateTime,
                toDateTime,
                pageable
            );
        }

        return contacts.map(contactMapper::toDto);
    }

    public Page<ContactDto> getContactsByStatus(Contact.Status status, Pageable pageable) {
        Page<Contact> contacts = contactRepository.findByStatus(status, pageable);
        return contacts.map(contactMapper::toDto);
    }

    public Page<ContactDto> searchContactsByKeyword(String keyword, Pageable pageable) {
        Page<Contact> contacts = contactRepository.findByKeyword(keyword, pageable);
        return contacts.map(contactMapper::toDto);
    }
    
    public Optional<ContactDto> getContactById(Long id) {
        return contactRepository.findById(id)
                .map(contactMapper::toDto);
    }
    
    public ContactDto updateContactStatus(Long id, Contact.Status status) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        
        contact.setStatus(status);
        Contact updated = contactRepository.save(contact);
        
        return contactMapper.toDto(updated);
    }
    
    private String getClientIp(HttpServletRequest request) {
        // Same logic as Django get_client_ip method
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    @Transactional
    public Optional<ContactDto> updateContact(Long id, ContactUpdateRequest request) {
        return contactRepository.findById(id)
                .map(contact -> {
                    if (request.getFullName() != null) {
                        contact.setFullName(request.getFullName());
                    }
                    if (request.getEmail() != null) {
                        contact.setEmail(request.getEmail());
                    }
                    if (request.getSubject() != null) {
                        contact.setSubject(request.getSubject());
                    }
                    if (request.getMessage() != null) {
                        contact.setMessage(request.getMessage());
                    }
                    if (request.getAdminNotes() != null) {
                        contact.setAdminNotes(request.getAdminNotes());
                    }

                    Contact savedContact = contactRepository.save(contact);
                    log.info("Updated contact with ID: {}", savedContact.getId());
                    return contactMapper.toDto(savedContact);
                });
    }

    @Transactional
    public boolean deleteContact(Long id) {
        if (contactRepository.existsById(id)) {
            contactRepository.deleteById(id);
            log.info("Deleted contact with ID: {}", id);
            return true;
        }
        return false;
    }
}
