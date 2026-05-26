package com.blog.post;

import com.blog.common.response.ApiResponse;
import com.blog.common.security.UserPrincipal;
import com.blog.post.dto.CreatePostRequest;
import com.blog.post.dto.PostDTO;
import com.blog.post.dto.UpdatePostRequest;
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
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "Posts", description = "Blog post management")
public class PostController {

    private final PostService postService;

    @GetMapping
    @Operation(summary = "List all published posts")
    public ResponseEntity<ApiResponse<Page<PostDTO>>> getPublished(
            @PageableDefault(size = 10, sort = "publishedAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(postService.getPublishedPosts(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get post by ID")
    public ResponseEntity<ApiResponse<PostDTO>> getPost(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(postService.getPostById(id)));
    }

    @GetMapping("/by-tag/{tagId}")
    @Operation(summary = "Get published posts by tag")
    public ResponseEntity<ApiResponse<Page<PostDTO>>> getByTag(
            @PathVariable Long tagId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(postService.getPostsByTag(tagId, pageable)));
    }

    @GetMapping("/my")
    @Operation(summary = "Get own posts (all statuses)", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<Page<PostDTO>>> getMyPosts(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                postService.getPostsByAuthor(principal.getId(), pageable)));
    }

    @PostMapping
    @Operation(summary = "Create new post", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<PostDTO>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreatePostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Post created", postService.createPost(principal.getId(), request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update post", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<PostDTO>> update(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdatePostRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                postService.updatePost(id, principal.getId(), request)));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publish a draft post", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<PostDTO>> publish(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success("Post published",
                postService.publishPost(id, principal.getId())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete post", security = @SecurityRequirement(name = "BearerAuth"))
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        postService.deletePost(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}
