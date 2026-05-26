package com.blog.comment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CommentDTO {
    private Long id;
    private String content;
    private Long authorId;
    private String authorUsername;
    private Long postId;
    private Long parentCommentId;
    private LocalDateTime createdAt;
}
