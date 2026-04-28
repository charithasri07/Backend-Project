package com.tribalart.service;

import com.tribalart.model.User;
import com.tribalart.model.User.Role;

import java.util.List;
import java.util.Map;

public interface UserService {
    User register(User user);
    User login(String email, String password);
    User getUserById(Long id);
    List<User> getAllUsers();
    List<User> getUsersByRole(Role role);
    List<User> getPendingApprovalUsers();
    User approveUser(Long id);
    User changeUserRole(Long userId, Role newRole);
    void deleteUser(Long id);
    String forgotPassword(String email, Integer luckyNumber);
    User changePassword(Long userId, String currentPassword, String newPassword);
    User updateProfile(Long userId, User updatedUser);
    Map<String, Object> getAdminDashboardStats();
}
