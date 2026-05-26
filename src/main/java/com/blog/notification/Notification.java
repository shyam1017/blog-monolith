package com.blog.notification;

import com.blog.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// MIGRATION NOTE: @ManyToOne to User spans module boundary.
// On migration:
//   - Replace recipient with Long recipientId
//   - notification-service does not need a FK to users table
//   - relatedPostId and relatedUserId are already plain Long (no FK) — correct pattern
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MIGRATION NOTE: Replace with Long recipientId
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    @Builder.Default
    private boolean read = false;

    private Long relatedPostId;   // denormalized — no FK constraint needed
    private Long relatedUserId;   // who triggered the notification

    @CreationTimestamp
    private LocalDateTime createdAt;
}
