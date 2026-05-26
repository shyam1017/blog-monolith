package com.blog.comment;

import com.blog.comment.dto.CommentDTO;
import com.blog.comment.dto.CreateCommentRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// MIGRATION NOTE: On migration, replace CommentServiceImpl with a Feign client
// that calls comment-service REST endpoints. Interface contract stays identical.
public interface CommentService {
    CommentDTO addComment(Long authorId, CreateCommentRequest request);
    Page<CommentDTO> getCommentsByPost(Long postId, Pageable pageable);
    void deleteComment(Long commentId, Long requesterId);
    long countByPost(Long postId);
}
