# Tools v9 (16 Tab • 19 Công Cụ Galaxy / One UI)

Bộ công cụ tiện ích & cảm biến tối ưu cho **Samsung Galaxy** chạy **One UI** (nền đen AMOLED `#000000`, tràn viền Edge-to-Edge, tiết kiệm pin theo tab, rung Haptic sắc nét, giữ nguyên icon cũ).

## 19 công cụ trong app (16 tab)
1. **Cân bằng (Thước thủy):** Đo góc nghiêng X/Y, rung khi cân `0°`, nhớ mốc hiệu chuẩn.
2. **La Bàn & Từ Trường:** Dùng `TYPE_ROTATION_VECTOR` chống rung tay mượt mà, cảnh báo từ trường mạnh (`>= 80 µT`).
3. **Đo Độ Sáng (Lux):** Cường độ sáng thực tế kèm gợi ý mức dùng.
4. **Địa chấn:** Biểu đồ sóng rung trực tiếp, lưu đỉnh, nút Tạm dừng (đổi tên súc tích từ "Rung chấn").
5. **Áp Suất & Độ Cao:** Tự nhận diện Barometer (`hPa`, độ cao, đặt mốc `0 m`).
6. **Đo Độ Ồn (dB) + Tần số âm (Tuner Hz) + Đỉnh nốt + Ghi âm `.WAV` độc lập:**
   - **Tách riêng 2 nút rõ ràng:** **Bắt đầu đo dB** (kèm **Đặt lại**) và **Bắt đầu ghi âm (.WAV)** riêng ở hàng dưới — chạy độc lập hoặc song song không xung đột mic, tự lưu về **`Music/Tools/Tools_dB_...wav`**.
   - **Tự động hiệu chỉnh dB:** bấm nút **Tự hiệu chỉnh dB (theo độ ồn nền)** để máy lấy mẫu ~2 giây và tự tính mức bù `-15..+15 dB` lưu lại tự động.
   - **Đỉnh nốt:** lưu và hiển thị nốt cao nhất bắt được cùng tần số (`Hz`), tự reset khi bấm **Đặt lại**.
7. **Morse & Đèn Pin (bố cục 3 thẻ gọn gàng):**
   - **Phát mã Morse:** gõ chữ phát với **2 tùy chọn**: **Nhấp nháy đèn** hoặc **Kêu tiếng (`760 Hz`) + Rung**.
   - **Dịch mã Morse từ âm thanh (Mic):** nhấn **Nghe & Dịch** để thu tiếng bíp Morse bên ngoài qua micro, hiển thị chuỗi `.` / `-` và dịch tự động sang chữ/số.
   - **Đèn pin & SOS:** hàng nút gọn bật/tắt đèn pin và chớp SOS.
8. **Thước (cm / inch):** Vạch chia milimet & inch theo đúng DPI thật, kéo vạch vàng xem số đo (đổi tên từ "Thước cm").
9. **Đo Size Ốc Vít (M2 – M12):** Vòng tròn tỷ lệ thật `1:1` trên màn hình kèm thông số **bước ren thô & cỡ cờ-lê/ê-cu**, có thanh kéo tùy chỉnh `1.0 – 25.0 mm`.
10. **Đẩy Nước & Test Loa:** Sóng sine `100–4000 Hz`, nút **165 Hz**, test riêng **Trái / Cả hai / Phải**.
11. **Bảng Chữ LED:** Chạy chữ neon toàn màn hình ngang trên nền đen AMOLED (5 ô màu không chữ).
12. **Tab Timer (3 công cụ — `Bấm giờ` / `Phản xạ` / `Cờ vua`):**
    - **Bấm giờ (Rubik):** Giữ tay `~0,45s` đến khi chuyển xanh → thả để chạy, chạm để dừng, đo đến `0.000s`, tự tính **Best / PB** và **Ao5**.
    - **Phản xạ:** 2 nguồn tín hiệu (**5 đèn + tiếng bíp** hoặc **âm thanh tự ghi / tải file lên** kèm nút nghe thử) và 2 kiểu bấm (**Chạm / Ấn** hoặc **Giữ rồi thả tay**), bắt lỗi bấm/thả sớm và lưu kỷ lục.
    - **Cờ vua:** Toàn màn hình chia đôi đối diện (nửa trên xoay `180°`), preset **`1+0`, `3+2`, `5+0`, `10+0`, `15+10`** + tùy chỉnh phút/giây cộng.
13. **Tốc Độ (GPS):** Đồng hồ tốc độ vệ tinh offline (`km/h`, `m/s`, `mph`), tối đa, trung bình, quãng đường (`km`), sai số & tọa độ; có tùy chọn **Giữ GPS chạy nền khi tắt màn** (Foreground Service, thông báo tối giản **`Đang đo tốc độ`**).
14. **Đếm Lượt (Counter):** Nút bấm lớn có rung haptic, chọn bước nhảy (`1 / 5 / 10`), trừ/đặt lại, tự động lưu số đếm khi thoát app.
15. **Tab Random (3 công cụ):**
    - **Tung đồng xu:** Sấp / Ngửa kèm thống kê số lần.
    - **Tung xúc xắc:** Tùy chọn **1–6 viên xúc xắc**, hiện mặt xúc xắc, chi tiết từng viên và tổng điểm.
    - **Chọn số ngẫu nhiên:** Nhập khoảng Min–Max, tùy chọn **không lặp lại số**, lưu lịch sử 15 số gần nhất.
16. **Thông Tin Máy:** Model, Android API, Hz màn hình, % pin, nhiệt độ pin (°C), danh sách cảm biến.

## Cập nhật lên GitHub
Giải nén `tools-v9.zip`, ghi đè **thư mục `app/`** và **`README.md`** lên repo GitHub cũ → Commit → vào tab **Actions** tải thẳng **`app-debug.apk`**.
