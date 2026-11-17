CREATE TABLE learning_courses (
    id UUID PRIMARY KEY,
    learning_language_code VARCHAR(12) NOT NULL,
    native_language_code VARCHAR(12) NOT NULL,
    hsk_band VARCHAR(20) NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    display_order INTEGER NOT NULL,
    is_published BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (learning_language_code, native_language_code, hsk_band)
);

CREATE TABLE learning_categories (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL REFERENCES learning_courses(id) ON DELETE CASCADE,
    slug VARCHAR(100) NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    display_order INTEGER NOT NULL,
    UNIQUE(course_id, slug),
    UNIQUE(course_id, display_order)
);

CREATE TABLE learning_units (
    id UUID PRIMARY KEY,
    category_id UUID NOT NULL REFERENCES learning_categories(id) ON DELETE CASCADE,
    slug VARCHAR(100) NOT NULL,
    title TEXT NOT NULL,
    learning_objective TEXT,
    display_order INTEGER NOT NULL,
    required_xp INTEGER NOT NULL DEFAULT 0,
    UNIQUE(category_id, slug),
    UNIQUE(category_id, display_order)
);

CREATE TABLE learning_lessons (
    id UUID PRIMARY KEY,
    unit_id UUID NOT NULL REFERENCES learning_units(id) ON DELETE CASCADE,
    slug VARCHAR(100) NOT NULL,
    title TEXT NOT NULL,
    subtitle TEXT,
    learning_objective TEXT NOT NULL,
    estimated_minutes SMALLINT NOT NULL CHECK (estimated_minutes BETWEEN 1 AND 90),
    award_xp INTEGER NOT NULL DEFAULT 0,
    display_order INTEGER NOT NULL,
    prerequisite_lesson_id UUID REFERENCES learning_lessons(id),
    publish_status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    UNIQUE(unit_id, slug),
    UNIQUE(unit_id, display_order)
);

CREATE TABLE lesson_vocabulary (
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    dictionary_word_id BIGINT REFERENCES dictionary_words(id),
    simplified TEXT NOT NULL,
    pinyin TEXT NOT NULL,
    vietnamese_meaning TEXT NOT NULL,
    example_zh TEXT,
    example_pinyin TEXT,
    example_vi TEXT,
    display_order INTEGER NOT NULL,
    is_core BOOLEAN NOT NULL DEFAULT true,
    PRIMARY KEY(lesson_id, display_order),
    UNIQUE(lesson_id, simplified, pinyin)
);

CREATE TABLE lesson_sentences (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    chinese_text TEXT NOT NULL,
    pinyin TEXT NOT NULL,
    vietnamese_text TEXT NOT NULL,
    display_order INTEGER NOT NULL,
    audio_cache_key TEXT,
    UNIQUE(lesson_id, display_order)
);

CREATE TABLE lesson_grammar_items (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    explanation_vi TEXT NOT NULL,
    pattern TEXT,
    display_order INTEGER NOT NULL,
    UNIQUE(lesson_id, display_order)
);

CREATE TABLE lesson_activities (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    activity_type VARCHAR(50) NOT NULL,
    instruction_vi TEXT NOT NULL,
    content JSONB NOT NULL,
    display_order INTEGER NOT NULL,
    xp_award INTEGER NOT NULL DEFAULT 0,
    pass_score SMALLINT NOT NULL DEFAULT 70 CHECK(pass_score BETWEEN 0 AND 100),
    UNIQUE(lesson_id, display_order)
);

CREATE TABLE lesson_dialogue_lines (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES learning_lessons(id) ON DELETE CASCADE,
    scene_key VARCHAR(100) NOT NULL,
    speaker_key VARCHAR(100) NOT NULL,
    chinese_text TEXT NOT NULL,
    pinyin TEXT NOT NULL,
    vietnamese_text TEXT NOT NULL,
    learner_turn BOOLEAN NOT NULL DEFAULT false,
    expected_intents JSONB NOT NULL DEFAULT '[]'::jsonb,
    display_order INTEGER NOT NULL,
    audio_cache_key TEXT,
    UNIQUE(lesson_id, scene_key, display_order)
);

CREATE INDEX idx_learning_lessons_unit_order ON learning_lessons(unit_id, display_order);
CREATE INDEX idx_lesson_vocabulary_word ON lesson_vocabulary(dictionary_word_id, simplified);
