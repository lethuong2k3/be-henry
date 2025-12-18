package com.victor_dev.henry.service;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.dto.request.SearchBlogRequest;
import com.victor_dev.henry.model.Blog;
import org.springframework.data.domain.Page;

import java.security.Principal;
import java.util.List;

public interface BlogService {
    Blog create(BlogRequest request, Principal principal);
    Blog update(Long id, BlogRequest request, Principal principal);
    Page<Blog> getBlogs(SearchBlogRequest blogRequest);
    List<Blog> getBlogsByActive();
    void deleteBlog(Long id);
    void blogsUpdateStatus(List<Long> ids, String status);
    void blogsUpdateActive(List<Long> ids, String active);
    void blogsDelete(List<Long> ids);
}
