package com.example.secureapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

// Аутентификация полностью своя (JWT + bcrypt), встроенный in-memory
// UserDetailsService от Spring Boot не используется — исключаем его.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class SecureApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureApiApplication.class, args);
    }
}
