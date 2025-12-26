package com.messenger.service;

import com.messenger.dto.AuthResponse;
import com.messenger.dto.LoginRequest;
import com.messenger.dto.RegisterRequest;
import com.messenger.model.User;
import com.messenger.repository.UserRepository;
import com.messenger.util.EmailValidator;
import com.messenger.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = EmailValidator.normalize(request.getEmail());
        
        if (!EmailValidator.isValid(normalizedEmail)) {
            throw new IllegalArgumentException("Некорректный формат email");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Имя пользователя уже занято");
        }
        
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("Email уже используется");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDisplayName(request.getDisplayName() != null && !request.getDisplayName().trim().isEmpty() 
                ? request.getDisplayName().trim() 
                : request.getUsername());
        user.setIsOnline(false);

        try {
            user = userRepository.save(user);
        } catch (Exception e) {
            if (e.getMessage().contains("username") || e.getMessage().contains("UK_")) {
                throw new IllegalArgumentException("Имя пользователя или email уже заняты");
            }
            throw new RuntimeException("Ошибка при сохранении пользователя", e);
        }

        String token = jwtUtil.generateToken(user.getUsername());

        return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName()
        );
    }

    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            User user = userRepository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            user.setIsOnline(true);
            userRepository.save(user);

            String token = jwtUtil.generateToken(user.getUsername());

            return new AuthResponse(
                    token,
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getDisplayName()
            );
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            throw new IllegalArgumentException("Неверное имя пользователя или пароль");
        }
    }
}

