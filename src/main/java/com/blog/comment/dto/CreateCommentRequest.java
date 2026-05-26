package com.blog.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCommentRequest {

    @NotNull
    private Long postId;

    @NotBlank
    private String content;

    private Long parentCommentId; // null = top-level comment
}
