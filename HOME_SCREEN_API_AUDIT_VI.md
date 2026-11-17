# Đối chiếu Home Meliya với code Praktika

Nguồn Praktika: tên package, Page, ViewModel, Bindings, mapper, generated `FromJson` và endpoint lấy trực tiếp từ `libapp.so` phiên bản 4.42.0. Không dùng cache để xác định màn/API.

## Home chính

| Khu vực | Code Praktika xác nhận | Meliya hiện tại | Trạng thái |
|---|---|---|---|
| Lesson roadmap | `LessonsViewModel`, `StudyPlanContent`, `StudyPlanMapper`, `/bff-service/v1/study-plans`, `/api/v15/lessons` | `LessonRoadmapScreen` đọc `study_plan.json` + `lessons.json` qua repository | Đã có |
| Practice catalog | `PracticeCollectionsPage`, `CollectionDetailsPage`, `PracticeCatalogMapper`, `/api/v15/practice/catalog` | `PracticeScreen` và `PracticeCollectionsScreen` đọc `practice_catalog.json` | Đã bổ sung collection; detail sâu còn thiếu |
| Dictionary | Dictionary/flashcard model và `/api/v15/dictionary/words` | `VocabularyScreen` đọc `vocabulary.json` | Đã chuyển khỏi Kotlin hardcode |
| Word of day | `WordOfDayPage`, `/bff-service/v1/words-of-day` | `WordOfDayScreen`, banner Library điều hướng đúng | Đã bổ sung |
| Profile | account/profile schema, `/api/v15/account`, `/api/v15/profile` | `UserProfileScreen` đọc `user_profile.json` | Đã chuyển khỏi Kotlin hardcode |
| Completed lessons | `CompletedLessonsPage`, `get_sessions_with_lessons_v1` | `CompletedLessonsScreen`, mở từ Profile | Đã bổ sung |
| Streak | daily streak schemas, `/api/v15/daily-streaks` | `DayStreakScreen`, mở từ Profile/Lesson | Đã có |
| Tutor/avatar | avatar schemas, `/api/v15/avatars` | `TutorSelectionScreen`, `AvatarTutorScreen` | Có UI; data tutor vẫn cần chuyển sang JSON/API |
| Premium | nhiều Paywall page + subscription | `PremiumScreen` | Có UI; purchase thật chưa làm |

## Màn sâu có trong Praktika nhưng Meliya còn thiếu

1. `CollectionDetailsPage`: chi tiết một bộ chủ đề và danh sách activity.
2. `CustomActivityCreationPage`, review và tutor picker.
3. `LessonPracticeEntryPage`: màn chuẩn bị trước khi vào hội thoại.
4. `LessonPracticePage`: session chat/video hoàn chỉnh, hint, attachment, material.
5. `ContentMaterialSummaryPage`: tổng kết từ vựng/ngữ pháp sau lesson.
6. `SessionResultsPage`, `LessonFeedbackPage`, `PronunciationScorePage`.
7. `LeaderboardPage` và friendship/invitation.
8. Các setting con: speech speed, response length, text size, teaching style, microphone mode và support.

## Thứ tự nên làm tiếp

1. Collection detail + custom activity vì nối trực tiếp từ tab Practice.
2. Lesson entry → lesson session → session result vì là luồng học cốt lõi.
3. Material reading/listening và content summary.
4. Settings con và leaderboard/social.
5. Thay từng fake datasource bằng Retrofit implementation, giữ nguyên repository interface và ViewModel.

