package com.firstword.backend.repository;

import com.firstword.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByHandle(String handle);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhoneNumber(String phoneNumber);
    
    boolean existsByHandle(String handle);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT u FROM User u WHERE u.region = :region AND u.isActive = true")
    java.util.List<User> findActiveUsersByRegion(@Param("region") String region);
}
