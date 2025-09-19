package com.firstword.backend.repository;

import com.firstword.backend.entity.Post;
import com.firstword.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    Page<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    Page<Post> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.content LIKE %:keyword% ORDER BY p.createdAt DESC")
    Page<Post> findByContentContainingKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.location = :location ORDER BY p.createdAt DESC")
    Page<Post> findByLocation(@Param("location") String location, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.createdAt >= :since ORDER BY p.createdAt DESC")
    List<Post> findRecentPosts(@Param("since") LocalDateTime since);
    
    @Query("SELECT p FROM Post p WHERE p.isAggregated = true ORDER BY p.authenticityScore DESC, p.createdAt DESC")
    Page<Post> findAggregatedPostsByAuthenticityScore(Pageable pageable);
}
