package com.victor_dev.henry.repository;

import com.victor_dev.henry.model.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogRepo extends JpaRepository<Blog, Long> {
    Page<Blog> findByTitleContaining(String title, Pageable pageable);

}
