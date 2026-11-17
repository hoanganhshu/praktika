CREATE TABLE avatar_voice_profiles (
    avatar_key VARCHAR(100) PRIMARY KEY,
    display_name TEXT NOT NULL,
    learning_language_code VARCHAR(12) NOT NULL,
    tts_voice_id VARCHAR(100) NOT NULL,
    speaking_rate NUMERIC(4,2) NOT NULL DEFAULT 1.00,
    prompt_style TEXT NOT NULL,
    preview_cache_key VARCHAR(128) REFERENCES tts_audio_cache(cache_key),
    is_active BOOLEAN NOT NULL DEFAULT true,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO avatar_voice_profiles(avatar_key, display_name, learning_language_code, tts_voice_id, speaking_rate, prompt_style)
VALUES
    ('meliya-guide', 'Meliya', 'cmn-CN', 'meliya-tutor-01', 0.90, 'Ấm áp, rõ ràng, khích lệ người học mới.'),
    ('meliya-companion', 'Linh', 'cmn-CN', 'meliya-tutor-02', 1.00, 'Tự nhiên, ngắn gọn, ưu tiên đối thoại đời thường.')
ON CONFLICT (avatar_key) DO NOTHING;
