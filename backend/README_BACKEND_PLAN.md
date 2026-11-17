# Meliya Backend — Implementation Plan

## 1. Mục tiêu

Xây backend Java Spring Boot cho app học tiếng Trung dành cho người Việt, với luồng giống Praktika:

```text
Course → Category → Unit → Activity → Dynamic Activity Content → Material → Learning Session → Progress
```

Backend chỉ trả data/API. Android Compose chịu trách nhiệm render UI theo `activityType` và JSON content được trả về.

## 2. Technology quyết định

| Phần | Công nghệ |
| --- | --- |
| Backend | Java 17, Spring Boot 3.x |
| Data access | Spring Data JPA cho domain CRUD; JDBC cho import/search/báo cáo bulk |
| Database | PostgreSQL 17 |
| Migration | Flyway |
| JSON dynamic content | PostgreSQL `JSONB` + Jackson |
| Local environment | Docker Compose |
| Asset storage | Cloudflare R2 + CDN khi deploy |
| Authentication | Firebase ID token verification hoặc JWT do backend cấp, quyết định ở phase auth |
| API documentation | OpenAPI / springdoc |
| Test | JUnit 5, Spring Boot Test, Testcontainers PostgreSQL |

## 3. Data model đã có

| Layer | Bảng | Trạng thái |
| --- | --- | --- |
| Curriculum | `curricula` | Có |
| Curriculum | `curriculum_categories` | Có |
| Curriculum | `curriculum_units` | Có |
| Curriculum | `curriculum_activities` | Có |
| Ordering | `curriculum_unit_activities` | Có |
| Dynamic content | `activity_contents` | Có, 79 partial / 89 missing |
| Material reference | `activity_material_references` | Có 48 reference |
| Asset metadata | `curriculum_assets` | Có metadata ban đầu |
| Dictionary | `dictionary_words`, `dictionary_word_details`, `grammar_points`, `chinese_characters`... | Có |
| Reference data | `reference_course_levels`, `reference_lessons` | Có, chỉ dùng tham khảo |
| Meliya authored tree | `learning_courses`, `learning_categories`, `learning_units`, `learning_lessons` | Có schema + seed khởi đầu |
| Meliya lesson content | `lesson_vocabulary`, `lesson_sentences`, `lesson_grammar_items`, `lesson_activities`, `lesson_dialogue_lines` | Có schema + seed khởi đầu |
| Learner state | `learner_profiles`, `learner_lesson_progress`, `learner_activity_attempts`, `learner_vocabulary_reviews` | Có schema + local/dev write API; chưa gắn Firebase server verification |
| TTS cache | `tts_audio_cache` | Có API server-side/cache; provider key chỉ nằm trong biến môi trường backend |
| Vocabulary image | `vocabulary_images` | Có URL CDN, trạng thái review và mapping theo `dictionary_word_id` + `sense_key` |
| Media job | `media_jobs` | Có hàng đợi import ZIP/TSV của ảnh Muse, không map theo filename đơn thuần |
| Avatar / voice | `avatar_voice_profiles` | Có metadata API; chưa nối Google voice/provider secret |
| Dictionary audio manifest | `dictionary_audio_assets` | Có schema/importer/read endpoint, chưa public CDN |

Chi tiết model: [PRAKTIKA_ALIGNED_DATA_MODEL.md](docs/PRAKTIKA_ALIGNED_DATA_MODEL.md).

## 4. Phases triển khai

### Phase 0 — Ổn định dữ liệu local

Mục tiêu: dữ liệu import được lặp lại, có thể kiểm tra chất lượng và không phụ thuộc Android.

- [x] Docker PostgreSQL local.
- [x] Flyway migration cho curriculum/activity/material.
- [x] Import course, category, unit, activity, dictionary.
- [x] Import 79 activity body partial.
- [ ] Viết data quality checks: UUID orphan, activity không có unit, asset/material thiếu reference.
- [ ] Tạo endpoint admin chỉ đọc để kiểm tra import run và thống kê data.
- [ ] Lưu checksum/version nguồn do Meliya quản lý cho mỗi lần import.

Kết quả hoàn thành: DB local có thể reset + migrate + import lại bằng một lệnh documented.

### Phase 1 — Read-only Curriculum API

Mục tiêu: Android đọc được lesson map và mở một activity.

API đề xuất:

```text
GET /api/v1/curricula
GET /api/v1/curricula/{curriculumId}
GET /api/v1/curricula/{curriculumId}/categories
GET /api/v1/units/{unitId}
GET /api/v1/units/{unitId}/activities
GET /api/v1/activities/{activityId}
GET /api/v1/materials/{materialId}
```

`GET /activities/{activityId}` trả contract:

```json
{
  "activityId": "uuid",
  "activityType": "VOCABULARY",
  "caption": "...",
  "contentStatus": "PARTIAL",
  "content": {
    "status": "generated",
    "lexis": [],
    "grammar": []
  },
  "materials": [],
  "assets": []
}
```

Việc cần làm:

- [ ] Tạo DTO, service, controller read-only.
- [ ] Không trả `source_payload` thô cho mobile.
- [ ] Phân trang / cache cho danh sách curriculum nếu cần.
- [ ] Trả lỗi chuẩn: `NOT_FOUND`, `CONTENT_NOT_READY`, `VALIDATION_ERROR`.
- [ ] Viết integration test bằng Testcontainers.

Trạng thái: endpoint authored `GET /api/v1/learning/courses`, course tree và lesson detail đã có;
Android roadmap ưu tiên chúng, rồi fallback fixture nếu server local không sẵn sàng.

Việc còn lại: mở activity detail từ response authored, phân biệt trạng thái progress thật và bỏ fallback
khi backend đã được deploy.

### Phase 2 — Meliya authored activity content

Mục tiêu: thay `PARTIAL`/`MISSING` bằng nội dung mà Meliya có quyền sử dụng và lesson chạy được end-to-end.

Không tạo bảng cứng theo từng lesson type. Nội dung vẫn nằm tại `activity_contents.content`.

Schema convention cho body:

```json
{
  "version": 1,
  "steps": [
    {
      "id": "intro-1",
      "type": "MULTIPLE_CHOICE",
      "prompt": "...",
      "options": [],
      "answer": {},
      "explanation": "..."
    }
  ]
}
```

Việc cần làm:

- [ ] Chốt supported step types đầu tiên: `FLASHCARD`, `MULTIPLE_CHOICE`, `REORDER`, `FILL_BLANK`, `LISTEN`, `SPEAK`, `RESULT`.
- [ ] Viết JSON Schema validation cho từng `activityType`/step type.
- [ ] Xây admin import/authoring pipeline (JSON file trước, CMS sau).
- [ ] Tạo activity body mẫu hoàn chỉnh cho 1 unit để test Android.
- [ ] Xây material body cho Reading/Listening theo `materialId`.
- [ ] Upload audio/image do Meliya sở hữu lên R2, lưu URL/version/checksum.

Kết quả hoàn thành: hoàn thành một unit thật từ mở lesson đến kết quả, không cần data source bên ngoài.

### Phase 3 — Authentication và study plan

Mục tiêu: mỗi user có course và điểm bắt đầu riêng.

Bảng cần thêm:

```text
users
user_learning_profiles
study_plans
```

Data tối thiểu:

- User ID từ auth provider.
- Native language = `vi`; target language = `zh-CN`.
- Curriculum, level/start unit, daily goal, active state.

API đề xuất:

```text
POST /api/v1/auth/firebase
GET  /api/v1/me
PUT  /api/v1/me/learning-profile
GET  /api/v1/study-plans/active
POST /api/v1/study-plans
```

Kết quả hoàn thành: Home và lesson map trả đúng plan của user đã đăng nhập.

### Phase 4 — Learning session và progress

Mục tiêu: user học, tạm dừng, tiếp tục; map phản ánh locked/current/completed.

Bảng cần thêm:

```text
learning_sessions
session_results
activity_progress
```

API đề xuất:

```text
POST /api/v1/activities/{activityId}/sessions
PATCH /api/v1/sessions/{sessionId}
POST /api/v1/sessions/{sessionId}/complete
GET /api/v1/study-plans/active/map
```

Quy tắc:

- Completion chỉ được server quyết định.
- Điểm/XP/unlock được tính từ payload kết quả đã validate.
- Session có idempotency key để tránh gửi completion trùng khi mạng chập chờn.
- Progress tách khỏi curriculum tĩnh hoàn toàn.

Kết quả hoàn thành: restart app/process không làm mất tiến độ server-side.

### Phase 5 — Material media, TTS và speaking

Mục tiêu: Reading/Listening/Speaking có media do Meliya quản lý.

TTS flow:

```text
Mobile gửi text + avatar/voice config
→ backend validate + cache theo content hash
→ Google Cloud TTS
→ audio lưu Cloudflare R2
→ backend trả signed/public CDN URL
```

Bảng cần thêm khi bắt đầu TTS:

```text
tts_jobs
tts_audio_cache
```

Speaking có thể dùng cùng `learning_sessions`; transcript, user response và feedback lưu trong `session_results`/JSON payload ban đầu. Chỉ tách bảng khi query/reporting thực sự cần thiết.

Kết quả hoàn thành: một activity Speaking có voice nhân vật, session và kết quả.

### Phase 6 — Practice và spaced repetition

Chỉ làm sau khi progress core đã ổn định.

- [ ] Tạo review queue từ activity result và dictionary word IDs trong activity body.
- [ ] Bảng `word_review_states` cho interval, ease, next review, mistake count.
- [ ] API daily practice queue và submit result.
- [ ] Không sao chép practice content, audio hoặc exercise assets của bên thứ ba.

## 5. Quy tắc API/data quan trọng

1. API public chỉ trả DTO, không trả raw `source_payload` hay credential.
2. `contentStatus = MISSING` phải có response rõ ràng để Android hiển thị fallback, không crash/blank screen.
3. `activityType` quyết định Compose renderer; database không cần migration khi thêm một type mới.
4. Asset URL phải do backend cấp hoặc qua CDN Meliya; mobile không hard-code URL nguồn ngoài.
5. Các payload JSON phải versioned (`version`) để app cũ vẫn đọc được.
6. Mọi endpoint thay đổi state cần auth, authorization và idempotency phù hợp.
7. Content source chỉ dùng làm tham khảo cấu trúc; production thay bằng content/asset do Meliya tự tạo hoặc có license.

## 6. Test plan

| Nhóm | Test bắt buộc |
| --- | --- |
| Flyway | Empty DB migrate tới schema mới nhất. |
| Importer | Re-run không tạo duplicate; invalid JSON báo lỗi rõ. |
| Curriculum API | Thứ tự category/unit/activity đúng; không trả raw source payload. |
| Activity API | Type/content mapping đúng; `MISSING` có response đúng. |
| Session | Complete hai lần không cộng XP hai lần. |
| Progress | Unlock chỉ xảy ra khi completion hợp lệ. |
| Auth | User không đọc/ghi progress của user khác. |
| TTS | Cùng input dùng cache; job fail có retry/status. |

## 7. Thứ tự thực hiện ngay

1. Xong Phase 0: quality checks + admin data summary.
2. Làm Phase 1: read-only APIs cho curriculum/activity/material.
3. Tạo một unit content do Meliya biên soạn ở Phase 2.
4. Kết nối Android Lesson/Home với API Phase 1.
5. Sau đó mới bắt đầu auth, study plan, session và progress ở Phase 3–4.

## 8. Definition of Done cho MVP lesson

MVP đạt khi một user có thể:

1. Chọn course tiếng Trung.
2. Nhìn thấy lesson map từ backend.
3. Mở unit/activity hiện tại.
4. Hoàn thành một activity bằng content Meliya.
5. Backend lưu session/result/progress.
6. Mở lại app vẫn thấy node completed và node tiếp theo unlocked.
