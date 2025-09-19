package com.firstword.backend.controller;

import com.firstword.backend.dto.PostRequest;
import com.firstword.backend.dto.PostResponse;
import com.firstword.backend.entity.Post;
import com.firstword.backend.entity.User;
import com.firstword.backend.service.PostService;
import com.firstword.backend.service.UserService;
import com.firstword.backend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/posts")
@CrossOrigin(origins = "*")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request,
                                                  @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String handle = jwtUtil.extractUsername(token);
            
            Optional<User> userOpt = userService.findByHandle(handle);
            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            User user = userOpt.get();
            Post post = postService.createPostWithMedia(
                user, 
                request.getContent(), 
                Post.PostType.valueOf(request.getPostType().toUpperCase()),
                request.getImageUrl(),
                request.getVideoUrl()
            );

            if (request.getLocation() != null) {
                post.setLocation(request.getLocation());
                post = postService.updatePost(post);
            }

            PostResponse response = convertToPostResponse(post);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    public ResponseEntity<Page<PostResponse>> getAllPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postService.getAllPosts(pageable);
        Page<PostResponse> response = posts.map(this::convertToPostResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long id) {
        Optional<Post> postOpt = postService.findById(id);
        if (postOpt.isPresent()) {
            PostResponse response = convertToPostResponse(postOpt.get());
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<PostResponse>> getPostsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Optional<User> userOpt = userService.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postService.getPostsByUser(userOpt.get(), pageable);
        Page<PostResponse> response = posts.map(this::convertToPostResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<Page<PostResponse>> searchPosts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postService.searchPostsByKeyword(keyword, pageable);
        Page<PostResponse> response = posts.map(this::convertToPostResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<Page<PostResponse>> getPostsByLocation(
            @PathVariable String location,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Post> posts = postService.getPostsByLocation(location, pageable);
        Page<PostResponse> response = posts.map(this::convertToPostResponse);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<PostResponse>> getRecentPosts(
            @RequestParam(defaultValue = "24") int hours) {
        
        LocalDateTime since = LocalDateTime.now().minusHours(hours);
        List<Post> posts = postService.getRecentPosts(since);
        List<PostResponse> response = posts.stream()
                .map(this::convertToPostResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id,
                                          @RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String handle = jwtUtil.extractUsername(token);
            
            Optional<User> userOpt = userService.findByHandle(handle);
            Optional<Post> postOpt = postService.findById(id);
            
            if (userOpt.isEmpty() || postOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Post post = postOpt.get();
            User user = userOpt.get();
            
            // Check if user owns the post
            if (!post.getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            postService.deletePost(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private PostResponse convertToPostResponse(Post post) {
        PostResponse response = new PostResponse();
        response.setId(post.getId());
        response.setContent(post.getContent());
        response.setImageUrl(post.getImageUrl());
        response.setVideoUrl(post.getVideoUrl());
        response.setPostType(post.getPostType().toString());
        response.setLikeCount(post.getLikeCount());
        response.setCommentCount(post.getCommentCount());
        response.setShareCount(post.getShareCount());
        response.setAuthenticityScore(post.getAuthenticityScore());
        response.setLocation(post.getLocation());
        response.setCreatedAt(post.getCreatedAt());
        response.setUpdatedAt(post.getUpdatedAt());
        
        // User information
        response.setUserId(post.getUser().getId());
        response.setUserHandle(post.getUser().getHandle());
        response.setUserAvatarUrl(post.getUser().getAvatarUrl());
        
        return response;
    }
}
