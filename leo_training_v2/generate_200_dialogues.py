from pathlib import Path


TOPICS = [
    ("buổi sáng", "thức dậy sớm", "một cốc nước ấm", "ban công", "bình tĩnh"),
    ("học ngoại ngữ", "ôn từ mới", "một cuốn sổ nhỏ", "góc học tập", "tự tin"),
    ("công việc", "lập kế hoạch", "danh sách nhiệm vụ", "văn phòng", "tập trung"),
    ("gia đình", "chuẩn bị bữa tối", "món canh nóng", "nhà bếp", "ấm áp"),
    ("bạn bè", "gọi điện hỏi thăm", "một câu chuyện vui", "quán cà phê", "thoải mái"),
    ("du lịch", "xếp hành lý", "chiếc ba lô màu xanh", "nhà ga", "háo hức"),
    ("đi biển", "đi dạo chậm", "một chai nước mát", "bờ biển", "thư giãn"),
    ("nấu ăn", "rửa rau sạch", "một bát gia vị", "gian bếp", "vui vẻ"),
    ("mua sắm", "so sánh sản phẩm", "một chiếc áo mới", "cửa hàng", "hài lòng"),
    ("thời tiết", "xem dự báo", "một chiếc ô gọn", "trước cửa nhà", "chủ động"),
    ("sức khỏe", "tập thở sâu", "một bình nước đầy", "công viên", "khỏe khoắn"),
    ("thể thao", "khởi động kỹ", "một đôi giày mềm", "sân tập", "tràn đầy năng lượng"),
    ("đọc sách", "đọc một chương", "một quyển sách hay", "thư viện", "yên tĩnh"),
    ("âm nhạc", "nghe một bản nhạc", "chiếc tai nghe nhỏ", "phòng khách", "dễ chịu"),
    ("công nghệ", "cập nhật phần mềm", "chiếc điện thoại mới", "bàn làm việc", "tò mò"),
    ("chụp ảnh", "chọn góc sáng", "một chiếc máy ảnh", "khu vườn", "sáng tạo"),
    ("trồng cây", "tưới nước vừa đủ", "một chậu hoa nhỏ", "sân thượng", "nhẹ nhàng"),
    ("dọn nhà", "sắp xếp đồ đạc", "một chiếc hộp lớn", "phòng ngủ", "gọn gàng"),
    ("giao thông", "kiểm tra tuyến đường", "một tấm bản đồ", "trạm xe buýt", "kiên nhẫn"),
    ("học nấu món mới", "đọc kỹ công thức", "một đĩa rau quả", "bếp ăn", "hứng thú"),
    ("làm việc nhóm", "trao đổi ý tưởng", "một bản kế hoạch", "phòng họp", "cởi mở"),
    ("ngày nghỉ", "ngủ thêm một chút", "một bộ phim vui", "ghế sofa", "thoải mái"),
    ("chăm sóc thú cưng", "chuẩn bị thức ăn", "một bát nước sạch", "góc ban công", "vui vẻ"),
    ("đi khám", "đặt lịch trước", "một cuốn sổ sức khỏe", "phòng chờ", "yên tâm"),
    ("học trực tuyến", "kiểm tra đường truyền", "một chiếc máy tính", "bàn học", "sẵn sàng"),
]

TIMES = [
    "sáng nay", "chiều nay", "tối nay", "ngày mai", "cuối tuần này",
    "sau bữa sáng", "trước buổi trưa", "khi tan làm",
]
DETAILS = [
    "mọi thứ diễn ra khá thuận lợi", "tôi không cần phải vội vàng",
    "kết quả tốt hơn tôi mong đợi", "không khí xung quanh rất dễ chịu",
    "tôi đã học thêm một điều hữu ích", "kế hoạch nhỏ này giúp tôi tiết kiệm thời gian",
    "tôi muốn duy trì thói quen này", "trải nghiệm đó khiến tôi mỉm cười",
]
QUESTIONS = [
    "Bạn có muốn thử cùng tôi không?", "Bạn thường bắt đầu việc này như thế nào?",
    "Theo bạn, cách làm này có phù hợp không?", "Bạn đã từng có trải nghiệm tương tự chưa?",
    "Nếu có thời gian, bạn sẽ chọn điều gì trước?", "Bạn có lời khuyên nào hay hơn không?",
    "Bạn thích thực hiện việc này vào lúc nào?", "Bạn cảm thấy thế nào về kế hoạch đó?",
]
ADVICE = [
    "Hãy bắt đầu bằng một bước thật nhỏ.", "Bạn nên chuẩn bị mọi thứ từ trước.",
    "Đừng quên nghỉ một lát khi thấy mệt.", "Hãy giữ nhịp độ vừa phải và ổn định.",
    "Bạn có thể ghi lại kết quả để dễ theo dõi.", "Hãy ưu tiên sự thoải mái và an toàn.",
    "Đừng ngại thay đổi nếu cách cũ chưa phù hợp.", "Một kế hoạch đơn giản thường dễ duy trì hơn.",
]
CLOSINGS = [
    "Tôi tin ngày hôm nay sẽ rất đáng nhớ.", "Hy vọng mọi việc sẽ diễn ra thật suôn sẻ.",
    "Tôi sẽ kể cho bạn nghe kết quả vào lần sau.", "Chúng ta cùng cố gắng từng ngày nhé.",
    "Một thay đổi nhỏ cũng có thể tạo ra khác biệt lớn.", "Tôi cảm thấy sẵn sàng cho bước tiếp theo.",
    "Điều quan trọng là chúng ta đã bắt đầu.", "Ngày mới luôn mang đến một cơ hội mới.",
]


def make_dialogue(number: int) -> tuple[str, list[str]]:
    topic_index = (number - 1) % len(TOPICS)
    variant = (number - 1) // len(TOPICS)
    topic, action, item, place, feeling = TOPICS[topic_index]
    time = TIMES[variant % len(TIMES)]
    detail = DETAILS[(topic_index + variant * 3) % len(DETAILS)]
    question = QUESTIONS[(topic_index * 3 + variant) % len(QUESTIONS)]
    advice = ADVICE[(topic_index + variant * 5) % len(ADVICE)]
    closing = CLOSINGS[(topic_index * 5 + variant) % len(CLOSINGS)]
    sentences = [
        f"{time.capitalize()}, tôi muốn nói với bạn về {topic}.",
        f"Tôi dự định {action} trước khi bắt đầu những việc khác.",
        f"Tôi đã chuẩn bị {item} và đặt nó ở {place}.",
        f"Ban đầu tôi hơi bối rối, nhưng sau đó tôi cảm thấy {feeling} hơn.",
        f"Tôi thực hiện từng bước chậm rãi để không bỏ sót chi tiết quan trọng.",
        f"Thật may là {detail}.",
        question,
        advice,
        f"Tôi sẽ dành thêm vài phút để kiểm tra lại mọi thứ lần thứ {variant + 1}.",
        closing,
    ]
    return f"Video {number:03d} — {topic}", sentences


def main() -> None:
    instruction = """PROMPT CHUNG CHO TẤT CẢ 200 VIDEO

Sử dụng cùng một nhân vật, cùng một chất giọng nam tiếng Việt và cùng góc máy trong toàn bộ 200 video. Đầu phải đứng yên tuyệt đối trong mọi frame. Không quay, cúi, ngẩng, nghiêng hoặc dịch chuyển đầu. Camera đứng yên, không zoom và không rung. Mắt nhìn cố định; không thay đổi biểu cảm, lông mày, má, vai hoặc cơ thể. Chỉ môi và một phần rất nhỏ hàm dưới được chuyển động theo âm thanh. Khi im lặng, môi trở về trạng thái khép tự nhiên. Không thêm nhạc, tạp âm, phụ đề hoặc chữ trên màn hình. Xuất từng đoạn dưới đây thành một video riêng, 24 FPS, audio mono 24 kHz. Dùng cùng một giọng đọc, tốc độ và âm sắc cho cả 200 video.

LOCK THE HEAD AND FACE COMPLETELY. Keep the head perfectly still in every frame. Animate only the lips and minimal lower-jaw movement synchronized with speech.
"""
    blocks = [instruction.strip()]
    for number in range(1, 201):
        title, sentences = make_dialogue(number)
        blocks.append(title + "\n" + " ".join(sentences))
    output = Path(__file__).with_name("prompts_200_vietnamese_videos.txt")
    output.write_text("\n\n".join(blocks) + "\n", encoding="utf-8")
    output_50 = Path(__file__).with_name("prompts_50_vietnamese_videos.txt")
    output_50.write_text("\n\n".join(blocks[:51]) + "\n", encoding="utf-8")
    print(output.resolve())
    print(output_50.resolve())
    print("videos=200 sentences=2000")


if __name__ == "__main__":
    main()
