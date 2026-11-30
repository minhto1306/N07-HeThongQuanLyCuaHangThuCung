# Copilot / AI Agent Instructions

Đọc và tuân thủ **100% quy tắc trong file [`AGENTS.md`](../AGENTS.md)** ở thư mục gốc của repository trước khi thực hiện bất kỳ thay đổi code nào.

Tóm tắt bắt buộc:
- Chỉ sửa file thuộc phân hệ của nhánh `feature/*` hiện tại.
- Không tự ý sửa Shared Kernel (`src/entity/*`, `src/utils/*`, `src/run/Main.java`, `src/gui/MainDashboard.java`, `sql/*`, `lib/*`).
- Không tự ý đổi chữ ký hàm `public`, không hardcode kết nối DB, dùng `PreparedStatement` + `try-with-resources`, giữ encoding UTF-8.
- Chạy `powershell -ExecutionPolicy Bypass -File scripts/check_pr.ps1` trước báo hoàn thành.
- **Quota & Checkpoint (Mandatory):** Read `docs/CODEBASE_MAP.md` and `docs/CHECKPOINT.json` FIRST; run `python scripts/codebase_map.py --estimate <files>` before reading large files (>500 LOC) or >3 files; run `python scripts/codebase_map.py --build` after edits.
