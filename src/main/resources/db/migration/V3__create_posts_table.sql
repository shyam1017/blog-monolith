-- post-service DB schema (after migration: this file belongs to post-service only)
-- MIGRATION NOTE: author_id FK to users will be removed (no cross-service FK).
--   post-service stores author_id as a plain column (no FK constraint).
CREATE TABLE posts (
    id           BIGSERIAL    PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    content      TEXT         NOT NULL,
    summary      VARCHAR(500),
    status       VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    author_id    BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    published_at TIMESTAMP
);

CREATE INDEX idx_posts_author_id    ON posts (author_id);
CREATE INDEX idx_posts_status       ON posts (status);
CREATE INDEX idx_posts_published_at ON posts (published_at DESC) WHERE status = 'PUBLISHED';
