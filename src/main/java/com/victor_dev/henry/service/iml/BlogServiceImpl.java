package com.victor_dev.henry.service.iml;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.model.Blog;
import com.victor_dev.henry.model.User;
import com.victor_dev.henry.repository.BlogRepo;
import com.victor_dev.henry.repository.UserRepo;
import com.victor_dev.henry.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class BlogServiceImpl implements BlogService {

    private final BlogRepo blogRepo;

    private final UserRepo userRepo;

    @Override
    public Blog create(BlogRequest request, Principal principal) {
        User user = userRepo.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setDescription(request.getDescription());
        blog.setImageUrl(request.getImageURL());
        blog.setActive(request.isActive());
        blog.setStatus(request.getStatus());
        blog.setCreatedAt(new Date());
        blog.setCreatedBy(user.getName());
        return blogRepo.save(blog);
    }
}
