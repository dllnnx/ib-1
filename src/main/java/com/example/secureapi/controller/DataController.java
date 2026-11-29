package com.example.secureapi.controller;

import com.example.secureapi.dto.PostResponse;
import com.example.secureapi.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Защищённый эндпоинт: попасть сюда можно только с валидным JWT
 * (см. SecurityConfig). Возвращает список постов — "данные" из задания.
 */
@RestController
public class DataController {

    private final PostService postService;

    public DataController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/api/data")
    public List<PostResponse> data() {
        return postService.listAll();
    }
}
