package com.blog.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private Long recipientId;
    private String type;
    private String message;
    private boolean read;
    private Long relatedPostId;
    private Long relatedUserId;
    private LocalDateTime createdAt;
}
