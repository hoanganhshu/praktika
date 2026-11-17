CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TABLE import_runs (
    id                 BIGSERIAL PRIMARY KEY,
    source_name        VARCHAR(100) NOT NULL,
    source_root        TEXT NOT NULL,
    started_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    finished_at        TIMESTAMPTZ,
    status             VARCHAR(20) NOT NULL,
    imported_counts    JSONB NOT NULL DEFAULT '{}'::jsonb,
    error_message      TEXT
);

CREATE TABLE course_levels (
    id                 SMALLINT PRIMARY KEY,
    title              VARCHAR(200) NOT NULL,
    position           SMALLINT NOT NULL,
    lesson_count       INTEGER NOT NULL DEFAULT 0,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE lessons (
    id                 BIGINT PRIMARY KEY,
    source_lid         BIGINT NOT NULL UNIQUE,
    level_id           SMALLINT NOT NULL REFERENCES course_levels(id),
    position           INTEGER NOT NULL,
    location_code      VARCHAR(40) NOT NULL UNIQUE,
    title              TEXT NOT NULL,
    introduction       TEXT,
    item_type          VARCHAR(50),
    experience_points  INTEGER NOT NULL DEFAULT 0,
    source_image       TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_lessons_level_position ON lessons(level_id, position);

CREATE TABLE dictionary_words (
    id                 BIGINT PRIMARY KEY,
    word               TEXT NOT NULL,
    pinyin             TEXT,
    phonetic           TEXT,
    word_kind          TEXT,
    topic              TEXT,
    word_rank          TEXT,
    source_status      TEXT,
    source_audio_id    TEXT,
    meaning_text       TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_dictionary_words_word_trgm ON dictionary_words USING gin(word gin_trgm_ops);
CREATE INDEX idx_dictionary_words_pinyin_trgm ON dictionary_words USING gin(pinyin gin_trgm_ops);
CREATE INDEX idx_dictionary_words_audio_id ON dictionary_words(source_audio_id);

CREATE TABLE dictionary_word_details (
    word_id            BIGINT PRIMARY KEY REFERENCES dictionary_words(id) ON DELETE CASCADE,
    content            TEXT,
    compounds          TEXT,
    measure_words      TEXT,
    synonyms           TEXT,
    comparisons        TEXT,
    popularity         TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE dictionary_reverse_entries (
    id                 BIGINT PRIMARY KEY,
    search_text        TEXT,
    meaning_text       TEXT,
    pinyin_chinese     TEXT,
    pinyin_vietnamese  TEXT,
    pinyin             TEXT,
    source_audio_id    TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_reverse_search_trgm ON dictionary_reverse_entries USING gin(search_text gin_trgm_ops);
CREATE INDEX idx_reverse_meaning_trgm ON dictionary_reverse_entries USING gin(meaning_text gin_trgm_ops);

CREATE TABLE grammar_points (
    id                 BIGINT PRIMARY KEY,
    title              TEXT NOT NULL,
    level_code         VARCHAR(50),
    use_for            TEXT,
    keywords           TEXT,
    contents           TEXT,
    examples           TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_grammar_title_trgm ON grammar_points USING gin(title gin_trgm_ops);

CREATE TABLE chinese_characters (
    id                 BIGINT PRIMARY KEY,
    character_text     TEXT NOT NULL,
    pinyin             TEXT,
    stroke_count       INTEGER,
    strokes            TEXT,
    medians            TEXT,
    character_sets     TEXT,
    vietnamese_reading TEXT,
    glyph              TEXT,
    traditional_strokes TEXT,
    traditional_stroke_count INTEGER,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_chinese_characters_text ON chinese_characters(character_text);

CREATE TABLE han_viet_readings (
    word               TEXT PRIMARY KEY,
    reading            TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE zhuyin_readings (
    id                 BIGINT PRIMARY KEY,
    word               TEXT NOT NULL,
    zhuyin             TEXT,
    source_payload     JSONB NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_zhuyin_word ON zhuyin_readings(word);
