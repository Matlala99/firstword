package com.firstword.backend.repository;

import com.firstword.backend.entity.Post;
import com.firstword.backend.entity.PostInteraction;
import com.firstword.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostInteractionRepository extends JpaRepository<PostInteraction, Long> {
    
    Optional<PostInteraction> findByUserAndPostAndInteractionType(
        User user, Post post, PostInteraction.InteractionType interactionType);
    
    List<PostInteraction> findByPostAndInteractionType(
        Post post, PostInteraction.InteractionType interactionType);
    
    @Query("SELECT COUNT(pi) FROM PostInteraction pi WHERE pi.post = :post AND pi.interactionType = :type")
    Long countByPostAndInteractionType(@Param("post") Post post, 
                                      @Param("type") PostInteraction.InteractionType type);
    
    List<PostInteraction> findByPostAndInteractionTypeOrderByCreatedAtDesc(
        Post post, PostInteraction.InteractionType interactionType);
}
