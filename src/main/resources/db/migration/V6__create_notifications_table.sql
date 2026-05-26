-- notification-service DB schema (after migration: this file belongs to notification-service only)
-- MIGRATION NOTE: recipient_id FK to users will be removed.
--   notification-service stores recipient_id as a plain column (no cross-service FK).
--   related_post_id and related_user_id are already plain columns — correct pattern.
CREATE TABLE notifications (
    id              BIGSERIAL    PRIMARY KEY,
    recipient_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    type            VARCHAR(50)  NOT NULL,
    message         VARCHAR(500) NOT NULL,
    read            BOOLEAN      NOT NULL DEFAULT FALSE,
    related_post_id BIGINT,
    related_user_id BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_recipient    ON notifications (recipient_id);
CREATE INDEX idx_notifications_unread       ON notifications (recipient_id, read) WHERE read = FALSE;
