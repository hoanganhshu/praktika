CREATE TABLE learning_roadmap_nodes (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL REFERENCES learning_courses(id) ON DELETE CASCADE,
    node_key TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    icon_url TEXT,
    cover_image_url TEXT,
    lesson_count INTEGER NOT NULL DEFAULT 0,
    estimated_minutes INTEGER NOT NULL DEFAULT 0,
    display_order INTEGER NOT NULL,
    UNIQUE (course_id, node_key),
    UNIQUE (course_id, display_order)
);

CREATE TABLE learning_roadmap_node_scenes (
    id UUID PRIMARY KEY,
    roadmap_node_id UUID NOT NULL REFERENCES learning_roadmap_nodes(id) ON DELETE CASCADE,
    image_url TEXT NOT NULL,
    image_description TEXT NOT NULL,
    interaction_goal TEXT NOT NULL DEFAULT '',
    tutor_opening TEXT NOT NULL DEFAULT '',
    actions JSONB NOT NULL DEFAULT '[]'::jsonb,
    display_order INTEGER NOT NULL,
    UNIQUE (roadmap_node_id, display_order)
);

CREATE TABLE learning_roadmap_node_vocabulary (
    roadmap_node_id UUID NOT NULL REFERENCES learning_roadmap_nodes(id) ON DELETE CASCADE,
    dictionary_word_id BIGINT NOT NULL REFERENCES dictionary_words(id) ON DELETE RESTRICT,
    display_order INTEGER NOT NULL,
    is_core BOOLEAN NOT NULL DEFAULT true,
    PRIMARY KEY (roadmap_node_id, dictionary_word_id),
    UNIQUE (roadmap_node_id, display_order)
);

-- Temporary HSK 1 map. Each node is an authored course stage; individual
-- vocabulary/grammar/reading/speaking activities remain nested within it.
INSERT INTO learning_roadmap_nodes(id, course_id, node_key, title, description, lesson_count, estimated_minutes, display_order) VALUES
('91000000-0000-4000-8000-000000000001','90000000-0000-4000-8000-000000000001','introduce','Làm quen và tự giới thiệu','Chào hỏi, nói tên và thông tin cá nhân cơ bản.',16,110,1),
('91000000-0000-4000-8000-000000000002','90000000-0000-4000-8000-000000000001','family','Gia đình và sinh hoạt hằng ngày','Nói về gia đình, một ngày của bạn và sở thích cơ bản.',16,110,2),
('91000000-0000-4000-8000-000000000003','90000000-0000-4000-8000-000000000001','time','Thời gian, ngày tháng và lịch hẹn','Hỏi giờ, nói ngày tháng và hẹn một thời điểm đơn giản.',16,110,3),
('91000000-0000-4000-8000-000000000004','90000000-0000-4000-8000-000000000001','food','Ăn uống và gọi món cơ bản','Gọi đồ ăn, đồ uống và nói điều mình thích.',16,110,4),
('91000000-0000-4000-8000-000000000005','90000000-0000-4000-8000-000000000001','places','Nhà ở và địa điểm quen thuộc','Nói mình ở đâu và hỏi về các địa điểm gần đó.',16,110,5),
('91000000-0000-4000-8000-000000000006','90000000-0000-4000-8000-000000000001','transport','Di chuyển và chỉ đường đơn giản','Hỏi đường, nói đi đến đâu và phương tiện.',16,110,6),
('91000000-0000-4000-8000-000000000007','90000000-0000-4000-8000-000000000001','shopping','Mua sắm, số lượng và giá tiền','Hỏi giá, số lượng và giao dịch đơn giản.',16,110,7),
('91000000-0000-4000-8000-000000000008','90000000-0000-4000-8000-000000000001','school','Trường học và nơi làm việc','Nói về trường, lớp, công việc và hoạt động.',16,110,8),
('91000000-0000-4000-8000-000000000009','90000000-0000-4000-8000-000000000001','health','Cơ thể, sức khỏe và nhờ giúp đỡ','Hỏi thăm sức khỏe và yêu cầu hỗ trợ.',16,110,9),
('91000000-0000-4000-8000-000000000010','90000000-0000-4000-8000-000000000001','hobbies','Sở thích và thời gian rảnh','Nói sở thích, hoạt động giải trí và lời mời.',16,110,10),
('91000000-0000-4000-8000-000000000011','90000000-0000-4000-8000-000000000001','weather','Thời tiết và kế hoạch gần','Nói về thời tiết và dự định hôm nay, ngày mai.',16,110,11),
('91000000-0000-4000-8000-000000000012','90000000-0000-4000-8000-000000000001','social','Trò chuyện xã giao hằng ngày','Duy trì hội thoại ngắn bằng câu hỏi, phản hồi và lời mời.',16,116,12)
ON CONFLICT (course_id, node_key) DO UPDATE SET
 title=EXCLUDED.title, description=EXCLUDED.description, lesson_count=EXCLUDED.lesson_count,
 estimated_minutes=EXCLUDED.estimated_minutes, display_order=EXCLUDED.display_order;
