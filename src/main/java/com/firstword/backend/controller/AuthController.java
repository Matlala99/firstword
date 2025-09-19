package com.firstword.backend.controller;

import com.firstword.backend.dto.AuthRequest;
import com.firstword.backend.dto.AuthResponse;
import com.firstword.backend.dto.UserRegistrationRequest;
import com.firstword.backend.entity.User;
import com.firstword.backend.service.UserService;
import com.firstword.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/guest")
    public ResponseEntity<AuthResponse> createGuestUser() {
        try {
            User guestUser = userService.createGuestUser();
            String token = jwtUtil.generateToken(guestUser.getHandle());
            
            AuthResponse response = new AuthResponse();
            response.setToken(token);
            response.setUserId(guestUser.getId());
            response.setHandle(guestUser.getHandle());
            response.setIsGuest(true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            User user = userService.createUser(request.getHandle(), request.getEmail());
            String token = jwtUtil.generateToken(user.getHandle());
            
            AuthResponse response = new AuthResponse();
            response.setToken(token);
            response.setUserId(user.getId());
            response.setHandle(user.getHandle());
            response.setEmail(user.getEmail());
            response.setIsGuest(false);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        try {
            Optional<User> userOpt;
            
            if (request.getEmail() != null) {
                userOpt = userService.findByEmail(request.getEmail());
            } else if (request.getHandle() != null) {
                userOpt = userService.findByHandle(request.getHandle());
            } else if (request.getPhoneNumber() != null) {
                userOpt = userService.findByPhoneNumber(request.getPhoneNumber());
            } else {
                return ResponseEntity.badRequest().build();
            }

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                String token = jwtUtil.generateToken(user.getHandle());
                
                AuthResponse response = new AuthResponse();
                response.setToken(token);
                response.setUserId(user.getId());
                response.setHandle(user.getHandle());
                response.setEmail(user.getEmail());
                response.setIsGuest(user.getIsGuest());
                
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/convert-guest")
    public ResponseEntity<AuthResponse> convertGuestUser(@Valid @RequestBody UserRegistrationRequest request,
                                                        @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            String currentHandle = jwtUtil.extractUsername(token);
            
            Optional<User> guestUserOpt = userService.findByHandle(currentHandle);
            if (guestUserOpt.isEmpty() || !guestUserOpt.get().getIsGuest()) {
                return ResponseEntity.badRequest().build();
            }

            User convertedUser = userService.convertGuestToRegularUser(
                guestUserOpt.get(), request.getHandle(), request.getEmail());
            
            String newToken = jwtUtil.generateToken(convertedUser.getHandle());
            
            AuthResponse response = new AuthResponse();
            response.setToken(newToken);
            response.setUserId(convertedUser.getId());
            response.setHandle(convertedUser.getHandle());
            response.setEmail(convertedUser.getEmail());
            response.setIsGuest(false);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            boolean isValid = jwtUtil.validateToken(token);
            
            Map<String, Object> response = new HashMap<>();
            response.put("valid", isValid);
            
            if (isValid) {
                String handle = jwtUtil.extractUsername(token);
                Optional<User> userOpt = userService.findByHandle(handle);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    response.put("userId", user.getId());
                    response.put("handle", user.getHandle());
                    response.put("isGuest", user.getIsGuest());
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("valid", false);
            return ResponseEntity.ok(response);
        }
    }
}
