ALTER TABLE learning_roadmap_node_scenes
    ADD COLUMN IF NOT EXISTS tutor_opening_translation TEXT NOT NULL DEFAULT '';

UPDATE learning_roadmap_node_scenes
SET tutor_opening_translation='Xin chào! Tôi là giáo viên tiếng Trung của bạn. Chúng ta cùng luyện tập nhé.'
WHERE tutor_opening='你好，我是你的中文老师。我们一起练习吧。';
