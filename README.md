# Praktika - Ứng Dụng Học Tiếng Anh AI (Flutter)

Dự án ứng dụng học tiếng Anh đàm thoại trực tiếp với gia sư ảo AI theo phong cách Praktika. Toàn bộ mã nguồn đã được khôi phục nguyên bản trên nền tảng **Flutter & Dart** (`lib/`), sử dụng mô hình kiến trúc Feature-First MVVM với 28+ tính năng hoàn chỉnh.

---

## 📌 Bảng Điều Khiển Nhanh (Executive Summary)

* **Nền tảng & Ngôn ngữ:** **Flutter 3.47.5** • **Dart 3.13.4**
* **Điểm khởi chạy ứng dụng:** [`lib/main.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/main.dart)
* **Tổng số màn hình chức năng:** **29 màn hình** (24 màn khảo sát Onboarding + 5 màn Luyện tập & Quản trị trung tâm).
* **Thư mục ảnh chụp màn hình:** 👉 [`docs/screens/`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/docs/screens/) (Đã được đặt tên trực quan theo thứ tự bước và tên màn hình: `01_language_selection.png` đến `29_dictionary.png`).
* **Bản xem tương tác trực quan (Interactive Visual HTML):** 👉 [`Praktika_Visual_Screen_Flow_And_Architecture.html`](file:///C:/Users/ACER/.gemini/antigravity/brain/37cfce7f-f95d-46a6-907b-4b7b41cfbb70/Praktika_Visual_Screen_Flow_And_Architecture.html)

---

## 📂 Danh Sách Tệp Ảnh Màn Hình Chuẩn Hóa (`docs/screens/`)

Toàn bộ ảnh chụp màn hình thực tế đã được chuẩn hóa tên file theo định dạng số thứ tự bước và chức năng màn hình:

| STT | Tên Tệp Ảnh | Tên Màn Hình & Tính Năng Tương Ứng | File Mã Nguồn Flutter |
| :---: | :--- | :--- | :--- |
| **01** | `01_language_selection.png` | Chọn ngôn ngữ muốn học | `lib/features/language_selection/views/language_selection_screen.dart` |
| **02** | `02_native_language.png` | Chọn tiếng mẹ đẻ | `lib/features/native_language_selection/views/native_language_selection_screen.dart` |
| **03** | `03_age_selection.png` | Khảo sát độ tuổi học viên | `lib/features/age_selection/views/age_selection_screen.dart` |
| **04** | `04_gender_selection.png` | Khảo sát giới tính | `lib/features/gender_selection/views/gender_selection_screen.dart` |
| **05** | `05_learning_goal.png` | Lý do & Mục tiêu học | `lib/features/learning_goal/views/learning_goal_screen.dart` |
| **06** | `06_proficiency_selection.png` | Trình độ tự đánh giá hiện tại | `lib/features/proficiency_selection/views/proficiency_selection_screen.dart` |
| **07** | `07_target_proficiency.png` | Mục tiêu trình độ mong muốn | `lib/features/target_proficiency/views/target_proficiency_screen.dart` |
| **08** | `08_learning_experience.png` | Kinh nghiệm học trước đây | `lib/features/learning_experience/views/learning_experience_screen.dart` |
| **09** | `09_learning_methods.png` | Phương pháp học từng áp dụng | `lib/features/learning_methods/views/learning_methods_screen.dart` |
| **10** | `10_last_study_time.png` | Lần gần nhất học ngoại ngữ | `lib/features/last_study_time/views/last_study_time_screen.dart` |
| **11** | `11_learning_context.png` | Ngữ cảnh sử dụng ngoại ngữ | `lib/features/learning_context/views/learning_context_screen.dart` |
| **12** | `12_personal_interests.png` | Sở thích cá nhân của học viên | `lib/features/personal_interests/views/personal_interests_screen.dart` |
| **13** | `13_upcoming_event.png` | Sự kiện quan trọng sắp tới | `lib/features/upcoming_event/views/upcoming_event_screen.dart` |
| **14** | `14_event_date.png` | Ngày diễn ra sự kiện | `lib/features/event_date/views/event_date_screen.dart` |
| **15** | `15_user_name_input.png` | Tên gọi thân mật của học viên | `lib/features/user_name_input/views/user_name_screen.dart` |
| **16** | `16_few_more_questions.png` | Màn hình đệm chuyển tiếp | `lib/features/few_more_questions/views/few_more_questions_screen.dart` |
| **17** | `17_vocabulary_survey_a1_a2.png`| Test từ vựng sơ cấp A1-A2 | `lib/features/vocabulary_survey/views/vocabulary_survey_screen.dart` |
| **18** | `18_intermediate_vocab_b1_b2.png`| Test từ vựng trung cấp B1-B2 | `lib/features/intermediate_vocabulary_survey/views/intermediate_vocabulary_screen.dart` |
| **19** | `19_advanced_vocab_c1_c2.png`| Test từ vựng cao cấp C1-C2 | `lib/features/advanced_vocabulary_survey/views/advanced_vocabulary_screen.dart` |
| **20** | `20_vocabulary_test_result.png` | Bảng phân tích vốn từ CEFR | `lib/features/vocabulary_test_result/views/vocabulary_test_result_screen.dart` |
| **21** | `21_social_proof.png` | Đánh giá 30 triệu học viên | `lib/features/social_proof/views/social_proof_screen.dart` |
| **22** | `22_personalized_plan_ready.png`| Lộ trình cá nhân hóa sẵn sàng | `lib/features/personalized_plan_ready/views/personalized_plan_ready_screen.dart` |
| **23** | `23_superior_experience.png`| Trải nghiệm học vượt trội AI | `lib/features/superior_experience/views/superior_experience_screen.dart` |
| **24** | `24_tutor_selection.png` | Chọn 1 trong 4 gia sư AI | `lib/features/tutor_selection/views/tutor_selection_screen.dart` |
| **25** | `25_practice_dashboard.png` | Dashboard luyện tập & Streak | `lib/features/practice/views/practice_screen.dart` |
| **26** | `26_avatar_tutor_session.png` | Đàm thoại trực tiếp với AI | `lib/features/avatar_tutor/views/avatar_tutor_screen.dart` |
| **27** | `27_user_profile.png` | Hồ sơ cá nhân & Cài đặt | `lib/features/user_profile/views/user_profile_screen.dart` |
| **28** | `28_premium_subscription.png` | Gói nâng cấp VIP Praktika Plus| `lib/features/premium_subscription/views/premium_subscription_screen.dart` |
| **29** | `29_dictionary.png` | Tra cứu từ điển thông minh | `lib/features/dictionary/views/dictionary_screen.dart` |

---

## 🔍 1. Hiện Trạng Kết Nối Luồng (Màn Nào Đang Dùng & Màn Nào Chưa Dùng)

Hiện tại, codebase được xây dựng theo phương pháp Modular Feature-First & Widget Testing độc lập. Trạng thái kết nối của 29 màn hình như sau:

### 🟢 Nhóm Màn Hình Đang Được Nối Trực Tiếp Trong Luồng Chạy:
1. **`LanguageSelectionScreen`** (Khởi chạy từ `main.dart`): Chọn ngôn ngữ học.
2. Khi người dùng chọn ngôn ngữ và bấm **Tiếp tục**, app chuyển thẳng đến:
   👉 **`PracticeScreen`** (Dashboard luyện tập trung tâm, Streak, Daily Goal).
3. Tại `PracticeScreen`, khi bấm vào avatar gia sư AI Alisha, app chuyển đến:
   👉 **`AvatarTutorScreen`** (Phiên đàm thoại trực tiếp, sóng âm nhận diện giọng nói).

### 🟡 Nhóm 26 Màn Hình Đã Xây Dựng Hoàn Chỉnh Nhưng CHƯA Nối Vào Luồng Tuần Tự:
Các màn hình này đã có đầy đủ **View**, **ViewModel**, **Widgets**, **Test file**, nhưng chưa được ráp thành một luồng Wizard Onboarding liên tục từ Bước 1 đến Bước 25:
* **23 màn khảo sát Onboarding (Bước 2 → 24):** `native_language_selection`, `age_selection`, `gender_selection`, `learning_goal`, `proficiency_selection`, `target_proficiency`, `learning_experience`, `learning_methods`, `last_study_time`, `learning_context`, `personal_interests`, `upcoming_event`, `event_date`, `user_name_input`, `few_more_questions`, `vocabulary_survey`, `intermediate_vocabulary_survey`, `advanced_vocabulary_survey`, `vocabulary_test_result`, `social_proof`, `personalized_plan_ready`, `superior_experience`, `tutor_selection`.
* **3 màn chức năng mở rộng độc lập:** `user_profile` *(chưa nối vào Tab Hồ sơ)*, `premium_subscription` *(chưa nối vào banner VIP)*, `dictionary` *(chưa nối vào thanh tìm kiếm từ)*.

---

## 🗺️ 2. Sơ Đồ Luồng Chi Tiết Kèm Ảnh Thực Tế Của Từng Màn Hình

---

### GIAI ĐOẠN 1: ĐỊNH TUYẾN NGÔN NGỮ & NHÂN KHẨU HỌC

#### Bước 1: Chọn ngôn ngữ muốn học (Target Language)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/01_language_selection.png`<br>• **File:** [`lib/features/language_selection/views/language_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/language_selection/views/language_selection_screen.dart)<br>• **ViewModel:** `LanguageViewModel`<br>• **Đầu vào (Input):** Click chọn 1 trong 7 ngôn ngữ<br>• **Đầu ra (Output):** `selectedTargetLanguage = 'English'`<br>• **Logic:** Lọc thời gian thực, bật nút Tiếp tục khi chọn.<br>• **Trạng thái:** 🟢 Đang kích hoạt trong `main.dart`. | <img src="docs/screens/01_language_selection.png" width="220" alt="01_language_selection" /> |

#### Bước 2: Chọn ngôn ngữ mẹ đẻ (Native Language)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/02_native_language.png`<br>• **File:** [`lib/features/native_language_selection/views/native_language_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/native_language_selection/views/native_language_selection_screen.dart)<br>• **ViewModel:** `NativeLanguageSelectionViewModel`<br>• **Đầu vào (Input):** Chọn ngôn ngữ bản địa (Tiếng Việt)<br>• **Đầu ra (Output):** `nativeLanguage = 'Vietnamese'`<br>• **Logic:** Định hình ngôn ngữ dịch thuật, ngữ pháp và phụ đề.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/02_native_language.png" width="220" alt="02_native_language" /> |

#### Bước 3: Khảo sát độ tuổi học viên (Age Group)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/03_age_selection.png`<br>• **File:** [`lib/features/age_selection/views/age_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/age_selection/views/age_selection_screen.dart)<br>• **ViewModel:** `AgeSelectionViewModel`<br>• **Đầu vào (Input):** Radio Option (Dưới 18, 18-24, 25-34, 35-44, 45+)<br>• **Đầu ra (Output):** `userAgeGroup = '18-24'`<br>• **Logic:** Điều chỉnh tốc độ nói và chủ đề giao tiếp phù hợp.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/03_age_selection.png" width="220" alt="03_age_selection" /> |

#### Bước 4: Khảo sát giới tính (Gender Selection)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/04_gender_selection.png`<br>• **File:** [`lib/features/gender_selection/views/gender_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/gender_selection/views/gender_selection_screen.dart)<br>• **ViewModel:** `GenderSelectionViewModel`<br>• **Đầu vào (Input):** Chọn Nam / Nữ / Khác<br>• **Đầu ra (Output):** `gender = 'Male'`<br>• **Logic:** Giúp AI xưng hô chuẩn xác đại từ nhân xưng khi roleplay.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/04_gender_selection.png" width="220" alt="04_gender_selection" /> |

---

### GIAI ĐOẠN 2: NHU CẦU & LỊCH SỬ HỌC TẬP

#### Bước 5: Lý do & Mục tiêu học ngoại ngữ (Learning Goal)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/05_learning_goal.png`<br>• **File:** [`lib/features/learning_goal/views/learning_goal_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/learning_goal/views/learning_goal_screen.dart)<br>• **ViewModel:** `LearningGoalViewModel`<br>• **Đầu vào (Input):** Chọn mục tiêu (Sự nghiệp, Du lịch, Định cư)<br>• **Đầu ra (Output):** `primaryGoal = 'Career Advancement'`<br>• **Logic:** Ưu tiên kho bài học đàm thoại theo mục đích thực tế.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/05_learning_goal.png" width="220" alt="05_learning_goal" /> |

#### Bước 6: Trình độ tự đánh giá hiện tại (Current Proficiency)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/06_proficiency_selection.png`<br>• **File:** [`lib/features/proficiency_selection/views/proficiency_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/proficiency_selection/views/proficiency_selection_screen.dart)<br>• **ViewModel:** `ProficiencySelectionViewModel`<br>• **Đầu vào (Input):** Mức độ (Beginner A1, Intermediate B1, Advanced B2/C1)<br>• **Đầu ra (Output):** `currentLevel = 'Intermediate B1'`<br>• **Logic:** Xác định điểm bắt đầu của khóa học.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/06_proficiency_selection.png" width="220" alt="06_proficiency_selection" /> |

#### Bước 7: Trình độ mục tiêu mong muốn đạt được (Target Proficiency)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/07_target_proficiency.png`<br>• **File:** [`lib/features/target_proficiency/views/target_proficiency_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/target_proficiency/views/target_proficiency_screen.dart)<br>• **ViewModel:** `TargetProficiencyViewModel`<br>• **Đầu vào (Input):** Mức đích (B2 Lưu loát, C1 Chuyên gia)<br>• **Đầu ra (Output):** `targetLevel = 'Upper-Intermediate B2'`<br>• **Logic:** Tính khoảng cách kỹ năng (Skill Gap) cần bù đắp.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/07_target_proficiency.png" width="220" alt="07_target_proficiency" /> |

#### Bước 8: Kinh nghiệm học ngoại ngữ trước đây (Learning Experience)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/08_learning_experience.png`<br>• **File:** [`lib/features/learning_experience/views/learning_experience_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/learning_experience/views/learning_experience_screen.dart)<br>• **ViewModel:** `LearningExperienceViewModel`<br>• **Đầu vào (Input):** Tự học / Trung tâm ngoại ngữ / Trường học<br>• **Đầu ra (Output):** `pastExperience = 'Self-study'`<br>• **Logic:** Điều chỉnh cách khích lệ để tránh lặp lại sự chán nản cũ.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/08_learning_experience.png" width="220" alt="08_learning_experience" /> |

#### Bước 9: Phương pháp học từng áp dụng (Learning Methods)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/09_learning_methods.png`<br>• **File:** [`lib/features/learning_methods/views/learning_methods_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/learning_methods/views/learning_methods_screen.dart)<br>• **ViewModel:** `LearningMethodsViewModel`<br>• **Đầu vào (Input):** Học qua ngữ pháp / Xem phim / Luyện app<br>• **Đầu ra (Output):** `preferredMethod = 'Conversational'`<br>• **Logic:** Tập trung 100% vào phản xạ nói và nghe thay vì trắc nghiệm.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/09_learning_methods.png" width="220" alt="09_learning_methods" /> |

#### Bước 10: Lần gần nhất học ngoại ngữ (Last Study Time)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/10_last_study_time.png`<br>• **File:** [`lib/features/last_study_time/views/last_study_time_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/last_study_time/views/last_study_time_screen.dart)<br>• **ViewModel:** `LastStudyTimeViewModel`<br>• **Đầu vào (Input):** Dưới 1 tháng / 6 tháng / Trên 1 năm<br>• **Đầu ra (Output):** `lastStudyTime = '6 months ago'`<br>• **Logic:** Bổ sung các bài khởi động (Warm-up) tùy độ mai một phản xạ.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/10_last_study_time.png" width="220" alt="10_last_study_time" /> |

#### Bước 11: Ngữ cảnh sử dụng ngoại ngữ (Learning Context)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/11_learning_context.png`<br>• **File:** [`lib/features/learning_context/views/learning_context_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/learning_context/views/learning_context_screen.dart)<br>• **ViewModel:** `LearningContextViewModel`<br>• **Đầu vào (Input):** Hội họp công ty, Du lịch, Kết bạn<br>• **Đầu ra (Output):** `contexts = ['Business Meetings', 'Travel']`<br>• **Logic:** Tải trước các gói bài tập tình huống theo ngữ cảnh thực tế.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/11_learning_context.png" width="220" alt="11_learning_context" /> |

#### Bước 12: Sở thích cá nhân của học viên (Personal Interests)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/12_personal_interests.png`<br>• **File:** [`lib/features/personal_interests/views/personal_interests_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/personal_interests/views/personal_interests_screen.dart)<br>• **ViewModel:** `PersonalInterestsViewModel`<br>• **Đầu vào (Input):** Tags: Công nghệ, Điện ảnh, Âm nhạc, Thể thao<br>• **Đầu ra (Output):** `interests = ['Tech', 'Cinema']`<br>• **Logic:** Đề tài để gia sư AI mở đầu câu chuyện Free Talk tự nhiên.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/12_personal_interests.png" width="220" alt="12_personal_interests" /> |

---

### GIAI ĐOẠN 3: MỐC THỜI GIAN & ĐỊNH DANH HỌC VIÊN

#### Bước 13: Sự kiện quan trọng sắp tới (Upcoming Event)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/13_upcoming_event.png`<br>• **File:** [`lib/features/upcoming_event/views/upcoming_event_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/upcoming_event/views/upcoming_event_screen.dart)<br>• **ViewModel:** `UpcomingEventViewModel`<br>• **Đầu vào (Input):** Phỏng vấn việc làm / Thi IELTS / Đi công tác<br>• **Đầu ra (Output):** `event = 'Job Interview'`<br>• **Logic:** Kích hoạt kế hoạch chạy nước rút (Sprint) cho sự kiện.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/13_upcoming_event.png" width="220" alt="13_upcoming_event" /> |

#### Bước 14: Ngày diễn ra sự kiện (Event Date)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/14_event_date.png`<br>• **File:** [`lib/features/event_date/views/event_date_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/event_date/views/event_date_screen.dart)<br>• **ViewModel:** `EventDateViewModel`<br>• **Đầu vào (Input):** Date Picker (Ngày trong tương lai)<br>• **Đầu ra (Output):** `targetDate = '2026-12-15'`<br>• **Logic:** Phân bổ số bài học mỗi ngày dựa trên số ngày còn lại.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/14_event_date.png" width="220" alt="14_event_date" /> |

#### Bước 15: Tên gọi thân mật của bạn (User Name Input)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/15_user_name_input.png`<br>• **File:** [`lib/features/user_name_input/views/user_name_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/user_name_input/views/user_name_screen.dart)<br>• **ViewModel:** `UserNameViewModel`<br>• **Đầu vào (Input):** Tên / Nickname (tối thiểu 2 ký tự)<br>• **Đầu ra (Output):** `userName = 'Alex'`<br>• **Logic:** Gia sư AI xưng hô trực tiếp bằng tên trong mỗi lời chào.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/15_user_name_input.png" width="220" alt="15_user_name_input" /> |

#### Bước 16: Màn hình chuyển tiếp (Few More Questions)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/16_few_more_questions.png`<br>• **File:** [`lib/features/few_more_questions/views/few_more_questions_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/few_more_questions/views/few_more_questions_screen.dart)<br>• **ViewModel:** `FewMoreQuestionsViewModel`<br>• **Đầu vào (Input):** Bấm "Tiếp tục"<br>• **Đầu ra (Output):** `readyForVocabTest = true`<br>• **Logic:** Đệm tâm lý giúp giảm tỉ lệ thoát trước bài test từ vựng.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/16_few_more_questions.png" width="220" alt="16_few_more_questions" /> |

---

### GIAI ĐOẠN 4: KIỂM TRA TỪ VỰNG TIÊU CHUẨN CEFR

#### Bước 17: Khảo sát từ vựng cơ bản A1-A2 (Elementary Vocabulary)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/17_vocabulary_survey_a1_a2.png`<br>• **File:** [`lib/features/vocabulary_survey/views/vocabulary_survey_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/vocabulary_survey/views/vocabulary_survey_screen.dart)<br>• **ViewModel:** `VocabularySurveyViewModel`<br>• **Đầu vào (Input):** Chọn từ đã biết (tối thiểu 3 từ)<br>• **Đầu ra (Output):** `selectedA1Words = List<String>`<br>• **Logic:** Đo lường nền móng từ vựng, validate chọn đủ 3 từ.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/17_vocabulary_survey_a1_a2.png" width="220" alt="17_vocabulary_survey_a1_a2" /> |

#### Bước 18: Khảo sát từ vựng trung cấp B1-B2 (Intermediate Vocabulary)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/18_intermediate_vocab_b1_b2.png`<br>• **File:** [`lib/features/intermediate_vocabulary_survey/views/intermediate_vocabulary_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/intermediate_vocabulary_survey/views/intermediate_vocabulary_screen.dart)<br>• **ViewModel:** `IntermediateVocabViewModel`<br>• **Đầu vào (Input):** Chọn từ vựng giao tiếp công sở, cuộc họp<br>• **Đầu ra (Output):** `selectedB1Words = List<String>`<br>• **Logic:** Đo lường từ vựng cấp độ đàm phán và thuyết trình.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/18_intermediate_vocab_b1_b2.png" width="220" alt="18_intermediate_vocab_b1_b2" /> |

#### Bước 19: Khảo sát từ vựng cao cấp C1-C2 (Advanced Vocabulary)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/19_advanced_vocab_c1_c2.png`<br>• **File:** [`lib/features/advanced_vocabulary_survey/views/advanced_vocabulary_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/advanced_vocabulary_survey/views/advanced_vocabulary_screen.dart)<br>• **ViewModel:** `AdvancedVocabViewModel`<br>• **Đầu vào (Input):** Chọn từ vựng học thuật chuyên sâu<br>• **Đầu ra (Output):** `selectedC1Words = List<String>`<br>• **Logic:** Xác định ngưỡng tiệm cận người bản xứ (Near-native).<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/19_advanced_vocab_c1_c2.png" width="220" alt="19_advanced_vocab_c1_c2" /> |

#### Bước 20: Bảng kết quả phân tích vốn từ (Vocabulary Test Result)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/20_vocabulary_test_result.png`<br>• **File:** [`lib/features/vocabulary_test_result/views/vocabulary_test_result_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/vocabulary_test_result/views/vocabulary_test_result_screen.dart)<br>• **ViewModel:** `VocabularyTestResultViewModel`<br>• **Đầu vào (Input):** Xem báo cáo kết quả<br>• **Đầu ra (Output):** `estimatedVocabSize = 2450` từ<br>• **Logic:** Công thức ước tính kích thước vốn từ và dự báo số tuần cần học.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/20_vocabulary_test_result.png" width="220" alt="20_vocabulary_test_result" /> |

---

### GIAI ĐOẠN 5: CÁ NHÂN HÓA LỘ TRÌNH & CHỌN GIA SƯ AI

#### Bước 21: Bằng chứng xã hội & Đánh giá học viên (Social Proof)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/21_social_proof.png`<br>• **File:** [`lib/features/social_proof/views/social_proof_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/social_proof/views/social_proof_screen.dart)<br>• **ViewModel:** `SocialProofViewModel`<br>• **Đầu vào (Input):** Bấm "Tiếp tục"<br>• **Đầu ra (Output):** `socialProofAcknowledged = true`<br>• **Logic:** Hiển thị đánh giá 4.8★ từ 30 triệu học viên toàn cầu.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/21_social_proof.png" width="220" alt="21_social_proof" /> |

#### Bước 22: Kế hoạch cá nhân hóa sẵn sàng (Personalized Plan Ready)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/22_personalized_plan_ready.png`<br>• **File:** [`lib/features/personalized_plan_ready/views/personalized_plan_ready_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/personalized_plan_ready/views/personalized_plan_ready_screen.dart)<br>• **ViewModel:** `PersonalizedPlanReadyViewModel`<br>• **Đầu vào (Input):** Xem hiệu ứng khởi tạo lộ trình<br>• **Đầu ra (Output):** `planCreated = true`<br>• **Logic:** Tổng hợp dữ liệu từ 20 bước trước để sinh lộ trình 1-1.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/22_personalized_plan_ready.png" width="220" alt="22_personalized_plan_ready" /> |

#### Bước 23: Trải nghiệm học vượt trội cùng AI (Superior Experience)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/23_superior_experience.png`<br>• **File:** [`lib/features/superior_experience/views/superior_experience_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/superior_experience/views/superior_experience_screen.dart)<br>• **ViewModel:** `SuperiorExperienceViewModel`<br>• **Đầu vào (Input):** Bấm "Gặp gia sư AI"<br>• **Đầu ra (Output):** `readyForTutorSelection = true`<br>• **Logic:** Nêu bật các ưu thế: không sợ sai, học 24/7, chi phí tiết kiệm.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/23_superior_experience.png" width="220" alt="23_superior_experience" /> |

#### Bước 24: Chọn gia sư AI đồng hành (Tutor Selection)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/24_tutor_selection.png`<br>• **File:** [`lib/features/tutor_selection/views/tutor_selection_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/tutor_selection/views/tutor_selection_screen.dart)<br>• **ViewModel:** `TutorSelectionViewModel`<br>• **Đầu vào (Input):** Chọn Alisha, Emma, Liam hoặc Noah<br>• **Đầu ra (Output):** `selectedTutor = 'Alisha'`<br>• **Logic:** Gán gia sư làm tutor đại diện trong toàn bộ phiên đàm thoại.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào luồng). | <img src="docs/screens/24_tutor_selection.png" width="220" alt="24_tutor_selection" /> |

---

### GIAI ĐOẠN 6: TRUNG TÂM LUYỆN TẬP CHÍNH (MAIN PRACTICE HUB)

#### Bước 25: Dashboard luyện tập trung tâm (Practice Dashboard)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/25_practice_dashboard.png`<br>• **File:** [`lib/features/practice/views/practice_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/practice/views/practice_screen.dart)<br>• **ViewModel:** `PracticeViewModel`<br>• **Đầu vào (Input):** Chọn bài học / Bấm avatar gia sư AI<br>• **Đầu ra (Output):** Chuyển sang phiên nói `AvatarTutorScreen`<br>• **Logic:** Streak 5 ngày, thanh tiến độ học, điều hướng Bottom Nav.<br>• **Trạng thái:** 🟢 Đang kích hoạt (Màn hình chính của app). | <img src="docs/screens/25_practice_dashboard.png" width="220" alt="25_practice_dashboard" /> |

#### Bước 26: Đàm thoại trực tiếp với Avatar AI (Live AI Voice Session)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/26_avatar_tutor_session.png`<br>• **File:** [`lib/features/avatar_tutor/views/avatar_tutor_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/avatar_tutor/views/avatar_tutor_screen.dart)<br>• **ViewModel:** `AvatarTutorViewModel`<br>• **Đầu vào (Input):** Microphone giọng nói của học viên<br>• **Đầu ra (Output):** Giọng AI + Sóng âm visualizer + Sửa phát âm realtime<br>• **Logic:** Vòng đời đàm thoại 5 pha (Chờ - Nghe - Suy nghĩ - Nói - Sửa lỗi).<br>• **Trạng thái:** 🟢 Đang kích hoạt (Mở ra khi bấm avatar tại Dashboard). | <img src="docs/screens/26_avatar_tutor_session.png" width="220" alt="26_avatar_tutor_session" /> |

#### Bước 27: Hồ sơ cá nhân học viên & Cài đặt (User Profile)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/27_user_profile.png`<br>• **File:** [`lib/features/user_profile/views/user_profile_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/user_profile/views/user_profile_screen.dart)<br>• **ViewModel:** `UserProfileViewModel`<br>• **Đầu vào (Input):** Bấm cài đặt, đổi ngôn ngữ, xem thành tích<br>• **Đầu ra (Output):** Cập nhật User Settings<br>• **Logic:** Thống kê tổng số phút nói (42 mins), số từ mới, streak.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào tab Bottom Nav). | <img src="docs/screens/27_user_profile.png" width="220" alt="27_user_profile" /> |

#### Bước 28: Gói nâng cấp VIP Praktika Plus (Premium Subscription)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/28_premium_subscription.png`<br>• **File:** [`lib/features/premium_subscription/views/premium_subscription_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/premium_subscription/views/premium_subscription_screen.dart)<br>• **ViewModel:** `PremiumSubscriptionViewModel`<br>• **Đầu vào (Input):** Chọn gói Năm / Tháng & Bấm Dùng thử 7 ngày<br>• **Đầu ra (Output):** Kích hoạt VIP Praktika Plus<br>• **Logic:** Mở khóa hội thoại không giới hạn, trial 7 ngày không trừ phí trước.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào banner VIP). | <img src="docs/screens/28_premium_subscription.png" width="220" alt="28_premium_subscription" /> |

#### Bước 29: Tra cứu từ điển thông minh (Dictionary & Vocabulary Bank)
| Chi Tiết Kỹ Thuật | Giao Diện Màn Hình Thực Tế |
| :--- | :---: |
| • **Tệp ảnh:** `docs/screens/29_dictionary.png`<br>• **File:** [`lib/features/dictionary/views/dictionary_screen.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/features/dictionary/views/dictionary_screen.dart)<br>• **ViewModel:** `DictionaryViewModel`<br>• **Đầu vào (Input):** Tra từ vựng qua SearchBar<br>• **Đầu ra (Output):** Định nghĩa, phát âm IPA, ví dụ thực tế<br>• **Logic:** Lưu vào sổ tay để AI ôn luyện trong các buổi nói chuyện.<br>• **Trạng thái:** 🟡 Đã hoàn thiện UI/VM (Chưa nối vào thanh tìm kiếm). | <img src="docs/screens/29_dictionary.png" width="220" alt="29_dictionary" /> |

---

## 💻 3. Công Nghệ & Kỹ Thuật Đang Dùng Trong Ứng Dụng

| Hạng Mục | Công Nghệ Sử Dụng | Chi Tiết Kỹ Thuật Triển Khai |
| :--- | :--- | :--- |
| **Nền Tảng Cốt Lõi** | Flutter 3.47.5 & Dart 3.13.4 | 100% Native Flutter, cấu hình Gradle chuẩn, không lỗi cú pháp `flutter analyze`. |
| **Kiến Trúc Ứng Dụng** | Feature-First MVVM | Mỗi tính năng trong `lib/features/<name>/` gồm 3 tầng: `views/`, `viewmodels/`, `models/`. |
| **Quản Lý Trạng Thái** | `ChangeNotifier` + `ListenableBuilder` | Tối ưu hóa hiệu năng tái vẽ (re-render) cục bộ, hoàn toàn độc lập với các thư viện bên thứ ba. |
| **Hệ Thống Giao Diện** | Material 3 & Custom Design Tokens | Palette tím hoa oải hương độc quyền ([`lib/core/theme/app_colors.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/core/theme/app_colors.dart) & [`app_theme.dart`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/lib/core/theme/app_theme.dart)). |
| **Kỹ Thuật Đồ Họa** | `CustomPainter` Soundwave Visualizer | Vẽ sóng âm dao động thời gian thực theo tần số âm thanh đầu vào của microphone. |
| **Xử Lý Âm Thanh & AI** | Interface Contracts | Định nghĩa giao diện kết nối STT (Speech-To-Text), TTS (Text-To-Speech) và mô hình Lip-sync. |
| **Điều Hướng (Navigation)**| Navigator 1.0 & MaterialPageRoute | Sử dụng Stack Navigation linh hoạt, sẵn sàng ghép nối vào luồng tổng thể. |

---

## 🔒 4. Danh Sách Các Dữ Liệu Đang Được Fix Cứng (Hardcoded / Mocked Data)

1. **Danh sách ngôn ngữ chọn lọc:** 7 ngôn ngữ (Tiếng Anh, Tây Ban Nha, Pháp, Đức, Ý, Nhật, Hàn) kèm icon cờ SVG.
2. **Bộ 4 gia sư AI (AI Tutors):** Alisha (Mỹ), Emma (Anh), Liam (Kinh doanh/Công sở), Noah (Phản xạ/Tranh luận).
3. **Bộ từ vựng trắc nghiệm CEFR:** Nhóm từ mẫu theo 3 cấp độ A1–A2, B1–B2 và C1–C2.
4. **Chỉ số Luyện tập:** Chuỗi Streak 5 ngày, mục tiêu 10 phút/ngày, tổng thời gian nói 42 phút.
5. **Số liệu Social Proof:** Điểm đánh giá 4.8★ từ hơn 30.000.000 học viên toàn cầu.
6. **Bảng giá Gói VIP:** Gói 1 năm giá 1.290.000 VNĐ (ưu đãi 50%), dùng thử 7 ngày miễn phí.

---

## 📦 5. Bản Sao Lưu Jetpack Compose

Toàn bộ mã nguồn Jetpack Compose (Clean Architecture) được xây dựng trước đó đã được bảo lưu an toàn tại thư mục:
👉 [`backup_compose/`](file:///c:/Users/ACER/AndroidStudioProjects/Praktika/backup_compose/)
*(Không ảnh hưởng đến hoạt động của dự án Flutter chính)*.
