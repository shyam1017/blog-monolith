package com.blog.comment;

import com.blog.comment.dto.CommentDTO;
import com.blog.comment.dto.CreateCommentRequest;
import com.blog.common.response.ApiResponse;
import com.blog.common.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "Post comments")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/post/{postId}")
    @Operation(summary = "Get top-level comments for a post")
    public ResponseEntity<ApiResponse<Page<CommentDTO>>> getByPost(
            @PathVariable Long postId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(commentService.getCommentsByPost(postId, pageable)));
    }

    @PostMapping
    @Operation(summary = "Add a comment", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<CommentDTO>> add(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateCommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(commentService.addComment(principal.getId(), request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete own comment", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        commentService.deleteComment(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
