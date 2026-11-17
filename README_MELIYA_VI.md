# Meliya Android — tổng quan và kế hoạch backend

Tài liệu này phản ánh mã nguồn hiện tại của ứng dụng Android Jetpack Compose tại `android/`. Dữ liệu giả dùng cho phát triển được tách qua repository và `data/datasource`; khi backend sẵn sàng, thay implementation/binding, giữ nguyên contract ở `domain` và UI.

## 1. Tóm tắt

- Ứng dụng học ngoại ngữ, package/application ID: `com.nanova.language.meliya`.
- Luồng chính: khởi động → đăng nhập → chọn ngôn ngữ muốn học → onboarding → chọn gia sư → roadmap bài học; người dùng cũng có thể vào luyện tập, từ vựng, hồ sơ, cài đặt, streak và Premium.
- Onboarding hiện gồm các bước hỏi đáp và đánh giá từ vựng; phần onboarding còn có câu chữ, lựa chọn, từ vựng mẫu tĩnh trong UI catalog. Câu trả lời được ghi qua `OnboardingRepository` vào DataStore.
- Login Firebase email/Google đã có tích hợp. Login vẫn là điểm vào của Startup theo cấu hình hiện tại.
- Chưa có backend sản phẩm được cấu hình. Retrofit hiện chỉ khai báo endpoint dashboard luyện tập; các feature khác hiện dùng mock repository/local preference.

## 2. Công nghệ và phiên bản cấu hình

| Thành phần | Cấu hình |
|---|---|
| Ngôn ngữ/UI | Kotlin 2.4.0, Jetpack Compose, Compose BOM 2025.06.01, Material 3 |
| Android | AGP 9.1.0, compile/target SDK 36, min SDK 24, Java 17 |
| Dependency injection | Hilt 2.60.1, Hilt Navigation Compose 1.3.0 |
| Điều hướng | Navigation Compose 2.9.8; NavController tạo bằng `remember` nên back stack không được lưu qua process death |
| Lưu cục bộ | Preferences DataStore 1.2.1 |
| HTTP | Retrofit 3.0.0 + Gson 3.0.0; API gốc đang để trống/được cấu hình ở DI |
| Đăng nhập | Firebase Auth, Google Credential Manager |
| Test | JUnit 4, kotlinx-coroutines-test, Truth, AndroidX Test, Compose UI test, Hilt Android testing |

Nguồn version: `android/build.gradle.kts`, `android/app/build.gradle.kts`.

## 3. Cấu trúc và quy tắc kiến trúc

```text
android/app/src/main/kotlin/com/nanova/language/meliya/
  core/           theme, design system, tiện ích chung
  di/             Hilt modules và repository bindings
  domain/
    model/        entity/value model độc lập Android/UI
    repository/   contracts của feature
    usecase/      nghiệp vụ và phối hợp luồng dữ liệu
  data/
    datasource/   MockPraktikaDataSource, MockFeatureDataSource
    local/        UserPreferencesDataSource, cache dashboard
    remote/       Retrofit API/DTO và remote dashboard source
    repository/   implementation Firebase, local/mock và feature repositories
  presentation/
    navigation/   ScreenRoute, NavHost, StartupViewModel
    screens/      Compose screen, ViewModel và UI state theo feature
```

Luồng dự kiến: `Compose Screen → ViewModel → UseCase → Repository interface → repository implementation → local/remote source`. UI state là immutable state trong `StateFlow`; thao tác người dùng gọi hàm ViewModel. ViewModel không nên chứa dữ liệu nghiệp vụ mẫu. Mock được giữ ở data layer để có thể thay bằng implementation remote.

## 4. Màn hình và luồng điều hướng

| Màn/route | Vai trò và luồng |
|---|---|
| `startup` | Chọn route tiếp theo theo trạng thái xác thực/onboarding |
| `login` | Đăng nhập email/mật khẩu, tạo tài khoản, reset mật khẩu, Google |
| `language_selection` | Chọn ngôn ngữ đích muốn học |
| `onboarding_flow` | Các màn con: native language, tuổi, giới tính, mục tiêu, trình độ hiện tại/mục tiêu, trải nghiệm, phương pháp, thời điểm học gần nhất, ngữ cảnh/sở thích, tên, câu hỏi/từ vựng, kết quả, social proof, personalized plan, superior experience; câu hỏi lịch sự kiện hiện vẫn có screen/catalog nếu route step được cấu hình |
| `tutor_selection` | Chọn gia sư, nghe thử, hoàn tất onboarding |
| `learn_map` / `lesson` | Roadmap/lesson map, mở bài, chỉnh kế hoạch, Premium, streak; hiện hai route hiển thị chung LessonRoadmapScreen |
| `practice` | Chế độ luyện tập, tình huống nhanh, chủ đề; điều hướng sang avatar tutor |
| `avatar_tutor` | Màn gia sư hội thoại; ngữ cảnh nhận mode/scenario/topic; hội thoại hiện dùng mock repository, tạo video phụ thuộc LiteAvatar bridge chưa được kết nối |
| `vocabulary` | Thư viện từ vựng và điểm vào Premium/flashcard |
| `flashcard` | Ôn thẻ từ, bookmark |
| `user_profile` | Hồ sơ, thông tin học tập và truy cập cài đặt |
| `settings` | Ngôn ngữ, thông báo, widget streak, tài khoản, đăng xuất và liên kết ngoài |
| `notifications` | Cài đặt nhắc học/streak/từ mới |
| `app_language` | Ngôn ngữ hiển thị ứng dụng, tách riêng ngôn ngữ đích |
| `native_language` | Ngôn ngữ mẹ đẻ |
| `adjust_plan` | Thời lượng/ngưỡng mục tiêu, chọn bài hợp lệ trong kế hoạch |
| `day_streak` | Lịch streak theo ngày và tháng |
| `premium` | Màn Premium/plan |

Route được khai báo ở `ScreenRoute.kt`, nối trong `PraktikaNavHost.kt`. Một số hành động trong Settings (liên hệ, mạng xã hội, xóa tài khoản, privacy, v.v.) hiện mới là giao diện/callback, chưa có nghiệp vụ tích hợp hoàn chỉnh.

## 5. Data model, nguồn hiện tại và trạng thái

| Feature | Domain/repository | Nguồn hiện tại | Cần thay khi có backend |
|---|---|---|---|
| Auth | `AuthRepository` | Firebase Auth | Bổ sung đồng bộ hồ sơ/token backend nếu API yêu cầu |
| Ngôn ngữ đích / native / app | `LanguageRepository`, `AppLanguageRepository` | Catalog mẫu + DataStore lựa chọn | API catalog + đồng bộ preference tài khoản |
| Onboarding | `OnboardingRepository`, `OnboardingSession` | DataStore lưu câu trả lời; copy/options/từ vựng khảo sát còn hardcode trong `OnboardingSharedContent.kt` | API profile onboarding, catalog/questions và assessment words/results |
| Tutor | `TutorRepository` | `MockPraktikaDataSource.tutors`; lựa chọn ở DataStore | API danh sách/chi tiết/chọn tutor, media preview |
| Streak / kế hoạch / roadmap / flashcard | Các repository trong `Repositories.kt` | `MockFeatureDataSource` qua `FeatureRepositoryImpls`; lựa chọn/sửa state hiện tạm ở mock | API streak/calendar, learning plan, roadmap/lesson progress, cards/bookmark |
| Practice dashboard | `PracticeRepository` | Có remote/cache path và mock fallback; Retrofit có `GET v1/practice/dashboard` | Backend endpoint thật, DTO/error contract, paging/versioning nếu cần |
| Profile | `UserRepository` | Mock/default profile trong `MockPraktikaDataSource` | API profile, avatar upload, progress aggregate |
| Settings | `AccountSettingsRepository`, `NotificationRepository` | account demo trong `MockFeatureDataSource`; preferences local trong DataStore | API account/settings sync, push token và preferences server |
| Conversation | `ConversationRepository` | Mock initial transcript/reply ở repository data layer | API conversation/session/message, streaming response, feedback, translation/audio |
| Premium | `PremiumRepository` | Danh sách gói mẫu | Google Play Billing + entitlement backend/restore purchases |
| Avatar generation | Hiển thị lỗi bridge hiện trạng | Chưa gọi backend/bridge thực | API tạo job, status/polling hoặc stream, media URL và retry |

**Đã sửa trong đợt này:** dữ liệu streak, learning plan, flashcard, roadmap, account settings được chuyển vào mock data source và repository; ngôn ngữ hiển thị app có repository/DataStore riêng; ViewModel của Settings, roadmap, streak, adjust plan, flashcard, ngôn ngữ lấy dữ liệu qua use case/repository; chọn bài khóa trong Adjust Plan bị chặn; TutorViewModel không còn list tutor fallback và chỉ chấp nhận tutor ID có trong repository; hội thoại Avatar lấy transcript/phản hồi qua ConversationRepository/use case thay vì khai báo mẫu trong ViewModel; Practice không còn khởi tạo bằng mock/fallback list ở presentation; Profile lấy email, streak tuần, streak tốt nhất và bài hoàn thành qua UserProfile domain model/repository thay vì dựng dữ liệu trong UI state.

**Còn hardcode có chủ đích hoặc cần xử lý tiếp:** nội dung copy/options và bộ từ khảo sát onboarding trong `OnboardingSharedContent.kt`; text UI/empty states; các mock trong `MockPraktikaDataSource`, `MockFeatureDataSource`, `RepositoryImpls`; demo response hội thoại; vài thao tác Settings chưa nối. Không dùng dữ liệu tài khoản mẫu như dữ liệu production.

## 6. DataStore hiện dùng

`UserPreferencesDataSource` lưu lựa chọn ngôn ngữ đích, native/app language riêng, tutor, câu trả lời và cờ hoàn tất onboarding, tùy chọn notification và cờ widget streak. Đây là cache/preference phía thiết bị; backend sync chưa hoàn chỉnh. Không lưu bearer token thủ công; Firebase SDK quản lý credential/token.

## 7. API backend cần tạo (đề xuất)

Prefix đề xuất `/v1`; bảo vệ endpoint bằng Firebase ID token (`Authorization: Bearer <Firebase ID token>`), server xác minh token Firebase. Tránh dùng access token của ứng dụng khác.

| Method + endpoint | Mục đích / dữ liệu chính |
|---|---|
| `GET /me`, `PATCH /me` | Đọc/cập nhật hồ sơ, tên, native language, target language, level, avatar |
| `GET /languages?type=target` và `?type=native` | Catalog ngôn ngữ và metadata |
| `GET /onboarding/questions`, `POST /onboarding/answers`, `POST /onboarding/complete` | Cấu hình câu hỏi, lưu câu trả lời, hoàn tất onboarding |
| `GET /tutors`, `PUT /me/tutor` | Danh sách tutor, lựa chọn và preview metadata |
| `GET /learning/plan`, `PATCH /learning/plan` | Kế hoạch học, phút/ngày, mục tiêu và cấu hình |
| `GET /learning/roadmap`, `GET /lessons/{id}`, `POST /lessons/{id}/complete` | Roadmap, nội dung bài, trạng thái tiến độ |
| `GET /streak`, `GET /streak/calendar?month=YYYY-MM`, `POST /learning/sessions` | Streak/calendar, ghi nhận phiên học và cập nhật streak |
| `GET /vocabulary/cards/today`, `PUT /vocabulary/cards/{id}/bookmark` | Bộ thẻ hằng ngày và bookmark |
| `GET /practice/dashboard` | Đã có Retrofit DTO; trả modalities, scenarios, topics |
| `GET /practice/words`, `POST /practice/assessment` | Từ khảo sát, nộp đáp án và đánh giá level |
| `POST /conversations`, `GET /conversations/{id}`, `POST /conversations/{id}/messages` | Tạo phiên, lịch sử, gửi câu; có thể dùng SSE/WebSocket nếu streaming |
| `POST /conversations/{id}/messages/{messageId}/audio` | Tạo/phát audio; có thể tách service speech/TTS |
| `POST /avatar/jobs`, `GET /avatar/jobs/{id}` | Tạo job avatar, trạng thái, video URL/lỗi |
| `GET /notifications/preferences`, `PUT /notifications/preferences`, `POST /devices` | Reminder preferences và push-token registration |
| `GET /premium/plans`, `POST /billing/verify`, `GET /me/entitlements` | Gói, xác minh purchase Play, quyền VIP và restore |
| `DELETE /me` | Yêu cầu xóa tài khoản và dữ liệu liên quan |

Backend cần thống nhất response/error schema, timezone/UTC, IDs ổn định, pagination, idempotency cho purchase/session, và quy tắc khóa bài. API avatar/chat có thể là dịch vụ riêng nhưng app nên gọi qua repository contract.

## 8. Kiểm tra và build

```powershell
cd android
.\gradlew :app:testDebugUnitTest
.\gradlew :app:assembleDebug
```

APK debug: `android/app/build/outputs/apk/debug/app-debug.apk`.

## 9. Kết quả đối chiếu theo prompt review

1. **MVVM/UDF:** các màn feature chính dùng `StateFlow` read-only và ViewModel nhận thao tác qua hàm. Mock data đã rời khỏi các ViewModel streak, plan, flashcard, roadmap, tutor, practice, profile, Avatar transcript và settings. Onboarding còn dùng câu hỏi/copy và danh sách từ tĩnh ở `presentation/screens/onboarding/common/OnboardingSharedContent.kt`; đây là catalog nội dung phiên bản hiện tại, chưa được remote hóa. Một vài UiState vẫn có giá trị mặc định cho nội dung UI/loading.
2. **Compose:** danh sách lựa chọn lớn nên dùng LazyColumn/LazyVerticalGrid và key ổn định; các màn có `verticalScroll` cùng nhiều phần tử cố định phù hợp với số lượng hiện tại. Cần profiling trên thiết bị thật trước khi tối ưu sâu. Không đặt repository call trong composable.
3. **Design system:** màu dark và tím được dùng xuyên nhiều màn nhưng vẫn còn màu cục bộ khai báo trực tiếp trong screen, chưa gom toàn bộ semantic tokens vào theme. Màu flame/calendar còn khác thông số màu nêu trong prompt ở một số nơi; cần pixel review theo Stitch nếu coi việc giữ nguyên visual là tiêu chí.
4. **Navigation:** route tập trung trong `ScreenRoute`/`PraktikaNavHost`; controller dùng `remember` chủ động không khôi phục back stack sau process death. Bottom tabs hiện tạo route navigation chứ chưa phải một scaffold duy trì từng tab stack; cần thống nhất chính sách back stack và deep link trước release.
5. **Unit tests:** `:app:testDebugUnitTest` hiện chạy 58 test thành công, dùng fakes cục bộ. Tests đang bao quát state update chính của feature và một số trường hợp invalid selection/empty data. Compose UI tests tồn tại nhưng chưa được chạy trong bước xác minh này; cần mở rộng cho điều hướng, lỗi mạng/loading/empty, process recreation và accessibility.

### 5 việc nên làm tiếp để sẵn sàng production

1. Chốt API/error contract, auth token Firebase → backend, mapping DTO-domain, retry/timeouts và observability; thay mock repository theo feature.
2. Hoàn thiện dữ liệu profile/lesson progress từ server, đồng bộ offline và xung đột khi nhiều thiết bị.
3. Thêm Play Billing/entitlement server, push token/reminders và luồng xóa tài khoản thực.
4. Chạy Compose UI tests và screenshot/golden tests theo kích thước/font scale; kiểm tra TalkBack, tương phản và edge-to-edge.
5. Hoàn thiện UX lỗi/loading/empty cho từng màn và kiểm tra process death/deep link/back stack trên máy thật.
