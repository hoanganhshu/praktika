UPDATE tts_audio_cache SET emotion = '' WHERE emotion IS NULL;
ALTER TABLE tts_audio_cache ALTER COLUMN emotion SET DEFAULT '';
ALTER TABLE tts_audio_cache ALTER COLUMN emotion SET NOT NULL;
