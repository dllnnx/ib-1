package com.example.secureapi.service;

import com.example.secureapi.dto.PostRequest;
import com.example.secureapi.dto.PostResponse;
import com.example.secureapi.model.Post;
import com.example.secureapi.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<PostResponse> listAll() {
        return postRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public PostResponse create(String authorUsername, PostRequest request) {
        Post post = new Post();
        post.setAuthorUsername(authorUsername);
        // Экранирование HTML-спецсимволов (<, >, &, ", ') в пользовательском вводе:
        // даже если кто-то отправит <script>, он сохранится и вернётся как безобидный текст
        post.setTitle(HtmlUtils.htmlEscape(request.title()));
        post.setContent(HtmlUtils.htmlEscape(request.content()));
        Post saved = postRepository.save(post);
        return toResponse(saved);
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthorUsername(),
                post.getCreatedAt());
    }
}
