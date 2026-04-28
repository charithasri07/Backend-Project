package com.tribalart.service.impl;

import com.tribalart.model.User;
import com.tribalart.model.User.Role;
import com.tribalart.repository.UserRepository;
import com.tribalart.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        if (user.getRole() == Role.CUSTOMER) {
            user.setApproved(true);
        } else if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Cannot register as admin");
        } else {
            user.setApproved(false);
        }
        user.setActive(true);
        return userRepository.save(user);
    }

    @Override
    public User login(String email, String password) {
        User user = userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        if (!user.isApproved()) {
            throw new RuntimeException("Account not yet approved by admin");
        }
        if (!user.isActive()) {
            throw new RuntimeException("Account has been deactivated");
        }
        return user;
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getUsersByRole(Role role) {
        return userRepository.findByRole(role);
    }

    @Override
    public List<User> getPendingApprovalUsers() {
        List<User> pendingArtisans = userRepository.findByRoleAndApproved(Role.ARTISAN, false);
        List<User> pendingConsultants = userRepository.findByRoleAndApproved(Role.CONSULTANT, false);
        List<User> allPending = new ArrayList<>();
        allPending.addAll(pendingArtisans);
        allPending.addAll(pendingConsultants);
        return allPending;
    }

    @Override
    public User approveUser(Long id) {
        User user = getUserById(id);
        user.setApproved(true);
        return userRepository.save(user);
    }

    @Override
    public User changeUserRole(Long userId, Role newRole) {
        User user = getUserById(userId);
        user.setRole(newRole);
        if (newRole == Role.CUSTOMER) {
            user.setApproved(true);
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public String forgotPassword(String email, Integer luckyNumber) {
        User user = userRepository.findByEmailAndLuckyNumber(email, luckyNumber)
                .orElseThrow(() -> new RuntimeException("Email and lucky number do not match"));
        String newPassword = generateRandomPassword();
        user.setPassword(newPassword);
        userRepository.save(user);
        return newPassword;
    }

    @Override
    public User changePassword(Long userId, String currentPassword, String newPassword) {
        User user = getUserById(userId);
        if (!user.getPassword().equals(currentPassword)) {
            throw new RuntimeException("Current password is incorrect");
        }
        user.setPassword(newPassword);
        return userRepository.save(user);
    }

    @Override
    public User updateProfile(Long userId, User updatedUser) {
        User user = getUserById(userId);
        user.setFullName(updatedUser.getFullName());
        user.setPhone(updatedUser.getPhone());
        if (updatedUser.getLuckyNumber() != null) {
            user.setLuckyNumber(updatedUser.getLuckyNumber());
        }
        return userRepository.save(user);
    }

    @Override
    public Map<String, Object> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalCustomers", userRepository.findByRole(Role.CUSTOMER).size());
        stats.put("totalArtisans", userRepository.findByRole(Role.ARTISAN).size());
        stats.put("totalConsultants", userRepository.findByRole(Role.CONSULTANT).size());
        stats.put("pendingApprovals", getPendingApprovalUsers().size());
        return stats;
    }

    private String generateRandomPassword() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder();
        Random random = new SecureRandom();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
