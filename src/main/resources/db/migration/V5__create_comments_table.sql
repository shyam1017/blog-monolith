-- comment-service DB schema (after migration: this file belongs to comment-service only)
-- MIGRATION NOTE: author_id FK to users and post_id FK to posts will be removed.
--   comment-service stores both as plain columns (no cross-service FK constraints).
CREATE TABLE comments (
    id                BIGSERIAL PRIMARY KEY,
    content           TEXT      NOT NULL,
    author_id         BIGINT    NOT NULL REFERENCES users   (id) ON DELETE CASCADE,
    post_id           BIGINT    NOT NULL REFERENCES posts   (id) ON DELETE CASCADE,
    parent_comment_id BIGINT    REFERENCES comments (id) ON DELETE CASCADE,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_comments_post_id    ON comments (post_id);
CREATE INDEX idx_comments_author_id  ON comments (author_id);
CREATE INDEX idx_comments_parent_id  ON comments (parent_comment_id);
