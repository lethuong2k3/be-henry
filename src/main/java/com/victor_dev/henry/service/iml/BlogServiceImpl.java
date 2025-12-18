package com.victor_dev.henry.service.iml;

import com.victor_dev.henry.dto.request.BlogRequest;
import com.victor_dev.henry.dto.request.SearchBlogRequest;
import com.victor_dev.henry.exception.ResourceNotFoundException;
import com.victor_dev.henry.model.Blog;
import com.victor_dev.henry.model.User;
import com.victor_dev.henry.repository.BlogRepo;
import com.victor_dev.henry.repository.UserRepo;
import com.victor_dev.henry.service.BlogService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.security.Principal;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogServiceImpl implements BlogService {

    private final BlogRepo blogRepo;

    private final UserRepo userRepo;

    @Override
    public Blog create(BlogRequest request, Principal principal) {
        User user = userRepo.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        long activeCount = blogRepo.countByActiveTrue();
        if (activeCount >= 5) {
            throw new IllegalStateException("Number of active blogs must not exceed 5");
        }
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setDescription(request.getDescription());
        blog.setImageUrl(request.getImageUrl());
        blog.setActive("1".equals(request.getActive()));
        blog.setStatus(Integer.parseInt(request.getStatus()));
        blog.setCreatedAt(new Date());
        blog.setCreatedBy(user.getName());
        return blogRepo.save(blog);
    }

    @Override
    public Blog update(Long id, BlogRequest req, Principal principal) {
        User user = userRepo.findByEmail(principal.getName()).orElseThrow(() -> new RuntimeException("User not found"));
        long activeCount = blogRepo.countByActiveTrue();
        if ("1".equals(req.getActive()) && activeCount >= 5) {
            throw new IllegalStateException("Number of active blogs must not exceed 5");
        }
        Blog blog = blogRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Blog not found: " + id));
        blog.setTitle(req.getTitle());
        blog.setDescription(req.getDescription());
        blog.setImageUrl(req.getImageUrl());
        blog.setActive("1".equals(req.getActive()));
        blog.setStatus(Integer.parseInt(req.getStatus()));
        blog.setUpdatedAt(new Date());
        blog.setUpdatedBy(user.getName());
        return blogRepo.save(blog);
    }

    @Override
    public Page<Blog> getBlogs(SearchBlogRequest blogRequest) {
        Sort.Direction dir =
                "desc".equalsIgnoreCase(blogRequest.getDirection()) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(blogRequest.getPage(), blogRequest.getSize(), Sort.by(dir, blogRequest.getSortBy()));
        Integer status = StringUtils.hasText(blogRequest.getStatus())
                ? Integer.parseInt(blogRequest.getStatus())
                : null;

        Boolean active = StringUtils.hasText(blogRequest.getActive())
                ? Boolean.parseBoolean(blogRequest.getActive())
                : null;
        return blogRepo.searchBlog(blogRequest.getSearch(), status, active, pageable);
    }

    @Override
    public List<Blog> getBlogsByActive() {
        return blogRepo.findAllByActiveTrue();
    }

    @Override
    @Transactional
    public void deleteBlog(Long id) {
        if (!blogRepo.existsById(id)) {
            throw new ResourceNotFoundException("Blog not found: " + id);
        }
        blogRepo.deleteById(id);
    }

    @Override
    public void blogsUpdateStatus(List<Long> ids, String status) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException("Blog ids must not be empty");
        }
        int updated = blogRepo.bulkUpdateStatus(ids, Integer. parseInt(status));
        if (updated == 0) {
            throw new IllegalStateException("No blog updated");
        }
    }

    @Override
    public void blogsUpdateActive(List<Long> ids, String active) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException("Blog ids must not be empty");
        }

        if (Boolean.TRUE.equals("1".equals(active))) {
            long currentActive = blogRepo.countByActiveTrue();
            long willActive = ids.size();

            if (currentActive + willActive > 5) {
                throw new IllegalStateException("Only 5 blogs can be active at the same time");
            }
        }

        int updated = blogRepo.bulkUpdateActive(ids, "1".equals(active));
        if (updated == 0) {
            throw new IllegalStateException("No blog updated");
        }
    }

    @Override
    public void blogsDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalStateException("Ids must not be empty");
        }
        blogRepo.deleteAllByIdInBatch(ids);
    }
}
