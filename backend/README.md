# Meliya Backend (local learning data)

Backend Java 17 + Spring Boot + PostgreSQL cho Meliya tiếng Trung–Việt. Dữ liệu imported/reference
và nội dung lesson do Meliya biên soạn được tách biệt: app chỉ dùng endpoint `learning` cho course thật.

`curricula`/`curriculum_categories`/`curriculum_units`/`curriculum_activities` là curriculum chính.
`reference_course_levels`/`reference_lessons` chỉ là metadata lesson tham khảo, được tách riêng và không dùng cho luồng học chính.

Không import ở giai đoạn này: lesson bundle chưa đủ, audio, ảnh, video, animation và dữ liệu riêng tư trong `appdata/`.

## Chạy PostgreSQL

```powershell
cd backend
docker compose up -d
```

## Import dữ liệu

```powershell
$env:DATA_IMPORT_ENABLED='true'
$env:DATA_IMPORT_ROOT='C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\dataLearnLanguage'
mvn spring-boot:run '-Dspring-boot.run.arguments=--spring.main.web-application-type=none'
```

Importer dùng upsert nên có thể chạy lại. Mỗi lần chạy được ghi vào bảng `import_runs`.

## Import curriculum course/unit/lesson export

```powershell
$env:DATA_IMPORT_ENABLED='true'
$env:PRAKTIKA_CURRICULUM_IMPORT_ROOT='C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\game3DNew\game3d\Docs\praktika_local\api_export\direct_chinese_course_unit_lesson_api'
$env:PRAKTIKA_ACTIVITY_CONTENT_IMPORT_ROOT='C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\game3DNew\game3d\Docs\praktika_local\api_export\activity_contents'
mvn spring-boot:run '-Dspring-boot.run.arguments=--spring.main.web-application-type=none'
```

## Import HSK level mapping

```powershell
$env:DATA_IMPORT_ENABLED='true'
$env:HSK_VOCABULARY_IMPORT_ROOT='C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\dataLearnLanguage\staging\hsk-vocabulary'
mvn spring-boot:run '-Dspring-boot.run.arguments=--spring.main.web-application-type=none'
```

Importer chỉ thêm metadata HSK và exact mapping tới `dictionary_words`; không ghi đè dictionary, curriculum hay content lesson.

Các bảng import là `curricula`, `curriculum_categories`, `curriculum_units`, `curriculum_activities`,
`curriculum_unit_activities`, `activity_contents`, `activity_material_references`, `curriculum_assets`.
Chỉ body HTTP 200 được nhập vào `activity_contents`; HTTP 400 được giữ là thiếu nội dung. Không import
`userId`, session hoặc user progress.

## Seed lesson Meliya do đội nội dung biên soạn

Seed hiện có là một lesson khởi đầu nhỏ để kiểm tra cả pipeline (`Xin chào!`): từ vựng, câu mẫu,
ngữ pháp, flashcard, luyện nói và hội thoại. Nghĩa tiếng Việt trong file seed được biên soạn thủ công;
không lấy từ công cụ dịch tự động.

```powershell
$env:AUTHORED_SEED_IMPORT='true'
mvn spring-boot:run '-Dspring-boot.run.arguments=--spring.main.web-application-type=none'
```

File nguồn được liệt kê trong `src/main/resources/seed/authored_manifest.json`. Mỗi seed là một file JSON
course/category/unit/lesson độc lập; importer gộp chúng theo UUID, vì vậy editor có thể thêm lesson mới mà
không phải sửa code Java. Ba lesson HSK 1 hiện có là `Xin chào!`, `Bạn khỏe không?` và `Một, hai, ba`.
Quy ước biên soạn thủ công: [AUTHORED_LESSON_FORMAT.md](docs/AUTHORED_LESSON_FORMAT.md).
Khung HSK 1 đã có đủ 12 category theo catalog; chỉ C01 và C07 đang có unit/lesson `PUBLISHED`.
Các category còn lại là khung `DRAFT` có chủ đích, không được hiển thị như lesson có thể học cho tới khi
editor thêm unit/lesson và duyệt nội dung.

API học chỉ trả course có `is_published=true` và lesson có `publish_status=PUBLISHED`. Vì vậy catalog,
danh sách candidate từ hoặc bản nháp HSK2–HSK9 có thể được lưu để đội nội dung biên soạn mà không vô tình
hiện trên mobile. Chỉ khi một lesson đã có nghĩa Việt được biên soạn thủ công, câu mẫu, activity và dialogue
được review thì mới đổi sang `PUBLISHED`.

## Chạy API

```powershell
mvn spring-boot:run
```

Kiểm tra dữ liệu:

```text
GET http://localhost:8080/api/v1/data/summary
GET http://localhost:8080/actuator/health
GET http://localhost:8080/api/v1/learning/courses
GET http://localhost:8080/api/v1/learning/courses/{courseId}/tree
GET http://localhost:8080/api/v1/learning/lessons/{lessonId}
GET http://localhost:8080/api/v1/practice/dashboard
```

TTS request boundary (không nhận hay trả provider secret trên mobile):

```json
POST /api/v1/tts/requests
{
  "text": "你好！",
  "languageCode": "cmn-CN",
  "avatarKey": "meliya-guide",
  "speakingRate": 0.9,
  "emotion": "friendly"
}
```

API chỉ tạo/tái sử dụng một `tts_audio_cache` record `PENDING`. Worker backend là thành phần duy nhất
được phép dùng Google Cloud TTS credential, upload file do Meliya tạo sang R2/CDN rồi đổi status thành `READY`.
Mobile chỉ poll `GET /api/v1/tts/requests/{cacheKey}`; không nhận hoặc gửi provider voice ID/credential.

`GET /api/v1/avatars` trả metadata avatar/voice an toàn cho client. `tts_voice_id` chỉ tồn tại trong bảng
server-side và worker ánh xạ nó sang cấu hình Google Cloud trong secret server; endpoint không trả khóa này.

### Progress và SRS (local/dev contract)

```text
POST /api/v1/learners
GET  /api/v1/learners/{learnerId}
POST /api/v1/learners/{learnerId}/lessons/{lessonId}/start
POST /api/v1/learners/{learnerId}/lessons/{lessonId}/complete
POST /api/v1/learners/{learnerId}/activities/{activityId}/attempts
POST /api/v1/learners/{learnerId}/vocabulary/{wordId}/reviews
GET  /api/v1/learners/{learnerId}/flashcards
GET  /api/v1/learners/{learnerId}/courses/{courseId}/lesson-progress
```

`complete` cộng XP duy nhất ở lần hoàn thành đầu, cập nhật streak theo ngày và tạo state `AVAILABLE`
cho lesson kế tiếp trong cùng course. Với lesson có activity, server chỉ cho complete khi mọi activity đã có
attempt `passed`; điểm complete là trung bình score attempt đã pass, không lấy score client gửi lên. Review dùng schedule SM-2-inspired: `quality` 0–5, sai sẽ quay
về `LEARNING` sau 10 phút; đúng sẽ giãn 1 ngày, 6 ngày rồi theo ease factor. Hiện `learnerId` là UUID
local; trước production phải thay bằng subject đã xác thực Firebase ở server, không tin UUID do client tự gửi.

### Liên kết Android hiện có

Ứng dụng Compose dùng `MELIYA_BASE_URL` (mặc định emulator là `http://10.0.2.2:8080/`). Khi người học mở
một lesson từ roadmap, `LessonContentRepository` lấy hội thoại từ endpoint lesson; đồng thời
`LearnerProgressRepository` tạo profile anonymous đúng một lần nếu máy chưa có và gọi endpoint `start`.
UUID profile chỉ được lưu trong DataStore với key `meliya_learner_id`; nó chưa phải cơ chế đăng nhập production.

Mobile **không** tự gọi `complete` khi chỉ mở lesson hoặc gửi một chat message. Chỉ gọi `complete` khi luồng
bài học có một hành động hoàn tất thật; score thực tế được server tính từ attempt đã pass. Tương tự, review flashcard chỉ
gọi endpoint review sau khi có quality 0–5 do người học chọn.

Lesson mobile cũng hiển thị các `lesson_activities` do server trả về. Với `MULTIPLE_CHOICE`, mobile gửi
`selectedIndex` sau khi người học chọn đáp án; với `FLASHCARD` và `SPEAK_REPEAT`, mobile chỉ gửi attempt sau
khi người học chủ động xác nhận đã luyện. Attempt không cộng XP và không gọi `complete`; riêng đánh giá phát âm
chưa được triển khai vì cần STT/scoring server đáng tin cậy, nên không được giả lập điểm phát âm.

`GET /flashcards` là queue review dành cho mobile: chỉ lấy `lesson_vocabulary` thuộc lesson `PUBLISHED` do
Meliya biên soạn, có `dictionary_word_id`, và đang chưa review hoặc đã đến `due_at`. Nó không đưa toàn bộ
từ từ dictionary/import bên thứ ba vào trải nghiệm học. Mobile có ba thẻ Trung–Việt fallback chỉ cho trường hợp
development server chưa chạy; fallback không được đồng bộ thành review backend.

`GET /courses/{courseId}/lesson-progress` trả progress thuộc đúng learner cho roadmap. Nếu learner chưa có
progress, lesson `PUBLISHED` đầu tiên được tính `AVAILABLE`, các lesson tiếp theo `LOCKED`; `start` chuyển lesson
đó thành `IN_PROGRESS`, còn `complete` đánh dấu `COMPLETED` và mở lesson kế tiếp. Đây là endpoint mobile dùng
để render node map, thay vì tự suy diễn thứ tự node ở client.

Server cũng kiểm tra unlock khi nhận `start`: client không thể gọi thẳng một lesson phía sau nếu các lesson
`PUBLISHED` đứng trước trong cùng course chưa `COMPLETED`. Điều kiện này song song với node map để UI và API
không lệch trạng thái.

Mobile lấy `current_streak`, `longest_streak` và XP từ `GET /learners/{learnerId}`. Backend hiện chỉ lưu ngày
học gần nhất và streak liên tiếp, chưa lưu bảng lịch hoạt động theo từng ngày; vì vậy lịch streak trên mobile
được suy ra từ số ngày liên tiếp, còn số gem luôn là `0` cho tới khi product bổ sung economy schema thật.

`GET /api/v1/avatars` là nguồn metadata tutor/voice cho Android. App lưu `avatar_key` đã chọn trong DataStore;
khi API online, danh sách tutor được lấy từ server thay vì danh sách mock. API không trả credential, provider
voice name hoặc `tts_voice_id`; các giá trị đó chỉ tồn tại trong profile server-side.

`GET /api/v1/practice/dashboard` tạo discovery data từ category/unit/lesson `PUBLISHED`: topics là category có
lesson publish, scenario là lesson publish đầu tiên, còn ba modality là entry point product-owned. Android dựng
collection practice từ dashboard này, thay vì lấy catalog practice từ `FakeHomeDataSource`.

### Dictionary audio local

Importer lập manifest cho audio từ điển theo `dictionary_words.id`, không theo audio ID rời.
Khi chạy API, cấu hình thêm đường dẫn root dữ liệu để stream audio local:

```powershell
$env:MELIYA_MEDIA_ROOT='C:\Users\ACER\Downloads\DriverHocLieuSV_2024-5-8\DriverHocLieuSV_2024-5-8\dataLearnLanguage'
```

```text
GET /api/v1/data/dictionary/words/{wordId}/audio?voice=0
```

`voice=0` là biến thể mặc định hiện được xác nhận có mapping. Endpoint trả `404` mặc định, kể cả khi đã mount
nguồn audio ngoài. Chỉ môi trường nghiên cứu cục bộ, sau khi có quyền phù hợp, mới bật
`MELIYA_ALLOW_EXTERNAL_SOURCE_AUDIO=true`; production phải chuyển asset do Meliya sở hữu sang R2/CDN.

Thông tin PostgreSQL local mặc định:

```text
Database: meliya
Username: meliya
Password: meliya_local
Port: 5432
```

Production phải thay toàn bộ credential bằng secret của môi trường triển khai.
