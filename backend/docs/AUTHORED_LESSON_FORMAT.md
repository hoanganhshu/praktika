# Meliya authored lesson format (Chinese → Vietnamese)

Mỗi file seed trong `src/main/resources/seed/` là nội dung do Meliya sở hữu và biên soạn.
Không copy nội dung lesson, audio, ảnh, animation hay dialogue từ ứng dụng bên thứ ba vào đây.

## Quy trình thêm lesson

1. Tạo một file JSON mới theo cấu trúc của `zh_vi_hsk1_starter.json`.
2. Dùng UUID mới cho category, unit, lesson, sentence, grammar, activity và dialogue line.
3. Thêm đường dẫn file vào `seed/authored_manifest.json`.
4. Viết trực tiếp bằng người biên soạn các field Việt: `vietnameseMeaning`, `exampleVi`, `vi`,
   `explanationVi`, `instructionVi`, `promptVi`, `description`, `objective` và `hint`.
5. Chạy `mvn test`. Test kiểm tra toàn bộ file trong manifest có thể đọc, mỗi lesson có vocabulary,
   title/objective và vocabulary có nghĩa/câu ví dụ tiếng Việt không rỗng.
6. Chỉ chuyển `publishStatus` thành `PUBLISHED` sau khi người phụ trách nội dung duyệt.

## Cấu trúc bắt buộc

```text
course
  categories[]
    units[]
      lessons[]
        vocabulary[]
        sentences[]
        grammar[]
        activities[]
        dialogue[]
```

Mỗi lesson chạy được phải có ít nhất:

- 5–12 từ lõi, có chữ Hán, pinyin, nghĩa Việt và ví dụ song ngữ;
- 2–4 câu mẫu;
- 1 grammar note ngắn, chỉ giải thích điều thực sự dùng trong lesson;
- activity `FLASHCARD`, một activity phản hồi/luyện nói và một activity kiểm tra;
- tối thiểu hai dialogue line, có ít nhất một `learnerTurn=true` và `expectedIntents`.

## Nội dung JSON của activity

`content` là JSON động. Các type được hỗ trợ trước mắt:

- `FLASHCARD`: `{ "items": [{ "zh", "pinyin", "meaningVi" }] }`
- `SPEAK_REPEAT`: `{ "targetText", "targetPinyin", "acceptableKeywords" }`
- `MULTIPLE_CHOICE`: `{ "promptVi", "options", "correctIndex", "explanationVi" }`

Android render theo `activity_type`; không đưa đáp án, provider secret hoặc đường dẫn media nguồn bên thứ ba vào client log.

## Quy tắc tiếng Việt

- Nghĩa ngắn, đúng theo ngữ cảnh lesson; có thể ngăn cách bằng `;` khi cần hai nét nghĩa.
- Pinyin phải đánh dấu thanh; ví dụ `nǐ hǎo`, không viết `ni hao`.
- Ví dụ Việt dịch ý tự nhiên, không cần bám từng chữ Hán.
- Một từ Hán đa nghĩa chỉ dạy một nghĩa lõi trong lesson; nghĩa khác được đưa vào lesson khác khi có ngữ cảnh.
