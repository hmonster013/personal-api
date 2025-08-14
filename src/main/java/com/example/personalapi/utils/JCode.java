package com.example.personalapi.utils;

/**
 * Application response codes and status constants
 * Following industry standards for API response codes
 */
public final class JCode {

    // Private constructor to prevent instantiation
    private JCode() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // ========== Response Status ==========
    public static final String SUCCESS = "SUCCESS";
    public static final String ERROR = "ERROR";
    public static final String WARNING = "WARNING";
    public static final String INFO = "INFO";

    // ========== Business Logic Codes ==========
    public static final String OK = "0000";
    public static final String CREATED = "0001";
    public static final String UPDATED = "0002";
    public static final String DELETED = "0003";

    // ========== Client Error Codes (4xxx) ==========
    public static final String BAD_REQUEST = "4000";
    public static final String UNAUTHORIZED = "4001";
    public static final String FORBIDDEN = "4003";
    public static final String NOT_FOUND = "4004";
    public static final String METHOD_NOT_ALLOWED = "4005";
    public static final String CONFLICT = "4009";
    public static final String VALIDATION_ERROR = "4022";
    public static final String TOO_MANY_REQUESTS = "4029";

    // ========== Server Error Codes (5xxx) ==========
    public static final String INTERNAL_SERVER_ERROR = "5000";
    public static final String NOT_IMPLEMENTED = "5001";
    public static final String BAD_GATEWAY = "5002";
    public static final String SERVICE_UNAVAILABLE = "5003";
    public static final String GATEWAY_TIMEOUT = "5004";

    // ========== Database Error Codes (6xxx) ==========
    public static final String DATABASE_ERROR = "6000";
    public static final String DATABASE_CONNECTION_ERROR = "6001";
    public static final String DUPLICATE_ENTRY = "6002";
    public static final String CONSTRAINT_VIOLATION = "6003";

    // ========== External Service Error Codes (7xxx) ==========
    public static final String EXTERNAL_SERVICE_ERROR = "7000";
    public static final String EXTERNAL_SERVICE_TIMEOUT = "7001";
    public static final String EXTERNAL_SERVICE_UNAVAILABLE = "7002";

    // ========== Business Domain Error Codes (8xxx) ==========
    public static final String USER_NOT_FOUND = "8001";
    public static final String USER_ALREADY_EXISTS = "8002";
    public static final String INVALID_CREDENTIALS = "8003";
    public static final String ACCOUNT_LOCKED = "8004";
    public static final String ACCOUNT_EXPIRED = "8005";

    public static final String PROJECT_NOT_FOUND = "8101";
    public static final String PROJECT_ACCESS_DENIED = "8102";

    public static final String FILE_UPLOAD_ERROR = "8201";
    public static final String FILE_SIZE_EXCEEDED = "8202";
    public static final String INVALID_FILE_TYPE = "8203";

    // ========== Helper Methods ==========

    /**
     * Check if code represents success
     */
    public static boolean isSuccess(String code) {
        return OK.equals(code) || CREATED.equals(code) || UPDATED.equals(code) || DELETED.equals(code);
    }

    /**
     * Check if code represents client error
     */
    public static boolean isClientError(String code) {
        return code != null && code.startsWith("4");
    }

    /**
     * Check if code represents server error
     */
    public static boolean isServerError(String code) {
        return code != null && code.startsWith("5");
    }

    /**
     * Get error category from code
     */
    public static String getErrorCategory(String code) {
        if (code == null || code.length() < 4) {
            return "UNKNOWN";
        }

        switch (code.substring(0, 1)) {
            case "4": return "CLIENT_ERROR";
            case "5": return "SERVER_ERROR";
            case "6": return "DATABASE_ERROR";
            case "7": return "EXTERNAL_SERVICE_ERROR";
            case "8": return "BUSINESS_ERROR";
            default: return "UNKNOWN";
        }
    }
}
