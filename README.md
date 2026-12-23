# Tools v7 (17 Tab • 20 Công Cụ Galaxy / One UI)

Bộ công cụ tiện ích & cảm biến tối ưu cho **Samsung Galaxy** chạy **One UI** (nền đen AMOLED `#000000`, tràn viền Edge-to-Edge, tiết kiệm pin theo tab, rung Haptic sắc nét, giữ nguyên icon cũ).

## 20 công cụ trong app (17 tab)
1. **Thước Thủy:** Đo góc nghiêng X/Y, rung khi cân `0°`, nhớ mốc hiệu chuẩn.
2. **La Bàn & Từ Trường:** Dùng `TYPE_ROTATION_VECTOR` chống rung tay mượt mà, cảnh báo từ trường mạnh (`>= 80 µT`).
3. **Đo Độ Sáng (Lux):** Cường độ sáng thực tế kèm gợi ý mức dùng.
4. **Đồ Thị Rung Chấn:** Biểu đồ sóng trực tiếp, lưu đỉnh, nút Tạm dừng.
5. **Áp Suất & Độ Cao:** Tự nhận diện Barometer (`hPa`, độ cao, đặt mốc `0 m`).
6. **Đo Độ Ồn (dB) + Tần số âm (Tuner Hz) + Ghi âm `.WAV`:** Ưu tiên `UNPROCESSED` mic + hiệu chuẩn nền `+108 dB`, thanh **bù `-15..+15 dB`**, **biểu đồ sóng âm trực tiếp**, **đo tần số `Hz` & nốt nhạc (`C..B`, `¢`)**, và nút **Ghi âm lưu máy (.WAV)** chạy song song, tự lưu về **`Music/Tools/Tools_dB_...wav`**.
7. **Đèn Pin & Morse:** Bật/tắt flash, chớp SOS và gõ chữ phát mã Morse với **2 tùy chọn**: **Nhấp nháy đèn** hoặc **Kêu tiếng (`760 Hz`) + Rung**.
8. **Thước Đo Màn Hình (cm / inch):** Vạch chia milimet & inch theo đúng DPI thật, kéo vạch vàng xem số đo.
9. **Đo Size Ốc Vít (M2 – M12):** Vòng tròn tỷ lệ thật `1:1` trên màn hình kèm thông số **bước ren thô & cỡ cờ-lê/ê-cu**, có thanh kéo tùy chỉnh `1.0 – 25.0 mm`.
10. **Đẩy Nước & Test Loa:** Sóng sine `100–4000 Hz`, nút **165 Hz**, test riêng **Loa Trái / Phải / Cả hai**.
11. **Bảng Chữ LED:** Chạy chữ neon toàn màn hình ngang trên nền đen AMOLED.
12. **Test Motor Rung:** `Tick`, `Click`, `Double Click`, `Heavy Click`, rung dài và nhịp SOS.
13. **Tab Timer (3 công cụ):**
    - **Bấm giờ (Rubik):** Giữ tay `~0,45s` đến khi chuyển xanh → thả để chạy, chạm để dừng, đo đến `0.000s`, tự tính **Best / PB** và **Ao5**.
    - **Test phản xạ F1:** 2 nguồn tín hiệu (**5 đèn + tiếng bíp** hoặc **âm thanh tự ghi / tải file lên** kèm nút nghe thử) và 2 kiểu bấm (**Chạm / Ấn** hoặc **Giữ rồi thả tay**), bắt lỗi bấm/thả sớm và lưu kỷ lục.
    - **Đồng hồ cờ vua 2 người:** Toàn màn hình chia đôi đối diện (nửa trên xoay `180°`), preset **`1+0`, `3+2`, `5+0`, `10+0`, `15+10`** + tùy chỉnh phút/giây cộng.
14. **Tốc Độ (GPS):** Đồng hồ tốc độ vệ tinh offline (`km/h`, `m/s`, `mph`), tối đa, trung bình, quãng đường (`km`), sai số & tọa độ; có tùy chọn **Giữ GPS chạy nền khi tắt màn** (Foreground Service, thông báo tối giản **`Đang đo tốc độ`** với icon vector trắng sắc nét và nút **Dừng**).
15. **Đếm Lượt (Counter):** Nút bấm lớn có rung haptic, chọn bước nhảy (`1 / 5 / 10`), trừ/đặt lại, tự động lưu số đếm khi thoát app.
16. **Tab Random (3 công cụ):**
    - **Tung đồng xu:** Sấp / Ngửa kèm thống kê số lần.
    - **Tung xúc xắc:** Tùy chọn **1–6 viên xúc xắc**, hiện mặt xúc xắc, chi tiết từng viên và tổng điểm.
    - **Chọn số ngẫu nhiên:** Nhập khoảng Min–Max, tùy chọn **không lặp lại số**, lưu lịch sử 15 số gần nhất.
17. **Thông Tin Máy:** Model, Android API, Hz màn hình, % pin, nhiệt độ pin (°C), danh sách cảm biến.

## Cập nhật lên GitHub
Giải nén `tools-v7.zip`, ghi đè **thư mục `app/`** (có thêm `SpeedTrackingService.kt` và `ic_stat_speed.xml`) lên repo GitHub cũ → Commit → vào tab **Actions** tải thẳng **`app-debug.apk`**.
