# Tools v10 (Trang chủ lưới 17 thẻ • 20 Công Cụ Galaxy / One UI)

Bộ công cụ tiện ích & cảm biến tối ưu cho **Samsung Galaxy** chạy **One UI** (nền đen AMOLED `#000000`, tràn viền Edge-to-Edge, tiết kiệm pin theo công cụ, rung Haptic sắc nét, giữ nguyên icon gốc).

## Giao diện mới: Trang chủ lưới 2 cột (4 nhóm)
Chạm trực tiếp vào từng thẻ để mở công cụ, bấm nút **`←`** góc trên (hoặc vuốt cạnh quay lại kiểu Samsung One UI) để về trang chủ:

### 1. Đo & Định vị (6 thẻ)
- **Thước:** hiển thị số đo **`0.00 cm` / inch** theo DPI thật của máy, kéo vạch vàng để đo.
- **Thước đo độ (`0°–180°`, mới):** kéo kim trực tiếp trên màn hình hoặc bật **Cảm biến**, hỗ trợ **Chốt mốc A** để đo góc lệch giữa 2 cạnh.
- **Cân bằng (Thước thủy):** đo góc nghiêng X/Y, rung khi cân `0°`, nhớ mốc hiệu chuẩn.
- **Ốc vít (`M2–M12`):** vòng tròn tỷ lệ thật `1:1`, thông số bước ren & cờ-lê, tùy chỉnh `1.0–25.0 mm`.
- **La bàn & Từ trường:** `TYPE_ROTATION_VECTOR` mượt chống rung tay, cảnh báo từ trường mạnh (`>= 80 µT`).
- **Tốc độ (GPS):** `km/h`, `m/s`, `mph`, tối đa, trung bình, quãng đường (`km`), sai số & tọa độ; tùy chọn **Giữ GPS chạy nền khi tắt màn** (thông báo tối giản **`Đang đo tốc độ`**).

### 2. Cảm biến (4 thẻ)
- **Độ ồn (`dB` / `Hz` / `Đỉnh nốt` / `.WAV`):** nút **`Bắt đầu đo`** gọn gàng, tách riêng **`Bắt đầu ghi âm (.WAV)`** lưu về `Music/Tools/`, kèm **Tự hiệu chỉnh dB**.
- **Ánh sáng (`Lux`):** cường độ sáng thực tế kèm gợi ý mức dùng.
- **Địa chấn:** đồ thị sóng rung trực tiếp, lưu đỉnh, nút tạm dừng.
- **Áp suất (`hPa` / `m`):** tự nhận diện cảm biến Barometer.

### 3. Âm & Đèn (3 thẻ)
- **Morse & Đèn pin:**
  - Phát mã Morse (**Nhấp nháy đèn** hoặc **Tiếng + Rung**, không cắt chữ).
  - **Nghe & Dịch mã Morse** cải tiến cho **tốc độ nhanh** hơn (frame `~11.6 ms`).
  - **Đèn pin & SOS** căn đều 2 cột.
  - **Thư viện mã Morse** (`A–Z`, `0–9`) tích hợp sẵn ngay trong thẻ dưới cùng.
- **Loa:** sóng sine `100–4000 Hz`, nút **165 Hz**, **nhập tần số từ bàn phím số**, test riêng **Trái / Cả hai / Phải**.
- **LED:** bảng chữ neon cuộn ngang toàn màn hình (5 ô màu có **viền sáng báo màu đang chọn**).

### 4. Tiện ích (4 thẻ)
- **Timer:** **Bấm giờ Rubik** (giữ để sẵn sàng, Ao5/Best), **Phản xạ F1** (**5 đèn tròn**, 2 nguồn tín hiệu + 2 kiểu bấm) và **Đồng hồ cờ vua** 2 người đối diện (`1+0`, `3+2`, `5+0`, `10+0`, `15+10` + tùy chỉnh).
- **Random:** **Đồng xu**, **Xúc xắc (`1–6` viên)**, **Chọn số** (có **chữ nhỏ ghi chú giới hạn Min/Max**, tùy chọn không lặp lại).
- **Đếm lượt:** nút lớn có rung haptic, bước nhảy `1 / 5 / 10`, tự lưu khi thoát app.
- **Thông tin máy:** model, Android API, Hz màn hình, % pin, nhiệt độ pin (°C), danh sách cảm biến.

## Cập nhật lên GitHub
Giải nén `tools-v10.zip`, ghi đè **thư mục `app/`** (có thêm file mới `ProtractorView.kt`, `bg_f1_light_off.xml`, `bg_f1_light_on.xml`) và **`README.md`** lên repo GitHub cũ → Commit → vào tab **Actions** tải thẳng **`app-debug.apk`**.
