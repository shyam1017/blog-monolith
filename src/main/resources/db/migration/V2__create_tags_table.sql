-- tag-service DB schema (after migration: this file belongs to tag-service only)
CREATE TABLE tags (
    id         BIGSERIAL   PRIMARY KEY,
    name       VARCHAR(50) NOT NULL UNIQUE,
    slug       VARCHAR(50) NOT NULL UNIQUE,
    created_at TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_tags_slug ON tags (slug);
