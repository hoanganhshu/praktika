ALTER TABLE curriculum_lessons RENAME TO curriculum_activities;
ALTER TABLE curriculum_unit_lessons RENAME TO curriculum_unit_activities;
ALTER TABLE curriculum_unit_activities RENAME COLUMN lesson_id TO activity_id;
ALTER INDEX idx_curriculum_lessons_activity RENAME TO idx_curriculum_activities_activity;

CREATE TABLE activity_contents (
    activity_id         UUID PRIMARY KEY REFERENCES curriculum_activities(id) ON DELETE CASCADE,
    content_status      VARCHAR(50) NOT NULL,
    content_version     INTEGER NOT NULL DEFAULT 1,
    content             JSONB NOT NULL DEFAULT '{}'::jsonb,
    source_type         VARCHAR(50) NOT NULL DEFAULT 'API_DYNAMIC',
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE activity_material_references (
    activity_id         UUID NOT NULL REFERENCES curriculum_activities(id) ON DELETE CASCADE,
    material_id         UUID NOT NULL,
    material_type       VARCHAR(50) NOT NULL,
    word_count          INTEGER,
    header              TEXT,
    source_status       VARCHAR(50),
    source_payload      JSONB NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (activity_id, material_id)
);

CREATE INDEX idx_activity_material_references_material ON activity_material_references(material_id);

COMMENT ON TABLE curriculum_activities IS 'Generic curriculum activity metadata. This replaces a rigid lesson/exercise hierarchy.';
COMMENT ON TABLE activity_contents IS 'Flexible JSON body loaded or generated for an activity. Content varies by activity type.';
COMMENT ON TABLE activity_material_references IS 'Pointers to reading/listening material bodies supplied by a separate content API.';
