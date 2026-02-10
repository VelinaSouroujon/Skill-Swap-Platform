package com.skillswap.application.service;

import com.skillswap.domain.model.User;
import com.skillswap.domain.model.UserRole;
import com.skillswap.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void registerUser(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.MEMBER);
        user.setCredits(5);
        userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public void toggleUserRole(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        if (user.getRole() == UserRole.ADMINISTRATOR) {
            user.setRole(UserRole.MEMBER);
        } else {
            user.setRole(UserRole.ADMINISTRATOR);
        }
        userRepository.save(user);
    }

    @Transactional
    public void adjustCredits(Long userId, Integer amount) {
        User user = userRepository.findById(userId).orElseThrow();
        int newBalance = user.getCredits() + amount;
        if (newBalance < 0) newBalance = 0;

        user.setCredits(newBalance);
        userRepository.save(user);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}