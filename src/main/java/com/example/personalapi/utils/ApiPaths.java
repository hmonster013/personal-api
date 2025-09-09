package com.example.personalapi.utils;

/**
 * URI constants for API endpoints
 * Centralized management of all API endpoint paths
 */
public final class ApiPaths {

    // Private constructor to prevent instantiation
    private ApiPaths() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    // Base paths
    public static final String API = "/api";
    public static final String AUTH = "/auth";
    public static final String V1 = "/v1";

    // System endpoints
    public static final String HEALTH = "/health";
    public static final String STATUS = "/status";

    // Common action paths
    public static final String LIST = "/list";
    public static final String SEARCH = "/search";
    public static final String CREATE = "/create";
    public static final String VIEW = "/view";
    public static final String UPDATE = "/update";
    public static final String DELETE = "/delete";
    public static final String ID_PARAM = "/{id}";
    public static final String ENABLE = "/enable";
    public static final String DISABLE = "/disable";

    // Resource paths
    public static final String CONFIGS = "/configs";
    public static final String SKILLS = "/skills";
    public static final String LINKS = "/links";
    public static final String CONTACTS = "/contacts";
    public static final String BLOGS = "/blogs";
    public static final String EXPERIENCES = "/experiences";
    public static final String PROJECTS = "/projects";
    public static final String FILES = "/files";
    public static final String USERS = "/users";

    // Authentication endpoints
    public static final String LOGIN = "/login";
    public static final String REGISTER = "/register";
    public static final String REFRESH = "/refresh";
    public static final String LOGOUT = "/logout";
    public static final String ME = "/me";
    public static final String CHANGE_PASSWORD = "/change-password";

    // Specific endpoints
    public static final String ALL_CONFIGS = "/all-configs";
    public static final String UPLOAD = "/upload";
    public static final String DOWNLOAD = "/download";

    public static final String PROFILE = "/profile";
}
