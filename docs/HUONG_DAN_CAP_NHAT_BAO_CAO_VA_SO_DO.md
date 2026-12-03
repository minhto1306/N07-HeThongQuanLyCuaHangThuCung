# Hướng Dẫn Cập Nhật Báo Cáo & Sơ Đồ (AI-Ready Spec Từ Mã Nguồn Hiện Tại)

> **Mục đích file này:** Cung cấp bản đặc tả chuẩn xác 100% từ mã nguồn nhánh `develop` để thành viên nhóm (hoặc trợ lý AI) đọc và cập nhật lại báo cáo `Nhóm 07_HeThongQuanLyCuaHangThuCung.docx` cùng các sơ đồ **Activity, Sequence, Class, EER/SQL**.
> **File nội dung chữ viết sẵn (Word):** `C:\Users\lekha\Downloads\Nhóm 07_NOI_DUNG_CAP_NHAT_TU_CODE.docx` và `docs/MO_TA_DE_BAI_VA_BAO_CAO_CAP_NHAT.md`.

---

## 1. Bản đồ các vị trí cần sửa trong `Nhóm 07_HeThongQuanLyCuaHangThuCung.docx`

| Vị trí trong báo cáo gốc | Nội dung nguồn thay thế / bổ sung | Hành động cho AI / Người sửa |
| :--- | :--- | :--- |
| **Chương 1 (1.1, 1.4, 1.5)** | `docs/MO_TA_DE_BAI_VA_BAO_CAO_CAP_NHAT.md` (Phần 1) | Bổ sung đủ **FR01–FR19**, **NFR01–NFR04**: quét mã **EAN-8 (`DKSSSSSC`)** qua USB hoặc **iPhone Shortcuts + `HttpServer` cổng `8765`**, tự động đồng bộ `BANG_TEM_MA_VACH_50_SP.html`, CRUD Thêm/Sửa/Xóa (SP, Quy đổi ĐVT, Thú cưng, Nhân viên), VietQR + SePay + Offline EMVCo/CRC-16. |
| **Chương 2 (2.3, 2.4)** | `docs/MO_TA_DE_BAI_VA_BAO_CAO_CAP_NHAT.md` (Phần 2) | Cập nhật bảng **UC003, UC012, UC015, UC016, UC019** và đặc tả luồng quét EAN-8 + tự cập nhật bảng tem HTML. |
| **Hình 2 (Activity Diagram POS)** | **Mục 2 bên dưới** | Vẽ lại toàn bộ sơ đồ hoạt động POS theo luồng mới (có nhánh quét LAN `8765`, popup ĐVT, kiểm tra tồn cơ sở, dị ứng thú cưng, VietQR/SePay/EMVCo Offline). |
| **Hình 3 (Sequence Diagram POS)** | **Mục 3 bên dưới** | Vẽ lại sơ đồ tuần tự POS đúng tên class & tên hàm thực tế trong `BanHangPOSPanel`, `BanHangBus`, `ChonDonViTinhDialog`, `SanPhamDAO`, `VietQRDialog`. |
| **Hình 14 (Class Diagram & 3.1.2)** | **Mục 4 bên dưới** | Bổ sung các method mới ở `BanHangBus`, `BanHangPOSPanel`, `KhoLoHangBus`, `KhoLoHangPanel`, `ThietLapQuyDoiDialog`, `ThuCungBus`, `NhanVienBus`, `SanPhamDAO`. |
| **Hình 15, 16 & Mục 3.2.3 (EER / SQL)** | **Mục 5 bên dưới** | Đối chiếu chuẩn tên cột & constraint từ `sql/HeThongQuanLyCuaHangThuCung.sql` (đặc biệt `SanPham.maVach` + filtered index `UQ_SanPham_MaVach`, `QuyDoiDonVi`, `LoHang`, `HoSoThuCung.trangThaiNuoi`). |
| **Chương 3 (3.5.2) & Chương 4 (4.1, 4.2)** | `docs/MO_TA_DE_BAI_VA_BAO_CAO_CAP_NHAT.md` (Phần 3) | Thay số liệu test cũ (`285/285`) bằng số liệu thật (**101 file Java compile 0 lỗi**, **Smoke 21/21**, **E2E 22/22**, **R3StockReturn 5/5** — tổng **48/48 PASS** + quét LAN iPhone thực tế). Bỏ hạn chế "chưa tích hợp phần cứng quét mã". |

---

## 2. Sơ đồ Activity Diagram — Bán hàng POS (Cập nhật Hình 2)

> **Lưu ý khi vẽ:** Có 2 điểm vào quét mã (`F2` focus ô quét hoặc iPhone Shortcuts gọi HTTP `:8765/scan?code=...`), rẽ nhánh theo số lượng ĐVT của sản phẩm, kiểm tra tổng tồn cơ sở còn hạn dùng trên toàn giỏ, và 2 phương thức thanh toán (Tiền mặt / VietQR có SePay polling + Offline EMVCo).

```mermaid
flowchart TD
    Start([Bắt đầu phiên bán hàng POS]) --> InputMode{Cách nhập hàng?}
    InputMode -->|Bấm F2 / Máy quét USB| FocusScan[Chuyển tab POS & focus txtQuetBarcode]
    InputMode -->|iPhone Shortcuts LAN| HttpRecv["BanHangBus HttpServer :8765 (/scan?code=...)"]
    HttpRecv -->|Đẩy code lên Swing EDT| ScanHandler[BanHangPOSPanel.xuLyQuetBarcode]
    FocusScan -->|Nhập / Quét + Enter| ScanHandler

    ScanHandler --> TrimCode[Lọc \r\n\t & trim mã]
    TrimCode --> InCache{Có trong catalog cache?}
    InCache -->|Không| ReloadDB[Tải lại catalog còn hạn dùng từ SanPhamDAO]
    InCache -->|Có| CheckUnit
    ReloadDB --> FoundAfterReload{Tìm thấy SP?}
    FoundAfterReload -->|Không| ErrNotFound[Báo không tìm thấy mã vạch & giữ nguyên ô quét]
    FoundAfterReload -->|Có| CheckUnit

    CheckUnit{"Số QuyDoiDonVi >= 2?"}
    CheckUnit -->|Có| OpenUnitDialog[Mở ChonDonViTinhDialog chọn ĐVT]
    OpenUnitDialog -->|Hủy| EndCancel([Giữ nguyên giỏ hàng])
    OpenUnitDialog -->|Chọn ĐVT| CheckAllergy
    CheckUnit -->|Không - 1 ĐVT| CheckAllergy

    CheckAllergy{Khách chọn thú cưng bị dị ứng SP?}
    CheckAllergy -->|Có & NV chọn Hủy| KeepInput[Trả về false & giữ nguyên ô quét]
    CheckAllergy -->|Không hoặc NV xác nhận tiếp| CheckStock

    CheckStock["Quy đổi toàn giỏ cùng maSanPham về ĐVT cơ sở & đối chiếu tổng tồn LoHang còn HSD"]
    CheckStock -->|Vượt tồn khả dụng| WarnStock[Cảnh báo vượt tồn & trả về false]
    CheckStock -->|Đủ tồn| AddCart[Thêm/cộng dồn giỏ + Phát beep + Xóa ô quét]

    AddCart --> PayChoice{Chọn phương thức thanh toán?}
    PayChoice -->|Tiền mặt| CashCheck{Khách đưa >= Tổng cần trả?}
    CashCheck -->|Thiếu tiền| WarnCash[Chặn thanh toán & báo thiếu tiền]
    CashCheck -->|Đủ| SaveOrder
    PayChoice -->|Chuyển khoản VietQR| OpenQR[Mở VietQRDialog tạo QR + Bật SePay polling 3s]
    OpenQR -->|Khớp SePay hoặc NV bấm Đã đối chiếu| SaveOrder
    OpenQR -->|Hủy| EndCancel

    SaveOrder[Lưu HoaDon + ChiTietHoaDon + Trừ tồn FEFO + Cộng điểm VIP] --> PrintK80[Mở HoaDonPreviewDialog in K80]
    PrintK80 --> End([Kết thúc])
```

---

## 3. Sơ đồ Sequence Diagram — Bán hàng POS (Cập nhật Hình 3)

> **Lưu ý khi vẽ:** Giữ đúng tên class và tên hàm thực tế trong mã nguồn Java.

```mermaid
sequenceDiagram
    actor NV as Thu ngân / iPhone Shortcuts
    participant POS as BanHangPOSPanel
    participant BUS as BanHangBus
    participant DAO as SanPhamDAO
    participant DLG as ChonDonViTinhDialog
    participant QR as VietQRDialog
    participant SEPAY as VietQR / SePay API
    participant DB as SQL Server
    participant PRINT as HoaDonPreviewDialog

    alt Quét từ iPhone Shortcuts (LAN)
        NV->>BUS: GET /scan?code=11000013 (port 8765)
        BUS->>BUS: trichXuatMaQuet()
        BUS->>POS: SwingUtilities.invokeLater(xuLyQuetBarcode)
    else Quét USB / Nhập tay [F2]
        NV->>POS: Nhấn F2 -> chonTabPOS() & quét mã
        POS->>POS: xuLyQuetBarcode(rawCode)
    end

    opt Mã chưa có trong cache allItems
        POS->>DAO: layDanhSachSanPhamCatalogPOS()
        DAO->>DB: SELECT SanPham + QuyDoiDonVi + LoHang (soLuongTon > 0, hanSuDung >= GETDATE())
        DB-->>DAO: Danh sách tồn khả dụng
        DAO-->>POS: Cập nhật catalog
    end

    opt Sản phẩm có >= 2 QuyDoiDonVi
        POS->>DLG: Mở chọn ĐVT (focus tblDonVi)
        NV->>DLG: Chọn ĐVT + Enter
        DLG-->>POS: Trả về CatalogItem
    end

    POS->>POS: themSanPhamVaoGio() (kiểm tra dị ứng + tổng tồn cơ sở toàn giỏ)
    alt Thêm thành công (true)
        POS->>POS: Toolkit.beep() + Xóa ô quét
    else Thất bại (false)
        POS-->>NV: Cảnh báo & giữ mã trên ô quét
    end

    NV->>POS: Bấm Thanh toán
    alt Thanh toán VietQR
        POS->>QR: xacNhanThanhToanVietQR(maHD, canTra, tenKhach)
        QR->>SEPAY: POST /v2/generate (fallback EMVCo Offline nếu mất mạng)
        loop Mỗi 3 giây
            QR->>SEPAY: GET /userapi/transactions/list
        end
        SEPAY-->>QR: Khớp tiền + noiDungCK + thời gian
        QR-->>POS: true
    end

    POS->>BUS: Lưu HoaDon, trừ lô FEFO, cộng điểm VIP
    BUS->>DB: Transaction SQL Server
    POS->>PRINT: Mở xem trước & in K80
```

---

## 4. Sơ đồ Class Diagram — Các thành phần thêm/sửa mới (Cập nhật Hình 14 & Mục 3.1.2)

> **Hướng dẫn cho AI sửa Class Diagram:** Giữ khung N-Tier (`entity` → `dao` → `bus` → `gui`) hiện có, chỉ cần **cập nhật/bổ sung các thuộc tính & phương thức dưới đây** vào đúng lớp tương ứng:

| Lớp (`Package`) | Thuộc tính / Phương thức mới cần bổ sung vào Class Diagram |
| :--- | :--- |
| **`bus.BanHangBus`** | `+ BARCODE_HTTP_PORT: int = 8765`<br>`+ dangKyNhanBarcodeTuXa(Consumer<String>): void`<br>`- trichXuatMaQuet(String): String`<br>`- guiPhanHoiHttp(HttpExchange, int, String): void` |
| **`gui.BanHangPOSPanel`** | `+ chonTabPOS(): void`<br>`- xuLyQuetBarcode(String): void`<br>`- themSanPhamVaoGio(CatalogItem): boolean`<br>`- focusOQuetBarcode(): void` |
| **`gui.ChonDonViTinhDialog`** | `+ windowOpened` tự focus `tblDonVi` hỗ trợ chọn bằng phím |
| **`dao.SanPhamDAO`** | `+ getSanPhamById(String): SanPham` (`LEFT JOIN DanhMucHang`)<br>`+ findByMaVachHoacMaSP(String): SanPham` (`LTRIM(RTRIM(maVach))`)<br>`+ layDanhSachSanPhamCatalogPOS(): List<SanPhamCatalogItem>` |
| **`bus.KhoLoHangBus`** | `+ capNhatSanPham(SanPham): boolean`<br>`+ xoaSanPham(String): boolean`<br>`+ xuatBangTemHtml(Path): Path` (tự gọi sau Thêm/Sửa/Xóa SP) |
| **`gui.KhoLoHangPanel`** | Nút & handler: `Thêm SP & Lô` (`moDialogNhapHang()`), `Sửa SP` (`suaSanPhamDangChon()`), `Xóa SP` (`xoaSanPhamDangChon()`), `Quy đổi ĐVT` (`moDialogQuyDoi()`), `Tem mã vạch` (`moTemBarcodeSanPhamDangChon()`), `Bảng tem HTML` (`xuatVaMoBangTemHtml()`) |
| **`gui.ThietLapQuyDoiDialog`** | `QuyDoiItem.maQuyDoi`, fallback ĐVT cơ sở `tyLe <= 1`, `+ xuLyThemQuyDoi(): void` (`Thêm Quy đổi này`), `+ xuLyXoaQuyDoi(): void` (`Xóa quy cách đang chọn`) |
| **`bus.ThuCungBus`** | `+ layThuCungById(String): ThuCung`<br>`+ capNhatThuCung(ThuCung): boolean`<br>`+ xoaThuCung(String): boolean` (soft-delete `trangThaiNuoi`) |
| **`gui.ThuCungDichVuPanel`** | Nút & handler: `Đăng ký Thú cưng mới` (`moDialogDangKyThuCung()`), `Sửa Thú cưng` (`moDialogSuaThuCung()`), `Ngừng theo dõi / Xóa` (`xuLyXoaThuCung()`) |
| **`bus.NhanVienBus`** | `+ capNhatThongTinNhanVien(NhanVien): boolean` (kiểm tra quyền `NVQL`) |
| **`gui.QuanLyNhanVienPanel`** | Nút `Sửa` trên card nhân viên (`moDialogSuaNhanVien`) |

---

## 5. Sơ đồ CSDL / EER & Ràng buộc toàn vẹn (Cập nhật Hình 15, 16 & Mục 3.2.3)

> **Đối chiếu 100% từ `sql/HeThongQuanLyCuaHangThuCung.sql` (không bịa cột):**

1. **Bảng `SanPham` (L472–484):**
   - Khóa chính: `maSanPham NVARCHAR(20)`
   - Khóa ngoại: `maDanhMuc NVARCHAR(20) -> DanhMucHang(maDanhMuc)`
   - Cột mã vạch: `maVach NVARCHAR(30) NULL`
   - **Ràng buộc đặc biệt (`UQ_SanPham_MaVach`):** `CREATE UNIQUE NONCLUSTERED INDEX UQ_SanPham_MaVach ON SanPham(maVach) WHERE maVach IS NOT NULL` (cho phép nhiều sản phẩm chưa gắn mã vạch `NULL`, nhưng đã gắn mã EAN-8 thì tuyệt đối duy nhất).
   - `giaBanCoSo DECIMAL(18,2) CHECK (giaBanCoSo >= 0)`.
2. **Bảng `QuyDoiDonVi` (L531–541):**
   - `maQuyDoi PK`, `maSanPham FK -> SanPham`, `maDonVi FK -> DonViTinh`, `tyLeQuyDoi INT CHECK (tyLeQuyDoi > 0)`, `laDonViCoSo BIT`, `giaBan DECIMAL(18,2) CHECK (giaBan >= 0)`.
3. **Bảng `LoHang` (L559–572):**
   - `soLo PK`, `maSanPham FK -> SanPham`, `maNhaCungCap FK -> NhaCungCap`, `ngaySanXuat DATE`, `hanSuDung DATE`, `donGiaNhapCoSo >= 0`, `soLuongNhap >= 0`, `soLuongTon >= 0`.
4. **Bảng `ThuCung` & `HoSoThuCung` (L362–385):**
   - `ThuCung`: `(maThuCung PK, tenThuCung, giongLoai, ngaySinh, gioiTinh)`.
   - `HoSoThuCung`: `(maHoSo PK, maKhachHang FK, maThuCung FK, soMicrochip, ngayDangKy, trangThaiNuoi DEFAULT N'Đang nuôi')` — khi xóa thú cưng trên UI sẽ cập nhật mềm `trangThaiNuoi` để bảo toàn lịch sử khám/dịch vụ.
5. **Bảng `HoaDon` (L578–595):**
   - `maHoaDon PK`, `maKhachHang FK (NULL)`, `maNhanVien FK`, `giamGia >= 0`, `tienDoiDiem >= 0`, `tienBuTruDoiTra >= 0`, `phuongThucThanhToan`, `trangThaiHoaDon`.

---

## 6. Danh Sách Sơ Đồ Cần Vẽ (Bỏ Phần Phụ) & Bí Quyết In A4 Rõ Chữ

### 6.1. Danh sách sơ đồ trọng tâm cần vẽ
1. **Use Case Tổng Quát (Hình 1):** 4 tác nhân (`NVQL`, `NVTN`, `NVBH`, `NVCS`), chỉ giữ các UC nghiệp vụ cốt lõi (POS & Quét EAN-8, Đổi trả 7 ngày, Kho FEFO & Bảng tem, Spa 4 bước, Pet Hotel, Khách VIP & Thú cưng, Bàn giao ca K80, Phân ca & Báo biểu). *Bỏ Đăng xuất, Đổi mật khẩu.*
2. **Activity + Sequence POS (Hình 2, 3):** Vẽ theo Mục 2 & 3 phía trên (có `F2` USB + iPhone HTTP `:8765`, `ChonDonViTinhDialog`, check tồn cơ sở, Tiền mặt / VietQR SePay / EMVCo Offline).
3. **Activity + Sequence Đổi trả 7 ngày → POS (Hình 6):** Hoàn tiền tại chỗ hoặc đẩy phần bù `tienBuTruDoiTra` sang `BanHangPOSPanel` + hoàn tồn kho.
4. **Activity + Sequence Kho FEFO, Sinh EAN-8 & Bảng tem HTML:** `KhoLoHangPanel` (`Thêm SP & Lô` / `Sửa SP` / `Xóa SP`) → `KhoLoHangBus` → tự động gọi `xuatBangTemHtml` cập nhật `BANG_TEM_MA_VACH_50_SP.html`.
5. **Activity Spa 4 bước & Check-out Pet Hotel sang POS.**
6. **Activity + Sequence Bàn giao ca bất đồng bộ & Duyệt K80 (Hình 8, 9).**
7. **Class Diagram (tách 4 hình theo phân hệ — không nhồi 1 hình):**
   - **Hình 14a (POS & Đổi trả):** `BanHangPOSPanel`, `ChonDonViTinhDialog`, `VietQRDialog`, `BanHangBus`, `DoiTraBus`, `SanPhamDAO`, `HoaDonDAO`, `HoaDon`, `ChiTietHoaDon`.
   - **Hình 14b (Kho FEFO, EAN-8 & Quy đổi ĐVT):** `KhoLoHangPanel`, `NhapSanPhamVaLoHangDialog`, `ThietLapQuyDoiDialog`, `KhoLoHangBus`, `SanPhamDAO`, `LoHangDAO`, `SanPham`, `QuyDoiDonVi`, `LoHang`.
   - **Hình 14c (Thú cưng, Spa & Pet Hotel):** `ThuCungDichVuPanel`, `LichHenSpaPanel`, `PetHotelPanel`, `ThuCungBus`, `LichHenBus`, `KhachHang`, `ThuCung`, `HoSoThuCung`, `LichHen`, `PhongLuuTru`.
   - **Hình 14d (Nhân sự, Giao ca & Báo cáo):** `QuanLyNhanVienPanel`, `PhanCaTuanPanel`, `DuyetGiaoCaPanel`, `NhanVienBus`, `GiaoCaBus`, `NhanVien`, `BangGiaoCa`.
8. **EER & Lược đồ CSDL quan hệ (Hình 15, 16):** Đối chiếu theo Mục 5.

### 6.2. Mẹo vẽ Class Diagram bằng AI & in A4 không bị mờ
- Dùng **PlantUML** (`skinparam linetype ortho`, `skinparam dpi 300`, `top to bottom direction`) xuất **SVG hoặc PNG >= 2400px**.
- **Ẩn toàn bộ** `getter/setter`, constructor mặc định và biến UI (`JButton`, `JTextField`), chỉ giữ thuộc tính nghiệp vụ + hàm `public` chính.
- Đổi các trang chứa Class Diagram và EER sang khổ **A4 Ngang (Landscape)** trong Word (`Layout → Breaks → Next Page`).
