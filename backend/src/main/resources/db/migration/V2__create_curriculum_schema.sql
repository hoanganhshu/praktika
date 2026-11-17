CREATE TABLE curricula (
    id                 UUID PRIMARY KEY,
    source_system      VARCHAR(50) NOT NULL,
    language_code      VARCHAR(20) NOT NULL,
    caption            TEXT NOT NULL,
    description        TEXT,
    display_order      INTEGER NOT NULL DEFAULT 0,
    home_screen_type   VARCHAR(100),
    thumbnail_url      TEXT,
    is_default         BOOLEAN NOT NULL DEFAULT false,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE curriculum_categories (
    id                 UUID PRIMARY KEY,
    curriculum_id      UUID NOT NULL REFERENCES curricula(id) ON DELETE CASCADE,
    display_order      INTEGER NOT NULL,
    name               TEXT NOT NULL,
    description        TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (curriculum_id, display_order)
);

CREATE TABLE curriculum_units (
    id                 UUID PRIMARY KEY,
    category_id        UUID NOT NULL REFERENCES curriculum_categories(id) ON DELETE CASCADE,
    display_order      INTEGER NOT NULL,
    name               TEXT NOT NULL,
    subtitle           TEXT,
    description        TEXT,
    unit_type          VARCHAR(50),
    emoji              TEXT,
    expected_lesson_count INTEGER NOT NULL DEFAULT 0,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (category_id, display_order)
);

CREATE TABLE curriculum_lessons (
    id                 UUID PRIMARY KEY,
    activity_id        BIGINT,
    display_order      INTEGER NOT NULL,
    caption            TEXT NOT NULL,
    subtitle           TEXT,
    level_code         VARCHAR(30),
    lesson_type        VARCHAR(50),
    curriculum_type    VARCHAR(50),
    thumbnail_url      TEXT,
    image_url          TEXT,
    is_replayable      BOOLEAN NOT NULL DEFAULT false,
    content_status     VARCHAR(50),
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_curriculum_lessons_activity ON curriculum_lessons(activity_id);

CREATE TABLE curriculum_unit_lessons (
    unit_id            UUID NOT NULL REFERENCES curriculum_units(id) ON DELETE CASCADE,
    lesson_id          UUID NOT NULL REFERENCES curriculum_lessons(id) ON DELETE CASCADE,
    display_order      INTEGER NOT NULL,
    PRIMARY KEY (unit_id, lesson_id),
    UNIQUE (unit_id, display_order)
);

CREATE TABLE curriculum_assets (
    source_url         TEXT PRIMARY KEY,
    local_relative_path TEXT,
    media_type         VARCHAR(20),
    import_status      VARCHAR(30) NOT NULL,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);
