DELETE FROM avatar_voice_profiles
WHERE avatar_key <> 'leo';

UPDATE avatar_voice_profiles
SET is_active = TRUE
WHERE avatar_key = 'leo';
