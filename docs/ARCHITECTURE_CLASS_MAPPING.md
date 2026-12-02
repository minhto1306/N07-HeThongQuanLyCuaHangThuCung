# Mapping Kiến Trúc N-Tier & Sơ Đồ Class (N07 - Pet Shop Mio)

> Tài liệu chuẩn hóa sau đợt đóng băng & khắc phục kiểm toán kiến trúc (100% đồng bộ **34 Bảng SQL ↔ 31 Entity Pure POJO + 2 DTO ↔ 16 DAO ↔ 13 BUS ↔ 24 GUI**), phục vụ viết **File 9 Báo cáo cuối kỳ**, **Slide `.ppt`**, và **tra cứu nhanh khi bảo vệ trước hội đồng**.

---

## 1. Quy Tắc Kiến Trúc Đã Chuẩn Hóa (Theo Góp Ý Giảng Viên & R2)

1. **`Entity` thuần POJO (Không chứa trường suy dẫn):**
   - Toàn bộ 31 lớp Entity ánh xạ bảng SQL trong `src/entity/` chỉ chứa thuộc tính lưu trữ, constructor, `get`/`set`, `toString`. Không chứa logic tính toán (`tinhThanhTien`, `getThanhTien`, `getTienChenhLech`, `getSoBuoiConLai`) và không chứa trường tiền/số lượng suy dẫn.
   - Hai lớp `DoiTraTransferData` và `HotelCheckoutSnapshot` trong `src/entity/` là **`Serializable` DTO / Snapshot** dùng truyền tải dữ liệu giao dịch giữa UI/BUS hoặc tuần tự hóa vào `DonTam.hotelSnapshotsJson` (không phải bảng CSDL).
2. **Loại bỏ thuộc tính suy dẫn khỏi Entity & Class Diagram:**
   - `ChiTietHoaDon_SanPham.thanhTien`, `ChiTietHoaDon_DichVu.thanhTien`, `HoaDon.thanhTien` → tính tại `BanHangBus.tinhThanhTien(...)` / `tinhTongTienHoaDon(...)`.
   - `BangGiaoCa.tienCuoiCaHeThong` và `tienChenhLech` (trên Entity) → tính tại `GiaoCaBus.tinhTienCuoiCaHeThong(...)` & `tinhTienChenhLech(...)` (riêng bảng SQL `BangGiaoCa` vẫn lưu cột `tienChenhLech` để đối soát kiểm toán).
   - `TheSpaPass.soBuoiConLai` → tính tại `SpaPassBus.tinhSoBuoiConLai(...)`.
   - `LichSuLuuTru.tongTien` → tính khi thanh toán tại `PetHotelBus` (`soNgayLuuTru * donGiaNgay + phiPhatSinh`).
3. **Khóa chính tổ hợp cho toàn bộ 7 bảng yếu (`ChiTiet*`):**
   - `ChiTietHoaDon_SanPham`: `(maHoaDon, maSanPham, maQuyDoi)`
   - `ChiTietXuatLo`: `(maHoaDon, maSanPham, maQuyDoi, soLo)`
   - `ChiTietHoaDon_DichVu`: `(maHoaDon, maDichVu, maThuCung)` *(dùng bản ghi hệ thống `TC000` khi không gắn thú cưng cụ thể)*
   - `ChiTietDoiTra`: `(maPhieuDoiTra, maSanPham, maQuyDoi, soLo)`
   - `ChiTietLichHen`: `(maLichHen, maThuCung, maDichVu)`
   - `ChiTietDonTam_SanPham`: `(maDonTam, maSanPham, maQuyDoi)`
   - `ChiTietDonTam_DichVu`: `(maDonTam, maDichVu, maThuCung)`
4. **Phân tách tầng N-Tier nghiêm ngặt (`entity` → `dao` → `bus` → `gui`, `utils`, `run`):** `GUI` không `import`/`throws java.sql.SQLException`; `BUS` bọc `SQLException` và điều phối giữa các phân hệ.

---

## 2. Bảng Mapping 1-1 Toàn Hệ Thống (34 Bảng SQL — Use Case → GUI → BUS → DAO → Entity → SQL)

| Phân hệ | Use Case / Chức năng chính | `GUI` (Panel / Dialog) | `BUS` | `DAO` | `Entity` / `DTO` | Bảng SQL (`PK`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Đăng nhập, RBAC & Cấp số** | Đăng nhập, khóa tạm 5 lần sai (`ACC-01`), đổi/quên mật khẩu OTP, phân quyền 4 vai trò (`NVQL`, `NVTN`, `NVBH`, `NVCS`), cấp mã nguyên tử (`UPDLOCK`) | `LoginForm`, `MainDashboard` | `DangNhapBus` | `TaiKhoanDAO`, `NhanVienDAO` | `TaiKhoan`, `NhanVien` | `TaiKhoan(maTaiKhoan)`, `NhanVien(maNhanVien)`, `BangCapSo(loaiMa)` |
| **2. Tổng quan & Thống kê** | Dashboard 3 chế độ KPI thời gian thực (`RPT-01`), biểu đồ 7 ngày, cơ cấu doanh thu, trung tâm 7 báo biểu | `TongQuanPanel`, `BaoCaoThongKeDialog`, `BarChartPanel`, `DonutChartPanel` | `ThongKeBus` | `BaoCaoThongKeDAO`, `LichHenDAO`, `LoHangDAO` | *(DTO/Row nội bộ `BaoCaoThongKeDAO`)* | Đọc tổng hợp từ `HoaDon`, `ChiTietHoaDon_SanPham`, `ChiTietXuatLo`, `ChiTietHoaDon_DichVu`, `PhieuDoiTra`, `ChiTietDoiTra`, `LoHang`, `SanPham`, `QuyDoiDonVi`, `PhongLuuTru`, `LichSuLuuTru`, `LichHen`, `KhachHang`, `NhanVien` |
| **3. Bán hàng POS, Đơn tạm, Thanh toán & Đổi trả** | Bán lẻ/dịch vụ, quét mã vạch & popup chọn ĐVT (`R3`), xuất kho FEFO đa lô, tích/đổi điểm, đơn chờ dùng chung (`DonTam`), VietQR/SePay/VNPay (`GiaoDichThanhToan`), in K80, email OTP/biên nhận, đổi trả 7 ngày | `BanHangPOSPanel`, `ChonDonViTinhDialog`, `DoiTraHangPanel`, `HoaDonPreviewDialog`, `EmailPreviewDialog`, `VietQRDialog`, `VNPayDialog` | `BanHangBus`, `TaiChinhHoaDonBus`, `DoiTraBus`, `KhachHangBus` | `HoaDonDAO`, `KhachHangDAO`, `SanPhamDAO`, `LoHangDAO` | `HoaDon`, `ChiTietHoaDon`, `ChiTietXuatLo`, `ChiTietDichVu`, `PhieuDoiTra`, `ChiTietDoiTra`, `KhachHang`, `GiaoDichThanhToan`, `DonTam`, `ChiTietDonTamSanPham`, `ChiTietDonTamDichVu`, DTO: `DoiTraTransferData` | `HoaDon(maHoaDon)`, `ChiTietHoaDon_SanPham(maHoaDon, maSanPham, maQuyDoi)`, `ChiTietXuatLo(maHoaDon, maSanPham, maQuyDoi, soLo)`, `ChiTietHoaDon_DichVu(maHoaDon, maDichVu, maThuCung)`, `PhieuDoiTra(maPhieuDoiTra)`, `ChiTietDoiTra(maPhieuDoiTra, maSanPham, maQuyDoi, soLo)`, `KhachHang(maKhachHang)`, `GiaoDichThanhToan(maGiaoDich)`, `DonTam(maDonTam)`, `ChiTietDonTam_SanPham(maDonTam, maSanPham, maQuyDoi)`, `ChiTietDonTam_DichVu(maDonTam, maDichVu, maThuCung)` |
| **4. Kho & Lô hàng FEFO** | Danh mục, sản phẩm & mã vạch EAN-8, ĐVT & quy đổi đa cấp, nhập trực tiếp lô hàng từ NCC (`SPC-02`: không dùng bảng phiếu nhập riêng), kiểm kê & cảnh báo cận date FEFO | `KhoLoHangPanel`, `NhapSanPhamVaLoHangDialog`, `ThietLapQuyDoiDialog` | `KhoLoHangBus` | `SanPhamDAO`, `LoHangDAO`, `NhapKhoDAO` | `SanPham`, `DanhMucHang`, `DonViTinh`, `QuyDoiDonVi`, `LoHang`, `NhaCungCap` | `SanPham(maSanPham)`, `DanhMucHang(maDanhMuc)`, `DonViTinh(maDonVi)`, `QuyDoiDonVi(maQuyDoi)`, `LoHang(soLo)`, `NhaCungCap(maNhaCungCap)` |
| **5. Thú cưng, Lịch hẹn, Spa Pass & Pet Hotel** | Định danh thú cưng (`TC000` mặc định), hồ sơ nuôi & microchip, sổ sức khỏe & tiêm phòng, lịch hẹn & KTV (`maHoaDon` khóa thanh toán trùng), gói/thẻ/lịch sử Spa Pass, lưu trú & check-out Pet Hotel | `ThuCungDichVuPanel`, `QuanLyLichHenPanel`, `PetHotelPanel`, `DatLichHenDialog`, `ChonDichVuDialog` | `ThuCungBus`, `SpaPassBus`, `PetHotelBus` | `ThuCungDAO`, `DichVuDAO`, `LichHenDAO`, `GoiSpaPassDAO`, `TheSpaPassDAO`, `PhongLuuTruDAO` | `ThuCung`, `HoSoThuCung`, `HoSoSucKhoe`, `DichVu`, `LichHen`, `ChiTietLichHen`, `GoiSpaPass`, `TheSpaPass`, `PhongLuuTru`, DTO: `HotelCheckoutSnapshot` | `ThuCung(maThuCung)`, `HoSoThuCung(maHoSo)`, `HoSoSucKhoe(maSucKhoe)`, `DichVu(maDichVu)`, `LichHen(maLichHen)`, `ChiTietLichHen(maLichHen, maThuCung, maDichVu)`, `GoiSpaPass(maGoi)`, `TheSpaPass(maThe)`, `LichSuSuDungSpaPass(maSuDung)`, `PhongLuuTru(maPhong)`, `LichSuLuuTru(maLuuTru)` |
| **6. Nhân sự, Phân ca & Giao ca** | Hồ sơ nhân viên & tài khoản, xếp lịch phân ca tuần 4 ca, mở ca / chốt ca nửa mở `[batDau, ketThuc)` / quản lý duyệt két tiền | `QuanLyNhanVienPanel`, `LichPhanCaPanel`, `BanGiaoCaPanel` | `NhanVienBus`, `PhanCaBus`, `GiaoCaBus` | `NhanVienDAO`, `TaiKhoanDAO`, `PhanCaDAO`, `BangGiaoCaDAO` | `NhanVien`, `TaiKhoan`, `CaLamViec`, `BangPhanCong`, `BangGiaoCa` | `NhanVien(maNhanVien)`, `TaiKhoan(maTaiKhoan)`, `CaLamViec(maCa)`, `BangPhanCong(maPhanCong)`, `BangGiaoCa(maGiaoCa)` |

---

## 3. Sơ Đồ Class Diagram Chuẩn Hóa (Mermaid - Khớp 100% Entity Pure POJO & 34 Bảng SQL)

### Cụm A: Bán hàng POS, Hóa đơn, Thanh toán, Đơn tạm & Đổi trả (Không chứa trường suy dẫn)
```mermaid
classDiagram
    class KhachHang {
        -String maKhachHang
        -String hoTen
        -String soDienThoai
        -int diemTichLuy
        -String email
        -String diaChi
    }
    class HoaDon {
        -String maHoaDon
        -LocalDateTime ngayLap
        -LocalDateTime thoiGianThanhToan
        -BigDecimal giamGia
        -BigDecimal tienDoiDiem
        -BigDecimal tienBuTruDoiTra
        -String phuongThucThanhToan
        -String trangThaiHoaDon
    }
    class ChiTietHoaDon {
        <<abstract>>
        #HoaDon hoaDon
        #int soLuong
        #BigDecimal donGiaLucBan
        #SanPham sanPham
        #DichVu dichVu
    }
    class ChiTietXuatLo {
        -LoHang loHang
        -QuyDoiDonVi quyDoiDonVi
        -int soLuongXuatCoSo
    }
    class ChiTietDichVu {
        -DichVu dichVu
        -ThuCung thuCung
        -NhanVien ktvThucHien
        -BigDecimal tienHoaHong
    }
    class PhieuDoiTra {
        -String maPhieuDoiTra
        -LocalDateTime ngayDoiTra
        -String lyDoDoiTra
        -BigDecimal tongTienHoan
        -String trangThaiDoiTra
        -BigDecimal giaTriHangTra
        -BigDecimal giaTriHangDoi
        -BigDecimal tienHoanThucTe
        -BigDecimal tienKhachTraThem
        -String phuongThucHoanTien
        -String maHoaDonDoi
    }
    class ChiTietDoiTra {
        -SanPham sanPham
        -QuyDoiDonVi quyDoiDonVi
        -String soLo
        -int soLuongDoiTra
        -BigDecimal tienHoanLai
        -int soLuongCoSoHoan
        -Integer soLuong
        -BigDecimal donGiaHoan
        -String lyDoChiTiet
    }
    class GiaoDichThanhToan {
        -String maGiaoDich
        -String maHoaDonDuKien
        -String kenhThanhToan
        -BigDecimal soTien
        -String maThamChieuNganHang
        -String noiDungChuyenKhoan
        -String trangThai
        -LocalDateTime thoiGianTao
        -LocalDateTime thoiGianXacNhan
        -String ghiChu
    }
    class DonTam {
        -String maDonTam
        -String sdtKhachHang
        -String tenKhachHang
        -LocalDateTime ngayTao
        -LocalDateTime hanGiuCho
        -BigDecimal giamGia
        -int diemSuDung
        -String phuongThucDuKien
        -String trangThai
        -String ghiChu
        -String hotelSnapshotsJson
    }
    class ChiTietDonTamSanPham {
        -SanPham sanPham
        -QuyDoiDonVi quyDoiDonVi
        -int soLuong
        -BigDecimal donGiaLucGiu
        -int soLuongCoSoGiu
    }
    class ChiTietDonTamDichVu {
        -DichVu dichVu
        -ThuCung thuCung
        -NhanVien ktvThucHien
        -int soLuong
        -BigDecimal donGiaLucGiu
        -String maLichHen
        -String maPhongHotel
    }

    KhachHang "0..1" --> "0..*" HoaDon : mua hang
    NhanVien "1" --> "0..*" HoaDon : lap
    HoaDon "1" *-- "0..*" ChiTietHoaDon : gom
    ChiTietHoaDon <|-- ChiTietXuatLo
    ChiTietHoaDon <|-- ChiTietDichVu
    QuyDoiDonVi "1" --> "0..*" ChiTietXuatLo : quy doi
    HoaDon "1" --> "0..*" PhieuDoiTra : hoa don goc
    HoaDon "0..1" --> "0..*" PhieuDoiTra : hoa don doi
    NhanVien "1" --> "0..*" PhieuDoiTra : tiep nhan
    PhieuDoiTra "1" *-- "1..*" ChiTietDoiTra : chi tiet
    QuyDoiDonVi "1" --> "0..*" ChiTietDoiTra : quy doi
    HoaDon "0..1" -- "0..1" GiaoDichThanhToan : doi soat
    NhanVien "1" --> "0..*" GiaoDichThanhToan : thuc hien
    KhachHang "0..1" --> "0..*" DonTam : giu cho
    NhanVien "1" --> "0..*" DonTam : tao don tam
    DonTam "1" *-- "0..*" ChiTietDonTamSanPham : giu san pham
    DonTam "1" *-- "0..*" ChiTietDonTamDichVu : giu dich vu
```

### Cụm B: Thú cưng, Sức khỏe, Dịch vụ, Lịch hẹn, Spa Pass & Pet Hotel
```mermaid
classDiagram
    class KhachHang {
        -String maKhachHang
        -String hoTen
        -String soDienThoai
    }
    class ThuCung {
        -String maThuCung
        -String tenThuCung
        -String giongLoai
        -LocalDate ngaySinh
        -String gioiTinh
    }
    class HoSoThuCung {
        -String maHoSo
        -String soMicrochip
        -LocalDate ngayDangKy
        -String trangThaiNuoi
    }
    class HoSoSucKhoe {
        -String maSucKhoe
        -BigDecimal canNang
        -BigDecimal nhietDo
        -String tinhTrangVeRan
        -LocalDate tiemPhongDai
        -String ghiChuTheTrang
        -LocalDate ngayKiemTra
    }
    class DichVu {
        -String maDichVu
        -String tenDichVu
        -BigDecimal giaDichVu
        -int thoiLuongPhut
    }
    class LichHen {
        -String maLichHen
        -LocalDateTime ngayHen
        -String trangThaiLichHen
        -String ghiChu
        -String maHoaDon
    }
    class ChiTietLichHen {
        -LichHen lichHen
        -ThuCung thuCung
        -DichVu dichVu
        -NhanVien ktvChiDinh
    }
    class GoiSpaPass {
        -String maGoi
        -String tenGoi
        -int soBuoi
        -BigDecimal donGiaGoi
        -int thoiHanNgay
        -boolean trangThaiHoatDong
    }
    class TheSpaPass {
        -String maThe
        -String sdtKhachHang
        -String tenKhachHang
        -String tenGoi
        -int tongSoBuoi
        -int soBuoiDaDung
        -BigDecimal donGiaGoi
        -LocalDate ngayKichHoat
        -LocalDate ngayHetHan
        -String trangThai
        -String maHoaDonKichHoat
    }
    class PhongLuuTru {
        -String maPhong
        -String loaiPhong
        -long donGiaNgay
        -String trangThai
        -String tenThuCung
        -String giongLoai
        -String tenChu
        -String sdtChu
        -LocalDateTime thoiGianCheckIn
        -LocalDateTime duKienCheckOut
        -String ghiChuChamSoc
        -boolean daChoAnSang
        -boolean daChoAnToi
        -boolean daDiDaoVeSinh
        -long phiDichVuPhatSinh
    }

    KhachHang "1" --> "0..*" HoSoThuCung : dang ky
    ThuCung "1" --> "0..*" HoSoThuCung : dinh danh
    ThuCung "1" --> "0..*" HoSoSucKhoe : theo doi
    NhanVien "1" --> "0..*" HoSoSucKhoe : kiem tra
    KhachHang "1" --> "0..*" LichHen : dat lich
    NhanVien "0..1" --> "0..*" LichHen : tiep nhan
    HoaDon "0..1" -- "0..1" LichHen : thanh toan
    LichHen "1" *-- "1..*" ChiTietLichHen : chi tiet
    ThuCung "1" --> "0..*" ChiTietLichHen : su dung
    DichVu "1" --> "0..*" ChiTietLichHen : gom
    NhanVien "0..1" --> "0..*" ChiTietLichHen : ktv chi dinh
    HoaDon "0..1" -- "0..1" TheSpaPass : kich hoat
    PhongLuuTru "0..1" --> "0..*" ChiTietDonTamDichVu : giu cho hotel
```
> *Ghi chú bảng nhật ký SQL thuần:* `LichSuSuDungSpaPass(maSuDung)` (liên kết `TheSpaPass`, `HoaDon`, `NhanVien`) và `LichSuLuuTru(maLuuTru)` (liên kết `0..1` với `HoaDon`, tính `tongTien` khi checkout tại `PetHotelBus`) là các bảng nhật ký CSDL được truy vấn qua `TheSpaPassDAO` và `PhongLuuTruDAO`, không cần lớp Entity độc lập. `HotelCheckoutSnapshot` là DTO truyền/lưu snapshot checkout Pet Hotel qua `DonTam.hotelSnapshotsJson`.

### Cụm C: Kho hàng FEFO, Nhân sự, Phân ca & Giao ca
```mermaid
classDiagram
    class DanhMucHang {
        -String maDanhMuc
        -String tenDanhMuc
        -String moTa
    }
    class SanPham {
        -String maSanPham
        -String tenSanPham
        -String maVach
        -String donViCoSo
        -BigDecimal giaBanCoSo
        -String moTa
    }
    class DonViTinh {
        -String maDonVi
        -String tenDonVi
    }
    class QuyDoiDonVi {
        -String maQuyDoi
        -int tyLeQuyDoi
        -boolean laDonViCoSo
        -BigDecimal giaBan
    }
    class NhaCungCap {
        -String maNhaCungCap
        -String tenNhaCungCap
        -String diaChi
        -String soDienThoai
    }
    class LoHang {
        -String soLo
        -LocalDate ngaySanXuat
        -LocalDate hanSuDung
        -LocalDate ngayNhap
        -BigDecimal donGiaNhapCoSo
        -int soLuongNhap
        -int soLuongTon
    }
    class TaiKhoan {
        -String maTaiKhoan
        -String soDienThoai
        -String email
        -String matKhau
        -String vaiTro
        -boolean trangThaiHoatDong
        -int soLanDangNhapSai
        -LocalDateTime thoiGianKhoaTam
    }
    class NhanVien {
        -String maNhanVien
        -String hoTen
        -String chucVu
        -String soDienThoai
        -String email
    }
    class CaLamViec {
        -String maCa
        -String tenCa
        -LocalTime gioBatDau
        -LocalTime gioKetThuc
    }
    class BangPhanCong {
        -String maPhanCong
        -LocalDate ngayLamViec
        -String trangThaiCa
        -String ghiChu
    }
    class BangGiaoCa {
        -String maGiaoCa
        -BigDecimal tienDauCa
        -BigDecimal tienCuoiCaThucTe
        -BigDecimal tienThuTienMat
        -BigDecimal tienChuyenKhoan
        -BigDecimal tienHoanTra
        -String lyDoChenhLech
        -LocalDateTime gioBatDauCa
        -LocalDateTime gioKetThucThucTe
        -String trangThai
        -LocalDateTime thoiGianDuyet
    }

    DanhMucHang "1" --> "0..*" SanPham : phan loai
    SanPham "1" --> "1..*" QuyDoiDonVi : quy doi
    DonViTinh "1" --> "0..*" QuyDoiDonVi : don vi
    SanPham "1" --> "0..*" LoHang : nhap theo lo
    NhaCungCap "1" --> "0..*" LoHang : cung cap
    TaiKhoan "1" -- "1" NhanVien : xac thuc
    NhanVien "1" --> "0..*" BangPhanCong : phan ca
    CaLamViec "1" --> "0..*" BangPhanCong : ca truc
    NhanVien "1" --> "0..*" BangGiaoCa : lap
    NhanVien "0..1" --> "0..*" BangGiaoCa : duyet
    CaLamViec "1" --> "0..*" BangGiaoCa : theo ca
```

---

## 4. Mẹo Tra Cứu Nhanh Khi Bảo Vệ Trước Hội Đồng

- **Bản đồ mã nguồn & chỉ mục dòng lệnh:** Xem [`docs/CODEBASE_MAP.md`](CODEBASE_MAP.md) trước khi mở file `.java` lớn.
- **Tìm chỗ khởi tạo giao diện/dialog:** Mở file GUI tương ứng (tra ở Bảng Mục 2) — mỗi màn hình lớn trong `src/gui/` có phần **`MỤC LỤC CHỨC NĂNG`** ở đầu file.
- **Tìm chỗ tính tiền/nghiệp vụ:** Mở file `BUS` tương ứng (`BanHangBus`, `TaiChinhHoaDonBus`, `GiaoCaBus`, `SpaPassBus`, `DoiTraBus`, `KhoLoHangBus`, `ThuCungBus`, `PetHotelBus`, `ThongKeBus`) — toàn bộ công thức tính tiền tập trung tại `BUS`.
- **Tìm câu SQL CRUD:** Mở file `DAO` tương ứng (`HoaDonDAO`, `LoHangDAO`, `LichHenDAO`, `BangGiaoCaDAO`, `BaoCaoThongKeDAO`, `TaiKhoanDAO`...).
