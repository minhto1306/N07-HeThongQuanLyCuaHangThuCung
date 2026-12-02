# Copilot / AI Agent Instructions

Đọc và tuân thủ **100% quy tắc trong file [`AGENTS.md`](../AGENTS.md)** ở thư mục gốc của repository trước khi thực hiện bất kỳ thay đổi code nào.

Tóm tắt bắt buộc:
- Xác nhận Group ID và checkout local riêng. Chỉ sửa file trong WRITE_ALLOWLIST của nhóm. [Ownership](../docs/parallel-work/FILE_OWNERSHIP.md)
- Lấy mốc chung từ `develop`. Push theo lượt lên đúng `develop` sau khi đồng bộ và chạy lại hồi quy. [Tích hợp](../docs/parallel-work/INTEGRATION_PROTOCOL.md)
- Không tự ý sửa Shared Kernel (`src/entity/*`, `src/utils/*`, `src/run/Main.java`, `src/gui/MainDashboard.java`, `sql/*`, `lib/*`).
- Không tự ý đổi chữ ký hàm `public`, không hardcode kết nối DB, dùng `PreparedStatement` + `try-with-resources`, giữ encoding UTF-8.
- Chạy `powershell -ExecutionPolicy Bypass -File scripts/check_pr.ps1` trước báo hoàn thành.
- **Quota và checkpoint:** Đọc `docs/CODEBASE_MAP.md`, `docs/CHECKPOINT.json` và checkpoint của nhóm. Chạy `python scripts/codebase_map.py --estimate <files>` trước khi đọc rộng. Sinh lại bản đồ trong bản sao phân tích riêng theo AGENTS, rồi ghi bằng chứng và SHA vào checkpoint nhóm.
