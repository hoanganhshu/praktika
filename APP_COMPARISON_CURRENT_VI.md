# SO SÁNH APP HIỆN TẠI VỚI APP PRAKTIKA GỐC

Ngày cập nhật: 01/11/2026  
Project: `C:\Users\ACER\AndroidStudioProjects\Praktika`  
App tham chiếu: bộ APK Praktika trong `reference_apks/` và dữ liệu giải nén trong `.apk_analysis/`

---

## 1. Kết luận tổng quan

App hiện tại đã chuyển phần Android đang chạy từ Flutter sang Kotlin + Jetpack Compose. Native APK đã build thành công và không còn khởi chạy Flutter Engine.

Tuy nhiên, việc chuyển đổi mới hoàn thành ở cấp nền tảng và 5 màn hình chính:

1. Chọn ngôn ngữ.
2. Chọn gia sư.
3. Practice Dashboard.
4. Avatar Tutor.
5. User Profile.

Source Flutter cũ đã bị xóa khỏi working tree theo yêu cầu. Bản Flutter trước migration vẫn có thể xem hoặc khôi phục từ commit Git `0d37fff`. Các màn chưa được viết lại bằng Compose không nằm trong APK Android native hiện tại.

So với app Praktika gốc, app hiện tại mới đạt mức prototype native về UI và navigation. App chưa có hệ thống tài khoản, backend học tập, lưu tiến độ, thanh toán, từ điển thật hoặc hội thoại AI realtime.

> Lưu ý sau khi dọn project: mọi chỗ bên dưới nhắc tới “source/UI Flutter cũ” đều chỉ bản đã lưu trong lịch sử Git ở commit `0d37fff`; working tree hiện tại không còn file Dart hoặc Flutter source.

---

## 2. Luồng chạy thực tế của app hiện tại

### Luồng chính

`Language Selection → Tutor Selection → Practice Dashboard`

Từ Practice Dashboard có hai nhánh đang hoạt động:

- `Practice → Avatar Tutor → Practice`
- `Practice → User Profile → Practice/Tutor Selection`

### Các nhánh chưa hoạt động

- Tab Vocabulary chưa mở màn từ vựng.
- Nút Premium trong Profile chưa mở paywall.
- Chưa có Dictionary.
- Chưa có full onboarding từ màn 02 đến màn 23.
- Chưa có lesson session hoàn chỉnh.
- Chưa có đăng nhập/đăng ký.
- Chưa có phục hồi trạng thái khi đóng app.

---

## 3. So sánh công nghệ

### App hiện tại

- Ngôn ngữ: Kotlin.
- UI: Jetpack Compose.
- Android entry point: `ComponentActivity` và `setContent`.
- Theme: Material 3 và custom `PraktikaTheme`.
- State: `ViewModel`, `StateFlow`, `collectAsState`.
- Kiến trúc: presentation, domain, data.
- Điều hướng: state-based navigation tự viết bằng `AnimatedContent`.
- Dữ liệu: repository interface, use case và mock data source.
- Build: Gradle Kotlin DSL, Android Gradle Plugin 9.1.0.
- Android SDK: compile/target SDK 36, min SDK 24.

### Source Flutter cũ đã xóa

- Các thư mục `lib/`, `test/` và platform Flutter ngoài Android đã được xóa.
- `pubspec.yaml`, `pubspec.lock`, `.metadata` và cấu hình Dart đã được xóa.
- Source trước migration được bảo toàn trong lịch sử Git, commit `0d37fff`.
- Ảnh tham chiếu và tài liệu phân tích không bị xóa.

### App Praktika gốc

Dựa trên APK và asset đã giải nén:

- Có Flutter runtime/Flutter assets.
- Có số lượng lớn SVG icon.
- Có Rive animation.
- Có animation JSON/Lottie.
- Có audio effect cho lesson/game.
- Có TFLite audio encoder.
- Có model lip-sync TFLite riêng cho Tama, Skye, Raven và Noah.
- Có nhiều biến thể model 128 × 128 và 224 × 224.
- Có dấu hiệu kết hợp xử lý AI local với backend server.
- Có tài nguyên cho lesson, transcript, translation, voice feedback, streak và vocabulary.

Không thể xác định toàn bộ backend, model LLM hoặc kiến trúc server chỉ từ APK.

---

## 4. So sánh kiến trúc

### App hiện tại

```text
android/app/src/main/kotlin/com/example/praktika/
├── MainActivity.kt
├── core/
│   ├── designsystem/
│   └── theme/
├── data/
│   ├── datasource/
│   └── repository/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
└── presentation/
    ├── navigation/
    └── screens/
```

Điểm tốt:

- Đã tách UI, domain và data.
- ViewModel không phụ thuộc trực tiếp vào Composable.
- State sử dụng `StateFlow`, phù hợp với Compose.
- Repository interface cho phép thay mock data bằng API/database sau này.
- Theme và component dùng chung đã được tách riêng.
- Android APK không còn phụ thuộc Flutter Engine.

Điểm chưa hoàn thiện:

- ViewModel đang tự tạo dependency thay vì dùng Hilt/Koin.
- Navigation chưa dùng Navigation Compose.
- State navigation chỉ nằm trong `remember`, không phục hồi sau process death.
- Data source hiện là mock/hardcoded.
- Chưa có Room/DataStore.
- Chưa có Retrofit/Ktor/WebSocket.
- Chưa có error model và retry policy thống nhất.
- Chưa chia module theo feature.
- Chưa có unit/UI test native Compose.

### App Praktika gốc

App gốc có phạm vi hệ thống rộng hơn:

- Onboarding nhiều bước.
- User/account/session.
- Lesson catalog và learning progress.
- Subscription/paywall.
- Dictionary/vocabulary.
- Conversation session.
- Audio processing và lip-sync.
- Analytics, notification và remote content có khả năng được điều khiển từ server.

Khoảng cách lớn nhất không nằm ở Compose hay Flutter, mà ở hệ thống dữ liệu và nghiệp vụ phía sau UI.

---

## 5. So sánh từng màn hình

### 01. Language Selection

App hiện tại:

- Đã viết bằng Compose.
- Có ViewModel và StateFlow.
- Có danh sách ngôn ngữ, tìm kiếm và lựa chọn.
- Đã nằm trong runtime flow.
- Bấm tiếp tục chuyển tới Tutor Selection.
- Lựa chọn chưa được lưu bằng DataStore/backend.

App gốc:

- Có nhiều asset cờ và bản dịch.
- Lựa chọn được dùng để cấu hình trải nghiệm học tập.
- Có khả năng lưu vào user profile/server.

Đánh giá: UI và interaction cơ bản đã có; data lifecycle còn thiếu.

### 02. Native Language

App hiện tại:

- Chưa có màn Compose; source Flutter cũ đã xóa và chỉ còn trong lịch sử Git.
- Chưa có màn Compose.
- Không nằm trong APK native hiện tại.

App gốc:

- Dùng ngôn ngữ mẹ đẻ cho bản dịch, phụ đề và giải thích.

Đánh giá: chưa migrate.

### 03. Age Selection

App hiện tại:

- Chưa có màn Compose; source Flutter cũ chỉ còn trong lịch sử Git.
- Compose prototype cũ không tương thích design system và đã không được đưa vào APK build hiện tại.

App gốc:

- Là một bước onboarding.
- Có thể ảnh hưởng nội dung và chính sách người dùng.

Đánh giá: chưa migrate hoàn chỉnh.

### 04. Gender Selection

App hiện tại:

- Chưa có màn Compose; có thể tham chiếu bản Flutter từ Git.
- Chưa có Compose runtime.

App gốc:

- Lưu trong hồ sơ onboarding và có thể dùng để cá nhân hóa cách xưng hô.

Đánh giá: chưa migrate.

### 05. Learning Goal

App hiện tại:

- Chưa có UI Compose; bản Flutter cũ chỉ còn trong Git.
- Chưa có Compose.
- Chưa tác động tới lesson catalog.

App gốc:

- Dùng mục tiêu học để đề xuất bài học và lộ trình.

Đánh giá: chưa migrate và chưa có nghiệp vụ.

### 06. Current Proficiency

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa lưu level vào learning profile.

App gốc:

- Xác định điểm bắt đầu và độ khó bài học.

Đánh giá: chưa migrate.

### 07. Target Proficiency

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa có skill-gap calculation.

App gốc:

- Dùng để xây mục tiêu và tiến độ dài hạn.

Đánh giá: chưa migrate.

### 08. Learning Experience

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Thu thập kinh nghiệm học trước đây để cá nhân hóa onboarding.

Đánh giá: chưa migrate.

### 09. Learning Methods

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa có curriculum engine sử dụng lựa chọn.

App gốc:

- Có thể dùng cho recommendation/personalization.

Đánh giá: chưa migrate.

### 10. Last Study Time

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Có thể quyết định mức warm-up và độ khó ban đầu.

Đánh giá: chưa migrate.

### 11. Learning Context

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa nối lựa chọn với scenario.

App gốc:

- Dùng bối cảnh như công việc, du lịch hoặc giao tiếp để gợi ý lesson.

Đánh giá: chưa migrate.

### 12. Personal Interests

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Có thể dùng sở thích làm chủ đề hội thoại và recommendation.

Đánh giá: chưa migrate.

### 13. Upcoming Event

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Dùng deadline/sự kiện để tạo kế hoạch học ngắn hạn.

Đánh giá: chưa migrate.

### 14. Event Date

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa có deadline calculation.

App gốc:

- Liên kết ngày sự kiện với personalized plan.

Đánh giá: chưa migrate.

### 15. User Name

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.
- Chưa có account/profile để lưu tên.

App gốc:

- Dùng tên trong hồ sơ và hội thoại tutor.

Đánh giá: chưa migrate.

### 16. Few More Questions

App hiện tại:

- Có source Flutter và ảnh tham chiếu.
- Chưa có Compose runtime.

App gốc:

- Là màn chuyển tiếp trong onboarding.

Đánh giá: chưa migrate.

### 17. Vocabulary Survey A1–A2

App hiện tại:

- Có source Flutter cũ và API service có fallback.
- Compose version chưa được đưa vào APK vì prototype cũ không tương thích.
- Tab Vocabulary trong Practice hiện chưa điều hướng.

App gốc:

- Có vocabulary assessment và dữ liệu/server liên quan.

Đánh giá: chưa có runtime native.

### 18. Vocabulary Survey B1–B2

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Là bước tiếp theo của assessment.

Đánh giá: chưa migrate.

### 19. Vocabulary Survey C1–C2

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Đánh giá vốn từ nâng cao.

Đánh giá: chưa migrate.

### 20. Vocabulary Result

App hiện tại:

- Có UI Flutter cũ.
- Chưa có Compose.
- Chưa có scoring engine chung.

App gốc:

- Tổng hợp kết quả và gán level/khuyến nghị.

Đánh giá: chưa migrate và thiếu scoring backend.

### 21. Social Proof

App hiện tại:

- Có source Flutter với dữ liệu marketing hardcoded.
- Chưa có Compose runtime.

App gốc:

- Là màn conversion trong onboarding.

Đánh giá: chưa migrate.

### 22. Personalized Plan Ready

App hiện tại:

- Có giao diện Flutter cũ.
- Chưa có Compose.
- Không có plan generator thật.

App gốc:

- Hiển thị kết quả personalization từ onboarding.

Đánh giá: chưa migrate và thiếu nghiệp vụ.

### 23. Superior Experience

App hiện tại:

- Có source Flutter.
- Chưa có Compose runtime.

App gốc:

- Là màn giới thiệu giá trị AI tutor.

Đánh giá: chưa migrate.

### 24. Tutor Selection

App hiện tại:

- Đã viết bằng Compose.
- Có ViewModel/StateFlow.
- Đã nằm trong runtime flow.
- Có thể chọn tutor và tiếp tục tới Practice.
- Tutor đã chọn mới chỉ nằm trong mock repository/in-memory state.
- Chưa truyền đầy đủ tutor tới AI pipeline thực.

App gốc:

- Có nhiều tutor với avatar/model/voice/personality riêng.
- APK có model lip-sync riêng theo tutor.

Đánh giá: UI và lựa chọn cơ bản đã có; tutor engine còn thiếu.

### 25. Practice Dashboard

App hiện tại:

- Đã viết bằng Compose.
- Có các modality, scenario, topic, streak mẫu.
- Có bottom navigation.
- Có thể mở Avatar Tutor, Tutor Selection và Profile.
- Vocabulary tab chưa được nối.
- Data lấy từ `MockPraktikaDataSource`.

App gốc:

- Có lesson catalog, recommendation, streak và progress thật.
- Nội dung có khả năng được tải từ server.

Đánh giá: giao diện khung đã có; backend và lesson engine chưa có.

### 26. Avatar Tutor

App hiện tại:

- Đã viết bằng Compose.
- Có UI mô phỏng trạng thái tutor, microphone, input và message.
- ViewModel sử dụng coroutine/StateFlow.
- Chưa nối lại service sinh video Flutter cũ.
- Chưa có microphone/ASR/LLM/TTS/lip-sync native thực.

App gốc:

- Có audio encoder và lip-sync TFLite local.
- Có model riêng cho nhiều tutor.
- Có dấu hiệu của conversation backend và voice feedback.

Đánh giá: mới là UI/session mock; khoảng cách AI rất lớn.

### 27. User Profile

App hiện tại:

- Đã viết bằng Compose.
- Có ViewModel và dữ liệu profile mẫu.
- Có thể quay lại Practice hoặc mở Tutor Selection.
- Nút Premium chưa mở paywall.
- Chưa có account persistence.

App gốc:

- Có dữ liệu tài khoản, streak, lesson và subscription thật.

Đánh giá: UI đã có; dữ liệu người dùng chưa có.

### 28. Premium Subscription

App hiện tại:

- Có source Flutter cũ.
- Compose prototype cũ chưa tương thích nên không nằm trong APK native.
- Không có Google Play Billing.
- Không có entitlement hoặc restore purchase.

App gốc:

- Có paywall, subscription lifecycle và purchase backend.

Đánh giá: chưa migrate và chưa có billing.

### 29. Dictionary

App hiện tại:

- Có source Flutter cũ.
- Chưa có Compose runtime.
- Không có dictionary API hoặc database từ đã lưu.

App gốc:

- Có vocabulary/dictionary, word state và learning context.

Đánh giá: chưa migrate.

---

## 6. So sánh dữ liệu

### Dữ liệu app hiện tại

Nguồn chính là `MockPraktikaDataSource`:

- Languages.
- Tutors.
- Practice modalities.
- Practice scenarios.
- Topic cards.
- User profile.
- Streak và progress mẫu.

Đặc điểm:

- Dữ liệu nằm trong source.
- State chỉ tồn tại trong memory.
- Đóng app sẽ mất lựa chọn.
- Không có database local.
- Không có đồng bộ server.
- Không có schema/version/migration.

### Dữ liệu source Flutter cũ

- Phần lớn model và lựa chọn onboarding hardcoded.
- Vocabulary service thử gọi API rồi fallback sang hardcoded.
- Avatar service cũ gọi local GenAvatar bridge và polling video URL.

Hai service này chưa được port sang Kotlin native.

### Dữ liệu app gốc

Dựa trên APK có thể xác nhận:

- Asset giao diện và animation lớn.
- Audio lesson/game.
- TFLite model.
- File bản dịch.
- Dữ liệu cấu hình nhiều tutor.

Những phần nhiều khả năng nằm ở server:

- Account/session.
- Lesson catalog.
- Personalized plan.
- Progress và streak.
- Transcript và conversation history.
- LLM response.
- Subscription entitlement.
- Analytics và experiment config.

---

## 7. So sánh AI và Avatar

### App hiện tại

- Avatar Tutor Compose mới là giao diện mô phỏng.
- Chưa capture microphone.
- Chưa nhận diện giọng nói.
- Chưa gọi LLM.
- Chưa tổng hợp giọng nói.
- Chưa chạy model lip-sync native.
- Chưa phát video/avatar realtime.

### Source Flutter trước migration

- Có `AvatarGenerationService` gọi HTTP.
- Gửi text, avatar ID và voice.
- Polling job mỗi 2 giây.
- Nhận MP4 hoàn chỉnh rồi phát bằng `video_player`.

Đây là pipeline bất đồng bộ, không phải realtime streaming.

### App gốc

- Có audio encoder TFLite.
- Có lip-sync model theo tutor.
- Có khả năng xử lý một phần animation/lip-sync trên thiết bị.
- Phần ASR, LLM, TTS và lesson intelligence có khả năng phụ thuộc server.

---

## 8. Chất lượng build và test

### Kotlin/Compose hiện tại

- `:app:assembleDebug` build thành công.
- Native debug APK đã được tạo.
- Còn warning về icon `VolumeUp` deprecated.
- Gradle còn cảnh báo cấu hình Kotlin cũ do `gradle.properties` kế thừa từ Flutter template.
- Chưa có Compose UI test hoặc native unit test.

### Flutter trước migration

- `flutter analyze` có 7 warning import thừa trong test.
- Nhiều render test sinh ảnh thành công.
- Full test suite từng chạy quá lâu ở nhóm render test và phải dừng.

---

## 9. Mức hoàn thiện hiện tại

### Đã hoàn thành

- Chuyển Android entry point từ Flutter sang Kotlin.
- Thiết lập Jetpack Compose/Material 3.
- Native Gradle build.
- Theme và design system cơ bản.
- Data/domain/presentation skeleton.
- ViewModel và StateFlow.
- 5 màn Compose chính.
- Navigation cơ bản giữa 5 màn.
- Build native APK thành công.

### Chưa hoàn thành

- 24 màn Compose còn lại.
- Full onboarding flow.
- Navigation Compose chuẩn.
- Persistence.
- API/backend.
- Auth/account.
- Lesson engine.
- Dictionary.
- Billing.
- Conversation AI realtime.
- Avatar/lip-sync native.
- Compose tests.
- Pixel comparison giữa Compose và 29 ảnh tham chiếu.

---

## 10. Thứ tự nên tiếp tục

### Giai đoạn 1: Hoàn thành giao diện Compose

1. Native Language.
2. Age/Gender.
3. Learning Goal và Proficiency.
4. Learning Experience/Methods/Context/Interests.
5. Event/Date/Name.
6. Vocabulary A1–C2 và Result.
7. Social Proof/Plan/Superior Experience.
8. Premium.
9. Dictionary.

Mỗi màn cần đối chiếu screenshot Flutter/reference ở cùng kích thước thiết bị.

### Giai đoạn 2: Hoàn thành navigation và state

1. Dùng Navigation Compose.
2. Tạo `OnboardingSession` dùng chung.
3. Dùng `SavedStateHandle`.
4. Thêm DataStore/Room.
5. Khôi phục luồng khi app bị đóng.

### Giai đoạn 3: Backend sản phẩm

1. Retrofit/Ktor client.
2. Auth/token refresh.
3. Lesson/content repository.
4. Progress/streak sync.
5. Dictionary API/cache.
6. Billing và entitlement.

### Giai đoạn 4: AI Tutor

1. Audio capture và VAD.
2. Streaming ASR.
3. Conversation orchestrator.
4. LLM context.
5. Streaming TTS.
6. Lip-sync/avatar renderer.
7. Pronunciation scoring.
8. Retry, interruption và network recovery.

---

## 11. Đánh giá cuối

Việc chuyển sang Kotlin + Jetpack Compose đã thành công ở cấp nền tảng: app Android native build và chạy mà không cần Flutter Engine. Kiến trúc Kotlin hiện tại cũng phù hợp hơn với việc tích hợp Android audio, TensorFlow Lite, camera/microphone và xử lý realtime sau này.

Tuy nhiên, giao diện chưa thể được xem là “không thay đổi” trên toàn bộ app vì chỉ 5/29 màn đã được viết lại bằng Compose. App hiện tại mới giữ được ngôn ngữ thiết kế và cấu trúc của một số màn chính; chưa có đủ màn, đủ dữ liệu và đủ nghiệp vụ để tương đương Praktika gốc.

Ưu tiên gần nhất nên là hoàn thành 24 màn Compose còn thiếu và dựng bộ screenshot test native. Sau khi giao diện đủ, mới nên đầu tư backend và AI pipeline để tránh vừa thay UI vừa thay nghiệp vụ cùng lúc.
