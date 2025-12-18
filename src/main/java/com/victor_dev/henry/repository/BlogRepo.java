package com.victor_dev.henry.repository;

import com.victor_dev.henry.model.Blog;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BlogRepo extends JpaRepository<Blog, Long> {
    @Query("""
        SELECT b FROM Blog b
        WHERE (:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:status IS NULL OR b.status = :status)
          AND (:active IS NULL OR b.active = :active)
    """)
    Page<Blog> searchBlog(
            @Param("search") String search,
            @Param("status") Integer status,
            @Param("active") Boolean active,
            Pageable pageable
    );
    long countByActiveTrue();
    List<Blog> findAllByActiveTrue();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Blog b SET b.status = :status WHERE b.id IN :ids")
    int bulkUpdateStatus(
            @Param("ids") List<Long> ids,
            @Param("status") Integer status
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query("UPDATE Blog b SET b.active = :active WHERE b.id IN :ids")
    int bulkUpdateActive(
            @Param("ids") List<Long> ids,
            @Param("active") Boolean active
    );
}
