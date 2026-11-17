CREATE TABLE vocabulary_images (
    id UUID PRIMARY KEY,
    dictionary_word_id BIGINT NOT NULL REFERENCES dictionary_words(id) ON DELETE CASCADE,
    sense_key VARCHAR(64) NOT NULL DEFAULT 'primary',
    image_url TEXT,
    thumbnail_url TEXT,
    storage_key TEXT NOT NULL,
    source VARCHAR(40) NOT NULL,
    source_asset_id TEXT,
    license TEXT,
    attribution_text TEXT,
    prompt_version TEXT,
    quality_score NUMERIC(5,2),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK(status IN ('PENDING','READY','REJECTED','FAILED')),
    rejection_reason TEXT,
    reviewed_by UUID,
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK(status <> 'READY' OR (image_url IS NOT NULL AND thumbnail_url IS NOT NULL)),
    UNIQUE(dictionary_word_id, sense_key)
);

CREATE INDEX idx_vocabulary_images_ready
    ON vocabulary_images(dictionary_word_id, status);

CREATE TABLE media_jobs (
    id UUID PRIMARY KEY,
    job_type VARCHAR(40) NOT NULL CHECK(job_type IN ('IMAGE_IMPORT','IMAGE_REPROCESS','TTS')),
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    status VARCHAR(20) NOT NULL DEFAULT 'QUEUED'
        CHECK(status IN ('QUEUED','RUNNING','DONE','FAILED')),
    attempts INTEGER NOT NULL DEFAULT 0 CHECK(attempts >= 0),
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ
);

CREATE INDEX idx_media_jobs_claim
    ON media_jobs(status, job_type, created_at);

CREATE TABLE admin_audit_logs (
    id UUID PRIMARY KEY,
    actor_id UUID,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id TEXT NOT NULL,
    detail JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
