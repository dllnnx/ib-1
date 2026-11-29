package com.example.secureapi.service;

import com.example.secureapi.dto.AuthResponse;
import com.example.secureapi.dto.LoginRequest;
import com.example.secureapi.model.User;
import com.example.secureapi.repository.UserRepository;
import com.example.secureapi.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(this::invalidCredentials);
        // Сравнение сырого пароля с bcrypt-хэшем из БД (хэш создаётся
        // при создании пользователя — см. DataSeeder)
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        String token = jwtService.generate(user.getUsername());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs() / 1000);
    }

    /**
     * Одно и то же сообщение и для "нет такого пользователя",
     * и для "неверный пароль" — чтобы нельзя было перебором
     * выяснять, какие логины зарегистрированы.
     */
    private BadCredentialsException invalidCredentials() {
        return new BadCredentialsException("Invalid username or password");
    }
}
