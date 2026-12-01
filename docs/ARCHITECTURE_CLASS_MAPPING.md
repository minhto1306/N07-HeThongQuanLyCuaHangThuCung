# Mapping Kiến Trúc 3 Lớp & Sơ Đồ Class (N07 - Pet Shop Mio)

> Tài liệu chuẩn hóa sau đợt đóng băng kiến trúc (100% đồng bộ **SQL ↔ Entity Pure POJO ↔ DAO ↔ BUS ↔ GUI**), phục vụ viết **File 9 Báo cáo cuối kỳ**, **Slide `.ppt`**, và **tra cứu nhanh khi bảo vệ trước hội đồng**.

---

## 1. Quy Tắc Kiến Trúc Đã Chuẩn Hóa (Theo Góp Ý Giảng Viên)

1. **`Entity` thuần POJO:** Chỉ chứa thuộc tính lưu trữ, constructor, `get`/`set`, `toString`. Không chứa logic tính toán (`tinhThanhTien`, `getThanhTien`, `getTienChenhLech`, `getSoBuoiConLai`) và không chứa helper thao tác nghiệp vụ (`addChiTiet`, `removeChiTiet`).
2. **Loại bỏ thuộc tính suy dẫn khỏi CSDL & Entity:**
   - `ChiTietHoaDon_SanPham.thanhTien`, `ChiTietHoaDon_DichVu.thanhTien`, `HoaDon.thanhTien` → tính tại `BanHangBus.tinhThanhTien(...)` / `tinhTongTienHoaDon(...)`.
   - `BangGiaoCa.tienCuoiCaHeThong` → tính tại `GiaoCaBus.tinhTienCuoiCaHeThong(...)` & `tinhTienChenhLech(...)`.
   - `TheSpaPass.soBuoiConLai` → tính tại `SpaPassBus.tinhSoBuoiConLai(...)`.
   - `LichSuLuuTru.tongTien` → tính khi thanh toán tại `PetHotelBus`.
3. **Khóa chính tổ hợp cho bảng yếu (`ChiTiet*`):**
   - `ChiTietHoaDon_SanPham`: `(maHoaDon, maSanPham, maLo)` (đã bỏ `maChiTiet`).
   - `ChiTietHoaDon_DichVu`: `(maHoaDon, maDichVu, maThuCung)` (đã bỏ `maChiTiet`).
   - `ChiTietDoiTra`: `(maPhieuDoiTra, maSanPham, maLo)` (đã bỏ `maChiTietDoiTra`).
   - `ChiTietLichHen`: `(maLichHen, maThuCung, maDichVu)` (đã bỏ `maChiTietLichHen`).
4. **Phân tách 3 lớp nghiêm ngặt:** `GUI` không `import`/`throws java.sql.SQLException`; `BUS` bọc `SQLException` và điều phối giữa các phân hệ.

---

## 2. Bảng Mapping 1-1 Toàn Hệ Thống (Use Case → GUI → BUS → DAO → Entity → SQL)

| Phân hệ | Use Case / Chức năng chính | `GUI` (Panel / Dialog) | `BUS` | `DAO` | `Entity` (Pure POJO) | Bảng SQL (`PK`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Đăng nhập & Điều hướng** | Đăng nhập, đổi/quên mật khẩu, phân quyền RBAC (`NVQL`, `NVTN`, `NVBH`, `NVCS`), điều hướng | `LoginForm`, `MainDashboard` | `DangNhapBus` | `TaiKhoanDAO`, `NhanVienDAO` | `TaiKhoan`, `NhanVien` | `TaiKhoan(maTaiKhoan)`, `NhanVien(maNhanVien)` |
| **2. Tổng quan & Thống kê** | Dashboard KPI, biểu đồ 7 ngày, cơ cấu doanh thu, trung tâm 7 báo biểu | `TongQuanPanel`, `BaoCaoThongKeDialog`, `BarChartPanel`, `DonutChartPanel` | `ThongKeBus` | `BaoCaoThongKeDAO`, `LichHenDAO`, `LoHangDAO` | *(DTO/Row Object[])* | `HoaDon`, `ChiTietHoaDon_SanPham`, `ChiTietHoaDon_DichVu`, `LoHang`, `LichHen` |
| **3. Bán hàng POS & Đổi trả** | Tạo hóa đơn bán lẻ/dịch vụ, xuất lô FEFO, tích/dùng điểm, VietQR/VNPay/Tiền mặt, in K80, đổi trả hàng | `BanHangPOSPanel`, `DoiTraHangPanel`, `HoaDonPreviewDialog`, `EmailPreviewDialog`, `VietQRDialog`, `VNPayDialog` | `BanHangBus`, `TaiChinhHoaDonBus`, `DoiTraBus`, `KhachHangBus` | `HoaDonDAO`, `KhachHangDAO`, `SanPhamDAO`, `LoHangDAO` | `HoaDon`, `ChiTietHoaDon`, `ChiTietXuatLo`, `ChiTietDichVu`, `PhieuDoiTra`, `ChiTietDoiTra`, `KhachHang`, `DoiTraTransferData` | `HoaDon(maHoaDon)`, `ChiTietHoaDon_SanPham(maHoaDon, maSanPham, maLo)`, `ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung)`, `PhieuDoiTra(maPhieuDoiTra)`, `ChiTietDoiTra(maPhieuDoiTra, maSanPham, maLo)`, `KhachHang(maKhachHang)` |
| **4. Kho & Lô hàng FEFO** | Quản lý sản phẩm, quy đổi đơn vị tính, nhập kho nhà cung cấp, theo dõi lô hàng & cảnh báo cận date | `KhoLoHangPanel`, `NhapSanPhamVaLoHangDialog`, `ThietLapQuyDoiDialog` | `KhoLoHangBus` | `SanPhamDAO`, `LoHangDAO`, `NhapKhoDAO` | `SanPham`, `DanhMucHang`, `DonViTinh`, `QuyDoiDonVi`, `LoHang`, `PhieuNhapKho`, `ChiTietPhieuNhap`, `NhaCungCap` | `SanPham(maSanPham)`, `DanhMucHang(maDanhMuc)`, `DonViTinh(maDonVi)`, `QuyDoiDonVi(maSanPham, maDonVi)`, `LoHang(maLo)`, `PhieuNhapKho(maPhieuNhap)`, `ChiTietPhieuNhap(maPhieuNhap, maSanPham, maLo)`, `NhaCungCap(maNhaCungCap)` |
| **5. Thú cưng, Lịch hẹn & Pet Hotel** | Hồ sơ thú cưng & sức khỏe, gói/thẻ Spa Pass, đặt lịch hẹn & phân công KTV, check-in/check-out Pet Hotel | `ThuCungDichVuPanel`, `QuanLyLichHenPanel`, `PetHotelPanel`, `DatLichHenDialog`, `ChonDichVuDialog` | `ThuCungBus`, `SpaPassBus`, `PetHotelBus` | `ThuCungDAO`, `DichVuDAO`, `LichHenDAO`, `GoiSpaPassDAO`, `TheSpaPassDAO`, `PhongLuuTruDAO` | `HoSoThuCung`, `HoSoSucKhoe`, `DichVu`, `LichHen`, `ChiTietLichHen`, `GoiSpaPass`, `TheSpaPass`, `PhongLuuTru`, `LichSuLuuTru`, `HotelCheckoutSnapshot` | `HoSoThuCung(maThuCung)`, `HoSoSucKhoe(maHoSo)`, `DichVu(maDichVu)`, `LichHen(maLichHen)`, `ChiTietLichHen(maLichHen, maThuCung, maDichVu)`, `GoiSpaPass(maGoi)`, `TheSpaPass(maThe)`, `PhongLuuTru(maPhong)`, `LichSuLuuTru(maLichSu)` |
| **6. Nhân sự, Phân ca & Giao ca** | Quản lý nhân viên & tài khoản, xếp lịch phân ca tuần, mở ca / chốt ca / duyệt chênh lệch tiền mặt | `QuanLyNhanVienPanel`, `LichPhanCaPanel`, `BanGiaoCaPanel` | `NhanVienBus`, `PhanCaBus`, `GiaoCaBus` | `NhanVienDAO`, `TaiKhoanDAO`, `PhanCaDAO`, `BangGiaoCaDAO` | `NhanVien`, `TaiKhoan`, `CaLamViec`, `BangPhanCong`, `BangGiaoCa` | `NhanVien(maNhanVien)`, `TaiKhoan(maTaiKhoan)`, `CaLamViec(maCa)`, `BangPhanCong(maPhanCong)`, `BangGiaoCa(maGiaoCa)` |

---

## 3. Sơ Đồ Class Diagram Chuẩn Hóa (Mermaid - Chia Theo Cụm Để Đưa Vào Báo Cáo & Slide)

### Cụm A: Bán hàng POS, Hóa đơn & Đổi trả (Đã bỏ thuộc tính suy dẫn & khóa giả)
```mermaid
classDiagram
    class KhachHang {
        -String maKhachHang
        -String hoTen
        -String soDienThoai
        -int diemTichLuy
        -boolean laKhachVIP
    }
    class HoaDon {
        -String maHoaDon
        -LocalDateTime ngayLap
        -String phuongThucThanhToan
        -BigDecimal tienGiamGia
        -String trangThai
    }
    class ChiTietHoaDon {
        <<abstract>>
        #int soLuong
        #BigDecimal donGiaLucBan
    }
    class ChiTietXuatLo {
        -SanPham sanPham
        -LoHang loHang
        -DonViTinh donViBan
    }
    class ChiTietDichVu {
        -DichVu dichVu
        -HoSoThuCung thuCung
        -NhanVien ktvThucHien
    }
    class PhieuDoiTra {
        -String maPhieuDoiTra
        -LocalDateTime ngayDoiTra
        -String lyDo
        -BigDecimal tienBuTru
    }
    class ChiTietDoiTra {
        -SanPham sanPham
        -LoHang loHang
        -int soLuongTra
        -BigDecimal tienHoanLai
    }

    KhachHang "1" --> "0..*" HoaDon : lap
    HoaDon "1" *-- "1..*" ChiTietHoaDon : gom
    ChiTietHoaDon <|-- ChiTietXuatLo
    ChiTietHoaDon <|-- ChiTietDichVu
    HoaDon "1" --> "0..*" PhieuDoiTra : doi tra
    PhieuDoiTra "1" *-- "1..*" ChiTietDoiTra : chi tiet
```

### Cụm B: Thú cưng, Dịch vụ, Lịch hẹn, Spa Pass & Pet Hotel
```mermaid
classDiagram
    class KhachHang {
        -String maKhachHang
        -String hoTen
    }
    class HoSoThuCung {
        -String maThuCung
        -String tenThuCung
        -String chungLoai
        -String giong
    }
    class LichHen {
        -String maLichHen
        -LocalDateTime thoiGianHen
        -String trangThai
    }
    class ChiTietLichHen {
        -LichHen lichHen
        -HoSoThuCung thuCung
        -DichVu dichVu
        -NhanVien ktvChiDinh
    }
    class TheSpaPass {
        -String maThe
        -int tongSoBuoi
        -int soBuoiDaDung
        -String trangThai
    }
    class PhongLuuTru {
        -String maPhong
        -String tenPhong
        -BigDecimal donGiaNgay
        -String trangThai
    }

    KhachHang "1" --> "0..*" HoSoThuCung : so huu
    KhachHang "1" --> "0..*" LichHen : dat
    LichHen "1" *-- "1..*" ChiTietLichHen : chi tiet
    HoSoThuCung "1" --> "0..*" TheSpaPass : ap dung
    HoSoThuCung "1" --> "0..*" PhongLuuTru : luu tru
```

### Cụm C: Kho hàng FEFO, Nhân sự & Giao ca
```mermaid
classDiagram
    class SanPham {
        -String maSanPham
        -String maVach
        -String tenSanPham
        -BigDecimal giaBanCoSo
    }
    class LoHang {
        -String maLo
        -LocalDate hanSuDung
        -int soLuongTonCoSo
    }
    class NhanVien {
        -String maNhanVien
        -String hoTen
        -String chucVu
    }
    class TaiKhoan {
        -String maTaiKhoan
        -String soDienThoai
        -String vaiTro
    }
    class BangGiaoCa {
        -String maGiaoCa
        -BigDecimal tienDauCa
        -BigDecimal tienCuoiCaThucTe
        -BigDecimal tienThuTienMat
        -BigDecimal tienChuyenKhoan
        -BigDecimal tienHoanTra
        -String trangThai
    }

    SanPham "1" --> "0..*" LoHang : nhap theo lo
    TaiKhoan "1" -- "1" NhanVien : xac thuc
    NhanVien "1" --> "0..*" BangGiaoCa : ban giao ca
```

---

## 4. Mẹo Tra Cứu Nhanh Khi Bảo Vệ Trước Hội Đồng

Mỗi màn hình lớn trong `src/gui/` đều đã có phần **`MỤC LỤC CHỨC NĂNG`** ở đầu file và thẻ **`[FLOW]`** tại các luồng xử lý chính:
- **Tìm chỗ khởi tạo giao diện/dialog:** Mở file GUI tương ứng (tra ở Bảng Mục 2), nhấn `Ctrl + F` tìm `khoiTaoGiaoDien` hoặc `[FLOW]`.
- **Tìm chỗ tính tiền/nghiệp vụ:** Mở file `BUS` tương ứng (`BanHangBus`, `GiaoCaBus`, `SpaPassBus`, `DoiTraBus`, `KhoLoHangBus`, `ThuCungBus`, `PetHotelBus`) — toàn bộ công thức tính tiền đã tập trung tại `BUS`.
- **Tìm câu SQL CRUD:** Mở file `DAO` tương ứng (tên trùng với bảng chính: `HoaDonDAO`, `LoHangDAO`, `LichHenDAO`, `BangGiaoCaDAO`...).
