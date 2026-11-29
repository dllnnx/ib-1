package com.example.secureapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 100, message = "Title must be at most 100 characters long")
        String title,

        @NotBlank(message = "Content is required")
        @Size(max = 2000, message = "Content must be at most 2000 characters long")
        String content) {
}
