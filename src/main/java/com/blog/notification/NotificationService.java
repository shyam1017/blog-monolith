package com.blog.notification;

import com.blog.notification.dto.NotificationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

// MIGRATION NOTE: This interface splits into two concerns after migration:
//
//   notifyPostPublished / notifyNewComment
//     → consumed from message broker (Kafka/RabbitMQ) by notification-service.
//     → remove from interface; these become @KafkaListener / @RabbitListener methods.
//
//   getNotifications / countUnread / markAllRead
//     → remain as REST endpoints on notification-service.
//     → if other services need them, expose via Feign client.
public interface NotificationService {
    void notifyPostPublished(Long authorId, Long postId, String postTitle);
    void notifyNewComment(Long postAuthorId, Long commentAuthorId, Long postId, String postTitle);
    Page<NotificationDTO> getNotifications(Long userId, Pageable pageable);
    long countUnread(Long userId);
    void markAllRead(Long userId);
}
