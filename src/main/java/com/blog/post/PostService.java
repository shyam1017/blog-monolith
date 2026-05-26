package com.blog.post;

import com.blog.post.dto.CreatePostRequest;
import com.blog.post.dto.PostDTO;
import com.blog.post.dto.UpdatePostRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// MIGRATION NOTE: On migration, replace PostServiceImpl with a Feign client
// that calls post-service REST endpoints. Interface contract stays identical.
// CommentServiceImpl currently calls PostRepository directly — that call must
// be replaced with postService.getPostById() using this interface.
public interface PostService {
    PostDTO createPost(Long authorId, CreatePostRequest request);
    PostDTO updatePost(Long postId, Long authorId, UpdatePostRequest request);
    PostDTO publishPost(Long postId, Long authorId);
    PostDTO getPostById(Long id);
    Page<PostDTO> getPublishedPosts(Pageable pageable);
    Page<PostDTO> getPostsByAuthor(Long authorId, Pageable pageable);
    Page<PostDTO> getPostsByTag(Long tagId, Pageable pageable);
    void deletePost(Long postId, Long authorId);
}
