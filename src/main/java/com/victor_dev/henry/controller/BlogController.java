package com.victor_dev.henry.controller;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.dto.request.SearchBlogRequest;
import com.victor_dev.henry.dto.response.PageBlogResponse;
import com.victor_dev.henry.model.Blog;
import com.victor_dev.henry.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping
    public ResponseEntity<?> createBlog(@Valid @RequestBody BlogRequest request, Principal principal) {
        try {
            return ResponseEntity.ok(blogService.create(request, principal));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401)
                    .body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Blog> updateBlog(
            @PathVariable Long id,
            @Valid @RequestBody BlogRequest req,
            Principal principal
    ) {
        Blog updated = blogService.update(id, req, principal);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/search")
    public ResponseEntity<PageBlogResponse<Blog>> getBlogs(@Valid @RequestBody SearchBlogRequest blogRequest) {
        Page<Blog> page = blogService.getBlogs(blogRequest);

        PageBlogResponse<Blog> body = new PageBlogResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );

        return ResponseEntity.ok(body);
    }
}
