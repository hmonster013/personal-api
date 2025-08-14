package com.example.personalapi.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Request DTO for updating an existing contact")
public class ContactUpdateRequest {

    @Size(max = 100, message = "Full name must not exceed 100 characters")
    @Schema(description = "Full name of the contact", example = "John Doe")
    private String fullName;

    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    @Schema(description = "Email address", example = "john.doe@example.com")
    private String email;

    @Size(max = 500, message = "Subject must not exceed 500 characters")
    @Schema(description = "Subject of the contact", example = "Business Inquiry")
    private String subject;

    @Size(max = 1000, message = "Message must not exceed 1000 characters")
    @Schema(description = "Contact message", example = "I would like to discuss a potential collaboration...")
    private String message;

    @Size(max = 1000, message = "Admin notes must not exceed 1000 characters")
    @Schema(description = "Admin notes for internal use", example = "Follow up required")
    private String adminNotes;
}
