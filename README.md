# Cảm Biến Galaxy

Bộ công cụ cảm biến gọn nhẹ tối ưu cho các dòng **Samsung Galaxy** chạy **One UI** (hỗ trợ cả các máy tầm trung lẫn flagship S / Fold / Flip có cảm biến áp suất).

## Điểm tối ưu cho Galaxy & One UI
- **Nền đen AMOLED (`#000000`):** Tương phản sâu và tiết kiệm pin trên màn Super AMOLED 120Hz.
- **Tràn viền Edge-to-Edge:** Tự né camera nốt ruồi và thanh điều hướng cử chỉ Samsung.
- **Tiết kiệm pin thông minh:** Chỉ bật cảm biến của tab đang mở, tự ngắt cảm biến ở các tab ẩn.
- **Haptic kiểu One UI:** Rung sắc nét (`EFFECT_TICK` / `EFFECT_CLICK`).
- **Tự nhận diện cảm biến áp suất (Barometer):** Mở khóa tab **Áp suất & Độ cao** trên các dòng Galaxy có hỗ trợ, và báo gọn trên máy không có cảm biến này (không crash).
- **Nhớ hiệu chuẩn & Giữ màn hình sáng:** Lưu sẵn mốc `0°` của thước thủy (bù cụm camera sau lồi), kèm nút **Giữ sáng** trên góc phải.

## 5 công cụ trong app
1. **Thước Thủy:** Đo góc nghiêng X/Y, rung khi cân `0°`, lưu mốc hiệu chuẩn.
2. **La Bàn & Từ Trường:** Chỉ hướng Đ–T–N–B, nhắc xoay hình số 8 khi độ chính xác thấp, cảnh báo từ trường mạnh (`>= 80 µT`).
3. **Đo Độ Sáng (Lux):** Hiển thị cường độ sáng kèm gợi ý mức dùng thực tế.
4. **Đồ Thị Rung Chấn:** Biểu đồ sóng trực tiếp, lưu đỉnh cao nhất, có nút **Tạm dừng / Tiếp tục**.
5. **Áp Suất & Độ Cao:** Đo `hPa`, ước tính độ cao và đặt mốc `0 m` đo chênh lệch (thang máy, leo dốc).

## Build APK trên GitHub
1. Đẩy code (giữ nguyên cấu trúc thư mục `app/` và `.github/workflows/build-apk.yml`) lên repo GitHub.
2. Vào tab **Actions** → chờ tick xanh → tải **`galaxy-sensor-apk`** trong mục **Artifacts**, giải nén lấy `app-debug.apk` và cài lên máy Galaxy.
