package com.victor_dev.henry.controller;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.dto.request.BlogUpdateRequest;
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
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PostMapping("/api/auth/blogs")
    public ResponseEntity<?> createBlog(@Valid @RequestBody BlogRequest request, Principal principal) {
        try {
            return ResponseEntity.ok(blogService.create(request, principal));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401)
                    .body(e.getMessage());
        }
    }

    @PutMapping("/api/auth/blogs/{id}")
    public ResponseEntity<Blog> updateBlog(
            @PathVariable Long id,
            @Valid @RequestBody BlogRequest req,
            Principal principal
    ) {
        Blog updated = blogService.update(id, req, principal);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/api/auth/blogs/search")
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

    @DeleteMapping("/api/admin/blogs/{id}")
    public ResponseEntity<?> deleteBlog(@PathVariable Long id) {
        blogService.deleteBlog(id);
        return ResponseEntity.ok("Deleted blog with id " + id + " successfully");
    }

    @PatchMapping("/api/auth/blogs/status")
    public ResponseEntity<Void> BlogUpdateStatus(
            @RequestBody @Valid BlogUpdateRequest<String> req
    ) {
        blogService.blogsUpdateStatus(req.getIds(), req.getValue());
        return ResponseEntity.noContent().build(); // 204
    }

    @PatchMapping("/api/auth/blogs/active")
    public ResponseEntity<Void> BlogUpdateActive(
            @RequestBody @Valid BlogUpdateRequest<String> req
    ) {
        blogService.blogsUpdateActive(req.getIds(), req.getValue());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/admin/blogs")
    public ResponseEntity<Void> bulkDelete(@RequestBody @Valid BlogUpdateRequest<String> req) {
        blogService.blogsDelete(req.getIds());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/blogs-active")
    public ResponseEntity<?> getBlogsActive() {
        return ResponseEntity.ok(blogService.getBlogsByActive());
    }

}
