-- post-service DB schema (after migration: stays in post-service DB)
-- MIGRATION NOTE: tag_id FK to tags will be removed (no cross-service FK).
--   post-service stores tag_id as plain column. Tag names resolved via tag-service API.
CREATE TABLE post_tags (
    post_id BIGINT NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    tag_id  BIGINT NOT NULL REFERENCES tags  (id) ON DELETE CASCADE,
    PRIMARY KEY (post_id, tag_id)
);
