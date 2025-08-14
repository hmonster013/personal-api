package com.example.personalapi.dto.response;

import com.example.personalapi.entity.Contact;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactDto {
    private Long id;
    private String fullName;
    private String email;
    private String subject;
    private String message;
    private Contact.Status status;
    private LocalDateTime createdAt;
}
