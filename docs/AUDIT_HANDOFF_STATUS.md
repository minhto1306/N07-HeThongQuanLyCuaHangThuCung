# Trạng thái xử lý lỗi & bàn giao (`develop`)

> Cập nhật theo commit `2d0a221` (và bản ghi bàn giao này). Dùng để các thành viên khác nắm nhanh phần nào đã test thật, phần nào đã có code nhưng chưa test, và phần nào cần làm tiếp.

---

## 1. Việc cần làm NGAY khi `git pull` về máy
1. Mở SQL Server Management Studio (SSMS) và chạy lại [sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql](../sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql) trên DB thật `QuanLyCuaHangThuCung`.
   - Lý do: DB thật cũ đang thiếu cột mới (`soLanDangNhapSai`, `maQuyDoi`, ...), chạy app hoặc `scripts/run_smoke_test.ps1` sẽ báo fail `6/21` nếu chưa chạy lại SQL.
2. Chạy kiểm tra nhanh:
   - `powershell -ExecutionPolicy Bypass -File scripts/run_smoke_test.ps1`
   - `powershell -ExecutionPolicy Bypass -File scripts/run_e2e_test.ps1 -Tier all` (chạy trên DB `_Test`, tự động không đụng DB thật).

---

## 2. Đã xong & ĐÃ TEST PASS THẬT (`QuanLyCuaHangThuCung_Test`)
- **Compile toàn project (`100` file `src` + `8` file `test`):** `0` lỗi.
- **E2E F1 + F2 (`20/20 PASS`):**
  - `SQL-01`: Script cài nhanh không còn `SINGLE_USER` / `DROP DATABASE` phá DB mặc định.
  - `SQL-02`, `UML-01`: Đồng bộ `README.md` và `docs/ARCHITECTURE_CLASS_MAPPING.md`.
  - `SEC-01`: Tách/gỡ secret cứng khỏi file cấu hình theo dõi trên Git.
  - `SEQ-01`: Sinh mã tự động qua `BangCapSo` (`MaTuSinhHelper`), tránh trùng khi đa luồng/restart.
  - `GUI-01`: Xóa thông điệp nội bộ Slide 17 khỏi thanh trạng thái `MainDashboard`.
  - `DEMO-01`: Khớp dữ liệu 24 ca giao ca mẫu với quy tắc cửa sổ nửa mở.
  - **R2 (Quy tắc giảng viên):** Khóa chính kép trên toàn bộ bảng `ChiTiet*` và không thêm field suy diễn vào `Entity` / Class Diagram.
  - `ACC-01`: Khóa tạm tài khoản sau 5 lần đăng nhập sai, reset khi đúng, chặn tài khoản bị khóa.
  - `RBAC-01`: Phân quyền 4 vai trò (`NVQL`, `NVTN`, `NVBH`, `NVCS`), chặn non-`NVQL` sửa điểm khách hàng, duyệt giao ca, và đổi trả quá 7 ngày ở tầng `BUS`.
- **R3 + Đổi trả (`R3StockReturnCheck` `5/5 PASS`):**
  - **R3 (POS & Tồn kho đa đơn vị):** Quét mã vạch sản phẩm có ≥ 2 ĐVT ở `BanHangPOSPanel` tự bật `ChonDonViTinhDialog`; kiểm tồn theo tổng đơn vị cơ sở dùng chung `maSanPham`.
  - `RET-01`: Chặn đổi trả quá 7 ngày cho non-`NVQL` ở `DoiTraBus`.
  - `RET-03` & PK kép `ChiTietDoiTra`: Ghi đủ `maQuyDoi`, `soLo` khi lưu phiếu đổi trả; hàng lỗi (`nguyenTem = false`) không cộng lại vào tồn kho bán được ở cả 2 kịch bản trả hàng & đổi hàng qua POS.

---

## 3. Đã có code sửa (compile xanh) nhưng CHƯA TEST RUNTIME
Các mã lỗi dưới đây đã có chỉnh sửa trong `src/` nhưng chưa chạy test tự động (`F3`/`F4`) hoặc test tay đầy đủ từng luồng. Thành viên phụ trách từng phân hệ cần test lại trên giao diện/DB sau khi chạy lại SQL:
- **POS, QR, Thanh toán & Đổi trả (`Minh Tồ`):** `POS-01`, `POS-02`, `POS-03`, `POS-04`, `QR-01`, `QR-02`, `PAY-01`, `PAY-02`, `RET-02`, `RET-04`.
- **Kho & Lô hàng (`TĐạt`):** `KHO-01`.
- **Thú cưng, Dịch vụ, Spa Pass & Hotel (`Hồng Ngọc`):** `SPA-01`, `SPA-02`, `SPA-03`, `HOT-01`, `HOT-02`, `PASS-01`, `PASS-02`, `PASS-03`, `PET-01`, `PET-02`, `PERF-01`.
- **Nhân sự, Giao ca, Báo cáo & Tiện ích (`Lê Anh Minh`):** `SHIFT-01`, `SHIFT-02`, `RPT-01`, `KH-01`, `PRN-01`, `MAIL-01`.

*(Xem chi tiết từng file đã `verified` / `pending` trong [docs/CHECKPOINT.json](CHECKPOINT.json): hiện `6 verified`, `94 pending`.)*

---

## 4. Chưa làm / Cần nhóm chốt phạm vi
1. **Test tích hợp / test tay toàn bộ nhóm mục 3** rồi cập nhật `docs/CHECKPOINT.json` (`python scripts/codebase_map.py --mark <file> verified "<note>"`).
2. **`SPC-01` & `SPC-02`** (giữ tồn/khóa chứng từ gộp nhiều quầy & chứng từ nhập/công nợ NCC theo SRS): chưa triển khai — nhóm tự quyết định làm thêm hay giữ phạm vi hiện tại để bảo vệ đồ án.
