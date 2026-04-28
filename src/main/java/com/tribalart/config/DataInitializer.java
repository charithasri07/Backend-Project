package com.tribalart.config;

import com.tribalart.model.User;
import com.tribalart.model.User.Role;
import com.tribalart.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@tribalart.com")) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail("admin@tribalart.com");
            admin.setPassword("admin123");
            admin.setPhone("1234567890");
            admin.setLuckyNumber(7);
            admin.setRole(Role.ADMIN);
            admin.setApproved(true);
            admin.setActive(true);
            userRepository.save(admin);
            System.out.println("Default admin created: admin@tribalart.com / admin123");
        }
    }
}
