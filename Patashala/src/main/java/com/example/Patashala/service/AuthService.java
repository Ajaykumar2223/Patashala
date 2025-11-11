package com.example.Patashala.service;

import com.example.Patashala.model.User;
import com.example.Patashala.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public User register(String username, String password, String fullName) {
        // check existing
        User existing = userRepo.findByUsername(username);
        if (existing != null) return null;
        String hash = encoder.encode(password);
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(hash);
        u.setFullName(fullName);
        u.setRole("STUDENT");
        userRepo.create(u);
        return userRepo.findByUsername(username);
    }

    public User authenticate(String username, String password) {
        User u = userRepo.findByUsername(username);
        if (u == null) return null;
        if (encoder.matches(password, u.getPasswordHash())) return u;
        return null;
    }
}
