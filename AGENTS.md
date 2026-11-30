# AGENTS.md — Quy Tắc Chung Dự Án N07 (Cửa Hàng Thú Cưng)

> **Áp dụng cho:** Toàn bộ 4 thành viên nhóm N07, mọi Coding Agent (Antigravity, Copilot, Cursor...) và mọi LLM Web (khi đính kèm/dán file này vào đầu phiên chat).
> **Tech Stack:** Java 17 · Java Swing + FlatLaf 3.5.4 (`lib/flatlaf-3.5.4.jar`) · SQL Server (`lib/mssql-jdbc-12.8.1.jre11.jar`) · Kiến trúc N-Tier (`entity` → `dao` → `bus` → `gui`, `utils`, `run`).

---

## 1. Bản Đồ Phân Công & Ranh Giới Sở Hữu (Ownership)

Mỗi thành viên sở hữu **trọn vẹn theo chiều dọc** (`bus` + `dao` + `gui`) của phân hệ mình trên nhánh `feature/*` tương ứng:

| Thành viên | Nhánh Git | Các file được phép sửa (`BUS`, `DAO`, `GUI`) |
| :--- | :--- | :--- |
| **Minh Tồ** *(Tech Lead + POS)* | `feature/pos-ban-hang-doi-tra` | `BanHangBus`, `DoiTraBus`, `KhachHangBus`, `TaiChinhHoaDonBus`; `HoaDonDAO`, `KhachHangDAO`; `BanHangPOSPanel`, `DoiTraHangPanel`, `HoaDonPreviewDialog`, `EmailPreviewDialog`, `VietQRDialog`, `VNPayDialog` |
| **TĐạt** *(Kho & Lô hàng)* | `feature/kho-san-pham-lo-hang` | `KhoLoHangBus`; `SanPhamDAO`, `LoHangDAO`, `NhapKhoDAO`; `KhoLoHangPanel`, `NhapSanPhamVaLoHangDialog`, `ThietLapQuyDoiDialog` |
| **Hồng Ngọc** *(Thú cưng & Hotel)* | `feature/thu-cung-dich-vu-hotel` | `ThuCungBus`, `PetHotelBus`, `SpaPassBus`; `ThuCungDAO`, `DichVuDAO`, `LichHenDAO`, `PhongLuuTruDAO`, `GoiSpaPassDAO`, `TheSpaPassDAO`; `ThuCungDichVuPanel`, `QuanLyLichHenPanel`, `PetHotelPanel`, `DatLichHenDialog`, `ChonDichVuDialog` |
| **Lê Anh Minh** *(Nhân sự & Dashboard)* | `feature/nhan-su-giao-ca-dashboard` | `DangNhapBus`, `NhanVienBus`, `PhanCaBus`, `GiaoCaBus`, `ThongKeBus`; `TaiKhoanDAO`, `NhanVienDAO`, `PhanCaDAO`, `BangGiaoCaDAO`, `BaoCaoThongKeDAO`; `LoginForm`, `QuanLyNhanVienPanel`, `LichPhanCaPanel`, `BanGiaoCaPanel`, `TongQuanPanel`, `BaoCaoThongKeDialog`, `BarChartPanel`, `DonutChartPanel` |

### Lõi Dùng Chung (Shared Kernel) — CẤM SỬA LẺ TRÊN NHÁNH `feature/*`
- `src/entity/*`
- `src/utils/*` (`DBConnection`, `ThemeColors`, `UserSession`, `TrangThaiCuocHen`, `MaTuSinhHelper`, v.v.)
- `src/run/Main.java`
- `src/gui/MainDashboard.java`
- `sql/*`, `lib/*`, `.classpath`, `.project`

> **Cơ chế thay đổi Shared Kernel:** Nếu phân hệ bạn bắt buộc phải thêm field ở `entity`, thêm hàm ở `utils`, hoặc sửa menu ở `MainDashboard`, **KHÔNG tự ý sửa trực tiếp trên nhánh feature**. Hãy ghi rõ yêu cầu vào tin nhắn gửi Tech Lead để sửa tập trung trên `develop`, rồi cả nhóm `git pull --rebase origin develop`.

---

## 2. Năm Luật Cứng Khi Code (Người & AI Bắt Buộc Tuân Thủ)

1. **Đúng phạm vi (Strict Scope):** Chỉ sửa các file thuộc phân hệ được giao. Không "tiện tay" sửa, đổi tên hay refactor file của phân hệ khác hoặc file trong Shared Kernel.
2. **Bảo toàn Hợp đồng (Contract Preservation):** Không tự ý đổi tên `package`, tên `class`, tên bảng/cột SQL, hoặc chữ ký hàm `public` ở `BUS`/`DAO` đang được phân hệ khác gọi. Không tự ý thêm thư viện `.jar` mới.
3. **Không bịa code (Zero-Guessing):** Với LLM Web hoặc Agent, chỉ dùng đúng tên class, getter/setter, và phương thức thực sự tồn tại trong codebase được cung cấp. Thiếu thông tin phải hỏi lại hoặc báo thiếu, tuyệt đối không tự bịa thuộc tính mới cho `Entity`.
4. **Chuẩn Java Swing & SQL Server:**
   - Kết nối DB duy nhất qua `utils.DBConnection` — cấm hardcode URL/username/password trong `DAO` hoặc `GUI`.
   - Mọi truy vấn SQL phải dùng `PreparedStatement` với tham số `?` và đóng tài nguyên bằng `try-with-resources`.
   - Giữ nguyên chuẩn encoding **UTF-8**; không chạy Auto-Format toàn bộ file cũ (tránh làm nhiễu `git diff` khi review).
5. **Thay đổi tối giản & Tự kiểm tra:** Giữ diff ngắn gọn nhất có thể. Trước khi báo xong hoặc tạo PR, bắt buộc chạy kiểm tra compile toàn bộ `src/` và xem lại `git status`.

---

## 3. Quy Trình Git & Cổng Kiểm Duyệt (PR Gate)

1. **Nhánh chuẩn:** `develop` là nhánh tích hợp; `main` là nhánh ổn định để demo/nộp bài. Không push trực tiếp lên `develop` hay `main` (trừ Tech Lead khi đóng băng nền/merge PR).
2. **Trước khi code mỗi ngày:** `git pull --rebase origin develop` để nhận bản cập nhật mới nhất.
3. **Trước khi mở Pull Request (`feature/*` → `develop`):**
   - Chạy `powershell -ExecutionPolicy Bypass -File scripts/check_pr.ps1` (hoặc compile toàn `src/` với `lib/*`).
   - Đảm bảo **compile xanh 100%** và `git diff --name-only origin/develop` không chạm vào Shared Kernel ngoài thỏa thuận.
   - Ghi rõ trong PR: *đã sửa file nào, đã test luồng nào trên app*.

---

## 4. Quota-Saving & Checkpoint Protocol (Mandatory for All AI Agents)

> **SELF-SERVE RULE FOR EVERY AI AGENT / LLM:** Do NOT read raw `.java` files blindly (94 files = ~28,690 LOC). Follow this workflow automatically on every task without waiting for the user to remind you:

1. **Read the Map First:** Always read `docs/CODEBASE_MAP.md` and `docs/CHECKPOINT.json` BEFORE opening any `.java` file. Use the line numbers (`L<n>`) in `CODEBASE_MAP.md` to read only the exact function/block (`StartLine`–`EndLine`).
2. **Skip Unchanged Verified Files:** Check `status` (`verified` / `pending` / `issue`) and `sha256` in `docs/CHECKPOINT.json`. Never re-read `verified` files whose hash has not changed unless you are directly modifying them.
3. **Run Quota Gate Before Reading:** Before opening any file `> 500 LOC` or touching `> 3 files`, run:
   ```powershell
   python scripts/codebase_map.py --estimate <file_or_dir_1> [file_or_dir_2 ...]
   ```
   - `LOW (< 8,000 tokens)`: Proceed directly.
   - `MEDIUM (8,000 - 25,000 tokens)`: Read targeted line ranges only.
   - `HIGH (> 25,000 tokens)`: Inform the user of the estimated token cost and split by module before proceeding.
4. **Refresh Checkpoint After Edits:** After any code change, run `python scripts/codebase_map.py --build` (and `--mark <file> verified "<note>"` if audited) so the next agent/session sees the updated map and hashes.

