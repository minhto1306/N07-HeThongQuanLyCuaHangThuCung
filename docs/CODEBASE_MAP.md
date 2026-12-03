# CODEBASE_MAP.md — N07 Pet Store Architecture & Symbol Index

> **FOR ALL AI AGENTS:** Read this map and `CHECKPOINT.json` BEFORE opening raw `.java` files.
> Use `StartLine-EndLine` targeted reads (`L<n>`) and run `python scripts/codebase_map.py --estimate <files>` before large reads.
> **Generated:** 2026-12-03T14:09:49 | **Files:** 101 Java (39,552 LOC, ~497,446 raw tokens) + 35 SQL tables.

## 1. Architectural Alerts (Auto-Detected)

- `src/bus/BanHangBus.java` (Minh To): LARGE-FILE (958 LOC - read by line range only)
- `src/dao/HoaDonDAO.java` (Minh To): LARGE-FILE (2183 LOC - read by line range only)
- `src/gui/BanGiaoCaPanel.java` (Le Anh Minh): LARGE-FILE (1225 LOC - read by line range only); 3-LAYER-VIOLATION (imports dao.*)
- `src/gui/BanHangPOSPanel.java` (Minh To): LARGE-FILE (4665 LOC - read by line range only)
- `src/gui/BaoCaoThongKeDialog.java` (Le Anh Minh): 3-LAYER-VIOLATION (imports dao.*)
- `src/gui/DoiTraHangPanel.java` (Minh To): LARGE-FILE (1084 LOC - read by line range only)
- `src/gui/HoaDonPreviewDialog.java` (Minh To): LARGE-FILE (895 LOC - read by line range only)
- `src/gui/KhoLoHangPanel.java` (TDat): LARGE-FILE (1130 LOC - read by line range only)
- `src/gui/LichPhanCaPanel.java` (Le Anh Minh): LARGE-FILE (1089 LOC - read by line range only)
- `src/gui/NhapSanPhamVaLoHangDialog.java` (TDat): LARGE-FILE (1106 LOC - read by line range only)
- `src/gui/PetHotelPanel.java` (Hong Ngoc): LARGE-FILE (1135 LOC - read by line range only)
- `src/gui/ThuCungDichVuPanel.java` (Hong Ngoc): LARGE-FILE (1092 LOC - read by line range only)
- `src/gui/TongQuanPanel.java` (Le Anh Minh): LARGE-FILE (1055 LOC - read by line range only); 3-LAYER-VIOLATION (imports dao.*)
- `src/gui/VietQRDialog.java` (Minh To): LARGE-FILE (1188 LOC - read by line range only)
- `src/utils/IconHelper.java` (Shared Kernel): LARGE-FILE (854 LOC - read by line range only)

## 2. SQL Schema Summary (`sql/HeThongQuanLyCuaHangThuCung.sql`)

| Table | Columns | Primary Key(s) | Foreign Keys |
| :--- | :---: | :--- | :--- |
| `TaiKhoan` | 8 | `maTaiKhoan, maLichHen, maThuCung, maDichVu` | - |
| `NhanVien` | 6 | `maNhanVien` | maTaiKhoan -> TaiKhoan |
| `CaLamViec` | 4 | `maCa` | - |
| `BangPhanCong` | 6 | `maPhanCong, maLichHen, maThuCung, maDichVu` | maNhanVien -> NhanVien; maCa -> CaLamViec |
| `BangGiaoCa` | 17 | `maGiaoCa, maLichHen, maThuCung, maDichVu` | maNhanVien -> NhanVien; maCa -> CaLamViec; maQuanLyDuyet -> NhanVien |
| `KhachHang` | 6 | `maKhachHang` | - |
| `ThuCung` | 5 | `maThuCung` | - |
| `HoSoThuCung` | 6 | `maHoSo` | maKhachHang -> KhachHang; maThuCung -> ThuCung |
| `HoSoSucKhoe` | 9 | `maSucKhoe` | maThuCung -> ThuCung; maNhanVienKiemTra -> NhanVien |
| `DichVu` | 4 | `maDichVu` | - |
| `LichHen` | 7 | `maLichHen, maThuCung, maDichVu, maHoaDon, maSanPham, maQuyDoi` | maKhachHang -> KhachHang; maNhanVienTiepNhan -> NhanVien |
| `ChiTietLichHen` | 4 | `maLichHen, maThuCung, maDichVu` | maLichHen -> LichHen; maThuCung -> ThuCung; maDichVu -> DichVu; maKtvChiDinh -> NhanVien |
| `DanhMucHang` | 3 | `maDanhMuc` | - |
| `SanPham` | 7 | `maSanPham, maHoaDon, maQuyDoi` | maDanhMuc -> DanhMucHang |
| `DonViTinh` | 2 | `maDonVi` | - |
| `QuyDoiDonVi` | 6 | `maQuyDoi` | maSanPham -> SanPham; maDonVi -> DonViTinh |
| `NhaCungCap` | 4 | `maNhaCungCap` | - |
| `LoHang` | 9 | `soLo` | maSanPham -> SanPham; maNhaCungCap -> NhaCungCap |
| `HoaDon` | 10 | `maHoaDon` | maKhachHang -> KhachHang; maNhanVien -> NhanVien |
| `ChiTietHoaDon_SanPham` | 5 | `maHoaDon, maSanPham, maQuyDoi, soLo` | maHoaDon -> HoaDon; maSanPham -> SanPham; maQuyDoi -> QuyDoiDonVi |
| `ChiTietXuatLo` | 5 | `maHoaDon, maSanPham, maQuyDoi, soLo, maDichVu, maThuCung` | maHoaDon, maSanPham, maQuyDoi -> ChiTietHoaDon_SanPham; soLo -> LoHang; maQuyDoi -> QuyDoiDonVi |
| `ChiTietHoaDon_DichVu` | 7 | `maHoaDon, maDichVu, maThuCung` | maHoaDon -> HoaDon; maDichVu -> DichVu; maThuCung -> ThuCung; maKtvThucHien -> NhanVien |
| `PhieuDoiTra` | 14 | `maPhieuDoiTra, maSanPham, maQuyDoi, soLo` | maHoaDonGoc -> HoaDon; maNhanVienTiepNhan -> NhanVien; maHoaDonDoi -> HoaDon |
| `ChiTietDoiTra` | 10 | `maPhieuDoiTra, maSanPham, maQuyDoi, soLo, soLoDongTra` | maPhieuDoiTra -> PhieuDoiTra; maSanPham -> SanPham; maQuyDoi -> QuyDoiDonVi; soLo -> LoHang |
| `PhanBoDoiTra` | 10 | `maPhieuDoiTra, maSanPham, maQuyDoi, soLoDongTra, soLo` | - |
| `PhongLuuTru` | 15 | `maPhong` | - |
| `TheSpaPass` | 11 | `maThe` | maHoaDonKichHoat -> HoaDon |
| `LichSuSuDungSpaPass` | 6 | `maSuDung` | maThe -> TheSpaPass; maHoaDon -> HoaDon; maNhanVien -> NhanVien |
| `LichSuLuuTru` | 13 | `maLuuTru` | maHoaDon -> HoaDon |
| `GoiSpaPass` | 6 | `maGoi` | - |
| `BangCapSo` | 3 | `loaiMa` | - |
| `GiaoDichThanhToan` | 12 | `maGiaoDich` | maHoaDon -> HoaDon; maNhanVien -> NhanVien |
| `DonTam` | 13 | `maDonTam` | maKhachHang -> KhachHang; maNhanVienTao -> NhanVien |
| `ChiTietDonTam_SanPham` | 6 | `maDonTam, maSanPham, maQuyDoi` | maDonTam -> DonTam; maSanPham -> SanPham; maQuyDoi -> QuyDoiDonVi |
| `ChiTietDonTam_DichVu` | 8 | `maDonTam, maDichVu, maThuCung` | maDonTam -> DonTam; maDichVu -> DichVu; maThuCung -> ThuCung; maKtvThucHien -> NhanVien; maLichHen -> LichHen; maPhongHotel -> PhongLuuTru |

## 3. Java Package & Public Method Map

### Package `src/entity/` (33 files)

- **`src/entity/BangGiaoCa.java`** (`167 LOC`, sha:`2be880a2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: BangGiaoCa()` | `L81: getMaGiaoCa()` | `L85: setMaGiaoCa(String maGiaoCa)` | `L89: getNhanVien()` | `L93: setNhanVien(NhanVien nhanVien)` | `L97: getCaLamViec()` | `L101: setCaLamViec(CaLamViec caLamViec)` | `L105: getTienDauCa()` | `L109: setTienDauCa(BigDecimal tienDauCa)` | `L113: getTienCuoiCaThucTe()` | `L117: setTienCuoiCaThucTe(BigDecimal tienCuoiCaThucTe)` | `L121: getTienThuTienMat()` (+18 more)
- **`src/entity/BangPhanCong.java`** (`90 LOC`, sha:`0bed40fc`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: BangPhanCong()` | `L18: BangPhanCong(String maPhanCong, NhanVien nhanVien, CaLamViec caLamViec, LocalDate ngayLamViec, String trangThaiCa)` | `L22: BangPhanCong(String maPhanCong, NhanVien nhanVien, CaLamViec caLamViec, LocalDate ngayLamViec, String trangThaiCa, String ghiChu)` | `L31: getMaPhanCong()` | `L35: setMaPhanCong(String maPhanCong)` | `L39: getNhanVien()` | `L43: setNhanVien(NhanVien nhanVien)` | `L47: getCaLamViec()` | `L51: setCaLamViec(CaLamViec caLamViec)` | `L55: getNgayLamViec()` | `L59: setNgayLamViec(LocalDate ngayLamViec)` | `L63: getTrangThaiCa()` (+4 more)
- **`src/entity/CaLamViec.java`** (`64 LOC`, sha:`fce9f628`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: CaLamViec()` | `L16: CaLamViec(String maCa, String tenCa, LocalTime gioBatDau, LocalTime gioKetThuc)` | `L23: getMaCa()` | `L27: setMaCa(String maCa)` | `L31: getTenCa()` | `L35: setTenCa(String tenCa)` | `L39: getGioBatDau()` | `L43: setGioBatDau(LocalTime gioBatDau)` | `L47: getGioKetThuc()` | `L51: setGioKetThuc(LocalTime gioKetThuc)` | `L56: toString()`
- **`src/entity/ChiTietDichVu.java`** (`89 LOC`, sha:`ab67ab02`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L15: ChiTietDichVu()` | `L31: getDichVu()` | `L36: setDichVu(DichVu dichVu)` | `L41: getThuCung()` | `L45: setThuCung(ThuCung thuCung)` | `L49: getKtvThucHien()` | `L53: setKtvThucHien(NhanVien ktvThucHien)` | `L57: getTienHoaHong()` | `L61: setTienHoaHong(BigDecimal tienHoaHong)` | `L68: getTenKhoanMuc()` | `L76: getLoaiChiTiet()` | `L81: toString()`
- **`src/entity/ChiTietDoiTra.java`** (`120 LOC`, sha:`eceb5717`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: ChiTietDoiTra()` | `L26: ChiTietDoiTra(PhieuDoiTra phieuDoiTra, SanPham sanPham, int soLuongDoiTra, BigDecimal tienHoanLai)` | `L42: getPhieuDoiTra()` | `L46: setPhieuDoiTra(PhieuDoiTra phieuDoiTra)` | `L50: getSanPham()` | `L54: setSanPham(SanPham sanPham)` | `L58: getQuyDoiDonVi()` | `L62: setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi)` | `L66: getSoLuongDoiTra()` | `L70: setSoLuongDoiTra(int soLuongDoiTra)` | `L74: getTienHoanLai()` | `L78: setTienHoanLai(BigDecimal tienHoanLai)` (+11 more)
- **`src/entity/ChiTietDonTamDichVu.java`** (`60 LOC`, sha:`83209a81`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L18: ChiTietDonTamDichVu()` | `L35: getDonTam()` | `L36: setDonTam(DonTam donTam)` | `L38: getDichVu()` | `L39: setDichVu(DichVu dichVu)` | `L41: getThuCung()` | `L42: setThuCung(ThuCung thuCung)` | `L44: getKtvThucHien()` | `L45: setKtvThucHien(NhanVien ktvThucHien)` | `L47: getSoLuong()` | `L48: setSoLuong(int soLuong)` | `L50: getDonGiaLucGiu()` (+5 more)
- **`src/entity/ChiTietDonTamSanPham.java`** (`51 LOC`, sha:`869cf9a4`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: ChiTietDonTamSanPham()` | `L32: getDonTam()` | `L33: setDonTam(DonTam donTam)` | `L35: getSanPham()` | `L36: setSanPham(SanPham sanPham)` | `L38: getQuyDoiDonVi()` | `L39: setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi)` | `L41: getSoLuong()` | `L42: setSoLuong(int soLuong)` | `L44: getDonGiaLucGiu()` | `L45: setDonGiaLucGiu(BigDecimal donGiaLucGiu)` | `L49: getSoLuongCoSoGiu()` (+1 more)
- **`src/entity/ChiTietHoaDon.java`** (`96 LOC`, sha:`dd7872ea`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: ChiTietHoaDon()` | `L30: ChiTietHoaDon(HoaDon hoaDon, int soLuong, BigDecimal donGiaLucBan)` | `L36: getHoaDon()` | `L40: setHoaDon(HoaDon hoaDon)` | `L44: getSoLuong()` | `L48: setSoLuong(int soLuong)` | `L52: getDonGiaLucBan()` | `L56: setDonGiaLucBan(BigDecimal donGiaLucBan)` | `L60: getSanPham()` | `L64: setSanPham(SanPham sanPham)` | `L69: getDichVu()` | `L73: setDichVu(DichVu dichVu)` (+2 more)
- **`src/entity/ChiTietLichHen.java`** (`62 LOC`, sha:`158700d7`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L12: ChiTietLichHen()` | `L14: ChiTietLichHen(LichHen lichHen, ThuCung thuCung, DichVu dichVu, NhanVien ktvChiDinh)` | `L21: getLichHen()` | `L25: setLichHen(LichHen lichHen)` | `L29: getThuCung()` | `L33: setThuCung(ThuCung thuCung)` | `L37: getDichVu()` | `L41: setDichVu(DichVu dichVu)` | `L45: getKtvChiDinh()` | `L49: setKtvChiDinh(NhanVien ktvChiDinh)` | `L54: toString()`
- **`src/entity/ChiTietXuatLo.java`** (`98 LOC`, sha:`c1f80aae`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: ChiTietXuatLo()` | `L31: getLoHang()` | `L35: setLoHang(LoHang loHang)` | `L42: getQuyDoiDonVi()` | `L46: setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi)` | `L54: setSoLuong(int soLuong)` | `L59: getSoLuongXuatCoSo()` | `L63: setSoLuongXuatCoSo(int soLuongXuatCoSo)` | `L74: getTenKhoanMuc()` | `L86: getLoaiChiTiet()` | `L91: toString()`
- **`src/entity/DanhMucHang.java`** (`50 LOC`, sha:`5ccbb870`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L11: DanhMucHang()` | `L13: DanhMucHang(String maDanhMuc, String tenDanhMuc, String moTa)` | `L19: getMaDanhMuc()` | `L23: setMaDanhMuc(String maDanhMuc)` | `L27: getTenDanhMuc()` | `L31: setTenDanhMuc(String tenDanhMuc)` | `L35: getMoTa()` | `L39: setMoTa(String moTa)` | `L44: toString()`
- **`src/entity/DichVu.java`** (`66 LOC`, sha:`57e96d75`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: DichVu()` | `L18: DichVu(String maDichVu, String tenDichVu, BigDecimal giaDichVu, int thoiLuongPhut)` | `L25: getMaDichVu()` | `L29: setMaDichVu(String maDichVu)` | `L33: getTenDichVu()` | `L37: setTenDichVu(String tenDichVu)` | `L41: getGiaDichVu()` | `L45: setGiaDichVu(BigDecimal giaDichVu)` | `L49: getThoiLuongPhut()` | `L53: setThoiLuongPhut(int thoiLuongPhut)` | `L58: toString()`
- **`src/entity/DoiTraTransferData.java`** (`213 LOC`, sha:`557b9418`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L32: MonTraLai()` | `L61: getMaSP()` | `L62: setMaSP(String maSP)` | `L64: getTenSP()` | `L65: setTenSP(String tenSP)` | `L67: getDvt()` | `L68: setDvt(String dvt)` | `L70: getSoLuong()` | `L71: setSoLuong(int soLuong)` | `L73: getDonGia()` | `L74: setDonGia(long donGia)` | `L76: getThanhTien()` (+54 more)
- **`src/entity/DonTam.java`** (`87 LOC`, sha:`0c79f11a`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L29: DonTam()` | `L39: getMaDonTam()` | `L40: setMaDonTam(String maDonTam)` | `L42: getKhachHang()` | `L43: setKhachHang(KhachHang khachHang)` | `L45: getSdtKhachHang()` | `L46: setSdtKhachHang(String sdtKhachHang)` | `L48: getTenKhachHang()` | `L49: setTenKhachHang(String tenKhachHang)` | `L51: getNhanVienTao()` | `L52: setNhanVienTao(NhanVien nhanVienTao)` | `L54: getNgayTao()` (+19 more)
- **`src/entity/DonViTinh.java`** (`40 LOC`, sha:`813643e2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L10: DonViTinh()` | `L12: DonViTinh(String maDonVi, String tenDonVi)` | `L17: getMaDonVi()` | `L21: setMaDonVi(String maDonVi)` | `L25: getTenDonVi()` | `L29: setTenDonVi(String tenDonVi)` | `L34: toString()`
- **`src/entity/GiaoDichThanhToan.java`** (`75 LOC`, sha:`6448d8ba`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L23: GiaoDichThanhToan()` | `L40: getMaGiaoDich()` | `L41: setMaGiaoDich(String maGiaoDich)` | `L43: getMaHoaDonDuKien()` | `L44: setMaHoaDonDuKien(String maHoaDonDuKien)` | `L46: getHoaDon()` | `L47: setHoaDon(HoaDon hoaDon)` | `L49: getKenhThanhToan()` | `L50: setKenhThanhToan(String kenhThanhToan)` | `L52: getSoTien()` | `L53: setSoTien(BigDecimal soTien)` | `L55: getMaThamChieuNganHang()` (+13 more)
- **`src/entity/GoiSpaPass.java`** (`87 LOC`, sha:`c02b1fc2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: GoiSpaPass()` | `L26: GoiSpaPass(String maGoi, String tenGoi, int soBuoi, BigDecimal donGiaGoi, int thoiHanNgay, boolean trangThaiHoatDong)` | `L35: getMaGoi()` | `L39: setMaGoi(String maGoi)` | `L43: getTenGoi()` | `L47: setTenGoi(String tenGoi)` | `L51: getSoBuoi()` | `L55: setSoBuoi(int soBuoi)` | `L59: getDonGiaGoi()` | `L63: setDonGiaGoi(BigDecimal donGiaGoi)` | `L67: getThoiHanNgay()` | `L71: setThoiHanNgay(int thoiHanNgay)` (+3 more)
- **`src/entity/HoaDon.java`** (`149 LOC`, sha:`c6ea7dbd`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: HoaDon()` | `L48: getMaHoaDon()` | `L52: setMaHoaDon(String maHoaDon)` | `L56: getKhachHang()` | `L60: setKhachHang(KhachHang khachHang)` | `L64: getNhanVien()` | `L68: setNhanVien(NhanVien nhanVien)` | `L72: getNgayLap()` | `L76: setNgayLap(LocalDateTime ngayLap)` | `L80: getThoiGianThanhToan()` | `L84: setThoiGianThanhToan(LocalDateTime thoiGianThanhToan)` | `L88: getGiamGia()` (+12 more)
- **`src/entity/HoSoSucKhoe.java`** (`120 LOC`, sha:`f000c581`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: HoSoSucKhoe()` | `L37: getMaSucKhoe()` | `L41: setMaSucKhoe(String maSucKhoe)` | `L45: getThuCung()` | `L49: setThuCung(ThuCung thuCung)` | `L53: getNhanVienKiemTra()` | `L57: setNhanVienKiemTra(NhanVien nhanVienKiemTra)` | `L61: getCanNang()` | `L65: setCanNang(BigDecimal canNang)` | `L69: getNhietDo()` | `L73: setNhietDo(BigDecimal nhietDo)` | `L77: getTinhTrangVeRan()` (+8 more)
- **`src/entity/HoSoThuCung.java`** (`87 LOC`, sha:`883f4e31`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: HoSoThuCung()` | `L20: HoSoThuCung(String maHoSo, KhachHang khachHang, ThuCung thuCung, String soMicrochip, LocalDate ngayDangKy, String trangThaiNuoi)` | `L29: getMaHoSo()` | `L33: setMaHoSo(String maHoSo)` | `L37: getKhachHang()` | `L41: setKhachHang(KhachHang khachHang)` | `L45: getThuCung()` | `L49: setThuCung(ThuCung thuCung)` | `L53: getSoMicrochip()` | `L57: setSoMicrochip(String soMicrochip)` | `L61: getNgayDangKy()` | `L65: setNgayDangKy(LocalDate ngayDangKy)` (+3 more)
- **`src/entity/HotelCheckoutSnapshot.java`** (`142 LOC`, sha:`043d1719`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L27: HotelCheckoutSnapshot()` | `L47: getMaPhong()` | `L51: setMaPhong(String maPhong)` | `L55: getLoaiPhong()` | `L59: setLoaiPhong(String loaiPhong)` | `L63: getTenThuCung()` | `L67: setTenThuCung(String tenThuCung)` | `L71: getTenChu()` | `L75: setTenChu(String tenChu)` | `L79: getSdtChu()` | `L83: setSdtChu(String sdtChu)` | `L87: getThoiGianCheckIn()` (+13 more)
- **`src/entity/KhachHang.java`** (`93 LOC`, sha:`20c984a9`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L13: KhachHang()` | `L20: KhachHang(String maKhachHang, String hoTen, String soDienThoai, int diemTichLuy)` | `L25: KhachHang(String maKhachHang, String hoTen, String soDienThoai, int diemTichLuy, String email, String diaChi)` | `L34: getMaKhachHang()` | `L38: setMaKhachHang(String maKhachHang)` | `L42: getHoTen()` | `L46: setHoTen(String hoTen)` | `L50: getSoDienThoai()` | `L54: setSoDienThoai(String soDienThoai)` | `L58: getDiemTichLuy()` | `L62: setDiemTichLuy(int diemTichLuy)` | `L66: getEmail()` (+4 more)
- **`src/entity/LichHen.java`** (`108 LOC`, sha:`f46e4e6e`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: LichHen()` | `L25: LichHen(String maLichHen, KhachHang khachHang, NhanVien nhanVienTiepNhan, LocalDateTime ngayHen, String trangThaiLichHen, String ghiChu)` | `L35: getMaLichHen()` | `L39: setMaLichHen(String maLichHen)` | `L43: getKhachHang()` | `L47: setKhachHang(KhachHang khachHang)` | `L51: getNhanVienTiepNhan()` | `L55: setNhanVienTiepNhan(NhanVien nhanVienTiepNhan)` | `L59: getNgayHen()` | `L63: setNgayHen(LocalDateTime ngayHen)` | `L67: getTrangThaiLichHen()` | `L71: setTrangThaiLichHen(String trangThaiLichHen)` (+7 more)
- **`src/entity/LoHang.java`** (`124 LOC`, sha:`50a6c65f`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: LoHang()` | `L40: getSoLo()` | `L44: setSoLo(String soLo)` | `L48: getSanPham()` | `L52: setSanPham(SanPham sanPham)` | `L56: getNhaCungCap()` | `L60: setNhaCungCap(NhaCungCap nhaCungCap)` | `L64: getNgaySanXuat()` | `L68: setNgaySanXuat(LocalDate ngaySanXuat)` | `L72: getHanSuDung()` | `L76: setHanSuDung(LocalDate hanSuDung)` | `L80: getDonGiaNhapCoSo()` (+8 more)
- **`src/entity/NhaCungCap.java`** (`61 LOC`, sha:`ca78f2a6`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L12: NhaCungCap()` | `L14: NhaCungCap(String maNhaCungCap, String tenNhaCungCap, String diaChi, String soDienThoai)` | `L21: getMaNhaCungCap()` | `L25: setMaNhaCungCap(String maNhaCungCap)` | `L29: getTenNhaCungCap()` | `L33: setTenNhaCungCap(String tenNhaCungCap)` | `L37: getDiaChi()` | `L41: setDiaChi(String diaChi)` | `L45: getSoDienThoai()` | `L49: setSoDienThoai(String soDienThoai)` | `L54: toString()`
- **`src/entity/NhanVien.java`** (`93 LOC`, sha:`1ca77941`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: NhanVien()` | `L22: NhanVien(String maNhanVien, String hoTen, String chucVu, String soDienThoai, String email, TaiKhoan taiKhoan)` | `L31: NhanVien(String maNhanVien, String hoTen, String chucVu, String soDienThoai, TaiKhoan taiKhoan)` | `L35: getMaNhanVien()` | `L39: setMaNhanVien(String maNhanVien)` | `L43: getHoTen()` | `L47: setHoTen(String hoTen)` | `L51: getChucVu()` | `L55: setChucVu(String chucVu)` | `L59: getSoDienThoai()` | `L63: setSoDienThoai(String soDienThoai)` | `L67: getEmail()` (+4 more)
- **`src/entity/PhieuDoiTra.java`** (`172 LOC`, sha:`b81b4f5d`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L27: PhieuDoiTra()` | `L51: getMaPhieuDoiTra()` | `L55: setMaPhieuDoiTra(String maPhieuDoiTra)` | `L59: getHoaDonGoc()` | `L63: setHoaDonGoc(HoaDon hoaDonGoc)` | `L67: getNhanVien()` | `L71: setNhanVien(NhanVien nhanVien)` | `L75: getNgayDoiTra()` | `L79: setNgayDoiTra(LocalDateTime ngayDoiTra)` | `L83: getLyDoDoiTra()` | `L87: setLyDoDoiTra(String lyDoDoiTra)` | `L91: getTongTienHoan()` (+18 more)
- **`src/entity/PhongLuuTru.java`** (`129 LOC`, sha:`9e374902`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L30: PhongLuuTru()` | `L46: PhongLuuTru(String maPhong, String loaiPhong, long donGiaNgay, String trangThai)` | `L56: getMaPhong()` | `L57: setMaPhong(String maPhong)` | `L63: getLoaiPhong()` | `L64: setLoaiPhong(String loaiPhong)` | `L66: getDonGiaNgay()` | `L67: setDonGiaNgay(long donGiaNgay)` | `L74: getTrangThai()` | `L75: setTrangThai(String trangThai)` | `L81: getTenThuCung()` | `L82: setTenThuCung(String tenThuCung)` (+21 more)
- **`src/entity/QuyDoiDonVi.java`** (`88 LOC`, sha:`f44dded5`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: QuyDoiDonVi()` | `L22: QuyDoiDonVi(String maQuyDoi, SanPham sanPham, DonViTinh donViTinh, int tyLeQuyDoi, boolean laDonViCoSo, BigDecimal giaBan)` | `L31: getMaQuyDoi()` | `L35: setMaQuyDoi(String maQuyDoi)` | `L39: getSanPham()` | `L43: setSanPham(SanPham sanPham)` | `L47: getDonViTinh()` | `L51: setDonViTinh(DonViTinh donViTinh)` | `L55: getTyLeQuyDoi()` | `L59: setTyLeQuyDoi(int tyLeQuyDoi)` | `L63: isLaDonViCoSo()` | `L67: setLaDonViCoSo(boolean laDonViCoSo)` (+3 more)
- **`src/entity/SanPham.java`** (`130 LOC`, sha:`9d8b40f2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: SanPham()` | `L30: SanPham(String maSanPham, DanhMucHang danhMucHang, String tenSanPham, String moTa)` | `L45: getMaSanPham()` | `L49: setMaSanPham(String maSanPham)` | `L53: getDanhMucHang()` | `L57: setDanhMucHang(DanhMucHang danhMucHang)` | `L61: getTenSanPham()` | `L65: setTenSanPham(String tenSanPham)` | `L69: getMaVach()` | `L73: setMaVach(String maVach)` | `L77: getDonViCoSo()` | `L81: setDonViCoSo(String donViCoSo)` (+9 more)
- **`src/entity/TaiKhoan.java`** (`125 LOC`, sha:`579b64c6`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L24: TaiKhoan()` | `L28: TaiKhoan(String maTaiKhoan, String soDienThoai, String email, String matKhau, String vaiTro, boolean trangThaiHoatDong)` | `L38: TaiKhoan(String maTaiKhoan, String matKhau, String vaiTro, boolean trangThaiHoatDong)` | `L42: getMaTaiKhoan()` | `L46: setMaTaiKhoan(String maTaiKhoan)` | `L50: getSoDienThoai()` | `L54: setSoDienThoai(String soDienThoai)` | `L58: getEmail()` | `L62: setEmail(String email)` | `L66: getMatKhau()` | `L70: setMatKhau(String matKhau)` | `L74: getVaiTro()` (+10 more)
- **`src/entity/TheSpaPass.java`** (`101 LOC`, sha:`7062aa70`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L28: TheSpaPass()` | `L51: getMaThe()` | `L52: setMaThe(String maThe)` | `L54: getSdtKhachHang()` | `L55: setSdtKhachHang(String sdtKhachHang)` | `L57: getTenKhachHang()` | `L58: setTenKhachHang(String tenKhachHang)` | `L60: getTenGoi()` | `L61: setTenGoi(String tenGoi)` | `L63: getTongSoBuoi()` | `L64: setTongSoBuoi(int tongSoBuoi)` | `L66: getSoBuoiDaDung()` (+14 more)
- **`src/entity/ThuCung.java`** (`74 LOC`, sha:`48b93be2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L15: ThuCung()` | `L17: ThuCung(String maThuCung, String tenThuCung, String giongLoai, LocalDate ngaySinh, String gioiTinh)` | `L25: getMaThuCung()` | `L29: setMaThuCung(String maThuCung)` | `L33: getTenThuCung()` | `L37: setTenThuCung(String tenThuCung)` | `L41: getGiongLoai()` | `L45: setGiongLoai(String giongLoai)` | `L49: getNgaySinh()` | `L53: setNgaySinh(LocalDate ngaySinh)` | `L57: getGioiTinh()` | `L61: setGioiTinh(String gioiTinh)` (+1 more)

### Package `src/dao/` (17 files)

- **`src/dao/BangGiaoCaDAO.java`** (`767 LOC`, sha:`6ed28175`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien, utils.DBConnection`
  - Public API: `L22: timMaCaDaGiao(String maNhanVien, String maCa, java.time.LocalDate ngay)` | `L30: moCaLamViec(BangGiaoCa giaoCa)` | `L34: insertBangGiaoCa(BangGiaoCa giaoCa)` | `L38: taoBienBanTheoLich(BangGiaoCa bienBan, PhanCaDAO.LichGiaoCa lichDaXem)` | `L118: updateBangGiaoCaToanDien(BangGiaoCa giaoCa)` | `L140: suaKiemDemChoDuyet(BangGiaoCa ca, String maNhanVien)` | `L153: timGiaoCaTrongNgay(String maNhanVien, LocalDate ngay, String maCa)` | `L160: timGiaoCaTheoLich(String maNV, String maCa, PhanCaDAO.LichGiaoCa lich)` | `L212: chotKetCa(BangGiaoCa giaoCa)` | `L236: getAllBangGiaoCa()` | `L282: getTienThucTeCaBanGiaoGanNhat()` | `L293: getCaBanGiaoGanNhat()` (+15 more)
- **`src/dao/BaoCaoThongKeDAO.java`** (`454 LOC`, sha:`3cb7183b`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `utils.DBConnection`
  - Public API: `L102: getDoanhThu(LocalDateTime tu, LocalDateTime den)` | `L170: getTopBanChay(LocalDateTime tu, LocalDateTime den)` | `L216: getHieuSuatNhanSu(LocalDateTime tu, LocalDateTime den)` | `L260: getKhachHang()` | `L276: getHotelSummary()` | `L299: getDoiTraSummary(LocalDateTime tu, LocalDateTime den)` | `L331: getLoHangFefo()` | `L356: getXuatNhapTon(LocalDateTime tu, LocalDateTime den)` | `L418: getTongQuanSanPhamTonKho()` | `L433: getDoanhThuPetHotel(LocalDateTime tu, LocalDateTime den)`
- **`src/dao/DichVuDAO.java`** (`103 LOC`, sha:`247e125b`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.DichVu, utils.DBConnection`
  - Public API: `L22: getAllDichVu()` | `L43: getDichVuById(String maDichVu)` | `L65: insertDichVu(DichVu dv)` | `L80: updateDichVu(DichVu dv)` | `L95: deleteDichVu(String maDichVu)`
- **`src/dao/GiaoDichThanhToanDAO.java`** (`101 LOC`, sha:`bcdd98a0`, owner:`Unassigned`, status:`verified`)
  - Imports: `bus.BanHangBus, entity.HoaDon, utils.DBConnection`
  - Public API: `L13: GiaoDich(String ma, long soTien, String trangThai, String maHoaDon, String noiDung)` | `L14: daCoTien()` | `L19: timTheoHoaDon(String maHoaDon)` | `L37: khoiTao(String maHoaDon, long soTien, String maNhanVien, String noiDung)` | `L52: xacNhan(String id, String thamChieu, boolean quaSePay)` | `L68: choDoiSoat(String id)`
- **`src/dao/GoiSpaPassDAO.java`** (`67 LOC`, sha:`96487dd2`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.GoiSpaPass, utils.DBConnection`
  - Public API: `L20: getAllGoiSpaPass()` | `L42: findByMaGoi(String maGoi)`
- **`src/dao/HoaDonDAO.java`** (`2183 LOC`, sha:`db77c400`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (2183 LOC - read by line range only))
  - Imports: `entity.*, utils.DBConnection`
  - Public API: `L33: thanhToanHoaDon(HoaDon hoaDon)` | `L38: thanhToanHoaDonKemDoiTra(HoaDon hoaDon, PhieuDoiTra phieuDoiTra)` | `L202: hoaDonGocCoThanhVien(String maHoaDon)` | `L395: kiemTraSchemaThanhToan()` | `L798: getAllHoaDon()` | `L863: findById(String maHoaDon)` | `L887: getChiTietByHoaDon(String maHoaDon)` | `L932: getChiTietXuatLoByHoaDon(String maHoaDon)` | `L1053: getTongSoLuongGiuChoTheoSanPham(Connection conn, String maSanPham, String excludeMaDonTam)` | `L1079: layTongSoLuongGiuChoTheoSanPham(String maSanPham, String excludeMaDonTam)` | `L1085: layMapTonKhaDungThucTe(String excludeMaDonTam)` | `L1131: layTonCoSoKhaDung(String maSanPham, String excludeMaDonTam)` (+11 more)
- **`src/dao/KhachHangDAO.java`** (`175 LOC`, sha:`2dbe829e`, owner:`Minh To`, status:`pending`)
  - Imports: `entity.KhachHang, utils.DBConnection`
  - Public API: `L29: getAllKhachHang()` | `L50: findBySoDienThoai(String soDienThoai)` | `L56: findBySoDienThoai(Connection conn, String soDienThoai)` | `L77: findByMaKhachHang(String maKhachHang)` | `L83: findByMaKhachHang(Connection conn, String maKhachHang)` | `L104: insert(KhachHang kh)` | `L130: update(KhachHang kh)` | `L156: delete(String maKhachHang)` | `L166: capNhatDiemTichLuy(String maKhachHang, int diemThayDoi)`
- **`src/dao/LichHenDAO.java`** (`623 LOC`, sha:`8f0387a1`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.*, utils.DBConnection, utils.TrangThaiCuocHen`
  - Public API: `L44: chuanHoaTrangThai(String raw)` | `L62: namTrongKhungGioLamViec(LocalDateTime start, int thoiLuongPhut)` | `L78: getAllLichHen()` | `L92: getById(String maLichHen)` | `L176: kiemTraTrungLich(String maKtv, LocalDateTime ngayHen, int thoiLuongPhut)` | `L189: kiemTraTrungLichThuCung(String maThuCung, LocalDateTime ngayHen, int thoiLuongPhut)` | `L294: insertLichHen(LichHen lh)` | `L449: capNhatTrangThai(String maLichHen, String trangThaiMoi)` | `L482: ganHoaDon(String maLichHen, String maHoaDon)` | `L488: ganHoaDon(Connection conn, String maLichHen, String maHoaDon)` | `L506: capNhatKtvChiDinh(String maLichHen, String maThuCung, String maDichVu, String maKtv)` | `L589: deleteLichHen(String maLichHen)`
- **`src/dao/LoHangDAO.java`** (`386 LOC`, sha:`02fe6ba2`, owner:`TDat`, status:`pending`)
  - Imports: `entity.LoHang, entity.NhaCungCap, entity.SanPham, utils.DBConnection`
  - Public API: `L21: getAllLoHang()` | `L28: layDanhSachLoKhaDungTheoSanPham(String maSanPham)` | `L50: getAllLoHang(int limit)` | `L74: getLoHangBySoLo(String soLo)` | `L97: getLoHangFEFOBySanPham(String maSanPham)` | `L123: insertLoHang(LoHang lh)` | `L155: updateLoHang(LoHang lh)` | `L175: deleteLoHang(String soLo)` | `L187: truTonKho(String soLo, int soLuongXuat)` | `L207: congTonKho(String soLo, int soLuongCong)` | `L226: capNhatSoLuongTon(String soLo, int soLuongMoi)` | `L245: layDanhSachCanDate(int soNgayCanhBao)` (+5 more)
- **`src/dao/NhanVienDAO.java`** (`311 LOC`, sha:`acd0c7f9`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.NhanVien, entity.TaiKhoan, utils.DBConnection, utils.MaTuSinhHelper`
  - Public API: `L33: findBySoDienThoai(String soDienThoai)` | `L51: findByTenDangNhap(String tenDangNhap)` | `L62: findByMaNhanVien(String maNhanVien)` | `L79: getAllNhanVien()` | `L96: insertNhanVien(NhanVien nv, String matKhauHash, String vaiTro)` | `L161: updateNhanVien(NhanVien nv)` | `L204: deleteNhanVien(String maNhanVien)` | `L241: updateVaiTro(String maNVHoacSdt, String vaiTroMoi)` | `L255: resetMatKhau(String maNVHoacSdt, String matKhauMoiHash)` | `L269: toggleTrangThai(String maNVHoacSdt, boolean trangThaiMoi)`
- **`src/dao/NhapKhoDAO.java`** (`169 LOC`, sha:`515db562`, owner:`TDat`, status:`pending`)
  - Imports: `entity.LoHang, entity.QuyDoiDonVi, entity.SanPham, utils.DBConnection`
  - Public API: `L20: nhapSanPhamVaLoHang(SanPham sp, QuyDoiDonVi qd, LoHang lo)`
- **`src/dao/PhanCaDAO.java`** (`308 LOC`, sha:`1cc6379a`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, entity.TaiKhoan, utils.DBConnection`
  - Public API: `L21: getAllCaLamViec()` | `L46: getAllPhanCong()` | `L98: LichGiaoCa(Integer maPhanCong, LocalDate ngayLamViec, LocalDateTime batDau, LocalDateTime ketThuc)` | `L99: daPhanCong()` | `L109: docLichGiaoCa(String maNV, String maCa, LocalDateTime mocChot)` | `L146: insertPhanCong(BangPhanCong pc)` | `L252: updateCaPhanCong(String maPhanCong, String maCaMoi)` | `L290: updateGhiChu(String maPhanCong, String ghiChuMoi)` | `L300: deletePhanCong(String maPhanCong)`
- **`src/dao/PhongLuuTruDAO.java`** (`178 LOC`, sha:`5a4cd455`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.PhongLuuTru, utils.DBConnection`
  - Public API: `L15: getAllPhong()` | `L47: updatePhong(PhongLuuTru p)` | `L94: capNhatThongTinLuuTru(PhongLuuTru p)`
- **`src/dao/SanPhamDAO.java`** (`512 LOC`, sha:`bac05e8b`, owner:`TDat`, status:`pending`)
  - Imports: `entity.*, utils.DBConnection`
  - Public API: `L52: getAllSanPham()` | `L59: getAllSanPham(int limit)` | `L79: layDanhSachSanPhamVaQuyDoi(int limit)` | `L135: getSanPhamById(String maSanPham)` | `L154: findByMaVachHoacMaSP(String keyword)` | `L179: findMaSanPhamByMaVach(String maVach)` | `L199: insertSanPham(SanPham sp)` | `L228: updateSanPham(SanPham sp)` | `L250: deleteSanPham(String maSanPham)` | `L289: getQuyDoiBySanPham(String maSanPham)` | `L320: getQuyDoiById(String maQuyDoi)` | `L352: insertQuyDoi(QuyDoiDonVi qd)` (+8 more)
- **`src/dao/TaiKhoanDAO.java`** (`284 LOC`, sha:`be221bd1`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.TaiKhoan, utils.DBConnection`
  - Public API: `L24: findByMaTaiKhoan(String maTaiKhoan)` | `L41: findBySoDienThoai(String soDienThoai)` | `L58: findBySoDienThoaiVaEmail(String soDienThoai, String email)` | `L76: findByTenDangNhap(String tenDangNhap)` | `L90: kiemTraDangNhap(String soDienThoai, String matKhauHash)` | `L108: laySoGiayKhoaConLai(String maTaiKhoan)` | `L128: ghiNhanDangNhapSai(String maTaiKhoan, int maxAttempts, int lockMinutes)` | `L158: resetDangNhapSai(String maTaiKhoan)` | `L170: doiMatKhau(String maTaiKhoan, String matKhauMoiHash)` | `L183: doiMatKhauTheoSoDienThoai(String soDienThoai, String matKhauMoiHash)` | `L196: toggleTrangThai(String maTaiKhoan, boolean trangThaiMoi)` | `L212: updateVaiTro(String maTaiKhoan, String vaiTroMoi)` (+3 more)
- **`src/dao/TheSpaPassDAO.java`** (`197 LOC`, sha:`184ce96c`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.TheSpaPass, utils.DBConnection`
  - Public API: `L40: getAllTheSpaPass()` | `L53: getTheSpaPassBySdt(String sdt)` | `L70: findByMaThe(String maThe)` | `L85: insertTheSpaPass(TheSpaPass the)` | `L152: updateTheSpaPass(TheSpaPass the)` | `L165: suDungMotBuoi(String maThe, String maHoaDon, String maNhanVien, String ghiChu)`
- **`src/dao/ThuCungDAO.java`** (`423 LOC`, sha:`6d90ef6a`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.HoSoSucKhoe, entity.HoSoThuCung, entity.KhachHang, entity.NhanVien, entity.ThuCung, utils.DBConnection`
  - Public API: `L26: getAllHoSoThuCung()` | `L30: getAllHoSoThuCung(int limit)` | `L52: timKiemHoSoThuCung(String keyword, int limit)` | `L81: getHoSoThuCungByMaThuCung(String maThuCung)` | `L143: getThuCungByKhachHang(String maKhachHang)` | `L172: getThuCungById(String maThuCung)` | `L197: insertThuCung(ThuCung tc, String maKhachHang, String soMicrochip)` | `L246: updateThuCung(ThuCung tc)` | `L262: deleteThuCung(String maThuCung)` | `L294: getAllHoSoSucKhoe()` | `L298: getAllHoSoSucKhoe(int limit)` | `L347: insertHoSoSucKhoe(HoSoSucKhoe sk)` (+3 more)

### Package `src/bus/` (13 files)

- **`src/bus/BanHangBus.java`** (`958 LOC`, sha:`481304b3`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (958 LOC - read by line range only))
  - Imports: `dao.HoaDonDAO, dao.KhachHangDAO, dao.LoHangDAO, entity.ChiTietDichVu, entity.ChiTietHoaDon, entity.ChiTietXuatLo, entity.DichVu, entity.DonTam, entity.HoaDon, entity.HotelCheckoutSnapshot` ...
  - Public API: `L43: getCachedKhachHang()` | `L66: dongBoKhachHangTuDatabase()` | `L70: dongBoKhachHangTuDatabase(boolean force)` | `L83: BanHangBus()` | `L91: getLastErrorMessage()` | `L95: kiemTraSchemaThanhToan()` | `L104: khoiTaoHoaDonMoi(String maHoaDon, NhanVien nhanVien)` | `L118: getHoaDonHienTai()` | `L142: CatalogItem()` | `L182: layDanhSachMatHangCatalog()` | `L269: timCacDonViTheoMaVachHoacMaSP(String maInput)` | `L287: layTonCoSoKhaDung(String maSanPham)` (+29 more)
- **`src/bus/DangNhapBus.java`** (`274 LOC`, sha:`3c41c073`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.NhanVienDAO, dao.TaiKhoanDAO, entity.NhanVien, entity.TaiKhoan, utils.PasswordHasher`
  - Public API: `L25: DangNhapBus()` | `L38: KetQuaDangNhap(boolean thanhCong, String thongDiep, NhanVien nhanVien)` | `L44: isThanhCong()` | `L48: getThongDiep()` | `L52: getNhanVien()` | `L60: chuanHoaSoDienThoai(String sdt)` | `L73: xuLyDangNhap(String soDienThoaiHoacMa, String matKhau)` | `L167: xacThucQuenMatKhau(String soDienThoai, String email)` | `L192: sinhMaOTP()` | `L200: datLaiMatKhau(String soDienThoai, String matKhauMoi)` | `L217: doiMatKhau(String maHoacSdt, String matKhauCu, String matKhauMoi)` | `L255: getCurrentUser()` (+2 more)
- **`src/bus/DoiTraBus.java`** (`160 LOC`, sha:`8dac86f2`, owner:`Minh To`, status:`pending`)
  - Imports: `dao.HoaDonDAO, entity.PhieuDoiTra`
  - Public API: `L19: DoiTraBus()` | `L35: layDaTraTheoQuyCach(String maHoaDon)` | `L39: khoaDongTra(String maSP, String maQuyDoi)` | `L43: khongDuDieuKienNhapKho(String lyDo)` | `L47: layMapSoLuongDaTra(String maHoaDon)` | `L57: luuPhieuDoiTra(PhieuDoiTra pdt, String sdtKhachHang, int diemKhauTru)` | `L136: luuPhieuDoiTra(PhieuDoiTra pdt)` | `L140: hoaDonGocCoThanhVien(String maHoaDon)`
- **`src/bus/GiaoCaBus.java`** (`377 LOC`, sha:`f5e64447`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `dao.BangGiaoCaDAO, dao.PhanCaDAO, entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien, utils.MaTuSinhHelper, utils.UserSession`
  - Public API: `L27: GiaoCaBus()` | `L34: layCaBanGiaoGanNhat()` | `L46: tinhDoanhThuTienMatTuThoiDiem(LocalDateTime mocThoiGian)` | `L58: tinhDoanhThuChuyenKhoanTuThoiDiem(LocalDateTime mocThoiGian)` | `L70: tinhTongTienHoanTraTuThoiDiem(LocalDateTime mocThoiGian)` | `L84: tinhHoanTraTrongCa(LocalDateTime batDau, LocalDateTime ketThuc, String maNhanVien)` | `L88: TrangThaiGiaoCa(BangGiaoCa ganNhat, List<BangGiaoCa> lichSu, BangGiaoCa bienBanHienTai)` | `L94: docTrangThaiGiaoCa(String maNV, String maCa, PhanCaDAO.LichGiaoCa lich)` | `L104: layToanBoLichSuGiaoCa()` | `L116: phatSinhMaGiaoCa()` | `L120: taoBienBanChoDuyet(BangGiaoCa bienBan, PhanCaDAO.LichGiaoCa lichDaXem)` | `L137: chotBienBanDangMo(BangGiaoCa bienBan)` (+15 more)
- **`src/bus/KhachHangBus.java`** (`50 LOC`, sha:`b05ba299`, owner:`Minh To`, status:`pending`)
  - Imports: `dao.KhachHangDAO, entity.KhachHang`
  - Public API: `L16: KhachHangBus()` | `L23: timKhachHangTheoSoDienThoai(String soDienThoai)` | `L36: layEmailKhachHang(String soDienThoai)` | `L47: luuHoacCapNhatKhachHang(String sdt, String hoTen, int diemMoi)`
- **`src/bus/KhoLoHangBus.java`** (`406 LOC`, sha:`4d431d75`, owner:`TDat`, status:`pending`)
  - Imports: `dao.LoHangDAO, dao.NhapKhoDAO, dao.SanPhamDAO, entity.DanhMucHang, entity.DonViTinh, entity.LoHang, entity.NhaCungCap, entity.QuyDoiDonVi, entity.SanPham`
  - Public API: `L31: KhoLoHangBus()` | `L40: layDanhSachSanPham()` | `L44: layDanhSachSanPham(int limit)` | `L56: layDanhSachSanPhamVaQuyDoi(int limit)` | `L65: layDanhSachDanhMuc()` | `L74: layDanhSachDonViTinh()` | `L83: layDanhSachNhaCungCap()` | `L95: layQuyDoiBySanPham(String maSP)` | `L107: laySanPhamById(String maSP)` | `L119: themSanPham(SanPham sp)` | `L134: findMaSanPhamByMaVach(String maVach)` | `L149: kiemTraMaVachTonTai(String maVach)` (+14 more)
- **`src/bus/NhanVienBus.java`** (`146 LOC`, sha:`875401b4`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.NhanVienDAO, entity.NhanVien, entity.TaiKhoan, utils.MaTuSinhHelper, utils.PasswordHasher`
  - Public API: `L22: NhanVienBus()` | `L29: layDanhSachNhanVien()` | `L67: doiVaiTro(String maNVHoacSdt, String vaiTroMoi)` | `L82: resetMatKhau(String maNVHoacSdt, String matKhauMoi)` | `L99: toggleTrangThai(String maNVHoacSdt)` | `L132: layDanhSachKtvHoatDong()`
- **`src/bus/PetHotelBus.java`** (`99 LOC`, sha:`9c60b6d4`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `dao.PhongLuuTruDAO, entity.PhongLuuTru`
  - Public API: `L18: PetHotelBus()` | `L25: layDanhSachPhong()` | `L37: capNhatPhong(PhongLuuTru phong)` | `L50: capNhatThongTinLuuTru(PhongLuuTru phong)` | `L63: luuLichSuLuuTru(PhongLuuTru p, long soNgay, long tongTien)` | `L77: hoanTatCheckOutDaThanhToan(PhongLuuTru p, long soNgay, long tongTien, String maHoaDon)` | `L90: demSoPhongDangLuuTru()`
- **`src/bus/PhanCaBus.java`** (`345 LOC`, sha:`ae5a30e8`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, utils.UserSession`
  - Public API: `L26: PhanCaBus()` | `L46: dongBoPhanCongTuDatabase()` | `L118: layDanhSachCaLamViec()` | `L122: timCaTheoMa(String maCa)` | `L129: layPhanCongTrongTuan(LocalDate monday)` | `L140: layPhanCongTheoNhanVien(String maNV, LocalDate monday)` | `L153: timPhanCong(String maNV, LocalDate ngay)` | `L164: timPhanCong(String maNV, LocalDate ngay, String maCa)` | `L177: layPhanCongTheoNhanVienVaNgay(String maNV, LocalDate ngay)` | `L190: laHaiCaLienTiep(CaLamViec caA, CaLamViec caB)` | `L205: xepCaLamViec(NhanVien nv, CaLamViec ca, LocalDate ngay, String ghiChu)` | `L253: layPhanCongTheoCaVaNgay(String maCa, LocalDate ngay)` (+5 more)
- **`src/bus/SpaPassBus.java`** (`239 LOC`, sha:`390782ee`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `dao.TheSpaPassDAO, entity.TheSpaPass`
  - Public API: `L20: getLastError()` | `L28: dongBoDuLieuTuDatabase()` | `L47: timTheKhaDung(String sdt)` | `L69: suDungMotBuoi(String sdt)` | `L74: suDungMotBuoi(String maTheOrSdt, String maHD, String ghiChu)` | `L97: kichHoatTheMoi(String sdt, String tenKhach, String tenGoi, int soBuoi, long donGia)` | `L106: kichHoatTheMoi(String sdt, String tenKhach, String tenGoi, int soBuoi, long donGia, String maHoaDonKichHoat)` | `L163: layTatCaThe()` | `L167: timTheTheoMa(String maThe)` | `L177: napThemBuoiChoThe(String maThe, int soBuoi, int soNgayGiaHan)` | `L212: tinhSoBuoiConLai(TheSpaPass the)` | `L219: capNhatTrangThai(TheSpaPass the)` (+2 more)
- **`src/bus/TaiChinhHoaDonBus.java`** (`102 LOC`, sha:`25741654`, owner:`Minh To`, status:`pending`)
  - Public API: `L37: getTongTienHang()` | `L38: getGiamGia()` | `L39: getTienDoiDiem()` | `L40: getTienBuTruDoiTra()` | `L41: getTienPhaiThanhToan()` | `L42: getTienHoanDoiTra()` | `L84: chuanHoaPhuongThucHoan(String phuongThuc, boolean coTienHoan)`
- **`src/bus/ThongKeBus.java`** (`241 LOC`, sha:`f33614cb`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `dao.BaoCaoThongKeDAO, dao.BaoCaoThongKeDAO.*, dao.HoaDonDAO`
  - Public API: `L22: ThongKeBus()` | `L26: choHopThoaiBaoCao()` | `L41: layBaoCaoDoanhThu(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L50: layBaoCaoDoanhThu(LocalDate tuNgay, LocalDate denNgay)` | `L54: layTopBanChay(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L63: layTopBanChay(LocalDate tuNgay, LocalDate denNgay)` | `L67: layHieuSuatNhanSu(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L76: layHieuSuatNhanSu(LocalDate tuNgay, LocalDate denNgay)` | `L80: layThongKeKhachHang()` | `L89: layHotelSummary()` | `L98: layDoiTraSummary(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L107: layDoiTraSummary(LocalDate tuNgay, LocalDate denNgay)` (+11 more)
- **`src/bus/ThuCungBus.java`** (`375 LOC`, sha:`e48ff556`, owner:`Hong Ngoc`, status:`verified`)
  - Imports: `dao.DichVuDAO, dao.LichHenDAO, dao.ThuCungDAO, entity.*, utils.TrangThaiCuocHen`
  - Public API: `L29: ThuCungBus()` | `L34: getLastError()` | `L39: layDanhSachHoSoThuCung()` | `L43: layDanhSachHoSoThuCung(int limit)` | `L53: timKiemHoSoThuCung(String keyword)` | `L65: layHoSoTheoMaThuCung(String maThuCung)` | `L77: timHoSoTheoSoDienThoai(String soDienThoai)` | `L103: themThuCung(ThuCung tc, String maKhachHang, String soMicrochip)` | `L123: themThuCungTheoSdtChu(ThuCung tc, String tenChu, String sdtChu, String soMicrochip)` | `L146: layDanhSachHoSoSucKhoe()` | `L150: layDanhSachHoSoSucKhoe(int limit)` | `L161: themHoSoSucKhoe(HoSoSucKhoe sk)` (+6 more)

### Package `src/gui/` (24 files)

- **`src/gui/BanGiaoCaPanel.java`** (`1225 LOC`, sha:`a13051d6`, owner:`Le Anh Minh`, status:`verified` | **FLAGS:** LARGE-FILE (1225 LOC - read by line range only), 3-LAYER-VIOLATION (imports dao.*))
  - Imports: `bus.DangNhapBus, bus.GiaoCaBus, dao.PhanCaDAO.LichGiaoCa, entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien, entity.TaiKhoan, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L85: BanGiaoCaPanel()` | `L389: isCellEditable(int row, int col)` | `L425: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L483: lamMoiDuLieuCaHienTai()` | `L660: dongBoLichSuGiaoCaTuDatabase()` | `L707: thucHienGiaoCa()`
- **`src/gui/BanHangPOSPanel.java`** (`4665 LOC`, sha:`62af4dbb`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (4665 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.SpaPassBus, entity.DoiTraTransferData, entity.KhachHang, entity.TheSpaPass, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Sub-Tabs: `L870: 📦 Hàng Hóa Bán Lẻ` | `L871: ✂️ Dịch Vụ Spa & Chăm Sóc`
  - Public API: `L152: dongBoLichSuHoaDonTuDatabase()` | `L231: layDanhSachHoaDonDaThanhToan()` | `L236: laHoaDonHomNay(HoaDonDaThanhToan hd)` | `L243: coSanPhamBanLe(HoaDonDaThanhToan hd)` | `L254: coDichVuSpa(HoaDonDaThanhToan hd)` | `L265: laHoaDonHopLe(HoaDonDaThanhToan hd)` | `L275: tinhTongDoanhThuHomNay()` | `L286: demTongSoHoaDonHomNay()` | `L296: demSoDonBanLeHomNay()` | `L308: demSoDonDichVuHomNay()` | `L327: tinhDoanhThuDichVuSpaHomNay()` | `L343: tinhDoanhThuHangHoaHomNay()` (+62 more)
- **`src/gui/BaoCaoThongKeDialog.java`** (`419 LOC`, sha:`7d84734c`, owner:`Le Anh Minh`, status:`verified` | **FLAGS:** 3-LAYER-VIOLATION (imports dao.*))
  - Imports: `bus.ThongKeBus, dao.BaoCaoThongKeDAO.DoanhThuRow, dao.BaoCaoThongKeDAO.DoiTraSummary, dao.BaoCaoThongKeDAO.HieuSuatNhanSuRow, dao.BaoCaoThongKeDAO.HotelSummaryRow, dao.BaoCaoThongKeDAO.KhachHangRow, dao.BaoCaoThongKeDAO.LoHangFefoRow, dao.BaoCaoThongKeDAO.TopBanChayRow, dao.BaoCaoThongKeDAO.XuatNhapTonRow, utils.IconHelper` ...
  - Sub-Tabs: `L143: Doanh thu & Lợi nhuận` | `L145: Top Bán chạy` | `L147: Hiệu suất KTV & Nhân sự` | `L149: Khách VIP & Điểm` | `L151: Pet Hotel & Đổi trả` | `L154: Cảnh báo FEFO` | `L156: Xuất - Nhập - Tồn` | `L159: Không có quyền` | `L192: Đang tải dữ liệu...`
  - Public API: `L57: BaoCaoThongKeDialog(Frame parent, int defaultTabIndex)` | `L64: moHopThoaiBaoCao(Component parentComp, int tabIndex)` | `L213: dispose()`
- **`src/gui/BarChartPanel.java`** (`296 LOC`, sha:`32cd10b2`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.ThongKeBus, utils.IconHelper, utils.ThemeColors`
  - Public API: `L36: DayData(String dayLabel, String dateLabel, long revenue, int orders)` | `L48: BarChartPanel()` | `L80: napDuLieuThucTe()` | `L114: capNhatDoanhThuHomNay(long doanhThuHomNay, int soDonHomNay)` | `L138: ChartCanvas()` | `L146: mouseMoved(MouseEvent e)`
- **`src/gui/ChonDichVuDialog.java`** (`251 LOC`, sha:`00b3b281`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.NhanVienBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors`
  - Public API: `L48: ChonDichVuDialog(Frame parent, String maDichVu, String tenDichVu, long giaCoBan, String thoiLuong, OnDichVuSelectedListener listener)`
- **`src/gui/ChonDonViTinhDialog.java`** (`315 LOC`, sha:`bd662d4d`, owner:`Unassigned`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L95: getSelectedOption()` | `L144: isCellEditable(int row, int column)` | `L252: mouseClicked(MouseEvent e)` | `L264: actionPerformed(java.awt.event.ActionEvent e)`
- **`src/gui/DatLichHenDialog.java`** (`793 LOC`, sha:`1644f5ec`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.ThuCungBus, entity.*, utils.IconHelper, utils.ThemeColors`
  - Public API: `L61: DatLichHenDialog(Frame parent, ThuCungBus controller, Runnable onSuccessCallback)` | `L790: isConfirmed()`
- **`src/gui/DoiTraHangPanel.java`** (`1084 LOC`, sha:`18d0fe72`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (1084 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.DoiTraBus, entity.DoiTraTransferData, entity.KhachHang, utils.IconHelper, utils.ThemeColors`
  - Public API: `L75: DoiTraHangPanel()` | `L244: getColumnClass(int columnIndex)` | `L251: isCellEditable(int row, int column)` | `L491: lamMoiGiaoDien()` | `L525: isCellEditable(int r, int c)` | `L724: thucHienXacNhanDoiTra()`
- **`src/gui/DonutChartPanel.java`** (`323 LOC`, sha:`29c38f85`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L31: SliceData(String name, double percentage, long revenue, Color color)` | `L45: DonutChartPanel()` | `L96: capNhatCoCauDoanhThu(long dtSpa, long dtHangHoa, long dtKhac, int dichVuXong, int tongDichVu)` | `L229: DonutCanvas()`
- **`src/gui/EmailPreviewDialog.java`** (`206 LOC`, sha:`b5c22441`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.EmailThongBaoHelper, utils.IconHelper, utils.ThemeColors`
  - Public API: `L24: EmailPreviewDialog(Window owner, String toEmail, String tieuDe, String htmlContent)` | `L203: isDaGuiThanhCong()`
- **`src/gui/HoaDonPreviewDialog.java`** (`895 LOC`, sha:`a4e53e98`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (895 LOC - read by line range only))
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L161: isCellEditable(int r, int c)` | `L429: print(Graphics graphics, PageFormat pageFormat, int pageIndex)` | `L634: draw(Graphics2D g2, int x, int y, int width)` | `L650: draw(Graphics2D g2, int x, int y, int width)` | `L665: draw(Graphics2D g2, int x, int y, int width)` | `L680: draw(Graphics2D g2, int x, int y, int width)` | `L703: draw(Graphics2D g2, int x, int y, int width)`
- **`src/gui/KhoLoHangPanel.java`** (`1130 LOC`, sha:`067e5bff`, owner:`TDat`, status:`pending` | **FLAGS:** LARGE-FILE (1130 LOC - read by line range only))
  - Imports: `utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Sub-Tabs: `L241: Sản phẩm & Đơn vị tính Quy đổi` | `L243: Quản lý Lô hàng & Hạn sử dụng (FEFO)` | `L245: Điểm Tái Đặt Hàng (ROP) & Đề Xuất Nhập Kho`
  - Public API: `L56: LoHangRecord(String soLo, String maSP, String tenSP, String nhaCungCap, String ngaySX, String hanSD, String giaNhap, int soLuongNhap, int soLuongTon, String donVi, String trangThaiFEFO)` | `L60: LoHangRecord(String soLo, String maSP, String tenSP, String nhaCungCap, String ngaySX, String hanSD, String ngayNhap, String giaNhap, int soLuongNhap, int soLuongTon, String donVi, String trangThaiFEFO)` | `L127: layDanhSachLoHangFEFO()` | `L132: demSoLoCanhBaoFEFO()` | `L136: dongBoLoHangTuDatabase()` | `L146: truTonKhoTheoFEFO(String maSP, int soLuongMua)` | `L187: congTonKho(String maSP, int soLuongHoan)` | `L224: KhoLoHangPanel()` | `L251: chonTabSanPham()` | `L255: chonTabLoHangFEFO()` | `L259: moTabCanhBaoHanDung()` | `L267: chonTabDiemDatHangROP()` (+20 more)
- **`src/gui/LichPhanCaPanel.java`** (`1089 LOC`, sha:`a6e2b926`, owner:`Le Anh Minh`, status:`pending` | **FLAGS:** LARGE-FILE (1089 LOC - read by line range only))
  - Imports: `bus.PhanCaBus, entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, utils.IconHelper, utils.LichPhanCaExcelExporter, utils.ThemeColors, utils.UserSession`
  - Public API: `L68: LichPhanCaPanel()` | `L72: LichPhanCaPanel(PhanCaBus controller)` | `L84: thucHienPhanCa()` | `L88: traCuuLichCaNhan()` | `L291: isCellEditable(int row, int column)` | `L311: mouseClicked(MouseEvent e)` | `L329: mousePressed(MouseEvent e)` | `L341: mouseReleased(MouseEvent e)` | `L387: taiDuLieuMaTran()` | `L957: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L988: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)`
- **`src/gui/LoginForm.java`** (`509 LOC`, sha:`cc9c3e19`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.DangNhapBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors`
  - Public API: `L31: LoginForm()` | `L62: keyPressed(KeyEvent e)` | `L198: getForeground()` | `L216: mouseEntered(java.awt.event.MouseEvent e)` | `L221: mouseExited(java.awt.event.MouseEvent e)` | `L496: main(String[] args)`
- **`src/gui/MainDashboard.java`** (`795 LOC`, sha:`5e6f9460`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `bus.DangNhapBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L74: MainDashboard()` | `L81: MainDashboard(NhanVien nhanVien)` | `L368: mouseEntered(java.awt.event.MouseEvent e)` | `L378: mouseExited(java.awt.event.MouseEvent e)` | `L417: getOrInitPanel(String cardName)` | `L485: getTongQuanPanel()` | `L486: getBanHangPOSPanel()` | `L487: getQuanLyLichHenPanel()` | `L488: getThuCungDichVuPanel()` | `L489: getKhoLoHangPanel()` | `L490: getQuanLyNhanVienPanel()` | `L491: getBanGiaoCaPanel()` (+8 more)
- **`src/gui/NhapSanPhamVaLoHangDialog.java`** (`1106 LOC`, sha:`fddd6f66`, owner:`TDat`, status:`pending` | **FLAGS:** LARGE-FILE (1106 LOC - read by line range only))
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L73: NhapSanPhamVaLoHangDialog(Frame parent, OnNhapHangThanhCongListener listener)` | `L77: NhapSanPhamVaLoHangDialog(Frame parent, boolean macDinhNhapLoSpCoSan, OnNhapHangThanhCongListener listener)` | `L96: getMaVach()` | `L100: isNhapLoSanPhamCoSan()` | `L104: setLastErrorMessage(String msg)`
- **`src/gui/PetHotelPanel.java`** (`1135 LOC`, sha:`26e764e2`, owner:`Hong Ngoc`, status:`pending` | **FLAGS:** LARGE-FILE (1135 LOC - read by line range only))
  - Imports: `entity.PhongLuuTru, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L53: dongBoPhongTuDatabase()` | `L66: dongBoVaLamMoiGiaoDien()` | `L79: luuPhongXuongDB(PhongLuuTru p)` | `L89: luuThongTinLuuTruXuongDB(PhongLuuTru p)` | `L127: PetHotelPanel()` | `L285: capNhatSoLieuKPI()` | `L404: mouseClicked(MouseEvent e)` | `L411: mouseEntered(MouseEvent e)` | `L421: mouseExited(MouseEvent e)` | `L921: insertUpdate(javax.swing.event.DocumentEvent e)` | `L922: removeUpdate(javax.swing.event.DocumentEvent e)` | `L923: changedUpdate(javax.swing.event.DocumentEvent e)` (+2 more)
- **`src/gui/QuanLyLichHenPanel.java`** (`793 LOC`, sha:`db4677da`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.ThuCungBus, entity.ChiTietLichHen, entity.LichHen, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L64: QuanLyLichHenPanel()` | `L68: QuanLyLichHenPanel(ThuCungBus controller)` | `L161: insertUpdate(DocumentEvent e)` | `L163: removeUpdate(DocumentEvent e)` | `L165: changedUpdate(DocumentEvent e)` | `L259: isCellEditable(int row, int col)` | `L288: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L436: moDialogDatLich()` | `L442: tiepNhanLichHen()` | `L446: traCuuLichHen(String keyword)` | `L452: capNhatTienDoDichVu(String trangThai)` | `L456: taiDuLieuLichHen()`
- **`src/gui/QuanLyNhanVienPanel.java`** (`506 LOC`, sha:`7f751d12`, owner:`Le Anh Minh`, status:`verified`)
  - Imports: `bus.NhanVienBus, entity.NhanVien, entity.TaiKhoan, utils.IconHelper, utils.MaTuSinhHelper, utils.ThemeColors`
  - Public API: `L42: QuanLyNhanVienPanel()` | `L109: insertUpdate(DocumentEvent e)` | `L111: removeUpdate(DocumentEvent e)` | `L113: changedUpdate(DocumentEvent e)` | `L175: taiDuLieuNhanVien()` | `L328: mouseEntered(MouseEvent e)` | `L337: mouseExited(MouseEvent e)` | `L381: capNhatNhanSu()` | `L385: traCuuNhanVien(String kw)` | `L391: moDialogThemNhanVien()`
- **`src/gui/ThietLapQuyDoiDialog.java`** (`458 LOC`, sha:`b579a70c`, owner:`TDat`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L49: QuyDoiItem(String maSP, String tenSP, String donVi, int tyLe, boolean laCoSo, long giaBan)` | `L61: ThietLapQuyDoiDialog(Frame parent, OnQuyDoiUpdatedListener listener)` | `L264: isCellEditable(int row, int col)`
- **`src/gui/ThuCungDichVuPanel.java`** (`1092 LOC`, sha:`c5a7f60f`, owner:`Hong Ngoc`, status:`pending` | **FLAGS:** LARGE-FILE (1092 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.SpaPassBus, bus.ThuCungBus, entity.GoiSpaPass, entity.HoSoSucKhoe, entity.HoSoThuCung, entity.KhachHang, entity.TheSpaPass, entity.ThuCung, utils.IconHelper` ...
  - Sub-Tabs: `L85: Hồ sơ Thú cưng & Microchip` | `L87: Hồ sơ Sức khỏe & Thể trạng` | `L89: Lịch hẹn & Phân công KTV` | `L91: Khách hàng Thành viên & Điểm VIP` | `L93: Thẻ Hội Viên & Gói Spa Pass`
  - Public API: `L70: ThuCungDichVuPanel()` | `L99: chonTabHoSoThuCung()` | `L103: chonTabHoSoSucKhoe()` | `L107: chonTabLichHen()` | `L111: chonTabKhachHang()` | `L118: chonTabTheHoiVien()` | `L125: dangKyThuCungMoi()` | `L158: insertUpdate(DocumentEvent e)` | `L159: removeUpdate(DocumentEvent e)` | `L160: changedUpdate(DocumentEvent e)` | `L172: isCellEditable(int row, int col)` | `L308: isCellEditable(int row, int col)` (+17 more)
- **`src/gui/TongQuanPanel.java`** (`1055 LOC`, sha:`ccd773a9`, owner:`Le Anh Minh`, status:`pending` | **FLAGS:** LARGE-FILE (1055 LOC - read by line range only), 3-LAYER-VIOLATION (imports dao.*))
  - Imports: `bus.ThongKeBus, bus.ThuCungBus, dao.BaoCaoThongKeDAO, entity.ChiTietLichHen, entity.DichVu, entity.LichHen, entity.NhanVien, entity.ThuCung, utils.IconHelper, utils.ThemeColors`
  - Public API: `L103: TongQuanPanel()` | `L218: componentShown(ComponentEvent e)` | `L230: lamMoiDuLieuDashboardAll()` | `L239: lamMoiDuLieuDashboard()` | `L527: mouseClicked(java.awt.event.MouseEvent e)` | `L591: isCellEditable(int row, int column)` | `L598: mouseClicked(java.awt.event.MouseEvent e)` | `L621: isCellEditable(int row, int column)` | `L628: mouseClicked(java.awt.event.MouseEvent e)` | `L712: isCellEditable(int row, int col)` | `L732: isCellEditable(int row, int col)` | `L811: isCellEditable(int row, int col)` (+6 more)
- **`src/gui/VietQRDialog.java`** (`1188 LOC`, sha:`ed456520`, owner:`Minh To`, status:`verified` | **FLAGS:** LARGE-FILE (1188 LOC - read by line range only))
  - Imports: `utils.ThemeColors, utils.VietQRConfigHelper`
  - Public API: `L89: VietQRDialog(Frame parent, String maHoaDon, long tongThanhToan, String tenKhach)` | `L106: xacNhanThanhToanVietQR(Component parentComp, String maHD, long tongTien, String tenKhach)` | `L118: isXacNhanThanhCong()` | `L139: dispose()`
- **`src/gui/VNPayDialog.java`** (`579 LOC`, sha:`6f7b9a64`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.ThemeColors, utils.VNPayHelper`
  - Public API: `L60: VNPayDialog(Frame parent, String maHoaDon, long tongThanhToan, String tenKhach)` | `L71: isVNPayConfigured()` | `L78: xacNhanThanhToanVNPay(Component parentComp, String maHD, long tongTien, String tenKhach)` | `L98: isXacNhanThanhCong()` | `L103: dispose()` | `L143: handle(HttpExchange exchange)` | `L256: windowClosing(WindowEvent e)`

### Package `src/utils/` (13 files)

- **`src/utils/BootstrapAdminAccount.java`** (`342 LOC`, sha:`e87a4715`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `entity.TaiKhoan`
  - Public API: `L35: main(String[] args)` | `L83: handleBootstrapAdmin()` | `L172: handleResetPassword(String maTaiKhoan)` | `L321: validatePasswordComplexity(char[] password)`
- **`src/utils/CsvHelper.java`** (`15 LOC`, sha:`353737f8`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L7: cell(Object value)`
- **`src/utils/DBConnection.java`** (`192 LOC`, sha:`391af97f`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L106: getConnection()` | `L111: getNewConnection()` | `L145: isDatabaseAvailable()` | `L157: isOfflineMode()` | `L161: retryConnection()` | `L168: closeConnection()` | `L182: main(String[] args)`
- **`src/utils/EmailThongBaoHelper.java`** (`332 LOC`, sha:`55c51a14`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L54: napCauHinh()` | `L84: isSmtpConfigured()` | `L91: guiEmail(String toEmail, String tieuDe, String htmlContent)` | `L168: moHopThoaiGuiEmail(Window owner, String toEmail, String tieuDe, String htmlContent)` | `L312: taoEmailKhoiPhucMatKhau(String hoTen, String sdt, String maTK, String maOtp)`
- **`src/utils/IconHelper.java`** (`854 LOC`, sha:`92f90d3e`, owner:`Shared Kernel`, status:`pending` | **FLAGS:** LARGE-FILE (854 LOC - read by line range only))
  - Public API: `L77: getIcon(String name, int size, Color color)` | `L102: getVectorIcon(String name, int size, Color color)` | `L110: getIcon(String name, int size)` | `L117: getIcon(String name)` | `L124: getPrimaryIcon(String name, int size)` | `L133: loadImage(String relativePath, int width, int height, String fallbackVectorIcon)` | `L232: renderVectorIcon(String name, int size, Color color)` | `L831: main(String[] args)`
- **`src/utils/LichPhanCaExcelExporter.java`** (`123 LOC`, sha:`2d40532b`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: export(Path output, String sheetName, List<List<String>> rows)`
- **`src/utils/MaTuSinhHelper.java`** (`258 LOC`, sha:`9ec33ab3`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L93: sinhMaNhanVien()` | `L100: sinhMaSanPham()` | `L107: sinhMaDichVu()` | `L114: sinhMaQuyDoi()` | `L121: sinhSoLo()` | `L125: sinhSoLo(String maSP)` | `L135: sinhMaGiaoCa()` | `L142: sinhMaPhanCong()` | `L154: sinhMaHoaDon(String maNhanVien)` | `L173: sinhMaPhieuDoiTra()` | `L183: sinhMaLichHen()` | `L193: sinhMaKhachHang()` (+7 more)
- **`src/utils/PasswordHasher.java`** (`161 LOC`, sha:`9ae8408e`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L30: hashPBKDF2(char[] password)` | `L44: hashPBKDF2(String password)` | `L54: hashSHA256(String input)` | `L75: verifyPassword(String rawPassword, String storedHash)` | `L110: needsUpgrade(String storedHash)`
- **`src/utils/ThemeColors.java`** (`273 LOC`, sha:`6882fee7`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L128: RoundedBorder(Color color, int radius, int thickness)` | `L134: RoundedBorder(Color color, int radius)` | `L139: getBorderInsets(Component c)` | `L144: isBorderOpaque()` | `L149: paintBorder(Component c, Graphics g, int x, int y, int width, int height)` | `L162: createCardBorder(int top, int left, int bottom, int right)` | `L172: createCardBorder()` | `L179: createInputBorder()` | `L190: createPrimaryButton(String text, Icon icon)` | `L205: mouseEntered(java.awt.event.MouseEvent e)` | `L211: mouseExited(java.awt.event.MouseEvent e)` | `L222: createSecondaryButton(String text, Icon icon)` (+3 more)
- **`src/utils/TrangThaiCuocHen.java`** (`90 LOC`, sha:`b0f37498`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L26: moTa()` | `L30: getBgColor()` | `L34: getFgColor()` | `L42: fromString(String raw)` | `L71: isCaQuaGio(LocalDateTime thoiGianHen, TrangThaiCuocHen st, int thoiLuongPhut)`
- **`src/utils/UserSession.java`** (`272 LOC`, sha:`89be4b9b`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `entity.NhanVien, entity.TaiKhoan`
  - Public API: `L23: getCode()` | `L27: getDescription()` | `L32: fromString(String roleStr)` | `L73: initSession(NhanVien nhanVien)` | `L84: getCurrentUser()` | `L88: getCurrentRole()` | `L92: getUserId()` | `L96: getFullName()` | `L100: getRoleCode()` | `L104: getRoleDescription()` | `L108: isQuanLy()` | `L112: isBanHang()` (+26 more)
- **`src/utils/VietQRConfigHelper.java`** (`94 LOC`, sha:`0561e200`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L58: napCauHinh()` | `L86: getBankId()` | `L87: getBankName()` | `L88: getAccountNo()` | `L89: getAccountName()` | `L90: getTemplate()` | `L91: getSepayApiToken()` | `L92: getSepayApiUrl()` | `L93: getSepayPollIntervalSeconds()`
- **`src/utils/VNPayHelper.java`** (`212 LOC`, sha:`cc94b09e`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L54: napCauHinh()` | `L78: getTmnCode()` | `L79: getHashSecret()` | `L80: getPayUrl()` | `L81: getReturnPort()` | `L82: getReturnPath()` | `L87: hmacSHA512(String key, String data)` | `L108: taoUrlThanhToan(String maHD, long soTienVnd, String returnUrl)` | `L178: xacThucChuKy(Map<String, String> fields)`

### Package `src/run/` (1 files)

- **`src/run/Main.java`** (`103 LOC`, sha:`652ec42d`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `gui.LoginForm`
  - Public API: `L13: main(String[] args)`
