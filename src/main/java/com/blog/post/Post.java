package com.blog.post;

import com.blog.tag.Tag;
import com.blog.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

// MIGRATION NOTE (cross-module JPA relationships — both must be replaced):
//
//   author → @ManyToOne User
//     Replace with: Long authorId + String authorUsername (denormalized snapshot)
//     Resolve full user details via user-service REST call only when needed.
//
//   tags → @ManyToMany Tag
//     Replace with: Set<Long> tagIds
//     Resolve tag names via tag-service REST call only for display.
//
// The post_tags join table moves to post-service schema after DB split.
@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(length = 500)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PostStatus status = PostStatus.DRAFT;

    // MIGRATION NOTE: Replace with Long authorId + String authorUsername
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    // MIGRATION NOTE: Replace with Set<Long> tagIds
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<Tag> tags = new HashSet<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;
}
