package com.victor_dev.henry.service;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.dto.request.SearchBlogRequest;
import com.victor_dev.henry.model.Blog;
import org.springframework.data.domain.Page;

import java.security.Principal;

public interface BlogService {
    Blog create(BlogRequest request, Principal principal);
    Blog update(Long id, BlogRequest request, Principal principal);
    Page<Blog> getBlogs(SearchBlogRequest blogRequest);
}
