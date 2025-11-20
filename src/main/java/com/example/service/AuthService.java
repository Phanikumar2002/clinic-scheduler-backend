package com.example.service;

import com.example.dto.SignupRequest;
import com.example.model.Role;
import com.example.model.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Simple signup: checks if phone already exists, then creates USER.
     * Password is stored as plain text in password_hash for now.
     */
    public User signup(SignupRequest request) {
        Optional<User> existing = userRepository.findByPhone(request.getPhone());
        if (existing.isPresent()) {
            throw new RuntimeException("Phone already registered");
        }

        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setPasswordHash(request.getPassword()); // TODO: hash later if needed
        user.setRole(Role.USER);
        user.setActive(true);

        Long id = userRepository.save(user);
        user.setId(id);
        return user;
    }

    /**
     * Simple login: returns user if phone + password match.
     */
    public User login(String phone, String password) {
        Optional<User> opt = userRepository.findByPhone(phone);
        if (opt.isEmpty()) {
            throw new RuntimeException("Invalid phone or password");
        }

        User user = opt.get();
        if (!user.getPasswordHash().equals(password)) {
            throw new RuntimeException("Invalid phone or password");
        }

        if (!user.isActive()) {
            throw new RuntimeException("User is inactive");
        }

        return user;
    }
}
