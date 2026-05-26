package com.blog.comment;

import com.blog.post.Post;
import com.blog.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// MIGRATION NOTE: Two cross-module JPA relationships:
//
//   author → @ManyToOne User (user module)
//     Replace with: Long authorId + String authorUsername (snapshot)
//
//   post → @ManyToOne Post (post module)
//     Replace with: Long postId
//     Verify post exists via post-service API call at comment creation.
//
// parentComment self-reference stays within comment-service after migration.
@Entity
@Table(name = "comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // MIGRATION NOTE: Replace with Long authorId + String authorUsername
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // MIGRATION NOTE: Replace with Long postId
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    // Self-reference — stays within comment-service after migration
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private Comment parentComment;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
