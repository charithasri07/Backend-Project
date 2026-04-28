package com.tribalart.repository;

import com.tribalart.model.User;
import com.tribalart.model.User.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndPassword(String email, String password);
    Optional<User> findByEmailAndLuckyNumber(String email, Integer luckyNumber);
    List<User> findByRole(Role role);
    List<User> findByRoleAndApproved(Role role, boolean approved);
    boolean existsByEmail(String email);
}
