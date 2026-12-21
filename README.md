# LitemaPrint Auto

Auto-printer cho Litematica: đặt đúng hướng trong phạm vi 5 block, mở menu bằng Shift phải và bắt buộc ngồi xuống mới đặt block.

## Tính năng chính
- **Tự động xây theo Litematica** trong phạm vi **5.0 block** (có thể chỉnh từ `1.0` đến `6.0` block).
- **Đặt đúng hướng block**: hỗ trợ Cầu thang (facing + half), Gỗ trục (X/Y/Z), Phiến đá (top/bottom), Observer, Piston, Dispenser, Hopper, Cửa sập.
- **Mở menu bằng Giữ Shift + Click chuột phải** (khi tay trống) hoặc phím **Shift phải (Right Shift)** ngay trong game để bật/tắt, chỉnh tốc độ đặt block (`delayTicks`, `blocksPerTick`) và phạm vi hoạt động.
- **Bắt buộc ngồi xuống (Shift)**: ĐANG BẬT mặc định — bạn phải giữ Shift/ngồi xuống thì mod mới đặt block, thả Shift sẽ dừng ngay.
- **Tự chỉnh hướng & tự đổi ô hotbar**: Tự gửi gói xoay đúng hướng khi đặt.
- **Sẵn sàng build tự động trên GitHub Actions**: không cần cài Java trên máy.

## Phiên bản yêu cầu
- Minecraft: `1.21.1`
- Fabric Loader: `>=0.16.9`
- Fabric API: `0.107.0+1.21.1`
- **MaLiLib**: `0.21.5`
- **Litematica**: `0.19.50`
- Java: `21`

## Cách xuất file `.jar` bằng GitHub Actions (không cần cài Java)
1. Tạo một repository mới trên GitHub (ví dụ: `litemaprint`).
2. Giải nén file ZIP này và tải **toàn bộ file & thư mục** (bao gồm cả thư mục ẩn `.github/workflows/build.yml`) lên nhánh `main`.
3. Vào tab **Actions** trên GitHub -> chọn workflow **Build Fabric Mod** -> chờ khoảng 2 phút.
4. Khi dấu tích xanh xuất hiện, kéo xuống mục **Artifacts** và tải `litemaprint-mc1.21.1-jar.zip`.
5. Giải nén lấy file `.jar` bỏ vào thư mục `.minecraft/mods/` cùng với Fabric API, MaLiLib và Litematica.

## Lưu ý
- Khi chơi trên server multiplayer, hãy kiểm tra nội quy server về mod Auto-Printer / EasyPlace trước khi bật.
- Giao thức **Carpet Accurate** hoạt động tốt nhất khi server cài Carpet hoặc Servux.
