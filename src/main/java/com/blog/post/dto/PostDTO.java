package com.blog.post.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@AllArgsConstructor
public class PostDTO {
    private Long id;
    private String title;
    private String content;
    private String summary;
    private String status;
    private Long authorId;
    private String authorUsername;
    private Set<TagRef> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;

    // MIGRATION NOTE: TagRef is a denormalized snapshot of Tag data.
    // After migration, post-service calls tag-service to resolve names at query time,
    // or stores a snapshot (name) alongside the tagId at write time.
    @Data
    @AllArgsConstructor
    public static class TagRef {
        private Long id;
        private String name;
    }
}
