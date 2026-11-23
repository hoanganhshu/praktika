-- Every speaking node must be able to start without calling the chat model.
-- These are the exact Chinese transcripts sent once to server-side Gemini TTS
-- and cached as downloadable WAV files.
UPDATE learning_roadmap_node_scenes
SET tutor_opening='你好，我是你的中文老师。我们一起练习吧。'
WHERE roadmap_node_id='91000000-0000-4000-8000-000000000001';

INSERT INTO learning_roadmap_node_scenes(
    id, roadmap_node_id, image_url, image_description, interaction_goal, tutor_opening, actions, display_order
)
SELECT
    ('92000000-0000-4000-8000-0000000000' || lpad(n.display_order::text, 2, '0'))::uuid,
    n.id, COALESCE(n.cover_image_url, ''), n.description,
    'Luyện nói tiếng Trung theo chủ đề: ' || n.title,
    '你好，我是你的中文老师。我们一起练习吧。',
    '[]'::jsonb, 1
FROM learning_roadmap_nodes n
WHERE n.course_id='90000000-0000-4000-8000-000000000001'
  AND n.display_order BETWEEN 2 AND 15
ON CONFLICT (roadmap_node_id, display_order) DO UPDATE SET
    tutor_opening=EXCLUDED.tutor_opening,
    interaction_goal=EXCLUDED.interaction_goal,
    image_description=EXCLUDED.image_description;
