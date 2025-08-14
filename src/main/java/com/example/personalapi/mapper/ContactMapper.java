package com.example.personalapi.mapper;

import com.example.personalapi.dto.request.ContactCreateRequest;
import com.example.personalapi.dto.response.ContactDto;
import com.example.personalapi.entity.Contact;
import org.springframework.stereotype.Component;

@Component
public class ContactMapper {
    
    public ContactDto toDto(Contact contact) {
        if (contact == null) {
            return null;
        }
        
        return ContactDto.builder()
                .id(contact.getId())
                .fullName(contact.getFullName())
                .email(contact.getEmail())
                .subject(contact.getSubject())
                .message(contact.getMessage())
                .status(contact.getStatus())
                .createdAt(contact.getCreatedAt())
                .build();
    }
    
    public Contact toEntity(ContactCreateRequest request) {
        if (request == null) {
            return null;
        }
        
        Contact contact = new Contact();
        contact.setFullName(request.getFullName());
        contact.setEmail(request.getEmail());
        contact.setSubject(request.getSubject());
        contact.setMessage(request.getMessage());
        contact.setStatus(Contact.Status.NEW);
        return contact;
    }
}
