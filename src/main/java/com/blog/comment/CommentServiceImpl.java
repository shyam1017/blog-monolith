package com.blog.comment;

import com.blog.comment.dto.CommentDTO;
import com.blog.comment.dto.CreateCommentRequest;
import com.blog.common.exception.ResourceNotFoundException;
import com.blog.common.exception.UnauthorizedException;
import com.blog.notification.NotificationService;
import com.blog.post.Post;
import com.blog.post.PostRepository;
import com.blog.user.User;
import com.blog.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// MIGRATION NOTE: Four cross-module dependencies:
//
//   userService         → MIGRATION: → UserServiceClient (Feign)
//   postRepository      → MIGRATION: cross-module repo access — REMOVE.
//                         Replace with PostServiceClient.getPostById(id).
//                         After migration, comment-service stores Long postId only
//                         and does not hold a DB FK to posts table.
//   notificationService → MIGRATION: → publish CommentAddedEvent to message broker
//   post.getAuthor().getId() → MIGRATION: post-service must include authorId in PostDTO
//                              so comment-service can read it without calling back.
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final UserService userService;                  // MIGRATION: → UserServiceClient (Feign)
    private final PostRepository postRepository;            // MIGRATION: REMOVE — use PostServiceClient
    private final NotificationService notificationService;  // MIGRATION: → publish CommentAddedEvent

    @Override
    @Transactional
    public CommentDTO addComment(Long authorId, CreateCommentRequest request) {
        User author = userService.getUserEntityById(authorId);

        // MIGRATION NOTE: Direct cross-module repository access. Replace with:
        //   PostDTO post = postServiceClient.getPostById(request.getPostId());
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post", request.getPostId()));

        Comment.CommentBuilder builder = Comment.builder()
                .content(request.getContent())
                .author(author)
                .post(post);

        if (request.getParentCommentId() != null) {
            Comment parent = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Comment", request.getParentCommentId()));
            builder.parentComment(parent);
        }

        Comment saved = commentRepository.save(builder.build());

        // MIGRATION NOTE: Synchronous cross-module call. Replace with async event:
        //   eventPublisher.publish(new CommentAddedEvent(post.getAuthorId(), authorId, post.getId(), post.getTitle()));
        notificationService.notifyNewComment(
                post.getAuthor().getId(), authorId, post.getId(), post.getTitle());

        return toDTO(saved);
    }

    @Override
    public Page<CommentDTO> getCommentsByPost(Long postId, Pageable pageable) {
        return commentRepository.findByPostIdAndParentCommentIsNull(postId, pageable).map(this::toDTO);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId, Long requesterId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", commentId));

        if (!comment.getAuthor().getId().equals(requesterId)) {
            throw new UnauthorizedException("Cannot delete someone else's comment");
        }

        commentRepository.delete(comment);
    }

    @Override
    public long countByPost(Long postId) {
        return commentRepository.countByPostId(postId);
    }

    private CommentDTO toDTO(Comment comment) {
        return new CommentDTO(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getId(),
                comment.getAuthor().getUsername(),
                comment.getPost().getId(),
                comment.getParentComment() != null ? comment.getParentComment().getId() : null,
                comment.getCreatedAt()
        );
    }
}
