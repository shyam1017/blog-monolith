package com.blog.notification;

import com.blog.common.exception.ResourceNotFoundException;
import com.blog.notification.dto.NotificationDTO;
import com.blog.user.User;
import com.blog.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// MIGRATION NOTE: UserService is called synchronously to fetch the User entity
// so we can set the @ManyToOne recipient.
// On migration:
//   - Replace recipient (User entity) with Long recipientId directly.
//   - Remove UserService dependency entirely.
//   - notifyPostPublished/notifyNewComment become @KafkaListener methods
//     that consume events published by post-service and comment-service.
@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserService userService; // MIGRATION: remove — store recipientId (Long) directly

    @Override
    @Transactional
    public void notifyPostPublished(Long authorId, Long postId, String postTitle) {
        try {
            User author = userService.getUserEntityById(authorId);
            Notification notification = Notification.builder()
                    .recipient(author)
                    .type(NotificationType.POST_PUBLISHED)
                    .message("Your post \"" + postTitle + "\" was published.")
                    .relatedPostId(postId)
                    .relatedUserId(authorId)
                    .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            // Notification failure must not break the post publish flow
            log.error("Failed to create POST_PUBLISHED notification for post {}: {}", postId, e.getMessage());
        }
    }

    @Override
    @Transactional
    public void notifyNewComment(Long postAuthorId, Long commentAuthorId, Long postId, String postTitle) {
        if (postAuthorId.equals(commentAuthorId)) return; // no self-notification

        try {
            User postAuthor = userService.getUserEntityById(postAuthorId);
            Notification notification = Notification.builder()
                    .recipient(postAuthor)
                    .type(NotificationType.NEW_COMMENT)
                    .message("New comment on your post \"" + postTitle + "\".")
                    .relatedPostId(postId)
                    .relatedUserId(commentAuthorId)
                    .build();
            notificationRepository.save(notification);
        } catch (Exception e) {
            log.error("Failed to create NEW_COMMENT notification for post {}: {}", postId, e.getMessage());
        }
    }

    @Override
    public Page<NotificationDTO> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toDTO);
    }

    @Override
    public long countUnread(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        notificationRepository.markAllReadByRecipient(userId);
    }

    private NotificationDTO toDTO(Notification n) {
        return new NotificationDTO(
                n.getId(),
                n.getRecipient().getId(),
                n.getType().name(),
                n.getMessage(),
                n.isRead(),
                n.getRelatedPostId(),
                n.getRelatedUserId(),
                n.getCreatedAt()
        );
    }
}
