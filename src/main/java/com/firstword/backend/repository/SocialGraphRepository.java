package com.firstword.backend.repository;

import com.firstword.backend.entity.SocialGraph;
import com.firstword.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SocialGraphRepository extends JpaRepository<SocialGraph, Long> {
    
    Optional<SocialGraph> findByFollowerAndFollowing(User follower, User following);
    
    List<SocialGraph> findByFollower(User follower);
    
    List<SocialGraph> findByFollowing(User following);
    
    @Query("SELECT COUNT(sg) FROM SocialGraph sg WHERE sg.following = :user")
    Long countFollowers(@Param("user") User user);
    
    @Query("SELECT COUNT(sg) FROM SocialGraph sg WHERE sg.follower = :user")
    Long countFollowing(@Param("user") User user);
    
    @Query("SELECT sg.following FROM SocialGraph sg WHERE sg.follower = :user")
    List<User> findFollowingUsers(@Param("user") User user);
    
    @Query("SELECT sg.follower FROM SocialGraph sg WHERE sg.following = :user")
    List<User> findFollowerUsers(@Param("user") User user);
}
