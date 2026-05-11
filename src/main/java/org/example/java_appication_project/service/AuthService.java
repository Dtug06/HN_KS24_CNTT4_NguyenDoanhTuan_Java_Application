package org.example.java_appication_project.service;

import org.example.java_appication_project.dto.LoginRequest;
import org.example.java_appication_project.dto.RegisterRequest;
import org.example.java_appication_project.model.Role;
import org.example.java_appication_project.model.User;
import org.example.java_appication_project.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerStudent(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        User user = new User();
        user.setUsername(request.username().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.STUDENT);
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        return userRepository.save(user);
    }

    public User login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        String storedPassword = user.getPassword();
        boolean isBcrypt = storedPassword != null && storedPassword.startsWith("$2");
        if (isBcrypt) {
            if (!passwordEncoder.matches(request.password(), storedPassword)) {
                throw new IllegalArgumentException("Invalid username or password");
            }
        } else {
            // Backward compatibility for legacy plain-text rows, then migrate to hash.
            if (!request.password().equals(storedPassword)) {
                throw new IllegalArgumentException("Invalid username or password");
            }
            user.setPassword(passwordEncoder.encode(request.password()));
            userRepository.save(user);
        }
        return user;
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId).orElseThrow();
    }

    public User updateProfile(Long userId, String fullName, String email, String phone) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        return userRepository.save(user);
    }
}
