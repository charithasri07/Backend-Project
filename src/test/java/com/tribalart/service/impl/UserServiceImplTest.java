package com.tribalart.service.impl;

import com.tribalart.model.User;
import com.tribalart.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User buildCustomer() {
        User u = new User();
        u.setId(1L);
        u.setFullName("John Customer");
        u.setEmail("john@example.com");
        u.setPassword("pwd123");
        u.setPhone("1234567890");
        u.setLuckyNumber(42);
        u.setRole(User.Role.CUSTOMER);
        u.setApproved(true);
        u.setActive(true);
        return u;
    }

    @Test
    void register_customer_setsApprovedTrue() {
        User input = buildCustomer();
        input.setApproved(false);
        when(userRepository.existsByEmail(input.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.register(input);
        assertTrue(result.isApproved());
        assertTrue(result.isActive());
    }

    @Test
    void register_artisan_setsApprovedFalse() {
        User input = buildCustomer();
        input.setRole(User.Role.ARTISAN);
        when(userRepository.existsByEmail(input.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.register(input);
        assertFalse(result.isApproved());
    }

    @Test
    void register_consultant_setsApprovedFalse() {
        User input = buildCustomer();
        input.setRole(User.Role.CONSULTANT);
        when(userRepository.existsByEmail(input.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.register(input);
        assertFalse(result.isApproved());
    }

    @Test
    void register_emailAlreadyExists_throwsException() {
        User input = buildCustomer();
        when(userRepository.existsByEmail(input.getEmail())).thenReturn(true);
        assertThrows(RuntimeException.class, () -> userService.register(input));
    }

    @Test
    void register_adminRole_throwsException() {
        User input = buildCustomer();
        input.setRole(User.Role.ADMIN);
        when(userRepository.existsByEmail(input.getEmail())).thenReturn(false);
        assertThrows(RuntimeException.class, () -> userService.register(input));
    }

    @Test
    void login_success() {
        User user = buildCustomer();
        when(userRepository.findByEmailAndPassword("john@example.com", "pwd123"))
                .thenReturn(Optional.of(user));

        User result = userService.login("john@example.com", "pwd123");
        assertEquals(user, result);
    }

    @Test
    void login_invalidCredentials_throwsException() {
        when(userRepository.findByEmailAndPassword(any(), any())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.login("x@x.com", "wrong"));
    }

    @Test
    void login_notApproved_throwsException() {
        User user = buildCustomer();
        user.setApproved(false);
        when(userRepository.findByEmailAndPassword(any(), any())).thenReturn(Optional.of(user));
        assertThrows(RuntimeException.class, () -> userService.login("john@example.com", "pwd123"));
    }

    @Test
    void login_notActive_throwsException() {
        User user = buildCustomer();
        user.setActive(false);
        when(userRepository.findByEmailAndPassword(any(), any())).thenReturn(Optional.of(user));
        assertThrows(RuntimeException.class, () -> userService.login("john@example.com", "pwd123"));
    }

    @Test
    void getUserById_found() {
        User user = buildCustomer();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertEquals(user, userService.getUserById(1L));
    }

    @Test
    void getUserById_notFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.getUserById(99L));
    }

    @Test
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(buildCustomer()));
        assertEquals(1, userService.getAllUsers().size());
    }

    @Test
    void getUsersByRole_returnsMatchingUsers() {
        when(userRepository.findByRole(User.Role.CUSTOMER)).thenReturn(List.of(buildCustomer()));
        List<User> result = userService.getUsersByRole(User.Role.CUSTOMER);
        assertEquals(1, result.size());
    }

    @Test
    void getPendingApprovalUsers_combinesArtisansAndConsultants() {
        User artisan = buildCustomer();
        artisan.setRole(User.Role.ARTISAN);
        artisan.setApproved(false);
        User consultant = buildCustomer();
        consultant.setId(2L);
        consultant.setRole(User.Role.CONSULTANT);
        consultant.setApproved(false);
        when(userRepository.findByRoleAndApproved(User.Role.ARTISAN, false)).thenReturn(List.of(artisan));
        when(userRepository.findByRoleAndApproved(User.Role.CONSULTANT, false)).thenReturn(List.of(consultant));

        List<User> pending = userService.getPendingApprovalUsers();
        assertEquals(2, pending.size());
    }

    @Test
    void approveUser_setsApprovedTrue() {
        User user = buildCustomer();
        user.setApproved(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.approveUser(1L);
        assertTrue(result.isApproved());
    }

    @Test
    void changeUserRole_toCustomer_setsApprovedTrue() {
        User user = buildCustomer();
        user.setRole(User.Role.ARTISAN);
        user.setApproved(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.changeUserRole(1L, User.Role.CUSTOMER);
        assertEquals(User.Role.CUSTOMER, result.getRole());
        assertTrue(result.isApproved());
    }

    @Test
    void changeUserRole_toArtisan_doesNotSetApproved() {
        User user = buildCustomer();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.changeUserRole(1L, User.Role.ARTISAN);
        assertEquals(User.Role.ARTISAN, result.getRole());
    }

    @Test
    void deleteUser_invokesRepository() {
        doNothing().when(userRepository).deleteById(1L);
        userService.deleteUser(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void forgotPassword_success_returnsNewPassword() {
        User user = buildCustomer();
        when(userRepository.findByEmailAndLuckyNumber("john@example.com", 42))
                .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        String newPwd = userService.forgotPassword("john@example.com", 42);
        assertNotNull(newPwd);
        assertEquals(8, newPwd.length());
    }

    @Test
    void forgotPassword_notFound_throwsException() {
        when(userRepository.findByEmailAndLuckyNumber(any(), any())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> userService.forgotPassword("x@x.com", 99));
    }

    @Test
    void changePassword_success_updatesPassword() {
        User user = buildCustomer();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.changePassword(1L, "pwd123", "newpwd");
        assertEquals("newpwd", result.getPassword());
    }

    @Test
    void changePassword_wrongCurrentPassword_throwsException() {
        User user = buildCustomer();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        assertThrows(RuntimeException.class, () -> userService.changePassword(1L, "wrong", "newpwd"));
    }

    @Test
    void updateProfile_success_updatesFields() {
        User user = buildCustomer();
        User updated = new User();
        updated.setFullName("Updated Name");
        updated.setPhone("9999999999");
        updated.setLuckyNumber(99);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.updateProfile(1L, updated);
        assertEquals("Updated Name", result.getFullName());
        assertEquals("9999999999", result.getPhone());
        assertEquals(99, result.getLuckyNumber());
    }

    @Test
    void updateProfile_nullLuckyNumber_doesNotUpdate() {
        User user = buildCustomer();
        User updated = new User();
        updated.setFullName("New Name");
        updated.setPhone("1111111111");
        updated.setLuckyNumber(null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.updateProfile(1L, updated);
        assertEquals(42, result.getLuckyNumber());
    }

    @Test
    void getAdminDashboardStats_returnsExpectedKeys() {
        when(userRepository.count()).thenReturn(10L);
        when(userRepository.findByRole(any())).thenReturn(List.of());
        when(userRepository.findByRoleAndApproved(any(), eq(false))).thenReturn(List.of());

        Map<String, Object> stats = userService.getAdminDashboardStats();
        assertTrue(stats.containsKey("totalUsers"));
        assertTrue(stats.containsKey("totalCustomers"));
        assertTrue(stats.containsKey("pendingApprovals"));
        assertEquals(10L, stats.get("totalUsers"));
    }
}
