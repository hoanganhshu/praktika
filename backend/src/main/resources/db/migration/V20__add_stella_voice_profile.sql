-- Gemini TTS currently uses the server-selected prebuilt voice; a distinct
-- profile still gives Stella her own cache namespace and opening-audio URL.
INSERT INTO avatar_voice_profiles(
    avatar_key, display_name, learning_language_code, tts_voice_id,
    speaking_rate, prompt_style, system_prompt, lipsync_model_key,
    idle_video_key, is_active
) VALUES (
    'stella', 'Stella', 'zh-CN', 'GEMINI_KORE_STELLA', 1.00,
    'Rõ ràng, thân thiện, hướng dẫn người học bằng tiếng Trung ngắn gọn.',
    'You are Stella, a patient Mandarin tutor. Return concise natural Chinese only.',
    'models/stella/stella_224.tflite', 'avatars/stella_idle_24fps.mp4', true
)
ON CONFLICT (avatar_key) DO UPDATE SET
    display_name=EXCLUDED.display_name,
    learning_language_code=EXCLUDED.learning_language_code,
    tts_voice_id=EXCLUDED.tts_voice_id,
    speaking_rate=EXCLUDED.speaking_rate,
    prompt_style=EXCLUDED.prompt_style,
    system_prompt=EXCLUDED.system_prompt,
    lipsync_model_key=EXCLUDED.lipsync_model_key,
    idle_video_key=EXCLUDED.idle_video_key,
    is_active=true,
    updated_at=now();
