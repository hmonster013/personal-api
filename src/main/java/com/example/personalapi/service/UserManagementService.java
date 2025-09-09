package com.example.personalapi.service;


import com.example.personalapi.dto.request.UserRegistrationDto;
import com.example.personalapi.dto.request.UserUpdateDto;
import com.example.personalapi.dto.response.UserProfileDto;
import com.example.personalapi.dto.response.UserResponse;
import com.example.personalapi.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface UserManagementService {

    // ========== User Registration & Creation ==========
    UserResponse registerUser(UserRegistrationDto request);

    UserResponse createUser(UserRegistrationDto request);

    // ========== User Retrieval ==========
    UserResponse getUserById(Long id);

    UserResponse getUserByUsername(String username);

    UserResponse getUserByEmail(String email);

    User findUserByUsername(String username);

    User findUserById(Long id);

    // ========== User Profile Management ==========
    UserProfileDto getUserProfile(String username);

    UserResponse updateUserProfile(String username, UserUpdateDto request);

    void updatePassword(String username, String newPassword);

    // ========== User Administration ==========
    Page<UserResponse> getAllUsers(Pageable pageable);

    Page<UserResponse> searchUsers(String keyword, Pageable pageable);

    List<UserResponse> getUsersByRole(String roleName);

    List<UserResponse> getActiveUsers();

    Page<UserResponse> getUsersCreatedBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // ========== User Status Management ==========
    void enableUser(Long userId);

    void disableUser(Long userId);

    void lockUser(Long userId);

    void unlockUser(Long userId);

    // ========== User Role Management ==========
    void assignRole(Long userId, String roleName);

    void removeRole(Long userId, String roleName);

    void updateUserRoles(Long userId, List<String> roleNames);

    // ========== User Deletion ==========
    void deleteUser(Long userId);

    void softDeleteUser(Long userId);

    // ========== Validation Methods ==========
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean isUsernameAvailableForUpdate(String username, Long userId);

    boolean isEmailAvailableForUpdate(String email, Long userId);
}
