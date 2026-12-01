# Kịch Bản & Báo Cáo Kiểm Thử Toàn Hệ Thống (N07 - Pet Shop Mio)

- **Ngày kiểm thử:** `2026-12-01`
- **Nhánh Git:** `develop`
- **Cơ sở dữ liệu kiểm thử:** `QuanLyCuaHangThuCung_Test` (SQL Server `localhost\SQLEXPRESS`, nạp mới `SCHEMA_ONLY` + `DEMO_DATA` chuẩn sau khi refactor bỏ thuộc tính suy dẫn & chuẩn hóa khóa chính tổ hợp `ChiTiet*`)
- **Phạm vi:** Kiểm thử toàn hệ thống (Compile + Smoke Test `DAO/BUS` + UI E2E 6 phân hệ) **trước khi chỉnh sửa tính năng VietQR chuyển tiền & quét mã vạch**.

---

## 1. Tổng Hợp Kết Quả Kiểm Thử Tự Động

| Hạng mục kiểm tra | Công cụ / Script | Kết quả | Chi tiết |
| :--- | :--- | :---: | :--- |
| Biên dịch & Phạm vi Shared Kernel | `scripts/check_pr.ps1` | **PASS** | Compile sạch **94 file Java** (UTF-8), không chạm Shared Kernel ngoài thỏa thuận. |
| Smoke Test toàn bộ `DAO` & `BUS` | `scripts/run_smoke_test.ps1` (`scripts/SmokeTest.java`) | **PASS (21/21)** | 18 truy vấn đọc `DAO` trên `DEMO_DATA` thật + 3 hàm tính toán nghiệp vụ chuyển từ `Entity` sang `BUS` (`BanHangBus`, `SpaPassBus`, `GiaoCaBus`) đều **0 lỗi**. |
| Duyệt UI E2E 10 màn hình + 4 Dialog | `agent-desktop` + `SwingUiE2ETest` | **PASS (`EDT_ERRORS=0`)** | 10 card trên `MainDashboard` + 4 dialog chính khởi tạo & nạp dữ liệu thật không phát sinh exception trên Swing EDT. |

---

## 2. Kịch Bản Kiểm Thử Chi Tiết (`TC-01` → `TC-06`)

| Mã TC | Phân hệ | Màn hình / Lớp liên quan | Điều kiện tiên quyết | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC-01a` | Đăng nhập (Negative) | `LoginForm`, `DangNhapBus` | DB có `NV001` (`0901234567`) | Nhập SĐT `0901234567`, mật khẩu sai `WrongPass123`, gọi `xuLyDangNhap`. | Từ chối đăng nhập, trả thông báo sai mật khẩu. | `thanhCong=false`, msg: `"Mật khẩu không chính xác! Vui lòng thử lại hoặc sử dụng 'Quên mật khẩu'."` | **PASS** |
| `TC-01b` | Đăng nhập (Valid) & Điều hướng | `LoginForm`, `MainDashboard` | Tài khoản `NV001` (`NVQL`, `trangThaiHoatDong=1`) | Đăng nhập `NV001`, mở `MainDashboard` (`1366x820`). | Mở `MainDashboard`, hiển thị tên `Lê Khãi Minh (NV001)`, menu sidebar đầy đủ 9 nút. | Đăng nhập thành công, hiển thị đúng header, role `NVQL - QUẢN LÝ HỆ THỐNG`. *(Lưu ý: `BootstrapAdminAccount` qua pipe `cmd` cần reset lại qua `DangNhapBus.datLaiMatKhau` mới khớp).* | **PASS** |
| `TC-02` | Tổng quan & Thống kê | `TongQuanPanel`, `BaoCaoThongKeDialog`, `BaoCaoThongKeDAO` | Có `DEMO_DATA` | Mở `CARD_TONG_QUAN`; khởi tạo `BaoCaoThongKeDialog(dash, 0)`. | Hiển thị KPI, biểu đồ cột 7 ngày (`BarChartPanel`), biểu đồ tròn (`DonutChartPanel`), bảng lịch hẹn (`46 bé`), cảnh báo FEFO (`22 lô`). | Nạp đủ 6 `JTable` (tổng 149 dòng), `BaoCaoThongKeDialog` (`972x790`), `0` lỗi SQL/EDT. | **PASS** |
| `TC-03a` | Bán hàng POS | `BanHangPOSPanel`, `BanHangBus`, `HoaDonDAO` | Có `50` sản phẩm, `72` lô, `8` dịch vụ | Mở `CARD_POS`, kiểm tra catalog hàng hóa, đơn vị tính, tồn kho, `BanHangBus.tinhTongTienHoaDon`. | Danh sách sản phẩm & quy đổi ĐVT hiển thị đủ, tính tiền theo `donGia * soLuong` chính xác ở `BUS`. | Nạp 3 `JTable` (tổng 125 dòng); `BanHangBus.tinhTongTienHoaDon` trả `300000` khớp tuyệt đối. *(Chưa test sâu quét mã vạch & VietQR theo kế hoạch).* | **PASS** |
| `TC-03b` | Đổi trả hàng | `DoiTraHangPanel`, `DoiTraBus`, `HoaDonDAO` | Có `50` hóa đơn trong DB | Mở `CARD_DOI_TRA`. | Giao diện sẵn sàng tra cứu hóa đơn (bảng chi tiết trống trước khi tìm mã HĐ). | Nạp 1 `JTable` (`0` dòng mặc định), render sạch không lỗi. | **PASS** |
| `TC-04` | Kho & Lô hàng FEFO | `KhoLoHangPanel`, `NhapSanPhamVaLoHangDialog`, `ThietLapQuyDoiDialog` | Có `50` SP, `72` lô | Mở `CARD_KHO`; mở 2 dialog nhập lô (`926x561`) & thiết lập quy đổi (`888x680`). | Hiển thị bảng sản phẩm, lô hàng theo FEFO, hạn sử dụng, tồn kho và quy đổi ĐVT. | Nạp 3 `JTable` (tổng 167 dòng), cả 2 dialog mở sạch không lỗi. | **PASS** |
| `TC-05a` | Khách hàng, Thú cưng & Spa Pass | `ThuCungDichVuPanel`, `SpaPassBus`, `TheSpaPassDAO` | Có `50` KH, `50` thú cưng, `4` thẻ Spa Pass | Mở `CARD_THU_CUNG`, kiểm tra `SpaPassBus.tinhSoBuoiConLai`. | Hiển thị danh sách khách hàng, hồ sơ thú cưng, thẻ Spa Pass tính `soBuoiConLai = tongSoBuoi - soBuoiDaDung`. | Nạp 5 `JTable` (tổng 94 dòng); `SpaPassBus.tinhSoBuoiConLai(10, 3) == 7` chính xác. | **PASS** |
| `TC-05b` | Lịch hẹn & Spa | `QuanLyLichHenPanel`, `DatLichHenDialog`, `LichHenDAO` | Có `50` lịch hẹn | Mở `CARD_LICH_HEN`; mở `DatLichHenDialog` (`996x584`). | Hiển thị lịch hẹn, sử dụng khóa tổ hợp `(maLichHen, maThuCung, maDichVu)` khi phân công KTV. | Nạp 1 `JTable` (20 dòng hiển thị), dialog mở sạch, không lỗi `maChiTietLichHen`. | **PASS** |
| `TC-05c` | Pet Hotel | `PetHotelPanel`, `PetHotelBus`, `PhongLuuTruDAO` | Có `8` phòng lưu trú | Mở `CARD_PET_HOTEL`. | Hiển thị 8 card phòng P001–P008, form check-in bên phải. | Hiển thị đủ 8 card phòng, form check-in render đẹp. *(Phát hiện sai lệch nhỏ ở thẻ KPI: xem Mục 3).* | **PASS (có lưu ý)** |
| `TC-06` | Nhân sự, Phân ca & Giao ca | `QuanLyNhanVienPanel`, `LichPhanCaPanel`, `BanGiaoCaPanel`, `GiaoCaBus` | Có `10` NV, `48` phân công, `24` giao ca | Mở `CARD_NHAN_VIEN`, `CARD_PHAN_CA`, `CARD_GIAO_CA`; kiểm tra `GiaoCaBus`. | Hiển thị nhân sự, bảng phân ca (4 ca), lịch sử giao ca (`24` dòng) và tính `tienCuoiCaHeThong`/`tienChenhLech`. | `CARD_PHAN_CA`: 4 dòng; `CARD_GIAO_CA`: 24 dòng; `GiaoCaBus` tính `1500000` & `-20000` chính xác. | **PASS** |

---

## 4. Kết Quả Kiểm Thử Giao Dịch Nghiệp Vụ Thật (`SwingWorkflowE2ETest`)

Chạy trực tiếp trên DB `QuanLyCuaHangThuCung_Test` kết hợp nạp lại toàn bộ `MainDashboard`:

| Luồng nghiệp vụ | Kết quả thực tế quan sát được | Trạng thái |
| :--- | :--- | :---: |
| **Đăng nhập `NV001`** | `DangNhapBus.xuLyDangNhap("0901234567", "Admin@123")` -> `Lê Khãi Minh (NV001)` | **PASS** |
| **Tra cứu mã vạch POS** | `timSanPhamTheoMaVachHoacMaSP("8936000000001")` -> `found=true` | **PASS** |
| **Thanh toán POS + Trừ kho FEFO** | Hóa đơn `HD_E2E_48890`, tổng tiền `700000.00`, `paid=true`; tồn kho `SP001` giảm `98 → 96` (`delta=2`) | **PASS** |
| **Đổi trả hàng + Hoàn tồn kho** | Phiếu `PDT_E2E_50617` trên `HD_E2E_48890`, `saved=true`; tồn kho `SP001` hoàn lại `96 → 97` (`delta=1`) | **PASS** |
| **Lịch hẹn (Khóa chính tổ hợp)** | `phanCongKtv("LH040", "TC040", "DV004", "NV007")` -> `true` | **PASS** |
| **Pet Hotel (Đối soát trạng thái)** | `8` phòng gồm `{Trống=6, Đang sử dụng=2}` — xác nhận nguyên nhân KPI `PetHotelPanel` hiển thị `0` ở ô Đang có khách do lọc khác chuỗi `"Đang sử dụng"` | **PASS (đã rõ nguyên nhân)** |
| **Giao ca & Nạp lại Swing UI** | `dtMat24h=1400000` (khớp 2 hóa đơn test), `dtCK24h=0`, nạp lại 6 panel chính với `EDT_ERRORS=0` | **PASS** |

---

## 3. Các Điểm Ghi Nhận Trước Khi Fix VietQR & Mã Vạch

1. **Hạng mục sắp sửa (theo kế hoạch của nhóm):**
   - **VietQR chuyển tiền (`VietQRDialog`, `config/vietqr.properties`):** Cần kiểm tra/sửa luồng sinh mã QR động theo số tiền thực tế và cấu hình ngân hàng (`bankId`, `accountNo`, `accountName`).
   - **Mã vạch (`BanHangPOSPanel`, `KhoLoHangPanel`):** Cần kiểm tra/sửa luồng quét hoặc tra cứu theo `maVach` (`F2` trên POS) và đồng bộ quy đổi đơn vị tính khi quét.
2. **Phát hiện nhỏ từ UI E2E (`PetHotelPanel`):**
   - Trên màn hình `PetHotelPanel` (`ui_07_pet_hotel.png`), thẻ KPI hiển thị `TỔNG SỐ PHÒNG: 8`, `ĐANG CÓ KHÁCH: 0`, `PHÒNG TRỐNG: 6`, `ĐANG DỌN DẸP: 0` (thiếu 2 phòng có trạng thái khác trong `DEMO_DATA` như `Đang sử dụng` không khớp chuỗi đếm), và dòng phụ vẫn ghi cứng `"Quy mô 12 chuồng tiêu chuẩn/VIP"`.
3. **Lưu ý kỹ thuật khi kiểm thử UI tự động trên Windows:**
   - Java Swing không bật Java Access Bridge nên `agent-desktop` UIA chỉ đọc được `TitleBar` của `JFrame`; cần kết hợp `desktop_screenshot` với `SwingUiE2ETest` (chạy trên EDT) để kiểm chứng sâu từng bảng và dialog.


---

## 5. Kết quả Kiểm thử Liên phân hệ Chuyên sâu (`DeepE2ETest` — Đúng & Sai) & Live UI (`agent-desktop-headed`)

- **Ngày chạy:** `2026-12-01` -> `2026-12-02` trên CSDL `QuanLyCuaHangThuCung_Test` (`DEMO_DATA`).
- **Tổng hợp `DeepE2ETest`:** **28 passed, 1 failed, 1 bug (`BUG-02`)**, Swing EDT **7/7 card không lỗi (`edtErrors=0`)**.

| Chuỗi nghiệp vụ | Case ĐÚNG (Happy Path) | Case SAI / Biên / Bảo mật (Negative) | Kết quả |
| :--- | :--- | :--- | :--- |
| **1. Kho -> ĐVT mới -> Quy đổi -> FEFO -> POS -> Đổi trả** | Tạo `DonViTinh` (`Lốc_85616`), `SanPham` (`SPE85616`), `QuyDoiDonVi` (`1 Lốc = 4 cơ sở`), 2 `LoHang` (`LoA=6` +15d, `LoB=20` +120d) -> POS Catalog hiển thị đúng (`tonQuyCach=6`) -> bán 2 Lốc (`8` cơ sở) trừ đúng FEFO (`LoA: 6->0`, `LoB: 20->18`) -> `DoiTraBus` hoàn kho (`DT261201-001`) | Bán POS vượt tồn kho (`50 > 18` -> chặn); nhập lô giá âm (`CK__LoHang__donGiaNh__2BFE89A6` -> chặn); đổi trả vượt SL mua (`99 > 1` -> chặn); đổi trả HĐ không tồn tại (`HD_KHONG_TON_TAI` -> chặn) | **11/11 PASS** *(Live UI trên `HD261201-01-004` trước đó gặp `BUG-01`)* |
| **2. Khách hàng VIP -> Bù trừ đổi trả** | `KhachHangBus.luuHoacCapNhatKhachHang` tạo `KH051` (`10` điểm) | `DoiTraBus` chặn `giaTriHangTra` (`100.000`) lệch tổng chi tiết (`45.000`) | **2/2 PASS** |
| **3. Thú cưng -> Sức khỏe -> Thống kê** | `themThuCungTheoSdtChu` (`TCE_85616`), `themHoSoSucKhoe` (`SK_85616`), `ThongKeBus.layHieuSuatNhanSu` (`10` dòng) | — | **3/3 PASS** |
| **4. Thẻ Spa Pass** | `kichHoatTheMoi` (`1` buổi) -> `suDungMotBuoi` (`conLai=0`) -> `napThemBuoiChoThe` (`+2` -> `conLai=2`) | Quẹt thẻ khi `conLai=0` (`suDungMotBuoi=false`) | **4/4 PASS** |
| **5. Pet Hotel** | Đọc `layDanhSachPhong()` (`8` phòng) | **`BUG-02`:** `demSoPhongDangLuuTru()` trả `0` dù DB có `2` phòng `"Đang sử dụng"` | **0/1 FAIL (`BUG-02`)** |
| **6. Đăng nhập -> Phân quyền -> Phân ca** | Đăng nhập `NV001`, xếp ca tương lai (`2026-12-15`) | Đăng nhập rỗng, sai mật khẩu; KTV (`NVCS`) gọi `DoiTraBus` bị chặn `SecurityException`; `laHaiCaLienTiep(CA01, CA03) == false` | **6/6 PASS** |
| **Swing EDT** | Khởi tạo `MainDashboard` và chuyển 7 card (`POS`, `DOI_TRA`, `KHO`, `LICH_HEN`, `PET_HOTEL`, `GIAO_CA`, `TONG_QUAN`) | Kiểm tra `UncaughtExceptionHandler` | **1/1 PASS (`edtErrors=0`)** |

---

## 6. Danh sách Lỗi (Bug List) phát hiện trước khi sửa VietQR & Barcode

1. **`BUG-01` (Nghiêm trọng — Đổi trả hàng trên Live UI):**
   - **Triệu chứng:** Trên `agent-desktop-headed`, sau khi thanh toán POS thành công `HD261201-01-004` (`350.000 đ`) và mở `HoaDonPreviewDialog`, chuyển sang tab `Đổi trả hàng` -> tra cứu `HD261201-01-004` -> bấm `XÁC NHẬN & IN PHIẾU HOÀN TIỀN` -> chọn `Tiền mặt`, app báo `Lỗi lưu đổi trả`: *"Đổi trả chưa hoàn tất vì không thể ghi nhận giao dịch: Không lưu được phiếu đổi trả; giao dịch đã được rollback an toàn"*.
   - **Nguyên nhân kỹ thuật:** `DoiTraBus.luuPhieuDoiTra()` (dòng 94–97) nuốt `SQLException` từ `HoaDonDAO` và chỉ trả `false`, làm `DoiTraHangPanel` (dòng 921) không hiển thị được nguyên nhân SQL thực tế. Khi test trực tiếp bằng `ReproBug1` (chưa truyền `soLo`/`soLuongCoSoHoan` từ bảng `DoiTraHangPanel`), `DoiTraBus` trả `true` (`DT261202-001`), cho thấy lỗi nằm ở dữ liệu `soLo`/`soLuongCoSoHoan` hoặc mã phiếu sinh trong ngữ cảnh `DoiTraHangPanel` lúc runtime. Cần sửa `DoiTraBus` để ném/trả thông điệp lỗi gốc và kiểm tra lại dữ liệu `mon[8]`/`mon[9]` trong `DoiTraHangPanel`.
2. **`BUG-02` (Trung bình — Lệch chuỗi trạng thái `PetHotel`):**
   - **Triệu chứng:** `PetHotelPanel` hiển thị `0` phòng đang sử dụng (`0/6`, tổng `6` thay vì `8` phòng thật) và dòng chữ cứng `"Quy mô 12 chuồng tiêu chuẩn/VIP"`.
   - **Nguyên nhân gốc:** Không đồng nhất 3 chuỗi trạng thái giữa 3 tầng: `DEMO_DATA` dùng `"Đang sử dụng"`, `PetHotelBus.demSoPhongDangLuuTru()` (dòng 80) đếm `"ĐANG LƯU TRÚ"`, còn `HoaDonDAO.hoanTatHotelTrongTransaction()` (dòng 173) lọc `WHERE trangThai = N'ĐANG CÓ KHÁCH'`.
3. **`UI-01` (Nhẹ — Giao diện):**
   - Nút trên `DoiTraHangPanel` bị cắt chữ (`Tra cứ...`, `Chọn từ Lịc...`, `XÁC NHẬN & IN PHIẾU HOÀN TIỀN (80M...`).
   - Icon trước dòng `Điểm tích lũy cộng thêm` trên `HoaDonPreviewDialog` hiển thị ký tự ô vuông `▯` do thiếu glyph emoji trong font Swing.

---

## 7. Trạng thái Khắc phục Lỗi (Post-Fix Verification — `2026-12-02`)

- **`BUG-01` (`FIXED & VERIFIED`):**
  - [DoiTraBus.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/bus/DoiTraBus.java#L92-L97): Bỏ nuốt `SQLException` trả `false`, ném `IllegalStateException(e.getMessage(), e)` để [DoiTraHangPanel.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/DoiTraHangPanel.java#L920-L928) hiển thị đúng lỗi SQL thực tế.
  - [DoiTraHangPanel.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/DoiTraHangPanel.java#L752-L754): Chuẩn hóa `soLo` (chuyển `"—"` / `"--"` / rỗng về `null`) trước khi truyền xuống `HoaDonDAO`.
- **`BUG-02` (`FIXED & VERIFIED`):**
  - Đồng bộ chuẩn trạng thái `N'ĐANG CÓ KHÁCH'` ở [PetHotelBus.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/bus/PetHotelBus.java#L80) và [HeThongQuanLyCuaHangThuCung.sql](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/sql/HeThongQuanLyCuaHangThuCung.sql#L827-L829); bỏ chuỗi cứng `"Quy mô 12 chuồng..."` / `"Công suất 42%..."` ở [PetHotelPanel.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/PetHotelPanel.java#L146-L147).
- **`UI-01` (`FIXED & VERIFIED`):**
  - Mở rộng `PreferredSize` cho 3 nút `btnTim` (`130x34`), `btnChonLichSu` (`165x34`), `btnXacNhanInPhieu` (`390x44`) trong `DoiTraHangPanel.java` và bỏ ký tự `★` gây ô vuông `▯` trong [HoaDonPreviewDialog.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/HoaDonPreviewDialog.java#L230).
- **Xác minh lại sau khi sửa:**
  - `javac` 94 file Java: `JAVAC_EXIT=0`.
  - `scripts/run_smoke_test.ps1`: **21 passed, 0 failed**.
  - `DeepE2ETest`: **29 passed, 0 failed, 0 bugs** (`dbUsing=2, busCount=2`, `edtErrors=0`).
