package com.example.personalapi.controller;

import com.example.personalapi.dto.request.ContactCreateRequest;
import com.example.personalapi.dto.request.ContactUpdateRequest;
import com.example.personalapi.dto.response.ContactDto;
import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.entity.Contact;
import com.example.personalapi.service.ContactService;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.CONTACTS)
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Contact", description = "Contact management endpoints")
public class ContactController {

    private final ContactService contactService;

    @PostMapping(ApiPaths.CREATE)
    @Operation(summary = "Create a new contact")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createContact(
            @Valid @RequestBody ContactCreateRequest request,
            BindingResult bindingResult,
            HttpServletRequest httpRequest) {
        
        log.info("Creating new contact");
        
        try {
            // Check validation errors
            if (bindingResult.hasErrors()) {
                log.error("Validation errors: {}", bindingResult.getAllErrors());
                
                Map<String, Object> errors = new HashMap<>();
                bindingResult.getFieldErrors().forEach(error -> 
                    errors.put(error.getField(), error.getDefaultMessage())
                );
                
                return ResponseEntity.badRequest()
                        .body(ApiResponse.<Map<String, Object>>builder()
                                .success(false)
                                .message("Invalid data")
                                .errors(errors)
                                .build());
            }
            
            ContactDto contact = contactService.createContact(request, httpRequest);
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("id", contact.getId());
            
            log.info("Contact created successfully [{}] - {}", contact.getId(), contact.getFullName());
            
            return ResponseEntity.status(201)
                    .body(ApiResponse.<Map<String, Object>>builder()
                            .success(true)
                            .message("Message sent successfully! We will respond as soon as possible.")
                            .data(responseData)
                            .build());
            
        } catch (Exception ex) {
            log.error("Error in ContactCreateView.post", ex);
            return ResponseUtil.internalServerError("An error occurred while sending the message");
        }
    }
    
    @GetMapping(ApiPaths.LIST)
    @Operation(summary = "Get all contacts with pagination and filtering")
    public ResponseEntity<ApiResponse<Page<ContactDto>>> getAllContacts(
            @Parameter(description = "Keyword to search in name, email, subject, or message")
            @RequestParam(required = false) String kw,

            @Parameter(description = "Filter by contact status")
            @RequestParam(required = false) Contact.Status status,

            @Parameter(description = "Filter by email (partial match)")
            @RequestParam(required = false) String email,

            @Parameter(description = "Filter contacts from this date (YYYY-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,

            @Parameter(description = "Filter contacts to this date (YYYY-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,

            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "20") int size,

            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "desc") String sortDir) {

        try {
            Sort sort = sortDir.equalsIgnoreCase("asc") ?
                       Sort.by("createdAt").ascending() :
                       Sort.by("createdAt").descending();

            Pageable pageable = PageRequest.of(page, size, sort);
            Page<ContactDto> contacts = contactService.searchContacts(kw, status, email, fromDate, toDate, pageable);

            log.info("Retrieved contacts list - page: {}, size: {}, keyword: {}, status: {}, email: {}, fromDate: {}, toDate: {}",
                    page, size, kw, status, email, fromDate, toDate);
            return ResponseUtil.success(contacts);

        } catch (Exception ex) {
            log.error("Error retrieving contacts list", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving contacts");
        }
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get contact by ID")
    public ResponseEntity<ApiResponse<ContactDto>> getContact(@PathVariable Long id) {
        return contactService.getContactById(id)
                .map(contact -> ResponseUtil.success(contact))
                .orElse(ResponseUtil.notFound("Contact not found"));
    }
    
    @PutMapping("/{id}" + ApiPaths.STATUS)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update contact status (Admin only)")
    public ResponseEntity<ApiResponse<ContactDto>> updateContactStatus(
            @PathVariable Long id,
            @RequestParam Contact.Status status) {

        ContactDto updated = contactService.updateContactStatus(id, status);
        return ResponseUtil.success(updated, "Contact status updated successfully");
    }

    @PutMapping("/{id}" + ApiPaths.UPDATE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update contact (Admin only)")
    public ResponseEntity<ApiResponse<ContactDto>> updateContact(
            @PathVariable Long id,
            @Valid @RequestBody ContactUpdateRequest request) {
        try {
            return contactService.updateContact(id, request)
                    .map(updatedContact -> {
                        log.info("Updated contact with ID: {}", id);
                        return ResponseUtil.success(updatedContact, "Contact updated successfully");
                    })
                    .orElse(ResponseUtil.notFound("Contact with ID [" + id + "] not found"));

        } catch (Exception ex) {
            log.error("Error updating contact with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while updating contact");
        }
    }

    @DeleteMapping("/{id}" + ApiPaths.DELETE)
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete contact (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteContact(@PathVariable Long id) {
        try {
            boolean deleted = contactService.deleteContact(id);
            if (deleted) {
                log.info("Deleted contact with ID: {}", id);
                return ResponseUtil.success(null, "Contact deleted successfully");
            } else {
                return ResponseUtil.notFound("Contact with ID [" + id + "] not found");
            }

        } catch (Exception ex) {
            log.error("Error deleting contact with ID: {}", id, ex);
            return ResponseUtil.internalServerError("An error occurred while deleting contact");
        }
    }
}
