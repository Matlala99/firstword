package com.firstword.backend.service;

import com.firstword.backend.entity.User;
import com.firstword.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User createUser(String handle, String email) {
        if (userRepository.existsByHandle(handle)) {
            throw new RuntimeException("Handle already exists");
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User(handle, email);
        user.setReferralId(UUID.randomUUID().toString());
        return userRepository.save(user);
    }

    public User createGuestUser() {
        String guestHandle = "guest_" + UUID.randomUUID().toString().substring(0, 8);
        User user = new User(guestHandle, null);
        user.setIsGuest(true);
        user.setReferralId(UUID.randomUUID().toString());
        return userRepository.save(user);
    }

    public Optional<User> findByHandle(String handle) {
        return userRepository.findByHandle(handle);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return userRepository.findByPhoneNumber(phoneNumber);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public User convertGuestToRegularUser(User guestUser, String handle, String email) {
        if (!guestUser.getIsGuest()) {
            throw new RuntimeException("User is not a guest");
        }
        
        if (userRepository.existsByHandle(handle)) {
            throw new RuntimeException("Handle already exists");
        }
        if (email != null && userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already exists");
        }

        guestUser.setHandle(handle);
        guestUser.setEmail(email);
        guestUser.setIsGuest(false);
        return userRepository.save(guestUser);
    }

    public List<User> findActiveUsersByRegion(String region) {
        return userRepository.findActiveUsersByRegion(region);
    }

    public boolean existsByHandle(String handle) {
        return userRepository.existsByHandle(handle);
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}
