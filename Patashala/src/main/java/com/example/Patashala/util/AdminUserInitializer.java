package com.example.Patashala.util;

import com.example.Patashala.model.User;
import com.example.Patashala.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Ensure admin user exists
        User admin = userRepository.findByUsername("admin");
        if (admin == null) {
            User newAdmin = new User();
            newAdmin.setUsername("admin");
            newAdmin.setPasswordHash(passwordEncoder.encode("vasu089"));
            newAdmin.setFullName("Administrator");
            newAdmin.setRole("ADMIN");
            userRepository.create(newAdmin);
            System.out.println("Admin user created: username=admin, password=vasu089");
        } else {
            // Update password if admin exists (in case it was changed)
            if (!passwordEncoder.matches("vasu089", admin.getPasswordHash())) {
                admin.setPasswordHash(passwordEncoder.encode("vasu089"));
                admin.setRole("ADMIN");
                userRepository.update(admin);
                System.out.println("Admin user password updated: username=admin, password=vasu089");
            }
        }
    }
}

