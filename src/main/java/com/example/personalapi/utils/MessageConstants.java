package com.example.personalapi.utils;

/**
 * Standard message constants for API responses
 * Centralized message management for consistency and internationalization
 */
public final class MessageConstants {
    
    // Private constructor to prevent instantiation
    private MessageConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    // ========== Success Messages ==========
    public static final String SUCCESS = "Operation completed successfully";
    public static final String CREATED = "Resource created successfully";
    public static final String UPDATED = "Resource updated successfully";
    public static final String DELETED = "Resource deleted successfully";
    public static final String RETRIEVED = "Resource retrieved successfully";
    
    // ========== Error Messages ==========
    public static final String BAD_REQUEST = "Invalid request data";
    public static final String UNAUTHORIZED = "Authentication required";
    public static final String FORBIDDEN = "Access denied";
    public static final String NOT_FOUND = "Resource not found";
    public static final String CONFLICT = "Resource already exists";
    public static final String INTERNAL_ERROR = "Internal server error occurred";
    public static final String SERVICE_UNAVAILABLE = "Service temporarily unavailable";
    
    // ========== Validation Messages ==========
    public static final String VALIDATION_ERROR = "Validation failed";
    public static final String REQUIRED_FIELD = "This field is required";
    public static final String INVALID_FORMAT = "Invalid format";
    public static final String INVALID_EMAIL = "Invalid email format";
    public static final String INVALID_LENGTH = "Invalid length";
    public static final String INVALID_RANGE = "Value out of range";
    
    // ========== Business Logic Messages ==========
    public static final String USER_NOT_FOUND = "User not found";
    public static final String USER_ALREADY_EXISTS = "User already exists";
    public static final String INVALID_CREDENTIALS = "Invalid username or password";
    public static final String ACCOUNT_LOCKED = "Account is locked";
    public static final String ACCOUNT_EXPIRED = "Account has expired";
    public static final String PASSWORD_EXPIRED = "Password has expired";
    
    public static final String PROJECT_NOT_FOUND = "Project not found";
    public static final String PROJECT_ACCESS_DENIED = "Access to project denied";
    
    public static final String SKILL_NOT_FOUND = "Skill not found";
    public static final String LINK_NOT_FOUND = "Link not found";
    public static final String CONTACT_NOT_FOUND = "Contact not found";
    
    // ========== File Upload Messages ==========
    public static final String FILE_UPLOAD_SUCCESS = "File uploaded successfully";
    public static final String FILE_UPLOAD_ERROR = "File upload failed";
    public static final String FILE_SIZE_EXCEEDED = "File size exceeds maximum limit";
    public static final String INVALID_FILE_TYPE = "Invalid file type";
    public static final String FILE_NOT_FOUND = "File not found";
    
    // ========== Contact Messages ==========
    public static final String CONTACT_CREATED = "Message sent successfully! We will respond as soon as possible.";
    public static final String CONTACT_STATUS_UPDATED = "Contact status updated successfully";
    
    // ========== Configuration Messages ==========
    public static final String CONFIG_RETRIEVED = "Configuration retrieved successfully";
    public static final String CONFIG_UPDATED = "Configuration updated successfully";
    
    // ========== Rate Limiting Messages ==========
    public static final String TOO_MANY_REQUESTS = "Too many requests. Please try again later.";
    public static final String RATE_LIMIT_EXCEEDED = "Rate limit exceeded";
    
    // ========== Database Messages ==========
    public static final String DATABASE_ERROR = "Database operation failed";
    public static final String CONNECTION_ERROR = "Database connection error";
    public static final String CONSTRAINT_VIOLATION = "Data constraint violation";
    public static final String DUPLICATE_ENTRY = "Duplicate entry detected";
    
    // ========== External Service Messages ==========
    public static final String EXTERNAL_SERVICE_ERROR = "External service error";
    public static final String EXTERNAL_SERVICE_TIMEOUT = "External service timeout";
    public static final String EXTERNAL_SERVICE_UNAVAILABLE = "External service unavailable";
    
    // ========== Helper Methods ==========
    
    /**
     * Format message with parameters
     */
    public static String format(String template, Object... args) {
        return String.format(template, args);
    }
    
    /**
     * Get not found message for specific resource
     */
    public static String notFound(String resourceType, Object id) {
        return format("%s with ID [%s] not found", resourceType, id);
    }
    
    /**
     * Get already exists message for specific resource
     */
    public static String alreadyExists(String resourceType, String field, Object value) {
        return format("%s with %s [%s] already exists", resourceType, field, value);
    }
    
    /**
     * Get access denied message for specific resource
     */
    public static String accessDenied(String resourceType, Object id) {
        return format("Access to %s [%s] denied", resourceType, id);
    }
}
