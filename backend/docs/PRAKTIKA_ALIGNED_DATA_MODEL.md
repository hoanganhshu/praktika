# Meliya data model — hướng Praktika

Phạm vi hiện tại: course tiếng Trung dành cho người nói tiếng Việt. Tài liệu này chỉ mô tả model bám theo luồng `course → category → unit → activity → dynamic content → material/session` của Praktika; không tạo các bảng cố định riêng cho Reading, Listening, Speaking, Vocabulary hoặc Grammar.

## Nguyên tắc

- `curriculum_activities` chỉ là metadata để vẽ lesson map và điều hướng.
- Mobile chọn Compose renderer bằng `activity_type`.
- Nội dung thực thi nằm trong một JSON động ở `activity_contents.content`.
- Reading/Listening có thể trỏ tới `material_id`; chi tiết material được lấy qua endpoint riêng.
- Session và progress là dữ liệu runtime theo user, không nằm trong curriculum tĩnh.
- Chỉ dùng nội dung/asset do Meliya có quyền sử dụng khi đưa vào production.

## Data curriculum hiện có

| Entity | Bảng | Trạng thái | Vai trò |
| --- | --- | --- | --- |
| Course | `curricula` | Có 1 | Khoá học gốc, ngôn ngữ, caption và metadata hiển thị. |
| Category | `curriculum_categories` | Có 8 | Nhóm unit trên lesson map. |
| Unit | `curriculum_units` | Có 48 | Một chặng học thuộc category. |
| Activity | `curriculum_activities` | Có 168 | Node lesson: caption, thumbnail, position, replayable, content status. |
| Unit–activity order | `curriculum_unit_activities` | Có 168 liên kết | Activity nào nằm trong unit nào, ở vị trí nào. |
| Dynamic activity body | `activity_contents` | Có 79 `PARTIAL`, 89 `MISSING` | JSON body mà mobile dùng để render lesson. |
| Material reference | `activity_material_references` | Có 48 | Pointer từ activity Reading/Listening tới `material_id`. |
| Asset catalog | `curriculum_assets` | Có 29 metadata | Metadata cho image/audio/video/animation; chưa phải thư viện media hoàn chỉnh. |

## Data cần bổ sung

| # | Nhóm | Vị trí theo model Praktika | Cần có | Dùng để làm gì |
| ---: | --- | --- | --- | --- |
| 1 | Activity body hoàn chỉnh | `activity_contents.content` | JSON theo `activity_type`: step, instruction, prompt, option, answer, explanation, XP/rule nếu có. | Mobile mở và chạy một activity. |
| 2 | Activity type | `activity_contents.activity_type` | `VOCABULARY`, `GRAMMAR`, `READING`, `LISTENING`, `SPEAKING` hoặc type Meliya tự định nghĩa. | Chọn Compose renderer phù hợp. |
| 3 | Reading/Listening material body | API/bảng material theo `material_id` | Passage, transcript, translation, audio asset reference, question flow. | Activity chỉ có reference; material API trả body thật. |
| 4 | Media file và URL | Object storage/CDN + `curriculum_assets` | Audio, image, avatar animation/video do Meliya sở hữu; MIME type, checksum, URL/version. | Hiển thị lesson, phát audio và animation. |
| 5 | Study plan | Bảng runtime mới `study_plans` | User, curriculum, level/start point, goal, schedule, active status. | Xác định course/unit/activity đang học cho từng user. |
| 6 | Progress | Bảng runtime mới `activity_progress` | User, activity, state, attempt, score, completed time, last position. | Vẽ node locked/current/completed và resume lesson. |
| 7 | Learning session | Bảng runtime mới `learning_sessions` | User, activity, session status, started/finished time, session payload. | Lưu một lượt học đang diễn ra. |
| 8 | Session result | Bảng runtime mới `session_results` | Session, answer/result payload, score/XP, completion decision. | Kết thúc activity và cập nhật progress. |

## Nội dung đang có trong `activity_contents`

79 response HTTP 200 đã được import, với các đặc điểm:

- Đều có JSON body gồm `status`, `lexis`, `grammar`.
- `status` trong body là `generated`.
- Có 258 lexis entries trong 53 activity.
- Có 26 grammar entries trong 26 activity.
- Chúng được đánh dấu `PARTIAL`, không phải activity hoàn chỉnh.
- 89 response HTTP 400 không được import body và vẫn là `MISSING`.

Phân bố 79 body partial:

| Activity type | Số body |
| --- | ---: |
| `VOCABULARY` | 24 |
| `GRAMMAR` | 16 |
| `READING` | 30 |
| `LISTENING` | 3 |
| `SPEAKING` | 6 |

## Dynamic JSON contract

Mobile không dựa vào bảng cứng. API trả về `activityType` và `content`; renderer đọc đúng schema của type đó.

```json
{
  "activityId": "uuid",
  "activityType": "READING",
  "contentStatus": "AVAILABLE",
  "content": {
    "status": "generated",
    "lexis": [],
    "grammar": [],
    "materialId": "uuid",
    "steps": []
  }
}
```

`steps` chỉ là convention của Meliya khi có content do mình biên soạn. Ví dụ một step có thể là `INTRO`, `FLASHCARD`, `MULTIPLE_CHOICE`, `REORDER`, `FILL_BLANK`, `LISTEN`, `SPEAK` hoặc `RESULT`. Backend không cần thay đổi schema database nếu thêm loại activity/step mới.

## Material contract

Với activity có material, activity body chỉ cần trỏ reference:

```json
{
  "materialId": "uuid",
  "materialType": "READING"
}
```

Material endpoint trả body động riêng:

```json
{
  "materialId": "uuid",
  "materialType": "READING",
  "content": {
    "title": "...",
    "passage": "...",
    "translation": "...",
    "questions": []
  },
  "assets": []
}
```

Với `LISTENING`, `content` có thể thêm `transcript` và `assets` trỏ audio Meliya; với `SPEAKING`, `content` có thể có scenario/turn nhưng vẫn là JSON động.

## Runtime contract

Sau khi user mở activity, backend tạo session. Khi hoàn tất, mobile gửi kết quả; backend quyết định progress/unlock. Curriculum tĩnh không bị sửa bởi tiến độ của một user.

```text
GET  /api/v1/study-plans/active
GET  /api/v1/activities/{activityId}
GET  /api/v1/materials/{materialId}
POST /api/v1/activities/{activityId}/sessions
POST /api/v1/sessions/{sessionId}/complete
```

Các endpoint là contract đề xuất cho Meliya, không phải endpoint sao chép từ Praktika.
