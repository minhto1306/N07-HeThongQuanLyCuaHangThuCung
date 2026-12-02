# AGENTS.md — Quy Tắc Chung Dự Án N07 (Cửa Hàng Thú Cưng)

> **Áp dụng cho:** Toàn bộ 4 thành viên nhóm N07, mọi Coding Agent (Antigravity, Copilot, Cursor...) và mọi LLM Web (khi đính kèm/dán file này vào đầu phiên chat).
> **Tech Stack:** Java 17 · Java Swing + FlatLaf 3.5.4 (`lib/flatlaf-3.5.4.jar`) · SQL Server (`lib/mssql-jdbc-12.8.1.jre11.jar`) · Kiến trúc N-Tier (`entity` → `dao` → `bus` → `gui`, `utils`, `run`).

---

## 1. Bản Đồ Phân Công & Ranh Giới Sở Hữu (Ownership)

Mỗi thành viên sở hữu **trọn vẹn theo chiều dọc** (`bus` + `dao` + `gui`) của phân hệ mình. Trước mọi lần sửa, xác nhận Group ID, SHA nền và checkout local. Khi chưa xác định Group ID, chỉ đọc repository và thu thập bằng chứng. Quyền ghi lấy từ WRITE_ALLOWLIST theo từng đường dẫn. [Bắt đầu](docs/parallel-work/README.md) · [Quyền file](docs/parallel-work/FILE_OWNERSHIP.md)

| Group ID | Đầu mối | Phân hệ |
| :--- | :--- | :--- |
| [G01](docs/parallel-work/G01/TASKS.md) | Minh Tồ | POS, hóa đơn, đổi trả, thanh toán |
| [G02](docs/parallel-work/G02/TASKS.md) | TĐạt | Sản phẩm, lô, tồn và nhập hàng |
| [G03](docs/parallel-work/G03/TASKS.md) | Hồng Ngọc | Khách hàng, thú cưng, Spa, Hotel và Spa Pass |
| [G04](docs/parallel-work/G04/TASKS.md) | Lê Anh Minh | Tài khoản, nhân sự, giao ca, báo cáo và xác minh hệ thống |

### Lõi Dùng Chung (Shared Kernel)
- `src/entity/*`
- `src/utils/*` (`DBConnection`, `ThemeColors`, `UserSession`, `TrangThaiCuocHen`, `MaTuSinhHelper`, v.v.)
- `src/run/Main.java`
- `src/gui/MainDashboard.java`
- `sql/*`, `lib/*`, `.classpath`, `.project`

> **Cơ chế thay đổi Shared Kernel:** Lập Change Request có hợp đồng, owner và test. Technical Lead hoặc người điều phối sở hữu các file dùng chung, kiểm chứng và điều phối phát hành lên `develop` để nhóm phụ thuộc đồng bộ. [Quy tắc CR](docs/parallel-work/DEVELOPMENT_RULES.md#cr-và-bằng-chứng)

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

## 3. Quy Trình Git và Cổng Kiểm Duyệt

1. **Mốc xuất phát:** Bốn nhóm lấy cùng SHA phát hành trên `develop`, mỗi nhóm một clone hoặc worktree local. `main` là nhánh demo/nộp bài và ngoài quy trình push của bốn nhóm.
2. **Phát hành:** Review cả diff, quyền file, thông tin nhạy cảm và bằng chứng test. Cập nhật checkpoint, commit riêng, nhận lượt tích hợp. Fetch, chỉ đồng bộ commit local chưa công bố, chạy lại biên dịch Java 17/hồi quy và kiểm diff với `origin/develop`. Push bình thường vào `develop` và xác minh remote. Nếu conflict, contract thay đổi hoặc protection từ chối, báo owner và dừng push. [Quy trình đầy đủ](docs/parallel-work/INTEGRATION_PROTOCOL.md)
3. **Xác minh:** Chạy `scripts/check_pr.ps1` hoặc biên dịch toàn `src/` với `lib/*`. Kiểm WRITE_ALLOWLIST bằng danh sách chính thức kể cả khi script cũ bỏ qua cảnh báo trên `develop`. Test dùng catalog TEST độc lập. [Nền TEST](docs/parallel-work/BASELINE_CHECKPOINT.md) · [Ma trận](docs/parallel-work/REGRESSION_MATRIX.md)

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
4. **Refresh Checkpoint After Edits:** Ghi checkpoint nhóm và chạy `python scripts/codebase_map.py --build` trong bản sao phân tích tách riêng để cập nhật bản đồ khi sửa Java. Bản `docs/CODEBASE_MAP.md` và `docs/CHECKPOINT.json` trên remote do điều phối cập nhật để tránh xung đột file sinh tự động.
5. **Năm skill:** Đọc `systematic-debugging`, `spec-driven-development`, `test-driven-development`, `code-review-and-quality` và `verification-before-completion` trong bộ skill cài local. Theo chu trình điều tra, RED, GREEN, REFACTOR khi cần, review và kiểm chứng. [Luật phát triển](docs/parallel-work/DEVELOPMENT_RULES.md)

