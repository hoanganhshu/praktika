# Meliya backend — chạy local

## Yêu cầu

- Java 17 và Maven.
- PostgreSQL (dùng Docker Compose khi Docker Desktop đang chạy).
- Biến môi trường `MELIYA_GEMINI_API_KEY` chỉ đặt ở máy/server backend; không đặt vào Android.

## Khởi động

```powershell
cd C:\Users\ACER\AndroidStudioProjects\Praktika\backend
docker compose up -d
$env:MELIYA_GEMINI_API_KEY = "<server-only-key>"
$env:MELIYA_ADMIN_TOKEN = "<long-random-admin-token>"
$env:MELIYA_CDN_BASE_URL = "https://cdn.example.com"
mvn spring-boot:run
```

Local fallback không cần CDN: asset được lưu tại `backend/build/object-storage` và backend trả URL `/api/v1/media/...`.

## Contract mobile

`GET /api/v1/dictionary/words/{wordId}` trả `image.url` và `image.thumbnailUrl`, không trả ảnh base64:

```json
{
  "id": 123,
  "word": "汽车",
  "pinyin": "qìchē",
  "meaning": "xe hơi",
  "image": { "url": "https://cdn.example.com/vocabulary/123/primary/car.webp" }
}
```

Chỉ ảnh có trạng thái `READY` mới được trả cho mobile.

## Nhập batch ảnh Muse

Gửi `multipart/form-data` đến `POST /api/v1/admin/vocabulary-images/imports` gồm:

- `manifest`: TSV bắt buộc có cột `word_id` và `filename`.
- `imagesZip`: ZIP có file khớp `filename`.

Worker chuyển file vào object storage, tạo/ghi đè ảnh `PENDING`. Sau khi kiểm tra, dùng:

```text
GET  /api/v1/admin/vocabulary-images
POST /api/v1/admin/vocabulary-images/{id}/approve
POST /api/v1/admin/vocabulary-images/{id}/reject
```

Route admin yêu cầu header `Authorization: Bearer <MELIYA_ADMIN_TOKEN>`. Đây là lớp bảo vệ vận hành tạm thời;
trước khi public production cần thay bằng Spring Security cùng Firebase/JWT và phân quyền admin.
