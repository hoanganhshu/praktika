CREATE TABLE hsk_vocabulary_entries (
    simplified          TEXT PRIMARY KEY,
    traditional         TEXT,
    pinyin              TEXT,
    radical             TEXT,
    frequency_rank      INTEGER,
    part_of_speech      JSONB NOT NULL DEFAULT '[]'::jsonb,
    hsk_levels          JSONB NOT NULL DEFAULT '[]'::jsonb,
    source_payload      JSONB NOT NULL,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE dictionary_hsk_level_mappings (
    dictionary_word_id  BIGINT NOT NULL REFERENCES dictionary_words(id) ON DELETE CASCADE,
    hsk_standard        VARCHAR(20) NOT NULL,
    hsk_level           SMALLINT NOT NULL CHECK (hsk_level BETWEEN 1 AND 7),
    source_entry        TEXT NOT NULL REFERENCES hsk_vocabulary_entries(simplified) ON DELETE CASCADE,
    PRIMARY KEY (dictionary_word_id, hsk_standard, hsk_level)
);

CREATE INDEX idx_dictionary_hsk_levels_lookup ON dictionary_hsk_level_mappings(hsk_standard, hsk_level);

COMMENT ON TABLE hsk_vocabulary_entries IS 'Staged HSK vocabulary source records; not authored course content.';
COMMENT ON TABLE dictionary_hsk_level_mappings IS 'Exact simplified-character mapping from local dictionary words to HSK bands.';
