package com.firstword.backend.repository;

import com.firstword.backend.entity.AuthenticityVote;
import com.firstword.backend.entity.Post;
import com.firstword.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthenticityVoteRepository extends JpaRepository<AuthenticityVote, Long> {
    
    Optional<AuthenticityVote> findByUserAndPost(User user, Post post);
    
    List<AuthenticityVote> findByPost(Post post);
    
    @Query("SELECT COUNT(av) FROM AuthenticityVote av WHERE av.post = :post AND av.voteType = :voteType")
    Long countByPostAndVoteType(@Param("post") Post post, 
                               @Param("voteType") AuthenticityVote.VoteType voteType);
    
    @Query("SELECT av.voteType, COUNT(av) FROM AuthenticityVote av WHERE av.post = :post GROUP BY av.voteType")
    List<Object[]> getVoteCountsByPost(@Param("post") Post post);
}
