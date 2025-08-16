package com.example.personalapi.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Slf4j
public class LoginAttemptService {
    
    private static final int MAX_ATTEMPTS = 5;
    private static final int LOCKOUT_DURATION_MINUTES = 15;
    
    private final ConcurrentMap<String, AttemptInfo> attemptsCache = new ConcurrentHashMap<>();
    
    public void loginSucceeded(String ipAddress) {
        attemptsCache.remove(ipAddress);
    }

    public void loginFailed(String ipAddress) {
        AttemptInfo attempts = attemptsCache.get(ipAddress);
        if (attempts == null) {
            attempts = new AttemptInfo();
            attemptsCache.put(ipAddress, attempts);
        }

        attempts.incrementAttempts();

        if (attempts.getAttempts() >= MAX_ATTEMPTS) {
            log.warn("IP address temporarily blocked due to {} failed login attempts: {}", MAX_ATTEMPTS, ipAddress);
        }
    }

    public boolean isBlocked(String ipAddress) {
        AttemptInfo attempts = attemptsCache.get(ipAddress);
        if (attempts == null) {
            return false;
        }

        if (attempts.getAttempts() >= MAX_ATTEMPTS) {
            // Check if lockout period has expired
            if (attempts.getLastAttempt().plusMinutes(LOCKOUT_DURATION_MINUTES).isBefore(LocalDateTime.now())) {
                attemptsCache.remove(ipAddress);
                return false;
            }
            return true;
        }

        return false;
    }
    
    private static class AttemptInfo {
        private int attempts = 0;
        private LocalDateTime lastAttempt = LocalDateTime.now();
        
        public void incrementAttempts() {
            this.attempts++;
            this.lastAttempt = LocalDateTime.now();
        }
        
        public int getAttempts() {
            return attempts;
        }
        
        public LocalDateTime getLastAttempt() {
            return lastAttempt;
        }
    }
}
