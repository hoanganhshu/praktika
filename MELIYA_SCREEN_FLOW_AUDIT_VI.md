# Rà soát màn hình và luồng Meliya so với Praktika tham chiếu

Ngày rà soát: 01/11/2026  
Phạm vi: source Android Kotlin/Compose trong `android/app/src/main`, tài liệu/ảnh tham chiếu trong `docs/screens`, `reference_apks/` và `.apk_analysis/`.

## Kết luận sau khi chuyển các màn cũ sang Compose

Source Flutter tại commit `0d37fff` có 29 feature folders. Các màn 02–23 trước đây đã bị xóa cùng Flutter source, nay được dựng lại trong Compose dưới một wizard `onboarding_flow`; màn 01 và 24–29 dùng các feature Compose hiện có, trong đó một số UI đã được chỉnh để khớp ảnh/source cũ hơn.

Các route hiện hành trong workspace:

| Route | Màn/luồng |
|---|---|
| `startup` | Chọn Login, onboarding đầu, hoặc Practice theo phiên Firebase và cờ `isCompleted` |
| `login` | Đăng nhập |
| `language_selection` | Chọn ngôn ngữ học (01) |
| `onboarding_flow` | Các trang 02–23; trang hiện tại chỉ nằm trong `remember`, câu trả lời lưu DataStore |
| `tutor_selection` | Chọn gia sư (24) |
| `practice` | Dashboard (25) |
| `avatar_tutor` | Tạo video gia sư (26) |
| `user_profile` | Hồ sơ (27) |
| `premium` | Gói Premium (28) |
| `vocabulary` | Từ điển (29) |

`Age Selection` và `Native Language` giờ đã được dựng lại thành các trang trong flow Compose. Không tạo 22 route NavHost riêng: wizard giữ tiến trình bằng `remember`; khi process chết, người dùng mở lại từ bước onboarding đầu, còn các câu trả lời đã lưu vẫn nằm trong DataStore. Startup đưa user đã hoàn tất onboarding vào Practice.

Git history xác nhận các màn Flutter cũ nằm trong `0d37fff`; commit `23baf89` xóa source Flutter. Source Compose hiện được rà soát là working tree chưa commit, nên HEAD chưa chứa bộ source hiện tại. Màn avatar cũ được xác định từ source Flutter vì `docs/screens/26_avatar_tutor_session.png` trùng với ảnh chọn gia sư số 24.

**Review giao diện:** đã dùng screenshot 01–29 và source Flutter làm căn cứ, đồng thời khôi phục asset tutor/restaurant/transition. Không có thiết bị Android kết nối (`adb devices` không liệt kê thiết bị), nên chưa thể chụp màn Compose thực tế và đo pixel sai khác. Vì vậy chưa thể xác nhận pixel-perfect; cần chạy trên thiết bị/emulator và so từng ảnh trước khi gọi là “giống hệt”.

## Bảng đối chiếu theo màn tham chiếu

| # | Màn/luồng của app tham chiếu | Trạng thái chính xác trong Meliya | Thiếu hoặc vấn đề logic | Đề xuất sửa | Ưu tiên |
|---|---|---|---|---|---|
| 00 | Đăng nhập/tài khoản | **ĐÃ CÓ — CẦN SỬA**: màn đăng nhập email/Google và Firebase Auth có trong source. `android/app/google-services.json` hiện mang package `com.nanova.language.meliya` và có OAuth client. Người dùng cho biết đã cấu hình Firebase Console; trạng thái bật provider chưa được xác minh trực tiếp từ console. | Chưa có đăng xuất/đổi tài khoản; profile chưa gắn theo UID. Cấu hình file không tự chứng minh đăng nhập Google thực tế đã chạy thành công trên thiết bị. | Giữ cấu hình JSON hiện tại; xác minh build + chạy thử email, reset mật khẩu, Google trên thiết bị; sau đó nối profile theo UID và thêm đăng xuất. | P0 |
| 01 | Chọn ngôn ngữ học | **ĐÃ CÓ — ĐÃ CHỈNH UI**: danh sách/thứ tự cờ, ô trống và mặc định tiếng Thái theo ảnh cũ.| Cần xác nhận runtime bằng screenshot; đã nối tiếp sang onboarding bước 02. | So giao diện trên emulator/device khi có thiết bị. | P1 |
| 02 | Chọn ngôn ngữ mẹ đẻ | **ĐÃ PORT — ONBOARDING COMPOSE, BƯỚC 02**: danh sách/chọn ngôn ngữ mẹ đẻ và lưu câu trả lời DataStore. | Nội dung lựa chọn hiện tĩnh; chưa ảnh hưởng nội dung bài/tutor. | Nối lựa chọn vào cấu hình hồ sơ và phiên học khi backend/session sẵn sàng. | P1 |
| 03 | Chọn độ tuổi | **ĐÃ PORT — ONBOARDING COMPOSE, BƯỚC 03**: lưới nhóm tuổi theo ảnh tham chiếu; lựa chọn được lưu khi tiếp tục. | Chưa dùng nhóm tuổi để cá nhân hóa nội dung. | Nối trường tuổi vào hồ sơ/chính sách cá nhân hóa nếu sản phẩm yêu cầu. | P2 |
| 04 | Giới tính/xưng hô | **ĐÃ PORT — BƯỚC 04**: 3 lựa chọn giới tính/xưng hô và ghi câu trả lời. | Thiếu tuỳ chọn cách xưng hô nếu tutor dùng thông tin này. | Ưu tiên tuỳ chọn xưng hô hoặc bỏ qua; cho phép Skip và giải thích mục đích. | P2 |
| 05 | Mục tiêu học | **ĐÃ PORT — BƯỚC 05**: chọn mục tiêu học. | Không phân biệt học vì công việc, du lịch, thi cử hay giao tiếp. | Thêm lựa chọn nhiều mục tiêu; dùng trong scenario, lesson và đề xuất nội dung. | P1 |
| 06 | Trình độ hiện tại | **ĐÃ PORT — BƯỚC 06**: lưới tự đánh giá trình độ. | Dashboard và tutor không có level đầu vào đáng tin. | Thêm tự đánh giá CEFR ngắn hoặc placement test; lưu điểm và độ tin cậy. | P1 |
| 07 | Trình độ mục tiêu | **ĐÃ PORT — BƯỚC 07**: chọn trình độ mục tiêu. | Không có mục tiêu đo lường/skill gap. | Chọn level đích và hạn mục tiêu; hiển thị khoảng cách cần học. | P1 |
| 08 | Kinh nghiệm học trước đây | **ĐÃ PORT — BƯỚC 08**: chọn nhiều trải nghiệm học trước đây. | Không biết cách học nào người dùng đã thử hoặc gặp khó. | Thêm câu hỏi ngắn, có “Chưa từng học/Không muốn trả lời”. | P2 |
| 09 | Phương pháp học ưa thích | **ĐÃ PORT — BƯỚC 09**: chọn nhiều phương pháp học. | Chưa cá nhân hóa luyện nói, nghe, đọc, ngữ pháp. | Cho chọn nhiều phương pháp; dùng để xếp modality và lesson. | P1 |
| 10 | Thời gian học gần nhất/thói quen | **ĐÃ PORT — BƯỚC 10**: chọn thời điểm học gần nhất. | Chưa có lịch học hoặc cường độ phù hợp. | Hỏi lịch rảnh/thời lượng mục tiêu; dùng cho daily goal và nhắc học. | P2 |
| 11 | Bối cảnh sử dụng ngôn ngữ | **ĐÃ PORT — BƯỚC 11**: chọn nhiều bối cảnh sử dụng. | Scenario dashboard là dữ liệu chung, không theo nhu cầu cá nhân. | Thu thập bối cảnh (công việc, du lịch, học tập…); lọc/gợi ý scenario tương ứng. | P1 |
| 12 | Sở thích cá nhân | **ĐÃ PORT — BƯỚC 12**: chọn nhiều sở thích. | Topic cards hiện cố định, không theo người học. | Thu thập chủ đề yêu thích dạng multi-select; truyền vào bài và hội thoại. | P2 |
| 13 | Sự kiện/mốc sắp tới | **ĐÃ PORT — BƯỚC 13**: chọn sự kiện sắp tới hoặc không có sự kiện. | Không có mục tiêu ngắn hạn theo phỏng vấn/chuyến đi/kỳ thi. | Thêm sự kiện tùy chọn; nếu bỏ qua vẫn hoàn thành onboarding. | P2 |
| 14 | Ngày sự kiện | **ĐÃ PORT — BƯỚC 14**: DatePicker chọn ngày sự kiện. | Không thể lập kế hoạch ngược theo deadline. | Date picker có timezone, validation và cập nhật được; không bắt buộc nếu không chọn sự kiện. | P2 |
| 15 | Tên người học | **ĐÃ PORT — BƯỚC 15**: nhập tên; tiếp tục yêu cầu có tên. | Tên trong UI không phản ánh tài khoản; hội thoại có greeting cố định. | Lấy display name từ Firebase hoặc hỏi tên; không hiển thị dữ liệu demo như dữ liệu thật. | P1 |
| 16 | Câu hỏi bổ sung/chuyển tiếp | **ĐÃ PORT — BƯỚC 16**: màn chuyển tiếp dùng asset cũ `few_more_questions`. | Không có bước kiểm tra/xác nhận profile trước khi sinh kế hoạch. | Tóm tắt lựa chọn, cho sửa nhanh, có nút hoàn tất rõ. | P2 |
| 17 | Đánh giá từ vựng A1–A2 | **ĐÃ PORT — BƯỚC 17**: 30 từ A1–A2 kèm pinyin, chọn nhiều từ. | Không có câu hỏi, chấm đáp án hay điểm số. | Xây bài placement với answer state, scoring và lưu kết quả theo UID. | P1 |
| 18 | Đánh giá từ vựng B1–B2 | **ĐÃ PORT — BƯỚC 18**: 28 từ B1–B2 kèm pinyin, chọn nhiều từ. | Không thể đánh giá vốn từ trung cấp. | Chỉ điều hướng đến phần phù hợp dựa kết quả phần trước; lưu từng câu. | P1 |
| 19 | Đánh giá từ vựng C1–C2 | **ĐÃ PORT — BƯỚC 19**: 29 từ C1–C2 kèm pinyin, chọn nhiều từ. | Không thể đánh giá người học nâng cao. | Thêm phần adaptive, có thể kết thúc sớm khi đủ độ tin cậy. | P2 |
| 20 | Kết quả placement | **ĐÃ PORT — BƯỚC 20**: form email nhận kết quả. | Profile level đang hardcode B1; không được tính từ câu trả lời. | Tính level từ điểm; hiển thị độ tin cậy, điểm mạnh/yếu và cách sửa kết quả. | P1 |
| 21 | Social proof | **ĐÃ PORT — BƯỚC 21**: social proof và review cards theo màn cũ. | Thiếu nội dung giải thích lợi ích/niềm tin trước khi vào app. | Có thể thêm sau khi có review và số liệu thật; không dùng review hoặc số người học giả. | P3 |
| 22 | Kế hoạch học cá nhân | **ĐÃ PORT — BƯỚC 22**: trang kế hoạch cá nhân hóa có tên và biểu đồ. | Không sinh kế hoạch từ onboarding; hiện hoàn tất chọn tutor là vào thẳng dashboard. | Sinh kế hoạch từ level, goal, lịch; lưu và cho chỉnh mục tiêu. | P1 |
| 23 | Giới thiệu trải nghiệm/tutor | **ĐÃ PORT — BƯỚC 23**: trang giới thiệu trải nghiệm, tiếp tục sang chọn tutor. | Người mới chưa được hướng dẫn mic, sửa lỗi, hội thoại và quyền cần cấp. | Onboarding ngắn có demo tương tác; xin quyền mic đúng lúc trước lần dùng đầu. | P2 |
| 24 | Chọn gia sư | **ĐÃ CÓ — ĐÃ CHỈNH UI/DATA**: khôi phục Tama/Skye/Raven/Noah, ảnh cũ, tag và chọn mặc định Tama.| Tutor hiện chưa được đưa thành tham số phiên; preview là ảnh tĩnh. | Chốt catalog Meliya; thêm preview âm thanh/video thật; truyền tutorId và voice/persona vào session. | P1 |
| 25 | Dashboard luyện tập | **ĐÃ CÓ — ĐÃ CHỈNH UI/DATA**: 4 modality, 4 quick scenario, Lifestyle/Restaurant và bottom nav nhãn cũ.| Tất cả modality/scenario đều mở cùng một màn chat, không truyền loại/bối cảnh. Tab “Tiến độ” không làm gì; thứ tự/nhãn khác app tham chiếu; dashboard không có trạng thái lỗi/làm mới. | Tạo PracticeSessionConfig từ modality/scenario/topic; định nghĩa route và handler cho từng tab; báo loading/error/cache rõ ràng. | P0 |
| 26 | Hội thoại/lesson với tutor | **ĐÃ PORT LẠI BỐ CỤC FLUTTER**: app bar Gia sư AI, vùng video, nhập văn bản và CTA tạo video.| Tin nhắn tutor luôn là câu trả lời mẫu; mic không ghi âm, không có permission, ASR/TTS/LLM/feedback; transcript mở sẵn là dữ liệu giả; không có retry/loading/end-session summary. | Tách session thật: permission, recording, speech-to-text, phản hồi AI, speech playback, lỗi/retry, lưu transcript và kết quả. | P0 |
| 27 | Hồ sơ/tiến độ | **ĐÃ CÓ KHUNG/DEMO — CẦN HOÀN THIỆN**: route `user_profile`; đây không phải màn Tiến độ riêng. | Profile mặc định cứng, repository chỉ giữ StateFlow trong RAM; không liên kết Firebase UID; các tuần/giờ/từ nhớ không phải kết quả thật; không có settings/logout. | Tạo UserProfile theo UID; dữ liệu chỉ tăng sau hoạt động hoàn tất; thêm settings, logout, xoá tài khoản và đồng bộ. | P0 |
| 28 | Premium/paywall | **ĐÃ DỰNG LẠI UI PREMIUM**: chọn gói, ưu đãi, phương thức thanh toán và CTA; Billing chưa nối.| Card gói bấm không có action; không có chọn gói, Google Play Billing, purchase/restore/entitlement, giá từ store hoặc điều khoản. | Tạm ẩn CTA mua hoặc đánh dấu preview; trước khi bán, tích hợp Billing, verify entitlement và restore. | P1 trước khi thương mại hóa |
| 29 | Từ điển | **ĐÃ DỰNG LẠI UI TỪ ĐIỂN**: word-of-day, empty state, saved-word list và bottom nav.| Không có tìm kiếm/phát âm/chi tiết/nhóm từ đã lưu/ôn tập SRS; state nằm trong RAM; tab “Từ vựng” chưa tương ứng “Từ điển” ở tham chiếu. | Thêm từ điển searchable, audio, save state bền vững, due-review queue và route bottom-nav đúng. | P1 |

## Review sau migration: phần còn thiếu hoặc cần xác minh

| STT | Hạng mục | Hiện trạng sau khi dựng lại | Việc còn lại |
|---|---|---|---|
| 1 | Onboarding 02–23 | Đã có UI Compose cho các bước trong một wizard; câu trả lời lưu DataStore, vị trí bước chỉ nằm trong remember. | Một số dữ liệu/câu hỏi vẫn là nội dung mẫu; cần xác nhận wording và từng trang với ảnh Flutter chạy thực tế. |
| 2 | Startup và điều hướng | Startup phân luồng login / onboarding / dashboard; nav controller không lưu back stack qua process death. | Chưa xác minh chuyển trạng thái thực tế trên thiết bị Android. |
| 3 | Language selection | Đã cập nhật danh sách, thứ tự, ô trống và trạng thái mặc định theo ảnh tham chiếu. | Cần so screenshot runtime để xác nhận khoảng cách, font, màu và trạng thái cuộn. |
| 4 | Tutor selection | Đã khôi phục bốn tutor và ảnh/tag từ Flutter. | Cần so screenshot runtime; lựa chọn tutor chưa được đưa vào cấu hình buổi học. |
| 5 | Dashboard | Đã khôi phục các nhãn và nội dung chính từ tham chiếu. | Scenario/modality vẫn chưa tạo cấu hình phiên riêng; tab Bài học chưa có màn đích. |
| 6 | Avatar tutor | Bố cục Compose được dựng theo source Flutter. | Tạo video phụ thuộc dịch vụ LiteAvatar chưa cấu hình; hiện chỉ có lỗi hướng dẫn, chưa tạo video thật. |
| 7 | Profile, từ điển, Premium | Các màn Compose tồn tại; từ điển có empty/saved state, Premium có lựa chọn gói. | Profile và từ điển còn dữ liệu mock/local; tìm kiếm và một số icon là UI chưa có hành động; Premium chưa tích hợp Play Billing. |
| 8 | Auth và dữ liệu tài khoản | Firebase Auth/config được nối trong project. | Chưa kiểm thử email/Google trên device; profile và DataStore chưa phân vùng theo Firebase UID. |
| 9 | Chất lượng giao diện | Đã dùng source Flutter và ảnh tham chiếu để dựng lại; các asset tutor/restaurant/transition đã được đưa sang Android resources. | Không có thiết bị/emulator kết nối để chụp ảnh runtime, do đó chưa thể xác nhận giao diện pixel-perfect. |
| 10 | Build và tests | Build debug được chạy để rà soát khả năng biên dịch. | Unit/UI tests chưa chạy; theo yêu cầu review hiện tại chỉ kiểm tra build và source. |

## Kết quả kiểm tra lần này

- Đã khôi phục luồng onboarding 02–23 trên Compose và nối từ màn chọn ngôn ngữ qua chọn tutor, rồi vào dashboard.
- Navigation chỉ giữ trạng thái trong remember; DataStore giữ câu trả lời onboarding, không giữ page hiện tại.
- Build debug là kiểm tra cần hoàn tất trước khi chốt review.
- Pixel-perfect chưa được xác nhận do không có thiết bị/emulator. Các điểm chức năng còn mock/placeholder được nêu ở bảng trên.
- Source Kotlin hiện nằm trong working tree; chưa commit hoặc push.



## Cập nhật logic sau lần sửa gần nhất

- Onboarding bắt đầu với lựa chọn trống thay vì tự chọn dữ liệu mẫu; câu trả lời đã lưu được nạp lại từ DataStore.
- Mỗi lần tiếp tục, câu trả lời được ghi xong trước khi chuyển bước. Các bước bắt buộc được kiểm tra; email nhận kết quả là tùy chọn.
- Chọn “không có sự kiện” bỏ qua trang ngày sự kiện; quay lại cũng quay về đúng câu hỏi sự kiện.
- Lựa chọn ngôn ngữ mặc định được ghi DataStore ngay cả khi người dùng không chạm vào ô chọn.
- Onboarding chỉ được đánh dấu hoàn tất nếu có ngôn ngữ đích, các lựa chọn bắt buộc, tên và tutor.
- Dashboard truyền mode/scenario/topic qua route sang ViewModel buổi học; ViewModel ghép thêm tutor, ngôn ngữ và trình độ đã chọn.
- Từ vựng đã lưu được giữ trong DataStore. Số giờ và số từ profile demo đã về 0 để không trình bày số liệu mẫu như thành tích thật.
- Chưa ghi lịch sử phiên học/streak từ buổi học: màn hiện tại chưa có phiên hội thoại hoàn tất thật và dịch vụ tạo tutor vẫn chưa hoạt động. Không tăng thành tích cho một phiên chưa diễn ra.

