# Cảm Biến Galaxy (8 Công Cụ)

Bộ công cụ tiện ích & cảm biến tối ưu cho các dòng **Samsung Galaxy** chạy **One UI** (nền đen AMOLED, tràn viền Edge-to-Edge, tiết kiệm pin theo tab, rung Haptic sắc nét).

## 8 công cụ trong app
1. **Thước Thủy:** Đo góc nghiêng X/Y, rung khi cân `0°`, lưu mốc hiệu chuẩn vĩnh viễn.
2. **La Bàn & Từ Trường:** Dùng cảm biến gộp **`TYPE_ROTATION_VECTOR`** + lọc mượt chống rung tay, nhắc xoay số 8 khi độ chính xác thấp, cảnh báo từ trường mạnh (`>= 80 µT`).
3. **Đo Độ Sáng (Lux):** Đo cường độ ánh sáng kèm đánh giá thực tế.
4. **Đồ Thị Rung Chấn:** Biểu đồ sóng trực tiếp, lưu đỉnh cao nhất, có nút **Tạm dừng / Tiếp tục**.
5. **Áp Suất & Độ Cao:** Đo `hPa`, ước tính độ cao và đặt mốc `0 m` (tự nhận diện Barometer).
6. **Đo Độ Ồn (dB):** Dùng micro (`RECORD_AUDIO`) đo mức ồn theo thời gian thực, hiện Trung bình & Đỉnh cao nhất.
7. **Đèn Pin & Mã Morse:** Bật/tắt đèn flash, chớp **SOS** khẩn cấp và gõ chữ phát **mã Morse** trực tiếp bằng đèn flash.
8. **Thông Tin Máy:** Xem model, Android API, tần số quét màn hình (Hz), % pin, nhiệt độ pin (°C) và danh sách cảm biến phần cứng.

## Cập nhật lên GitHub
Giải nén `galaxy-sensor-v2.zip`, ghi đè thư mục `app/` và `.github/workflows/build-apk.yml` lên repo → Commit → vào tab **Actions** tải thẳng **`app-debug.apk`** (đã cấu hình `archive: false`, không cần giải nén nữa!).
