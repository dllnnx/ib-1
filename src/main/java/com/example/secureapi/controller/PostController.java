package com.example.secureapi.controller;

import com.example.secureapi.dto.PostRequest;
import com.example.secureapi.dto.PostResponse;
import com.example.secureapi.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Защищённый эндпоинт создания поста — третий метод из задания,
 * демонстрирует защиту от XSS. Имя автора берётся из JWT-токена
 * (principal в SecurityContext), а не из тела запроса — подделать его нельзя.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostRequest request,
                                               @AuthenticationPrincipal String username) {
        PostResponse created = postService.create(username, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
