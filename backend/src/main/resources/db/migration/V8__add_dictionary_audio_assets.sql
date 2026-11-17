CREATE TABLE dictionary_audio_assets (
    dictionary_word_id  BIGINT NOT NULL REFERENCES dictionary_words(id) ON DELETE CASCADE,
    voice_variant       SMALLINT NOT NULL CHECK (voice_variant IN (0, 1)),
    local_relative_path TEXT NOT NULL,
    content_type        VARCHAR(100) NOT NULL DEFAULT 'audio/mpeg',
    byte_size           BIGINT NOT NULL CHECK (byte_size >= 0),
    availability        VARCHAR(30) NOT NULL DEFAULT 'LOCAL_AVAILABLE',
    source_payload      JSONB NOT NULL DEFAULT '{}'::jsonb,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (dictionary_word_id, voice_variant)
);

CREATE INDEX idx_dictionary_audio_assets_availability
    ON dictionary_audio_assets(availability, voice_variant);

COMMENT ON TABLE dictionary_audio_assets IS
    'Local pronunciation audio manifest. Files remain in object storage or the approved local media root.';
