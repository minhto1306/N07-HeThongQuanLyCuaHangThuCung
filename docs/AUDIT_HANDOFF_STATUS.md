# Trạng thái xử lý lỗi & bàn giao

> Tổng hợp từ `develop` tại `ea5f677` (đã gộp PR #25 `wip/g04` @ `3a7036d` và đồng bộ `TestDbHarness`).
> Mốc lịch sử cũ nằm ở các mục bên dưới; danh sách task 4 nhóm xem tại [checkpoint phát hành](parallel-work/BASELINE_CHECKPOINT.md) và [backlog đã đối chiếu](parallel-work/MASTER_BACKLOG.md).

## 0. Chốt phiên mới nhất (2026-12-03 — `ea5f677`)

- **Đã xong & gộp vào `origin/develop`:**
  - PR #25 (`wip/g04` → `develop` tại `3a7036d`): guard SQL preflight (`@InstanceDich`, `@DatabaseDich`, `SET NOEXEC ON`) và duyệt ca độc lập (`UC018`: `maQuanLyDuyet <> maNhanVien`).
  - `ThuCungBus` chặn ngày sinh thú cưng ở tương lai (`c585ad6`).
  - `TestDbHarness.java` (`ea5f677`) truyền đủ tham số guard SQL mới.
  - Biên dịch sạch `101 src + 9 test` và `run_e2e_test.ps1 -Tier all` đạt **22/22 PASS** trên `QuanLyCuaHangThuCung_Test`.
- **Việc tiếp theo cho tab mới:**
  1. Kiểm tra & xử lý triệt để luồng **quét Barcode** (`PEND-11`: `BanHangPOSPanel.xuLyQuetBarcode`, `ChonDonViTinhDialog`, `SanPhamDAO`, `ThietLapQuyDoiDialog` — mã lạ, mất focus ô quét, cùng SKU nhiều ĐVT, tồn cơ sở tổng).
  2. Chạy tổng kiểm thử lần cuối trên `develop` (và cập nhật `G02/CHECKPOINT.md`, `G03/CHECKPOINT.md` nếu cần) trước khi merge **PR #24 (`develop` → `main`)**.

---

## 1. Cài đặt khi nhận mã nguồn

- Dùng [script cài đặt](../sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql) cho database mới hoặc còn thiếu cấu trúc bắt buộc (ví dụ `soLanDangNhapSai`, `maQuyDoi`). Database đã cài cấu trúc hiện tại có thể dùng trực tiếp với bản sửa giao ca.
- Chạy [E2ERunner](../test/e2e/E2ERunner.java) trên database dành riêng cho kiểm thử. Theo mặc định, runner đặt lại dữ liệu của database `QuanLyCuaHangThuCung_Test`.

---

## 2. Kết quả đã ghi nhận trên `develop` (`QuanLyCuaHangThuCung_Test`)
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

## 3. Giao ca, Dashboard và tiện ích đã kiểm thử ngày 02/12/2026

Các kịch bản kiểm thử dùng dữ liệu mẫu trên một database SQL Server riêng, cùng trình in vào bộ nhớ và máy chủ SMTP mô phỏng trên máy kiểm thử.

| Mã | Kết quả |
| --- | --- |
| `SHIFT-01` | Xác nhận doanh thu tiền mặt và chuyển khoản được lọc theo nhân viên trong khoảng `[bắt đầu, kết thúc)`. Sửa màn hình Bàn giao ca để lấy số liệu mới tại chính thời điểm chốt rồi lưu cùng mốc đó. |
| `SHIFT-02` | Xác nhận chỉ cộng khoản hoàn bằng tiền mặt, kể cả dữ liệu cũ ghi `TIEN_MAT`. Trên nút chốt ca, hóa đơn 17.000 đồng và khoản hoàn 5.000 đồng phát sinh sau khi mở màn hình đều được lưu đúng. Trước bản sửa, cả hai khoản bị lưu thành 0. |
| `RPT-01` | Xác nhận mức thay đổi doanh thu hôm nay so với hôm qua và tỷ lệ lấp đầy Hotel khớp với truy vấn SQL đối chiếu. |
| `KH-01` | Xác nhận dialog báo thành công khi có khách hàng trong database và báo lỗi khi thao tác ghi bị SQL Server từ chối. |
| `PRN-01` | Kiểm tra khổ K80, hóa đơn nhiều trang và chạy `PrinterJob.print()` vào luồng PostScript trong bộ nhớ. Máy in K80 vật lý chưa được thử. |
| `MAIL-01` | Xác nhận cảnh báo khi thiếu cấu hình và thông báo đúng khi SMTP mô phỏng chấp nhận hoặc từ chối thư sau lệnh `DATA`. Dịch vụ SMTP thực tế chưa được thử. |

Biên dịch Java 17 thành công với 100 file dưới `src/`, 9 file dưới `test/` và `SmokeTest.java`.

---

## 4. Đã có code sửa nhưng còn chờ kiểm thử runtime
Các mã lỗi dưới đây đã có chỉnh sửa trong `src/` và còn chờ thành viên phụ trách kiểm thử trên giao diện hoặc database kiểm thử:
- **POS, QR, Thanh toán & Đổi trả (`Minh Tồ`):** `POS-01`, `POS-02`, `POS-03`, `POS-04`, `QR-01`, `QR-02`, `PAY-01`, `PAY-02`, `RET-02`, `RET-04`.
- **Kho & Lô hàng (`TĐạt`):** `KHO-01`.
- **Thú cưng, Dịch vụ, Spa Pass & Hotel (`Hồng Ngọc`):** `SPA-01`, `SPA-02`, `SPA-03`, `HOT-01`, `HOT-02`, `PASS-01`, `PASS-02`, `PASS-03`, `PET-01`, `PET-02`, `PERF-01`.

*[CHECKPOINT.json](CHECKPOINT.json) ghi trạng thái rà soát theo file. Kết quả ở mục 3 ghi theo kịch bản đã chạy.*

---

## 5. Chưa làm / Cần nhóm chốt phạm vi
1. **Test tích hợp / test tay toàn bộ nhóm mục 4** rồi cập nhật `docs/CHECKPOINT.json` (`python scripts/codebase_map.py --mark <file> verified "<note>"`).
2. **`SPC-01` & `SPC-02`** (giữ tồn/khóa chứng từ gộp nhiều quầy & chứng từ nhập/công nợ NCC theo SRS): chưa triển khai — nhóm tự quyết định làm thêm hay giữ phạm vi hiện tại để bảo vệ đồ án.
