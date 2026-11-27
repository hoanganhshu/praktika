"""Generate 300 ten-second Vietnamese clips for a locked 16:9 male avatar."""

from __future__ import annotations

import re
from pathlib import Path


# All lines are intentionally different from the earlier 200-video corpus.
TOPICS = [
    ("pha trà", "pha một ấm trà thơm", "thưởng thức hương vị nhẹ nhàng", "dọn chiếc bàn nhỏ"),
    ("đạp xe", "kiểm tra chiếc xe đạp", "đi qua con đường ven hồ", "cất mũ bảo hiểm gọn gàng"),
    ("viết nhật ký", "viết vài dòng nhật ký", "ghi nhớ khoảnh khắc đáng quý", "đọc lại trang vừa viết"),
    ("làm bánh", "trộn phần bột thật đều", "nướng mẻ bánh vàng thơm", "lau sạch khu vực bếp"),
    ("ngắm hoàng hôn", "chọn một chỗ ngồi yên", "ngắm bầu trời đổi màu", "chụp lại ánh sáng đẹp"),
    ("sắp xếp sách", "phân loại những cuốn sách", "tìm lại tài liệu cần thiết", "đặt chúng lên kệ ngay ngắn"),
    ("chăm sóc cá", "thay phần nước trong bể", "giữ đàn cá luôn khỏe mạnh", "quan sát chúng bơi một lúc"),
    ("luyện phát âm", "đọc chậm từng âm tiết", "nói rõ những từ khó", "thu lại giọng đọc của mình"),
    ("chuẩn bị chuyến đi", "xem lại lịch trình mới", "chọn những địa điểm thú vị", "đánh dấu tuyến đường phù hợp"),
    ("tập giãn cơ", "thực hiện vài động tác nhẹ", "giúp cơ thể bớt căng", "uống thêm một chút nước"),
    ("học vẽ", "phác những đường nét đầu tiên", "hoàn thành bức tranh nhỏ", "cất dụng cụ vào hộp"),
    ("nghe podcast", "chọn một chương trình mới", "học thêm câu chuyện hữu ích", "ghi lại ý tưởng nổi bật"),
    ("chuẩn bị bữa sáng", "cắt một ít trái cây", "làm bữa sáng đủ dinh dưỡng", "rửa sạch đĩa và dao"),
    ("thăm bảo tàng", "xem khu trưng bày mới", "hiểu thêm một giai đoạn lịch sử", "mua một tấm bưu thiếp"),
    ("sửa góc làm việc", "đổi vị trí chiếc đèn", "tạo không gian làm việc thoải mái", "kiểm tra lại độ sáng"),
    ("đi bộ buổi tối", "chọn con đường nhiều cây", "tận hưởng không khí mát mẻ", "trở về trước khi trời muộn"),
    ("học chơi cờ", "xem lại một thế cờ", "tìm nước đi hợp lý", "ghi nhớ chiến thuật vừa học"),
    ("làm đồ thủ công", "gấp tờ giấy nhiều màu", "tạo một món quà nhỏ", "thu gom phần giấy còn lại"),
    ("chọn quà sinh nhật", "tìm một món quà phù hợp", "mang lại niềm vui bất ngờ", "gói món quà thật đẹp"),
    ("khám phá quán mới", "xem kỹ thực đơn hôm nay", "thử một món chưa biết", "chia sẻ nhận xét chân thành"),
    ("học kỹ năng mới", "xem bài hướng dẫn ngắn", "thực hành thao tác cơ bản", "lặp lại phần còn lúng túng"),
    ("chăm sóc giày", "lau đôi giày thật sạch", "giữ chúng luôn bền đẹp", "đặt giày vào đúng vị trí"),
    ("chuẩn bị cuộc họp", "xem lại các ý chính", "trình bày nội dung mạch lạc", "gửi bản tóm tắt cho nhóm"),
    ("quan sát chim", "mang theo chiếc ống nhòm", "nhìn những đàn chim bay", "ghi tên loài vừa quan sát"),
    ("học pha cà phê", "đo lượng cà phê vừa đủ", "tạo hương vị cân bằng", "rửa dụng cụ sau khi dùng"),
    ("lên kế hoạch tuần", "ghi những mục tiêu quan trọng", "phân bổ thời gian hợp lý", "đánh dấu việc cần ưu tiên"),
    ("tìm hiểu thiên văn", "đọc về một chòm sao", "nhận ra hình dạng trên trời", "lưu lại điều vừa khám phá"),
    ("trang trí căn phòng", "chọn một bức tranh nhỏ", "làm bức tường sinh động", "điều chỉnh vị trí cho cân đối"),
    ("tập chụp chân dung", "đặt máy ảnh ngang tầm mắt", "bắt được ánh sáng tự nhiên", "xem lại độ nét của ảnh"),
    ("chuẩn bị buổi dã ngoại", "xếp thức ăn vào giỏ", "có một buổi chiều vui vẻ", "kiểm tra lại đồ trước khi đi"),
]

TIMES = [
    "Sáng nay", "Sau bữa sáng", "Trước buổi trưa", "Chiều nay", "Khi tan làm",
    "Lúc trời dịu nắng", "Tối nay", "Sau bữa tối", "Cuối tuần này", "Ngày mai",
]

SECOND_PATTERNS = [
    "Tôi muốn {purpose}, rồi {follow}.",
    "Mục tiêu là {purpose}, rồi {follow}.",
    "Nhờ vậy, tôi {purpose} rồi {follow}.",
    "Điều này giúp tôi {purpose}, rồi {follow}.",
    "Tôi sẽ {purpose} rồi {follow}.",
    "Kế hoạch là {purpose}, rồi {follow}.",
    "Tôi {purpose}, rồi cẩn thận {follow}.",
    "Sau đó, tôi {purpose} và {follow}.",
    "Việc này giúp tôi {purpose}, rồi {follow}.",
    "Cuối cùng, tôi {purpose} và {follow}.",
]


def count_words(text: str) -> int:
    return len(re.findall(r"\b[\wÀ-ỹĐđ]+\b", text, flags=re.UNICODE))


def make_dialogue(number: int) -> tuple[str, str]:
    topic_index = (number - 1) % len(TOPICS)
    variant = (number - 1) // len(TOPICS)
    topic, action, purpose, follow = TOPICS[topic_index]
    first = f"{TIMES[variant]}, tôi {action}."
    second = SECOND_PATTERNS[variant].format(purpose=purpose, follow=follow)
    return f"Video {number:03d} — {topic}", f"{first} {second}"


def main() -> None:
    instruction = """PROMPT HOÀN CHỈNH — 300 VIDEO NHÂN VẬT NAM — 10 GIÂY — 16:9

Sử dụng chính xác nhân vật nam trong ảnh tham chiếu cho toàn bộ 300 video. Giữ nguyên danh tính, khuôn mặt, kiểu tóc xoăn màu nâu, áo hoodie đen, màu da, tuổi, tỷ lệ khuôn mặt, phong cách hoạt hình 3D, ánh sáng hoàng hôn và hậu cảnh bokeh. Không tự thiết kế lại nhân vật và không thay đổi bất kỳ đặc điểm nhận dạng nào giữa các video.

BẮT BUỘC GIỮ NGUYÊN ĐỊNH DẠNG NGANG 16:9 GIỐNG ẢNH THAM CHIẾU. Xuất mọi video ở khung hình landscape 16:9, ưu tiên 1920×1080, tuyệt đối không chuyển thành 9:16, 1:1, portrait, crop dọc hoặc tự động zoom. Giữ đúng bố cục bán thân chính diện, đầu ở giữa khung hình và kích thước khuôn mặt giống nhau trong toàn bộ 300 video.

Mỗi mục bên dưới phải được tạo thành MỘT VIDEO RIÊNG dài đúng khoảng 10 giây. Nhân vật phải đọc nguyên văn đúng hai câu được cung cấp, không thêm, bớt, viết lại, lặp lại hoặc tự tạo lời thoại khác. Không đọc tiêu đề “Video” và không đọc phần chủ đề. Dùng cùng một chất giọng nam tiếng Việt tự nhiên, cùng người nói, tốc độ vừa phải, cao độ, âm sắc, âm lượng và cách phát âm trong toàn bộ 300 video. Không đổi giọng giữa các clip.

Đầu và toàn bộ khuôn mặt phải đứng yên tuyệt đối trong mọi frame. Không quay, cúi, ngẩng, nghiêng, rung hoặc dịch chuyển đầu. Camera khóa cố định, không pan, tilt, zoom, dolly, crop hoặc rung. Mắt nhìn thẳng và cố định; không chớp mắt; không chuyển động con ngươi, lông mày, má, mũi, tai, tóc, cổ, vai, áo hoặc cơ thể. Không thay đổi ánh sáng và hậu cảnh.

Chỉ môi và một phần cực nhỏ của hàm dưới được chuyển động theo âm thanh. Chuyển động môi phải rõ, tự nhiên và khớp chính xác với từng âm tiết tiếng Việt. Không chuyển động toàn bộ cằm, má hoặc đầu khi nói. Ảnh tham chiếu đang cười lộ răng nhưng video không được giữ nụ cười cố định. Trước câu thứ nhất, ở khoảng nghỉ giữa hai câu và sau câu thứ hai, môi phải trở về trạng thái khép tự nhiên, không lộ răng và không lộ lưỡi. Chỉ để lộ răng khi khẩu hình thực sự cần thiết.

Đầu video giữ môi khép tự nhiên khoảng 0,4 giây, sau đó đọc câu thứ nhất. Nghỉ tự nhiên khoảng 0,3–0,5 giây giữa hai câu. Sau khi đọc xong câu thứ hai, giữ môi khép tự nhiên đến hết giây thứ 10. Không kéo dài âm cuối để lấp đầy thời lượng.

Không thêm nhạc, tiếng môi trường, hiệu ứng âm thanh, tạp âm, tiếng vang, phụ đề, chữ, logo hoặc watermark. Audio chỉ có một giọng nam, mono 24 kHz. Video 24 FPS, thời lượng mục tiêu 10 giây, landscape 16:9, 1920×1080.

LOCK IDENTITY, HEAD, FACE, CAMERA, LIGHTING AND BACKGROUND. PRESERVE THE ORIGINAL LANDSCAPE 16:9 COMPOSITION. Animate only the lips and minimal lower-jaw motion, precisely synchronized to the exact two Vietnamese sentences. Return to a naturally closed mouth before speech, between sentences, and after speech."""

    blocks = [instruction]
    dialogues: list[str] = []
    for number in range(1, 301):
        title, dialogue = make_dialogue(number)
        sentence_count = len(re.findall(r"[.!?](?:\s|$)", dialogue))
        words = count_words(dialogue)
        if sentence_count != 2:
            raise RuntimeError(f"{title}: expected 2 sentences, got {sentence_count}")
        if not 21 <= words <= 27:
            raise RuntimeError(f"{title}: expected about 24 words, got {words}")
        dialogues.append(dialogue)
        blocks.append(f"{title}\nLời thoại chính xác: {dialogue}")

    if len(set(dialogues)) != 300:
        raise RuntimeError("Duplicate dialogue detected")

    output = Path(__file__).with_name("prompts_300_male_16x9_10s_videos.txt")
    output.write_text("\n\n".join(blocks) + "\n", encoding="utf-8")
    counts = [count_words(text) for text in dialogues]
    print(output.resolve())
    print(f"videos=300 sentences=600 unique_dialogues={len(set(dialogues))}")
    print(f"words_per_video=min:{min(counts)} max:{max(counts)} average:{sum(counts)/len(counts):.2f}")


if __name__ == "__main__":
    main()
