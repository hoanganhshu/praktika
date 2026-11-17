# Xem data đã import

Backend có data browser read-only tại `http://localhost:8080/api/v1/data`. Nó chỉ dùng cho local/development; không mở public endpoint này khi production chưa có role admin.

## Chạy backend

```powershell
cd C:\Users\ACER\AndroidStudioProjects\Praktika\backend
mvn spring-boot:run
```

## Mở trên browser

| Mục đích | URL |
| --- | --- |
| Tổng số record đã import | `http://localhost:8080/api/v1/data/summary` |
| Toàn bộ course → category → unit → activity | `http://localhost:8080/api/v1/data/curriculum-tree` |
| Xem body JSON một activity | `http://localhost:8080/api/v1/data/activities/{activityId}` |
| Tìm từ điển | `http://localhost:8080/api/v1/data/dictionary/words?query=nihao&page=0&size=30` |
| Xem grammar points | `http://localhost:8080/api/v1/data/grammar-points?size=50` |
| Xem từ HSK 3.0 theo level | `http://localhost:8080/api/v1/data/hsk/levels/1?page=0&size=30` |

`curriculum-tree` chỉ trả metadata cần xem: không trả raw `source_payload` lớn. Copy `id` của một activity trong cây, sau đó thay vào URL `activities/{activityId}` để xem `content`, `activityType` và các material reference.

## Cách đọc activity

Ví dụ một activity có thể trả:

```json
{
  "id": "...",
  "caption": "...",
  "content_status": "PARTIAL",
  "activity_type": "READING",
  "content": {
    "status": "generated",
    "lexis": [],
    "grammar": []
  },
  "materials": []
}
```

- `PARTIAL`: đã có enrichment như lexis/grammar nhưng chưa đủ flow lesson.
- `MISSING`: chưa có body; khi bạn thêm content thì cập nhật `activity_contents.content` và status.
- `materials`: reference sang Reading/Listening material body; metadata chưa đồng nghĩa passage/audio đã có.
