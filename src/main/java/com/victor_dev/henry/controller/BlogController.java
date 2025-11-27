package com.victor_dev.henry.controller;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.model.Blog;
import com.victor_dev.henry.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<?> createBlog(@Valid @RequestBody BlogRequest request, Principal principal) {
        return ResponseEntity.ok(blogService.create(request, principal));
    }
}
