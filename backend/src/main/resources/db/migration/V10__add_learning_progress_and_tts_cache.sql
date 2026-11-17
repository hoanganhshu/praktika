CREATE TABLE learner_profiles (
    id UUID PRIMARY KEY,
    native_language_code VARCHAR(12) NOT NULL DEFAULT 'vi',
    target_language_code VARCHAR(12) NOT NULL DEFAULT 'zh',
    display_name TEXT,
    total_xp INTEGER NOT NULL DEFAULT 0 CHECK(total_xp >= 0),
    current_streak INTEGER NOT NULL DEFAULT 0 CHECK(current_streak >= 0),
    longest_streak INTEGER NOT NULL DEFAULT 0 CHECK(longest_streak >= 0),
    last_studied_on DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE learner_lesson_progress (
    learner_id UUID NOT NULL REFERENCES learner_profiles(id) ON DELETE CASCADE,
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'LOCKED' CHECK(status IN ('LOCKED','AVAILABLE','IN_PROGRESS','COMPLETED')),
    best_score SMALLINT NOT NULL DEFAULT 0 CHECK(best_score BETWEEN 0 AND 100),
    earned_xp INTEGER NOT NULL DEFAULT 0 CHECK(earned_xp >= 0),
    completed_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY(learner_id, lesson_id)
);

CREATE TABLE learner_activity_attempts (
    id UUID PRIMARY KEY,
    learner_id UUID NOT NULL REFERENCES learner_profiles(id) ON DELETE CASCADE,
    activity_id UUID NOT NULL REFERENCES lesson_activities(id) ON DELETE CASCADE,
    score SMALLINT CHECK(score BETWEEN 0 AND 100),
    passed BOOLEAN NOT NULL,
    answer_payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE learner_vocabulary_reviews (
    learner_id UUID NOT NULL REFERENCES learner_profiles(id) ON DELETE CASCADE,
    dictionary_word_id BIGINT NOT NULL REFERENCES dictionary_words(id) ON DELETE CASCADE,
    state VARCHAR(20) NOT NULL DEFAULT 'NEW' CHECK(state IN ('NEW','LEARNING','REVIEW','MASTERED')),
    repetitions INTEGER NOT NULL DEFAULT 0 CHECK(repetitions >= 0),
    ease_factor NUMERIC(4,2) NOT NULL DEFAULT 2.50 CHECK(ease_factor >= 1.30),
    interval_days INTEGER NOT NULL DEFAULT 0 CHECK(interval_days >= 0),
    due_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_reviewed_at TIMESTAMPTZ,
    PRIMARY KEY(learner_id, dictionary_word_id)
);

CREATE INDEX idx_learner_vocabulary_reviews_due
    ON learner_vocabulary_reviews(learner_id, due_at);

CREATE TABLE tts_audio_cache (
    cache_key VARCHAR(128) PRIMARY KEY,
    text_hash VARCHAR(128) NOT NULL,
    language_code VARCHAR(20) NOT NULL,
    voice_id VARCHAR(100) NOT NULL,
    speaking_rate NUMERIC(4,2) NOT NULL DEFAULT 1.00,
    emotion VARCHAR(50),
    storage_url TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','READY','FAILED')),
    expires_at TIMESTAMPTZ,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE(text_hash, language_code, voice_id, speaking_rate, emotion)
);
