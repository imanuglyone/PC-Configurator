package com.example.pcconfigurator.service;

import com.example.pcconfigurator.entity.Role;
import com.example.pcconfigurator.entity.User;
import com.example.pcconfigurator.exception.BusinessValidationException;
import com.example.pcconfigurator.form.RegisterForm;
import com.example.pcconfigurator.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterForm form) {
        if (userRepository.findByEmailIgnoreCase(form.getEmail()).isPresent()) {
            throw new BusinessValidationException("Пользователь с таким email уже существует");
        }
        User user = new User();
        user.setEmail(form.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.USER);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new BusinessValidationException("Авторизованный пользователь не найден"));
    }
}
