package com.example.secureapi.bootstrap;

import com.example.secureapi.dto.PostRequest;
import com.example.secureapi.model.User;
import com.example.secureapi.repository.UserRepository;
import com.example.secureapi.service.PostService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Наполняет базу демо-данными при первом запуске (только если она пуста):
 * пользователи alice / alicepass123 и bob / bobpass123 (описаны в README).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PostService postService;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      PostService postService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.postService = postService;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.save(createUser("alice", "alicepass123"));
        userRepository.save(createUser("bob", "bobpass123"));

        // Пост с HTML-тегами: при сохранении теги экранируются —
        // можно наглядно показать работу защиты от XSS
        postService.create("alice", new PostRequest(
                "Welcome to the secure API",
                "This post contains <b>HTML tags</b> and <script>alert('xss')</script> — they are safely escaped."));
        postService.create("bob", new PostRequest(
                "Security notes",
                "Passwords are hashed with bcrypt, tokens are signed with HMAC-SHA256."));
    }

    private User createUser(String username, String rawPassword) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        return user;
    }
}
