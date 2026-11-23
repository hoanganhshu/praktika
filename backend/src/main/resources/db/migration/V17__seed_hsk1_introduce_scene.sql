UPDATE learning_roadmap_nodes
SET icon_url='handshake', cover_image_url='/api/v1/media/scenes/hsk1/introduce-tea-shop.png'
WHERE id='91000000-0000-4000-8000-000000000001';

INSERT INTO learning_roadmap_node_scenes(
    id, roadmap_node_id, image_url, image_description, interaction_goal, tutor_opening, actions, display_order
) VALUES (
    '92000000-0000-4000-8000-000000000001',
    '91000000-0000-4000-8000-000000000001',
    '/api/v1/media/scenes/hsk1/introduce-tea-shop.png',
    'Hai người trẻ gặp nhau lần đầu ở quán trà sáng, mỉm cười và giơ tay chào. Trên bàn có ấm trà và hai tách trà.',
    'Chào hỏi, hỏi tên và nói rất vui được làm quen.',
    'Chào người học trước, tự giới thiệu tên rồi hỏi người học tên gì.',
    '["greeting with a wave","introducing yourself","asking the learner name","offering tea"]'::jsonb,
    1
) ON CONFLICT (roadmap_node_id, display_order) DO UPDATE SET
    image_url=EXCLUDED.image_url, image_description=EXCLUDED.image_description,
    interaction_goal=EXCLUDED.interaction_goal, tutor_opening=EXCLUDED.tutor_opening, actions=EXCLUDED.actions;

INSERT INTO learning_roadmap_node_vocabulary(roadmap_node_id, dictionary_word_id, display_order, is_core)
SELECT '91000000-0000-4000-8000-000000000001', id,
       CASE word WHEN '朋友' THEN 1 WHEN '认识' THEN 2 WHEN '高兴' THEN 3 ELSE 9 END, true
FROM dictionary_words WHERE word IN ('朋友','认识','高兴')
ON CONFLICT (roadmap_node_id, dictionary_word_id) DO UPDATE SET display_order=EXCLUDED.display_order, is_core=true;
