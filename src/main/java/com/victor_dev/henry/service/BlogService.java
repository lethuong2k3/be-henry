package com.victor_dev.henry.service;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.model.Blog;

import java.security.Principal;

public interface BlogService {
    Blog create(BlogRequest request, Principal principal);
}
