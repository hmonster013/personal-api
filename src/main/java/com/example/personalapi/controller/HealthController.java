package com.example.personalapi.controller;

import com.example.personalapi.dto.ApiResponse;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check controller
 * Provides health status and system information
 */
@RestController
@RequestMapping(ApiPaths.API + ApiPaths.V1 + ApiPaths.HEALTH)
@Slf4j
@Tag(name = "Health", description = "Health check endpoints")
public class HealthController {

    @GetMapping
    @Operation(summary = "Health check", description = "Check if the application is running")
    public ResponseEntity<ApiResponse<Map<String, Object>>> health() {
        try {
            Map<String, Object> healthInfo = new HashMap<>();
            healthInfo.put("status", "UP");
            healthInfo.put("timestamp", LocalDateTime.now());
            healthInfo.put("service", "personal-api");
            healthInfo.put("version", "1.0.0");
            healthInfo.put("environment", System.getProperty("spring.profiles.active", "default"));

            log.info("Health check requested - status: UP");
            return ResponseUtil.success(healthInfo, "Application is healthy");

        } catch (Exception ex) {
            log.error("Health check failed", ex);
            return ResponseUtil.internalServerError("Health check failed: " + ex.getMessage());
        }
    }

    @GetMapping(ApiPaths.STATUS)
    @Operation(summary = "Detailed status check", description = "Get detailed application status information")
    public ResponseEntity<ApiResponse<Map<String, Object>>> status() {
        try {
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("application", "personal-api");
            statusInfo.put("version", "1.0.0");
            statusInfo.put("status", "RUNNING");
            statusInfo.put("timestamp", LocalDateTime.now());
            statusInfo.put("uptime", System.currentTimeMillis());
            statusInfo.put("environment", System.getProperty("spring.profiles.active", "default"));
            statusInfo.put("java_version", System.getProperty("java.version"));
            statusInfo.put("memory", getMemoryInfo());

            log.info("Status check requested");
            return ResponseUtil.success(statusInfo, "Application status retrieved successfully");

        } catch (Exception ex) {
            log.error("Status check failed", ex);
            return ResponseUtil.internalServerError("Failed to retrieve application status");
        }
    }

    private Map<String, Object> getMemoryInfo() {
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> memoryInfo = new HashMap<>();
        memoryInfo.put("total", runtime.totalMemory());
        memoryInfo.put("free", runtime.freeMemory());
        memoryInfo.put("used", runtime.totalMemory() - runtime.freeMemory());
        memoryInfo.put("max", runtime.maxMemory());
        return memoryInfo;
    }
}
