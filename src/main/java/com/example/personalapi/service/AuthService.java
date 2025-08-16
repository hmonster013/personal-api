package com.example.personalapi.service;

import com.example.personalapi.dto.request.ChangePasswordRequest;
import com.example.personalapi.dto.request.LoginRequest;
import com.example.personalapi.dto.request.RegisterRequest;
import com.example.personalapi.dto.request.RefreshTokenRequest;
import com.example.personalapi.utils.HttpUtils;
import com.example.personalapi.dto.response.AuthResponse;
import com.example.personalapi.dto.response.UserDto;
import com.example.personalapi.entity.Role;
import com.example.personalapi.entity.User;
import com.example.personalapi.exception.BusinessException;
import com.example.personalapi.mapper.UserMapper;
import com.example.personalapi.repository.RoleRepository;
import com.example.personalapi.repository.UserRepository;
import com.example.personalapi.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;
    private final LoginAttemptService loginAttemptService;
    
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String clientIp = getClientIpAddress();

        // Check if IP is temporarily blocked
        if (loginAttemptService.isBlocked(clientIp)) {
            log.warn("Login attempt blocked for temporarily blocked IP: {}", clientIp);
            throw new BusinessException("Too many failed login attempts from this IP. Please try again later.");
        }

        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsernameOrEmail(),
                            request.getPassword()
                    )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Get user details
            User user = userRepository.findByUsernameOrEmailWithRoles(request.getUsernameOrEmail())
                    .orElseThrow(() -> new BusinessException("User not found"));
            
            // Update last login time
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
            
            // Generate tokens
            String accessToken = jwtTokenProvider.generateAccessToken(authentication);
            String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);
            
            // Get token expiration info
            Long expiresIn = jwtTokenProvider.getAccessTokenExpirationInSeconds();
            LocalDateTime issuedAt = LocalDateTime.now();
            LocalDateTime expiresAt = issuedAt.plusSeconds(expiresIn);
            
            log.info("User {} logged in successfully from IP: {}", user.getUsername(), clientIp);

            // Reset failed login attempts on successful login
            loginAttemptService.loginSucceeded(clientIp);

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(expiresIn)
                    .user(userMapper.toDto(user))
                    .issuedAt(issuedAt)
                    .expiresAt(expiresAt)
                    .build();

        } catch (Exception e) {
            log.error("Login attempt failed for user: {} from IP: {} - Error: {}",
                     request.getUsernameOrEmail(), clientIp, e.getMessage(), e);

            // Record failed login attempt by IP
            loginAttemptService.loginFailed(clientIp);

            throw new BusinessException("Invalid username/email or password");
        }
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if username already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username is already taken");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email is already registered");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(true);
        user.setIsEmailVerified(false);
        
        // Set default role (USER)
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new BusinessException("Default USER role not found"));
        roles.add(userRole);
        user.setRoles(roles);
        
        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getUsername());
        
        // Auto-login after registration
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                savedUser,
                null,
                savedUser.getAuthorities()
        );

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);
        
        // Get token expiration info
        Long expiresIn = jwtTokenProvider.getAccessTokenExpirationInSeconds();
        LocalDateTime issuedAt = LocalDateTime.now();
        LocalDateTime expiresAt = issuedAt.plusSeconds(expiresIn);
        
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(userMapper.toDto(savedUser))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
    }
    
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();
        
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("Invalid or expired refresh token");
        }
        
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new BusinessException("User not found"));
        
        // Create new authentication
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getUsername(), 
                null, 
                user.getAuthorities()
        );
        
        // Generate new tokens
        String newAccessToken = jwtTokenProvider.generateAccessToken(authentication);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(authentication);
        
        // Get token expiration info
        Long expiresIn = jwtTokenProvider.getAccessTokenExpirationInSeconds();
        LocalDateTime issuedAt = LocalDateTime.now();
        LocalDateTime expiresAt = issuedAt.plusSeconds(expiresIn);
        
        log.info("Tokens refreshed for user: {}", user.getUsername());
        
        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(userMapper.toDto(user))
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
    }
    
    public UserDto getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("User not authenticated");
        }
        
        String username = authentication.getName();
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new BusinessException("User not found"));
        
        return userMapper.toDto(user);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("User not authenticated");
        }

        // Validate confirm password
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("New password and confirm password do not match");
        }

        String username = authentication.getName();
        User user = userRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> new BusinessException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect");
        }

        // Check if new password is same as current password
        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("New password must be different from current password");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", user.getUsername());
    }

    /**
     * Get client IP address from current HTTP request
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            return HttpUtils.getClientIpAddress(request);
        } catch (Exception e) {
            return "unknown";
        }
    }
}
