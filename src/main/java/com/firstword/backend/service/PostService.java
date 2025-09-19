package com.firstword.backend.service;

import com.firstword.backend.entity.Post;
import com.firstword.backend.entity.User;
import com.firstword.backend.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    public Post createPost(User user, String content, Post.PostType postType) {
        Post post = new Post(user, content, postType);
        return postRepository.save(post);
    }

    public Post createPostWithMedia(User user, String content, Post.PostType postType, 
                                   String imageUrl, String videoUrl) {
        Post post = new Post(user, content, postType);
        post.setImageUrl(imageUrl);
        post.setVideoUrl(videoUrl);
        return postRepository.save(post);
    }

    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }

    public Page<Post> getAllPosts(Pageable pageable) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<Post> getPostsByUser(User user, Pageable pageable) {
        return postRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    public Page<Post> searchPostsByKeyword(String keyword, Pageable pageable) {
        return postRepository.findByContentContainingKeyword(keyword, pageable);
    }

    public Page<Post> getPostsByLocation(String location, Pageable pageable) {
        return postRepository.findByLocation(location, pageable);
    }

    public List<Post> getRecentPosts(LocalDateTime since) {
        return postRepository.findRecentPosts(since);
    }

    public Page<Post> getAggregatedPostsByAuthenticityScore(Pageable pageable) {
        return postRepository.findAggregatedPostsByAuthenticityScore(pageable);
    }

    public Post updatePost(Post post) {
        return postRepository.save(post);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    public Post incrementLikeCount(Post post) {
        post.setLikeCount(post.getLikeCount() + 1);
        return postRepository.save(post);
    }

    public Post decrementLikeCount(Post post) {
        post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
        return postRepository.save(post);
    }

    public Post incrementCommentCount(Post post) {
        post.setCommentCount(post.getCommentCount() + 1);
        return postRepository.save(post);
    }

    public Post incrementShareCount(Post post) {
        post.setShareCount(post.getShareCount() + 1);
        return postRepository.save(post);
    }

    public Post updateAuthenticityScore(Post post, Double score) {
        post.setAuthenticityScore(score);
        return postRepository.save(post);
    }
}
