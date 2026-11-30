# CODEBASE_MAP.md — N07 Pet Store Architecture & Symbol Index

> **FOR ALL AI AGENTS:** Read this map and `CHECKPOINT.json` BEFORE opening raw `.java` files.
> Use `StartLine-EndLine` targeted reads (`L<n>`) and run `python scripts/codebase_map.py --estimate <files>` before large reads.
> **Generated:** 2026-11-30T19:10:03 | **Files:** 94 Java (33,022 LOC, ~405,931 raw tokens) + 30 SQL tables.

## 1. Architectural Alerts (Auto-Detected)

- `src/dao/HoaDonDAO.java` (Minh To): LARGE-FILE (968 LOC - read by line range only)
- `src/gui/BanGiaoCaPanel.java` (Le Anh Minh): LARGE-FILE (1211 LOC - read by line range only)
- `src/gui/BanHangPOSPanel.java` (Minh To): LARGE-FILE (4444 LOC - read by line range only)
- `src/gui/DoiTraHangPanel.java` (Minh To): LARGE-FILE (1060 LOC - read by line range only)
- `src/gui/KhoLoHangPanel.java` (TDat): LARGE-FILE (991 LOC - read by line range only)
- `src/gui/LichPhanCaPanel.java` (Le Anh Minh): LARGE-FILE (1083 LOC - read by line range only)
- `src/gui/PetHotelPanel.java` (Hong Ngoc): LARGE-FILE (1047 LOC - read by line range only)
- `src/gui/ThuCungDichVuPanel.java` (Hong Ngoc): LARGE-FILE (892 LOC - read by line range only)
- `src/gui/TongQuanPanel.java` (Le Anh Minh): LARGE-FILE (1042 LOC - read by line range only)
- `src/utils/IconHelper.java` (Shared Kernel): LARGE-FILE (854 LOC - read by line range only)

## 2. SQL Schema Summary (`sql/HeThongQuanLyCuaHangThuCung.sql`)

| Table | Columns | Primary Key(s) | Foreign Keys |
| :--- | :---: | :--- | :--- |
| `TaiKhoan` | 6 | `maTaiKhoan` | - |
| `NhanVien` | 6 | `maNhanVien` | maTaiKhoan -> TaiKhoan |
| `CaLamViec` | 4 | `maCa` | - |
| `BangPhanCong` | 6 | `maPhanCong` | maNhanVien -> NhanVien; maCa -> CaLamViec |
| `BangGiaoCa` | 18 | `maGiaoCa` | maNhanVien -> NhanVien; maCa -> CaLamViec; maQuanLyDuyet -> NhanVien |
| `KhachHang` | 6 | `maKhachHang` | - |
| `ThuCung` | 5 | `maThuCung` | - |
| `HoSoThuCung` | 6 | `maHoSo` | maKhachHang -> KhachHang; maThuCung -> ThuCung |
| `HoSoSucKhoe` | 9 | `maSucKhoe` | maThuCung -> ThuCung; maNhanVienKiemTra -> NhanVien |
| `DichVu` | 4 | `maDichVu` | - |
| `LichHen` | 6 | `maLichHen` | maKhachHang -> KhachHang; maNhanVienTiepNhan -> NhanVien |
| `ChiTietLichHen` | 4 | `maLichHen, maThuCung, maDichVu` | maLichHen -> LichHen; maThuCung -> ThuCung; maDichVu -> DichVu; maKtvChiDinh -> NhanVien |
| `DanhMucHang` | 3 | `maDanhMuc` | - |
| `SanPham` | 7 | `maSanPham, maHoaDon` | maDanhMuc -> DanhMucHang |
| `DonViTinh` | 2 | `maDonVi` | - |
| `QuyDoiDonVi` | 6 | `maQuyDoi` | maSanPham -> SanPham; maDonVi -> DonViTinh |
| `NhaCungCap` | 4 | `maNhaCungCap` | - |
| `LoHang` | 9 | `soLo` | maSanPham -> SanPham; maNhaCungCap -> NhaCungCap |
| `HoaDon` | 11 | `maHoaDon` | maKhachHang -> KhachHang; maNhanVien -> NhanVien |
| `ChiTietHoaDon_SanPham` | 5 | `maHoaDon, maSanPham` | maHoaDon -> HoaDon; maSanPham -> SanPham |
| `ChiTietXuatLo` | 5 | `maHoaDon, maSanPham, soLo` | maHoaDon, maSanPham -> ChiTietHoaDon_SanPham; soLo -> LoHang; maQuyDoi -> QuyDoiDonVi |
| `ChiTietHoaDon_DichVu` | 8 | `maHoaDon, maDichVu` | maHoaDon -> HoaDon; maDichVu -> DichVu; maThuCung -> ThuCung; maKtvThucHien -> NhanVien |
| `PhieuDoiTra` | 13 | `maPhieuDoiTra` | maHoaDonGoc -> HoaDon; maNhanVienTiepNhan -> NhanVien |
| `ChiTietDoiTra` | 9 | `maPhieuDoiTra, maSanPham` | maPhieuDoiTra -> PhieuDoiTra; maSanPham -> SanPham; soLo -> LoHang |
| `PhongLuuTru` | 15 | `maPhong` | - |
| `TheSpaPass` | 11 | `maThe` | maHoaDonKichHoat -> HoaDon |
| `LichSuSuDungSpaPass` | 6 | `maSuDung` | maThe -> TheSpaPass; maHoaDon -> HoaDon; maNhanVien -> NhanVien |
| `LichSuLuuTru` | 14 | `maLuuTru` | maHoaDon -> HoaDon |
| `GoiSpaPass` | 6 | `maGoi` | - |
| `BangCapSo` | 3 | `loaiMa` | - |

## 3. Java Package & Public Method Map

### Package `src/entity/` (29 files)

- **`src/entity/BangGiaoCa.java`** (`178 LOC`, sha:`2fe52282`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L26: BangGiaoCa()` | `L68: getMaGiaoCa()` | `L72: setMaGiaoCa(String maGiaoCa)` | `L76: getNhanVien()` | `L80: setNhanVien(NhanVien nhanVien)` | `L84: getCaLamViec()` | `L88: setCaLamViec(CaLamViec caLamViec)` | `L92: getTienDauCa()` | `L96: setTienDauCa(BigDecimal tienDauCa)` | `L100: getTienCuoiCaHeThong()` | `L104: setTienCuoiCaHeThong(BigDecimal tienCuoiCaHeThong)` | `L108: getTienCuoiCaThucTe()` (+22 more)
- **`src/entity/BangPhanCong.java`** (`90 LOC`, sha:`0bed40fc`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: BangPhanCong()` | `L18: BangPhanCong(String maPhanCong, NhanVien nhanVien, CaLamViec caLamViec, LocalDate ngayLamViec, String trangThaiCa)` | `L22: BangPhanCong(String maPhanCong, NhanVien nhanVien, CaLamViec caLamViec, LocalDate ngayLamViec, String trangThaiCa, String ghiChu)` | `L31: getMaPhanCong()` | `L35: setMaPhanCong(String maPhanCong)` | `L39: getNhanVien()` | `L43: setNhanVien(NhanVien nhanVien)` | `L47: getCaLamViec()` | `L51: setCaLamViec(CaLamViec caLamViec)` | `L55: getNgayLamViec()` | `L59: setNgayLamViec(LocalDate ngayLamViec)` | `L63: getTrangThaiCa()` (+4 more)
- **`src/entity/CaLamViec.java`** (`64 LOC`, sha:`fce9f628`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: CaLamViec()` | `L16: CaLamViec(String maCa, String tenCa, LocalTime gioBatDau, LocalTime gioKetThuc)` | `L23: getMaCa()` | `L27: setMaCa(String maCa)` | `L31: getTenCa()` | `L35: setTenCa(String tenCa)` | `L39: getGioBatDau()` | `L43: setGioBatDau(LocalTime gioBatDau)` | `L47: getGioKetThuc()` | `L51: setGioKetThuc(LocalTime gioKetThuc)` | `L56: toString()`
- **`src/entity/ChiTietDichVu.java`** (`91 LOC`, sha:`fe0c97cf`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L15: ChiTietDichVu()` | `L31: getDichVu()` | `L36: setDichVu(DichVu dichVu)` | `L41: getThuCung()` | `L45: setThuCung(ThuCung thuCung)` | `L49: getKtvThucHien()` | `L53: setKtvThucHien(NhanVien ktvThucHien)` | `L57: getTienHoaHong()` | `L61: setTienHoaHong(BigDecimal tienHoaHong)` | `L68: getTenKhoanMuc()` | `L76: getLoaiChiTiet()` | `L81: toString()`
- **`src/entity/ChiTietDoiTra.java`** (`112 LOC`, sha:`64512da7`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: ChiTietDoiTra()` | `L26: ChiTietDoiTra(String maChiTietDoiTra, PhieuDoiTra phieuDoiTra, SanPham sanPham, int soLuongDoiTra, BigDecimal tienHoanLai)` | `L34: getMaChiTietDoiTra()` | `L38: setMaChiTietDoiTra(String maChiTietDoiTra)` | `L42: getPhieuDoiTra()` | `L46: setPhieuDoiTra(PhieuDoiTra phieuDoiTra)` | `L50: getSanPham()` | `L54: setSanPham(SanPham sanPham)` | `L58: getSoLuongDoiTra()` | `L62: setSoLuongDoiTra(int soLuongDoiTra)` | `L66: getTienHoanLai()` | `L70: setTienHoanLai(BigDecimal tienHoanLai)` (+11 more)
- **`src/entity/ChiTietHoaDon.java`** (`112 LOC`, sha:`161faedd`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L26: ChiTietHoaDon()` | `L31: ChiTietHoaDon(String maChiTiet, HoaDon hoaDon, int soLuong, BigDecimal donGiaLucBan)` | `L38: getMaChiTiet()` | `L42: setMaChiTiet(String maChiTiet)` | `L46: getHoaDon()` | `L50: setHoaDon(HoaDon hoaDon)` | `L54: getSoLuong()` | `L58: setSoLuong(int soLuong)` | `L62: getDonGiaLucBan()` | `L66: setDonGiaLucBan(BigDecimal donGiaLucBan)` | `L71: getThanhTien()` | `L76: getSanPham()` (+5 more)
- **`src/entity/ChiTietLichHen.java`** (`72 LOC`, sha:`658d8da4`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L13: ChiTietLichHen()` | `L15: ChiTietLichHen(String maChiTietLichHen, LichHen lichHen, ThuCung thuCung, DichVu dichVu, NhanVien ktvChiDinh)` | `L23: getMaChiTietLichHen()` | `L27: setMaChiTietLichHen(String maChiTietLichHen)` | `L31: getLichHen()` | `L35: setLichHen(LichHen lichHen)` | `L39: getThuCung()` | `L43: setThuCung(ThuCung thuCung)` | `L47: getDichVu()` | `L51: setDichVu(DichVu dichVu)` | `L55: getKtvChiDinh()` | `L59: setKtvChiDinh(NhanVien ktvChiDinh)` (+1 more)
- **`src/entity/ChiTietXuatLo.java`** (`100 LOC`, sha:`90cbf55a`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: ChiTietXuatLo()` | `L31: getLoHang()` | `L35: setLoHang(LoHang loHang)` | `L42: getQuyDoiDonVi()` | `L46: setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi)` | `L54: setSoLuong(int soLuong)` | `L59: getSoLuongXuatCoSo()` | `L63: setSoLuongXuatCoSo(int soLuongXuatCoSo)` | `L74: getTenKhoanMuc()` | `L86: getLoaiChiTiet()` | `L91: toString()`
- **`src/entity/DanhMucHang.java`** (`50 LOC`, sha:`5ccbb870`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L11: DanhMucHang()` | `L13: DanhMucHang(String maDanhMuc, String tenDanhMuc, String moTa)` | `L19: getMaDanhMuc()` | `L23: setMaDanhMuc(String maDanhMuc)` | `L27: getTenDanhMuc()` | `L31: setTenDanhMuc(String tenDanhMuc)` | `L35: getMoTa()` | `L39: setMoTa(String moTa)` | `L44: toString()`
- **`src/entity/DichVu.java`** (`66 LOC`, sha:`57e96d75`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L14: DichVu()` | `L18: DichVu(String maDichVu, String tenDichVu, BigDecimal giaDichVu, int thoiLuongPhut)` | `L25: getMaDichVu()` | `L29: setMaDichVu(String maDichVu)` | `L33: getTenDichVu()` | `L37: setTenDichVu(String tenDichVu)` | `L41: getGiaDichVu()` | `L45: setGiaDichVu(BigDecimal giaDichVu)` | `L49: getThoiLuongPhut()` | `L53: setThoiLuongPhut(int thoiLuongPhut)` | `L58: toString()`
- **`src/entity/DoiTraTransferData.java`** (`202 LOC`, sha:`ad2db993`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L31: MonTraLai()` | `L53: getMaSP()` | `L54: setMaSP(String maSP)` | `L56: getTenSP()` | `L57: setTenSP(String tenSP)` | `L59: getDvt()` | `L60: setDvt(String dvt)` | `L62: getSoLuong()` | `L63: setSoLuong(int soLuong)` | `L65: getDonGia()` | `L66: setDonGia(long donGia)` | `L68: getThanhTien()` (+52 more)
- **`src/entity/DonViTinh.java`** (`40 LOC`, sha:`813643e2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L10: DonViTinh()` | `L12: DonViTinh(String maDonVi, String tenDonVi)` | `L17: getMaDonVi()` | `L21: setMaDonVi(String maDonVi)` | `L25: getTenDonVi()` | `L29: setTenDonVi(String tenDonVi)` | `L34: toString()`
- **`src/entity/GoiSpaPass.java`** (`87 LOC`, sha:`c02b1fc2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: GoiSpaPass()` | `L26: GoiSpaPass(String maGoi, String tenGoi, int soBuoi, BigDecimal donGiaGoi, int thoiHanNgay, boolean trangThaiHoatDong)` | `L35: getMaGoi()` | `L39: setMaGoi(String maGoi)` | `L43: getTenGoi()` | `L47: setTenGoi(String tenGoi)` | `L51: getSoBuoi()` | `L55: setSoBuoi(int soBuoi)` | `L59: getDonGiaGoi()` | `L63: setDonGiaGoi(BigDecimal donGiaGoi)` | `L67: getThoiHanNgay()` | `L71: setThoiHanNgay(int thoiHanNgay)` (+3 more)
- **`src/entity/HoaDon.java`** (`177 LOC`, sha:`5914c9e0`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: HoaDon()` | `L48: getMaHoaDon()` | `L52: setMaHoaDon(String maHoaDon)` | `L56: getKhachHang()` | `L60: setKhachHang(KhachHang khachHang)` | `L64: getNhanVien()` | `L68: setNhanVien(NhanVien nhanVien)` | `L72: getNgayLap()` | `L76: setNgayLap(LocalDateTime ngayLap)` | `L80: getThoiGianThanhToan()` | `L84: setThoiGianThanhToan(LocalDateTime thoiGianThanhToan)` | `L88: getGiamGia()` (+15 more)
- **`src/entity/HoSoSucKhoe.java`** (`120 LOC`, sha:`f000c581`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: HoSoSucKhoe()` | `L37: getMaSucKhoe()` | `L41: setMaSucKhoe(String maSucKhoe)` | `L45: getThuCung()` | `L49: setThuCung(ThuCung thuCung)` | `L53: getNhanVienKiemTra()` | `L57: setNhanVienKiemTra(NhanVien nhanVienKiemTra)` | `L61: getCanNang()` | `L65: setCanNang(BigDecimal canNang)` | `L69: getNhietDo()` | `L73: setNhietDo(BigDecimal nhietDo)` | `L77: getTinhTrangVeRan()` (+8 more)
- **`src/entity/HoSoThuCung.java`** (`87 LOC`, sha:`883f4e31`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: HoSoThuCung()` | `L20: HoSoThuCung(String maHoSo, KhachHang khachHang, ThuCung thuCung, String soMicrochip, LocalDate ngayDangKy, String trangThaiNuoi)` | `L29: getMaHoSo()` | `L33: setMaHoSo(String maHoSo)` | `L37: getKhachHang()` | `L41: setKhachHang(KhachHang khachHang)` | `L45: getThuCung()` | `L49: setThuCung(ThuCung thuCung)` | `L53: getSoMicrochip()` | `L57: setSoMicrochip(String soMicrochip)` | `L61: getNgayDangKy()` | `L65: setNgayDangKy(LocalDate ngayDangKy)` (+3 more)
- **`src/entity/HotelCheckoutSnapshot.java`** (`142 LOC`, sha:`043d1719`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L27: HotelCheckoutSnapshot()` | `L47: getMaPhong()` | `L51: setMaPhong(String maPhong)` | `L55: getLoaiPhong()` | `L59: setLoaiPhong(String loaiPhong)` | `L63: getTenThuCung()` | `L67: setTenThuCung(String tenThuCung)` | `L71: getTenChu()` | `L75: setTenChu(String tenChu)` | `L79: getSdtChu()` | `L83: setSdtChu(String sdtChu)` | `L87: getThoiGianCheckIn()` (+13 more)
- **`src/entity/KhachHang.java`** (`93 LOC`, sha:`20c984a9`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L13: KhachHang()` | `L20: KhachHang(String maKhachHang, String hoTen, String soDienThoai, int diemTichLuy)` | `L25: KhachHang(String maKhachHang, String hoTen, String soDienThoai, int diemTichLuy, String email, String diaChi)` | `L34: getMaKhachHang()` | `L38: setMaKhachHang(String maKhachHang)` | `L42: getHoTen()` | `L46: setHoTen(String hoTen)` | `L50: getSoDienThoai()` | `L54: setSoDienThoai(String soDienThoai)` | `L58: getDiemTichLuy()` | `L62: setDiemTichLuy(int diemTichLuy)` | `L66: getEmail()` (+4 more)
- **`src/entity/LichHen.java`** (`107 LOC`, sha:`e674d1d4`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L19: LichHen()` | `L24: LichHen(String maLichHen, KhachHang khachHang, NhanVien nhanVienTiepNhan, LocalDateTime ngayHen, String trangThaiLichHen, String ghiChu)` | `L34: getMaLichHen()` | `L38: setMaLichHen(String maLichHen)` | `L42: getKhachHang()` | `L46: setKhachHang(KhachHang khachHang)` | `L50: getNhanVienTiepNhan()` | `L54: setNhanVienTiepNhan(NhanVien nhanVienTiepNhan)` | `L58: getNgayHen()` | `L62: setNgayHen(LocalDateTime ngayHen)` | `L66: getTrangThaiLichHen()` | `L70: setTrangThaiLichHen(String trangThaiLichHen)` (+6 more)
- **`src/entity/LoHang.java`** (`124 LOC`, sha:`50a6c65f`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L21: LoHang()` | `L40: getSoLo()` | `L44: setSoLo(String soLo)` | `L48: getSanPham()` | `L52: setSanPham(SanPham sanPham)` | `L56: getNhaCungCap()` | `L60: setNhaCungCap(NhaCungCap nhaCungCap)` | `L64: getNgaySanXuat()` | `L68: setNgaySanXuat(LocalDate ngaySanXuat)` | `L72: getHanSuDung()` | `L76: setHanSuDung(LocalDate hanSuDung)` | `L80: getDonGiaNhapCoSo()` (+8 more)
- **`src/entity/NhaCungCap.java`** (`61 LOC`, sha:`ca78f2a6`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L12: NhaCungCap()` | `L14: NhaCungCap(String maNhaCungCap, String tenNhaCungCap, String diaChi, String soDienThoai)` | `L21: getMaNhaCungCap()` | `L25: setMaNhaCungCap(String maNhaCungCap)` | `L29: getTenNhaCungCap()` | `L33: setTenNhaCungCap(String tenNhaCungCap)` | `L37: getDiaChi()` | `L41: setDiaChi(String diaChi)` | `L45: getSoDienThoai()` | `L49: setSoDienThoai(String soDienThoai)` | `L54: toString()`
- **`src/entity/NhanVien.java`** (`93 LOC`, sha:`1ca77941`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: NhanVien()` | `L22: NhanVien(String maNhanVien, String hoTen, String chucVu, String soDienThoai, String email, TaiKhoan taiKhoan)` | `L31: NhanVien(String maNhanVien, String hoTen, String chucVu, String soDienThoai, TaiKhoan taiKhoan)` | `L35: getMaNhanVien()` | `L39: setMaNhanVien(String maNhanVien)` | `L43: getHoTen()` | `L47: setHoTen(String hoTen)` | `L51: getChucVu()` | `L55: setChucVu(String chucVu)` | `L59: getSoDienThoai()` | `L63: setSoDienThoai(String soDienThoai)` | `L67: getEmail()` (+4 more)
- **`src/entity/PhieuDoiTra.java`** (`169 LOC`, sha:`fd676e91`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L26: PhieuDoiTra()` | `L50: getMaPhieuDoiTra()` | `L54: setMaPhieuDoiTra(String maPhieuDoiTra)` | `L58: getHoaDonGoc()` | `L62: setHoaDonGoc(HoaDon hoaDonGoc)` | `L66: getNhanVien()` | `L70: setNhanVien(NhanVien nhanVien)` | `L74: getNgayDoiTra()` | `L78: setNgayDoiTra(LocalDateTime ngayDoiTra)` | `L82: getLyDoDoiTra()` | `L86: setLyDoDoiTra(String lyDoDoiTra)` | `L90: getTongTienHoan()` (+17 more)
- **`src/entity/PhongLuuTru.java`** (`129 LOC`, sha:`9e374902`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L30: PhongLuuTru()` | `L46: PhongLuuTru(String maPhong, String loaiPhong, long donGiaNgay, String trangThai)` | `L56: getMaPhong()` | `L57: setMaPhong(String maPhong)` | `L63: getLoaiPhong()` | `L64: setLoaiPhong(String loaiPhong)` | `L66: getDonGiaNgay()` | `L67: setDonGiaNgay(long donGiaNgay)` | `L74: getTrangThai()` | `L75: setTrangThai(String trangThai)` | `L81: getTenThuCung()` | `L82: setTenThuCung(String tenThuCung)` (+21 more)
- **`src/entity/QuyDoiDonVi.java`** (`88 LOC`, sha:`f44dded5`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: QuyDoiDonVi()` | `L22: QuyDoiDonVi(String maQuyDoi, SanPham sanPham, DonViTinh donViTinh, int tyLeQuyDoi, boolean laDonViCoSo, BigDecimal giaBan)` | `L31: getMaQuyDoi()` | `L35: setMaQuyDoi(String maQuyDoi)` | `L39: getSanPham()` | `L43: setSanPham(SanPham sanPham)` | `L47: getDonViTinh()` | `L51: setDonViTinh(DonViTinh donViTinh)` | `L55: getTyLeQuyDoi()` | `L59: setTyLeQuyDoi(int tyLeQuyDoi)` | `L63: isLaDonViCoSo()` | `L67: setLaDonViCoSo(boolean laDonViCoSo)` (+3 more)
- **`src/entity/SanPham.java`** (`130 LOC`, sha:`9d8b40f2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L25: SanPham()` | `L30: SanPham(String maSanPham, DanhMucHang danhMucHang, String tenSanPham, String moTa)` | `L45: getMaSanPham()` | `L49: setMaSanPham(String maSanPham)` | `L53: getDanhMucHang()` | `L57: setDanhMucHang(DanhMucHang danhMucHang)` | `L61: getTenSanPham()` | `L65: setTenSanPham(String tenSanPham)` | `L69: getMaVach()` | `L73: setMaVach(String maVach)` | `L77: getDonViCoSo()` | `L81: setDonViCoSo(String donViCoSo)` (+9 more)
- **`src/entity/TaiKhoan.java`** (`105 LOC`, sha:`3782f6b0`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L20: TaiKhoan()` | `L24: TaiKhoan(String maTaiKhoan, String soDienThoai, String email, String matKhau, String vaiTro, boolean trangThaiHoatDong)` | `L34: TaiKhoan(String maTaiKhoan, String matKhau, String vaiTro, boolean trangThaiHoatDong)` | `L38: getMaTaiKhoan()` | `L42: setMaTaiKhoan(String maTaiKhoan)` | `L46: getSoDienThoai()` | `L50: setSoDienThoai(String soDienThoai)` | `L54: getEmail()` | `L58: setEmail(String email)` | `L62: getMatKhau()` | `L66: setMatKhau(String matKhau)` | `L70: getVaiTro()` (+6 more)
- **`src/entity/TheSpaPass.java`** (`104 LOC`, sha:`6282c164`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L29: TheSpaPass()` | `L52: getMaThe()` | `L53: setMaThe(String maThe)` | `L55: getSdtKhachHang()` | `L56: setSdtKhachHang(String sdtKhachHang)` | `L58: getTenKhachHang()` | `L59: setTenKhachHang(String tenKhachHang)` | `L61: getTenGoi()` | `L62: setTenGoi(String tenGoi)` | `L64: getTongSoBuoi()` | `L65: setTongSoBuoi(int tongSoBuoi)` | `L67: getSoBuoiDaDung()` (+16 more)
- **`src/entity/ThuCung.java`** (`74 LOC`, sha:`48b93be2`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L15: ThuCung()` | `L17: ThuCung(String maThuCung, String tenThuCung, String giongLoai, LocalDate ngaySinh, String gioiTinh)` | `L25: getMaThuCung()` | `L29: setMaThuCung(String maThuCung)` | `L33: getTenThuCung()` | `L37: setTenThuCung(String tenThuCung)` | `L41: getGiongLoai()` | `L45: setGiongLoai(String giongLoai)` | `L49: getNgaySinh()` | `L53: setNgaySinh(LocalDate ngaySinh)` | `L57: getGioiTinh()` | `L61: setGioiTinh(String gioiTinh)` (+1 more)

### Package `src/dao/` (16 files)

- **`src/dao/BangGiaoCaDAO.java`** (`600 LOC`, sha:`f1be86fb`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien, utils.DBConnection`
  - Public API: `L22: timMaCaDaGiao(String maNhanVien, String maCa, java.time.LocalDate ngay)` | `L38: moCaLamViec(BangGiaoCa giaoCa)` | `L42: insertBangGiaoCa(BangGiaoCa giaoCa)` | `L85: updateBangGiaoCaToanDien(BangGiaoCa giaoCa)` | `L108: timGiaoCaTrongNgay(String maNhanVien, LocalDate ngay, String maCa)` | `L145: chotKetCa(BangGiaoCa giaoCa)` | `L167: getAllBangGiaoCa()` | `L215: getTienThucTeCaBanGiaoGanNhat()` | `L226: getCaBanGiaoGanNhat()` | `L265: tinhDoanhThuTienMatTuThoiDiem(LocalDateTime tuThoiDiem)` | `L274: tinhDoanhThuChuyenKhoanTuThoiDiem(LocalDateTime tuThoiDiem)` | `L284: tinhTongTienHoanTraTuThoiDiem(LocalDateTime tuThoiDiem)` (+10 more)
- **`src/dao/BaoCaoThongKeDAO.java`** (`406 LOC`, sha:`d82aec53`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `utils.DBConnection`
  - Public API: `L102: getDoanhThu(LocalDateTime tu, LocalDateTime den)` | `L165: getTopBanChay(LocalDateTime tu, LocalDateTime den)` | `L207: getHieuSuatNhanSu(LocalDateTime tu, LocalDateTime den)` | `L248: getKhachHang()` | `L264: getHotelSummary()` | `L287: getDoiTraSummary(LocalDateTime tu, LocalDateTime den)` | `L319: getLoHangFefo()` | `L344: getXuatNhapTon(LocalDateTime tu, LocalDateTime den)`
- **`src/dao/DichVuDAO.java`** (`103 LOC`, sha:`247e125b`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.DichVu, utils.DBConnection`
  - Public API: `L22: getAllDichVu()` | `L43: getDichVuById(String maDichVu)` | `L65: insertDichVu(DichVu dv)` | `L80: updateDichVu(DichVu dv)` | `L95: deleteDichVu(String maDichVu)`
- **`src/dao/GoiSpaPassDAO.java`** (`67 LOC`, sha:`96487dd2`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.GoiSpaPass, utils.DBConnection`
  - Public API: `L20: getAllGoiSpaPass()` | `L42: findByMaGoi(String maGoi)`
- **`src/dao/HoaDonDAO.java`** (`968 LOC`, sha:`55a868ec`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (968 LOC - read by line range only))
  - Imports: `entity.*, utils.DBConnection`
  - Public API: `L30: thanhToanHoaDon(HoaDon hoaDon)` | `L35: thanhToanHoaDonKemDoiTra(HoaDon hoaDon, PhieuDoiTra phieuDoiTra)` | `L137: hoaDonGocCoThanhVien(String maHoaDon)` | `L416: getAllHoaDon()` | `L477: findById(String maHoaDon)` | `L501: getChiTietByHoaDon(String maHoaDon)` | `L632: luuPhieuDoiTra(PhieuDoiTra pdt, String sdtKhachHang, int diemKhauTru)` | `L678: luuPhieuDoiTra(PhieuDoiTra pdt)` | `L872: huyHoaDon(String maHoaDon)`
- **`src/dao/KhachHangDAO.java`** (`165 LOC`, sha:`440df226`, owner:`Minh To`, status:`pending`)
  - Imports: `entity.KhachHang, utils.DBConnection`
  - Public API: `L29: getAllKhachHang()` | `L50: findBySoDienThoai(String soDienThoai)` | `L72: findByMaKhachHang(String maKhachHang)` | `L94: insert(KhachHang kh)` | `L120: update(KhachHang kh)` | `L146: delete(String maKhachHang)` | `L156: capNhatDiemTichLuy(String maKhachHang, int diemThayDoi)`
- **`src/dao/LichHenDAO.java`** (`267 LOC`, sha:`2891007a`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.*, utils.DBConnection`
  - Public API: `L19: getAllLichHen()` | `L127: kiemTraTrungLich(String maKtv, java.time.LocalDateTime ngayHen, int thoiLuongPhut)` | `L156: insertLichHen(LichHen lh)` | `L202: capNhatTrangThai(String maLichHen, String trangThaiMoi)` | `L215: capNhatKtvChiDinh(String maChiTietLichHen, String maKtv)` | `L233: deleteLichHen(String maLichHen)`
- **`src/dao/LoHangDAO.java`** (`385 LOC`, sha:`e8261d5b`, owner:`TDat`, status:`pending`)
  - Imports: `entity.LoHang, entity.NhaCungCap, entity.SanPham, utils.DBConnection`
  - Public API: `L21: getAllLoHang()` | `L28: layDanhSachLoKhaDungTheoSanPham(String maSanPham)` | `L50: getAllLoHang(int limit)` | `L74: getLoHangBySoLo(String soLo)` | `L96: getLoHangFEFOBySanPham(String maSanPham)` | `L136: insertLoHang(LoHang lh)` | `L156: updateLoHang(LoHang lh)` | `L176: deleteLoHang(String soLo)` | `L188: truTonKho(String soLo, int soLuongXuat)` | `L202: congTonKho(String soLo, int soLuongCong)` | `L215: capNhatSoLuongTon(String soLo, int soLuongMoi)` | `L228: layDanhSachCanDate(int soNgayCanhBao)` (+5 more)
- **`src/dao/NhanVienDAO.java`** (`304 LOC`, sha:`0cb57bb5`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.NhanVien, entity.TaiKhoan, utils.DBConnection, utils.MaTuSinhHelper`
  - Public API: `L31: findBySoDienThoai(String soDienThoai)` | `L49: findByTenDangNhap(String tenDangNhap)` | `L60: findByMaNhanVien(String maNhanVien)` | `L77: getAllNhanVien()` | `L94: insertNhanVien(NhanVien nv, String matKhauHash, String vaiTro)` | `L159: updateNhanVien(NhanVien nv)` | `L202: deleteNhanVien(String maNhanVien)` | `L239: updateVaiTro(String maNVHoacSdt, String vaiTroMoi)` | `L253: resetMatKhau(String maNVHoacSdt, String matKhauMoiHash)` | `L267: toggleTrangThai(String maNVHoacSdt, boolean trangThaiMoi)`
- **`src/dao/NhapKhoDAO.java`** (`99 LOC`, sha:`be0df6d7`, owner:`TDat`, status:`pending`)
  - Imports: `entity.LoHang, entity.QuyDoiDonVi, entity.SanPham, utils.DBConnection`
  - Public API: `L17: nhapSanPhamVaLoHang(SanPham sp, QuyDoiDonVi qd, LoHang lo)`
- **`src/dao/PhanCaDAO.java`** (`142 LOC`, sha:`65e23b11`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, entity.TaiKhoan, utils.DBConnection`
  - Public API: `L20: getAllCaLamViec()` | `L40: getAllPhanCong()` | `L92: insertPhanCong(BangPhanCong pc)` | `L114: updateCaPhanCong(String maPhanCong, String maCaMoi)` | `L124: updateGhiChu(String maPhanCong, String ghiChuMoi)` | `L134: deletePhanCong(String maPhanCong)`
- **`src/dao/PhongLuuTruDAO.java`** (`135 LOC`, sha:`ec5a7400`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.PhongLuuTru, utils.DBConnection`
  - Public API: `L15: getAllPhong()` | `L47: updatePhong(PhongLuuTru p)`
- **`src/dao/SanPhamDAO.java`** (`456 LOC`, sha:`e9273a18`, owner:`TDat`, status:`pending`)
  - Imports: `entity.*, utils.DBConnection`
  - Public API: `L52: getAllSanPham()` | `L59: getAllSanPham(int limit)` | `L79: layDanhSachSanPhamVaQuyDoi(int limit)` | `L135: getSanPhamById(String maSanPham)` | `L154: findByMaVachHoacMaSP(String keyword)` | `L178: insertSanPham(SanPham sp)` | `L200: updateSanPham(SanPham sp)` | `L222: deleteSanPham(String maSanPham)` | `L261: getQuyDoiBySanPham(String maSanPham)` | `L289: insertQuyDoi(QuyDoiDonVi qd)` | `L307: updateQuyDoi(QuyDoiDonVi qd)` | `L322: deleteQuyDoi(String maQuyDoi)` (+6 more)
- **`src/dao/TaiKhoanDAO.java`** (`215 LOC`, sha:`d388bc88`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.TaiKhoan, utils.DBConnection`
  - Public API: `L23: findByMaTaiKhoan(String maTaiKhoan)` | `L40: findBySoDienThoai(String soDienThoai)` | `L57: findBySoDienThoaiVaEmail(String soDienThoai, String email)` | `L75: findByTenDangNhap(String tenDangNhap)` | `L89: kiemTraDangNhap(String soDienThoai, String matKhauHash)` | `L107: doiMatKhau(String maTaiKhoan, String matKhauMoiHash)` | `L120: doiMatKhauTheoSoDienThoai(String soDienThoai, String matKhauMoiHash)` | `L133: toggleTrangThai(String maTaiKhoan, boolean trangThaiMoi)` | `L147: updateVaiTro(String maTaiKhoan, String vaiTroMoi)` | `L161: getAllTaiKhoan()` | `L177: insertTaiKhoan(TaiKhoan tk)` | `L195: deleteTaiKhoan(String maTaiKhoan)`
- **`src/dao/TheSpaPassDAO.java`** (`166 LOC`, sha:`e384397b`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.TheSpaPass, utils.DBConnection`
  - Public API: `L17: getAllTheSpaPass()` | `L44: getTheSpaPassBySdt(String sdt)` | `L73: findByMaThe(String maThe)` | `L102: insertTheSpaPass(TheSpaPass the)` | `L121: updateTheSpaPass(TheSpaPass the)` | `L134: suDungMotBuoi(String maThe, String maHoaDon, String maNhanVien, String ghiChu)`
- **`src/dao/ThuCungDAO.java`** (`419 LOC`, sha:`aaffefeb`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `entity.HoSoSucKhoe, entity.HoSoThuCung, entity.KhachHang, entity.NhanVien, entity.ThuCung, utils.DBConnection`
  - Public API: `L26: getAllHoSoThuCung()` | `L30: getAllHoSoThuCung(int limit)` | `L80: timKiemHoSoThuCung(String keyword, int limit)` | `L139: getThuCungByKhachHang(String maKhachHang)` | `L168: getThuCungById(String maThuCung)` | `L193: insertThuCung(ThuCung tc, String maKhachHang, String soMicrochip)` | `L242: updateThuCung(ThuCung tc)` | `L258: deleteThuCung(String maThuCung)` | `L290: getAllHoSoSucKhoe()` | `L294: getAllHoSoSucKhoe(int limit)` | `L343: insertHoSoSucKhoe(HoSoSucKhoe sk)` | `L364: updateHoSoSucKhoe(HoSoSucKhoe sk)` (+2 more)

### Package `src/bus/` (13 files)

- **`src/bus/BanHangBus.java`** (`751 LOC`, sha:`0af27f66`, owner:`Minh To`, status:`pending`)
  - Imports: `dao.HoaDonDAO, dao.KhachHangDAO, dao.LoHangDAO, entity.ChiTietDichVu, entity.ChiTietHoaDon, entity.ChiTietXuatLo, entity.DichVu, entity.HoaDon, entity.KhachHang, entity.LoHang` ...
  - Public API: `L36: getCachedKhachHang()` | `L59: dongBoKhachHangTuDatabase()` | `L63: dongBoKhachHangTuDatabase(boolean force)` | `L75: BanHangBus()` | `L88: khoiTaoHoaDonMoi(String maHoaDon, NhanVien nhanVien)` | `L102: getHoaDonHienTai()` | `L123: CatalogItem()` | `L132: layDanhSachMatHangCatalog()` | `L177: layTatCaHoaDon()` | `L189: luuHoaDonPOS(HoaDon hd)` | `L201: luuPhieuDoiTra(PhieuDoiTra pdt)` | `L211: luuHoaDonKemDoiTra(HoaDon hd, PhieuDoiTra pdt)` (+22 more)
- **`src/bus/DangNhapBus.java`** (`246 LOC`, sha:`fe461599`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.NhanVienDAO, dao.TaiKhoanDAO, entity.NhanVien, entity.TaiKhoan, utils.PasswordHasher`
  - Public API: `L23: DangNhapBus()` | `L36: KetQuaDangNhap(boolean thanhCong, String thongDiep, NhanVien nhanVien)` | `L42: isThanhCong()` | `L46: getThongDiep()` | `L50: getNhanVien()` | `L58: chuanHoaSoDienThoai(String sdt)` | `L71: xuLyDangNhap(String soDienThoaiHoacMa, String matKhau)` | `L139: xacThucQuenMatKhau(String soDienThoai, String email)` | `L164: sinhMaOTP()` | `L172: datLaiMatKhau(String soDienThoai, String matKhauMoi)` | `L189: doiMatKhau(String maHoacSdt, String matKhauCu, String matKhauMoi)` | `L227: getCurrentUser()` (+2 more)
- **`src/bus/DoiTraBus.java`** (`124 LOC`, sha:`c868b2e0`, owner:`Minh To`, status:`pending`)
  - Imports: `dao.HoaDonDAO, entity.PhieuDoiTra`
  - Public API: `L19: DoiTraBus()` | `L26: layMapSoLuongDaTra(String maHoaDon)` | `L36: luuPhieuDoiTra(PhieuDoiTra pdt, String sdtKhachHang, int diemKhauTru)` | `L100: luuPhieuDoiTra(PhieuDoiTra pdt)` | `L104: hoaDonGocCoThanhVien(String maHoaDon)`
- **`src/bus/GiaoCaBus.java`** (`279 LOC`, sha:`335344e4`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.BangGiaoCaDAO, entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien`
  - Public API: `L24: GiaoCaBus()` | `L31: layCaBanGiaoGanNhat()` | `L43: tinhDoanhThuTienMatTuThoiDiem(LocalDateTime mocThoiGian)` | `L55: tinhDoanhThuChuyenKhoanTuThoiDiem(LocalDateTime mocThoiGian)` | `L67: tinhTongTienHoanTraTuThoiDiem(LocalDateTime mocThoiGian)` | `L81: tinhHoanTraTrongCa(LocalDateTime batDau, LocalDateTime ketThuc, String maNhanVien)` | `L88: layToanBoLichSuGiaoCa()` | `L100: phatSinhMaGiaoCa()` | `L111: luuBangGiaoCa(BangGiaoCa bgc)` | `L148: timMaCaDaGiao(String maNhanVien, String maCa, java.time.LocalDate ngay)` | `L156: timGiaoCaTrongNgay(String maNV, LocalDate ngay, String maCa)` | `L168: layDanhSachCaChoDuyet()` (+6 more)
- **`src/bus/KhachHangBus.java`** (`50 LOC`, sha:`b05ba299`, owner:`Minh To`, status:`pending`)
  - Imports: `dao.KhachHangDAO, entity.KhachHang`
  - Public API: `L16: KhachHangBus()` | `L23: timKhachHangTheoSoDienThoai(String soDienThoai)` | `L36: layEmailKhachHang(String soDienThoai)` | `L47: luuHoacCapNhatKhachHang(String sdt, String hoTen, int diemMoi)`
- **`src/bus/KhoLoHangBus.java`** (`300 LOC`, sha:`05fcdbe8`, owner:`TDat`, status:`pending`)
  - Imports: `dao.LoHangDAO, dao.SanPhamDAO, entity.DanhMucHang, entity.DonViTinh, entity.LoHang, entity.NhaCungCap, entity.QuyDoiDonVi, entity.SanPham`
  - Public API: `L29: KhoLoHangBus()` | `L37: layDanhSachSanPham()` | `L41: layDanhSachSanPham(int limit)` | `L53: layDanhSachSanPhamVaQuyDoi(int limit)` | `L62: layDanhSachDanhMuc()` | `L71: layDanhSachDonViTinh()` | `L80: layDanhSachNhaCungCap()` | `L92: layQuyDoiBySanPham(String maSP)` | `L104: laySanPhamById(String maSP)` | `L116: themSanPham(SanPham sp)` | `L131: themDonViTinh(entity.DonViTinh dvt)` | `L146: themQuyDoi(QuyDoiDonVi qd)` (+12 more)
- **`src/bus/NhanVienBus.java`** (`142 LOC`, sha:`c7367125`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.NhanVienDAO, entity.NhanVien, entity.TaiKhoan, utils.MaTuSinhHelper, utils.PasswordHasher`
  - Public API: `L22: NhanVienBus()` | `L29: layDanhSachNhanVien()` | `L67: doiVaiTro(String maNVHoacSdt, String vaiTroMoi)` | `L82: resetMatKhau(String maNVHoacSdt, String matKhauMoi)` | `L99: toggleTrangThai(String maNVHoacSdt)` | `L128: layDanhSachKtvHoatDong()`
- **`src/bus/PetHotelBus.java`** (`86 LOC`, sha:`16bc2cf6`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `dao.PhongLuuTruDAO, entity.PhongLuuTru`
  - Public API: `L18: PetHotelBus()` | `L25: layDanhSachPhong()` | `L37: capNhatPhong(PhongLuuTru phong)` | `L50: luuLichSuLuuTru(PhongLuuTru p, long soNgay, long tongTien)` | `L64: hoanTatCheckOutDaThanhToan(PhongLuuTru p, long soNgay, long tongTien, String maHoaDon)` | `L77: demSoPhongDangLuuTru()`
- **`src/bus/PhanCaBus.java`** (`345 LOC`, sha:`ae5a30e8`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, utils.UserSession`
  - Public API: `L26: PhanCaBus()` | `L46: dongBoPhanCongTuDatabase()` | `L118: layDanhSachCaLamViec()` | `L122: timCaTheoMa(String maCa)` | `L129: layPhanCongTrongTuan(LocalDate monday)` | `L140: layPhanCongTheoNhanVien(String maNV, LocalDate monday)` | `L153: timPhanCong(String maNV, LocalDate ngay)` | `L164: timPhanCong(String maNV, LocalDate ngay, String maCa)` | `L177: layPhanCongTheoNhanVienVaNgay(String maNV, LocalDate ngay)` | `L190: laHaiCaLienTiep(CaLamViec caA, CaLamViec caB)` | `L205: xepCaLamViec(NhanVien nv, CaLamViec ca, LocalDate ngay, String ghiChu)` | `L253: layPhanCongTheoCaVaNgay(String maCa, LocalDate ngay)` (+5 more)
- **`src/bus/SpaPassBus.java`** (`223 LOC`, sha:`b98e1ad9`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `dao.TheSpaPassDAO, entity.TheSpaPass`
  - Public API: `L23: dongBoDuLieuTuDatabase()` | `L42: timTheKhaDung(String sdt)` | `L64: suDungMotBuoi(String sdt)` | `L69: suDungMotBuoi(String maTheOrSdt, String maHD, String ghiChu)` | `L92: kichHoatTheMoi(String sdt, String tenKhach, String tenGoi, int soBuoi, long donGia)` | `L146: layTatCaThe()` | `L150: timTheTheoMa(String maThe)` | `L160: napThemBuoiChoThe(String maThe, int soBuoi, int soNgayGiaHan)` | `L200: capNhatTrangThai(TheSpaPass the)` | `L214: isKhaDung(TheSpaPass the)` | `L218: coTheSuDung(TheSpaPass the)`
- **`src/bus/TaiChinhHoaDonBus.java`** (`102 LOC`, sha:`25741654`, owner:`Minh To`, status:`pending`)
  - Public API: `L37: getTongTienHang()` | `L38: getGiamGia()` | `L39: getTienDoiDiem()` | `L40: getTienBuTruDoiTra()` | `L41: getTienPhaiThanhToan()` | `L42: getTienHoanDoiTra()` | `L84: chuanHoaPhuongThucHoan(String phuongThuc, boolean coTienHoan)`
- **`src/bus/ThongKeBus.java`** (`204 LOC`, sha:`2c7f53f6`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `dao.BaoCaoThongKeDAO, dao.BaoCaoThongKeDAO.*, dao.HoaDonDAO`
  - Public API: `L21: ThongKeBus()` | `L26: layBaoCaoDoanhThu(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L35: layBaoCaoDoanhThu(LocalDate tuNgay, LocalDate denNgay)` | `L39: layTopBanChay(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L48: layTopBanChay(LocalDate tuNgay, LocalDate denNgay)` | `L52: layHieuSuatNhanSu(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L61: layHieuSuatNhanSu(LocalDate tuNgay, LocalDate denNgay)` | `L65: layThongKeKhachHang()` | `L74: layHotelSummary()` | `L83: layDoiTraSummary(LocalDateTime tuNgay, LocalDateTime denNgay)` | `L92: layDoiTraSummary(LocalDate tuNgay, LocalDate denNgay)` | `L96: layLoHangFefo()` (+7 more)
- **`src/bus/ThuCungBus.java`** (`214 LOC`, sha:`ee8120d8`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `dao.LichHenDAO, dao.ThuCungDAO, entity.*`
  - Public API: `L24: ThuCungBus()` | `L30: layDanhSachHoSoThuCung()` | `L34: layDanhSachHoSoThuCung(int limit)` | `L44: timKiemHoSoThuCung(String keyword)` | `L56: timHoSoTheoSoDienThoai(String soDienThoai)` | `L70: themThuCung(ThuCung tc, String maKhachHang, String soMicrochip)` | `L89: themThuCungTheoSdtChu(ThuCung tc, String tenChu, String sdtChu, String soMicrochip)` | `L111: layDanhSachHoSoSucKhoe()` | `L115: layDanhSachHoSoSucKhoe(int limit)` | `L126: themHoSoSucKhoe(HoSoSucKhoe sk)` | `L140: layDanhSachLichHen()` | `L151: datLichHenMoi(LichHen lh)` (+2 more)

### Package `src/gui/` (23 files)

- **`src/gui/BanGiaoCaPanel.java`** (`1211 LOC`, sha:`c3cdc740`, owner:`Le Anh Minh`, status:`pending` | **FLAGS:** LARGE-FILE (1211 LOC - read by line range only))
  - Imports: `bus.DangNhapBus, bus.GiaoCaBus, bus.PhanCaBus, entity.BangGiaoCa, entity.CaLamViec, entity.NhanVien, entity.TaiKhoan, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L71: BanGiaoCaPanel()` | `L373: isCellEditable(int row, int col)` | `L409: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L465: lamMoiDuLieuCaHienTai()` | `L634: dongBoLichSuGiaoCaTuDatabase()` | `L678: thucHienGiaoCa()`
- **`src/gui/BanHangPOSPanel.java`** (`4444 LOC`, sha:`4f03a63a`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (4444 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.SpaPassBus, entity.DoiTraTransferData, entity.KhachHang, entity.TheSpaPass, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Sub-Tabs: `L847: 📦 Hàng Hóa Bán Lẻ` | `L848: ✂️ Dịch Vụ Spa & Chăm Sóc`
  - Public API: `L137: dongBoLichSuHoaDonTuDatabase()` | `L215: layDanhSachHoaDonDaThanhToan()` | `L220: laHoaDonHomNay(HoaDonDaThanhToan hd)` | `L227: coSanPhamBanLe(HoaDonDaThanhToan hd)` | `L238: coDichVuSpa(HoaDonDaThanhToan hd)` | `L249: laHoaDonHopLe(HoaDonDaThanhToan hd)` | `L259: tinhTongDoanhThuHomNay()` | `L270: demTongSoHoaDonHomNay()` | `L280: demSoDonBanLeHomNay()` | `L292: demSoDonDichVuHomNay()` | `L311: tinhDoanhThuDichVuSpaHomNay()` | `L327: tinhDoanhThuHangHoaHomNay()` (+62 more)
- **`src/gui/BaoCaoThongKeDialog.java`** (`350 LOC`, sha:`37891ba1`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.ThongKeBus, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Sub-Tabs: `L122: Doanh thu & Lợi nhuận` | `L123: Top Bán chạy` | `L124: Hiệu suất KTV & Nhân sự` | `L125: Khách VIP & Điểm` | `L126: Pet Hotel & Đổi trả` | `L127: Cảnh báo FEFO` | `L128: Xuất - Nhập - Tồn` | `L130: Không có quyền`
  - Public API: `L42: BaoCaoThongKeDialog(Frame parent, int defaultTabIndex)` | `L48: moHopThoaiBaoCao(Component parentComp, int tabIndex)`
- **`src/gui/BarChartPanel.java`** (`296 LOC`, sha:`32cd10b2`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.ThongKeBus, utils.IconHelper, utils.ThemeColors`
  - Public API: `L36: DayData(String dayLabel, String dateLabel, long revenue, int orders)` | `L48: BarChartPanel()` | `L80: napDuLieuThucTe()` | `L114: capNhatDoanhThuHomNay(long doanhThuHomNay, int soDonHomNay)` | `L138: ChartCanvas()` | `L146: mouseMoved(MouseEvent e)`
- **`src/gui/ChonDichVuDialog.java`** (`251 LOC`, sha:`00b3b281`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.NhanVienBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors`
  - Public API: `L48: ChonDichVuDialog(Frame parent, String maDichVu, String tenDichVu, long giaCoBan, String thoiLuong, OnDichVuSelectedListener listener)`
- **`src/gui/DatLichHenDialog.java`** (`728 LOC`, sha:`dc1ec61a`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.ThuCungBus, entity.*, utils.IconHelper, utils.ThemeColors`
  - Public API: `L61: DatLichHenDialog(Frame parent, ThuCungBus controller, Runnable onSuccessCallback)` | `L725: isConfirmed()`
- **`src/gui/DoiTraHangPanel.java`** (`1060 LOC`, sha:`d1ac837a`, owner:`Minh To`, status:`pending` | **FLAGS:** LARGE-FILE (1060 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.DoiTraBus, entity.DoiTraTransferData, entity.KhachHang, utils.IconHelper, utils.ThemeColors`
  - Public API: `L69: DoiTraHangPanel()` | `L238: getColumnClass(int columnIndex)` | `L245: isCellEditable(int row, int column)` | `L483: lamMoiGiaoDien()` | `L517: isCellEditable(int r, int c)` | `L711: thucHienXacNhanDoiTra()`
- **`src/gui/DonutChartPanel.java`** (`313 LOC`, sha:`0486bb67`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L31: SliceData(String name, double percentage, long revenue, Color color)` | `L45: DonutChartPanel()` | `L96: capNhatCoCauDoanhThu(long dtSpa, long dtHangHoa, long dtKhac, int dichVuXong, int tongDichVu)` | `L229: DonutCanvas()`
- **`src/gui/EmailPreviewDialog.java`** (`126 LOC`, sha:`f8e64ead`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L21: EmailPreviewDialog(Window owner, String toEmail, String tieuDe, String htmlContent)` | `L123: isDaGuiThanhCong()`
- **`src/gui/HoaDonPreviewDialog.java`** (`490 LOC`, sha:`478b56fb`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L144: isCellEditable(int r, int c)`
- **`src/gui/KhoLoHangPanel.java`** (`991 LOC`, sha:`6a122167`, owner:`TDat`, status:`pending` | **FLAGS:** LARGE-FILE (991 LOC - read by line range only))
  - Imports: `utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Sub-Tabs: `L207: Sản phẩm & Đơn vị tính Quy đổi` | `L209: Quản lý Lô hàng & Hạn sử dụng (FEFO)` | `L211: Điểm Tái Đặt Hàng (ROP) & Đề Xuất Nhập Kho`
  - Public API: `L49: LoHangRecord(String soLo, String maSP, String tenSP, String nhaCungCap, String ngaySX, String hanSD, String giaNhap, int soLuongNhap, int soLuongTon, String donVi, String trangThaiFEFO)` | `L107: layDanhSachLoHangFEFO()` | `L112: demSoLoCanhBaoFEFO()` | `L116: dongBoLoHangTuDatabase()` | `L126: truTonKhoTheoFEFO(String maSP, int soLuongMua)` | `L153: congTonKho(String maSP, int soLuongHoan)` | `L190: KhoLoHangPanel()` | `L217: chonTabSanPham()` | `L221: chonTabLoHangFEFO()` | `L225: moTabCanhBaoHanDung()` | `L233: chonTabDiemDatHangROP()` | `L270: isCellEditable(int row, int col)` (+18 more)
- **`src/gui/LichPhanCaPanel.java`** (`1083 LOC`, sha:`6f3ebeb2`, owner:`Le Anh Minh`, status:`pending` | **FLAGS:** LARGE-FILE (1083 LOC - read by line range only))
  - Imports: `bus.PhanCaBus, entity.BangPhanCong, entity.CaLamViec, entity.NhanVien, utils.IconHelper, utils.LichPhanCaExcelExporter, utils.ThemeColors, utils.UserSession`
  - Public API: `L62: LichPhanCaPanel()` | `L66: LichPhanCaPanel(PhanCaBus controller)` | `L78: thucHienPhanCa()` | `L82: traCuuLichCaNhan()` | `L285: isCellEditable(int row, int column)` | `L305: mouseClicked(MouseEvent e)` | `L323: mousePressed(MouseEvent e)` | `L335: mouseReleased(MouseEvent e)` | `L381: taiDuLieuMaTran()` | `L951: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L982: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)`
- **`src/gui/LoginForm.java`** (`509 LOC`, sha:`b932c826`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.DangNhapBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors`
  - Public API: `L31: LoginForm()` | `L62: keyPressed(KeyEvent e)` | `L198: getForeground()` | `L216: mouseEntered(java.awt.event.MouseEvent e)` | `L221: mouseExited(java.awt.event.MouseEvent e)` | `L496: main(String[] args)`
- **`src/gui/MainDashboard.java`** (`789 LOC`, sha:`cf44df76`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `bus.DangNhapBus, entity.NhanVien, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L68: MainDashboard()` | `L75: MainDashboard(NhanVien nhanVien)` | `L362: mouseEntered(java.awt.event.MouseEvent e)` | `L372: mouseExited(java.awt.event.MouseEvent e)` | `L411: getOrInitPanel(String cardName)` | `L479: getTongQuanPanel()` | `L480: getBanHangPOSPanel()` | `L481: getQuanLyLichHenPanel()` | `L482: getThuCungDichVuPanel()` | `L483: getKhoLoHangPanel()` | `L484: getQuanLyNhanVienPanel()` | `L485: getBanGiaoCaPanel()` (+8 more)
- **`src/gui/NhapSanPhamVaLoHangDialog.java`** (`566 LOC`, sha:`5847e491`, owner:`TDat`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L48: NhapSanPhamVaLoHangDialog(Frame parent, OnNhapHangThanhCongListener listener)`
- **`src/gui/PetHotelPanel.java`** (`1047 LOC`, sha:`1a682df1`, owner:`Hong Ngoc`, status:`pending` | **FLAGS:** LARGE-FILE (1047 LOC - read by line range only))
  - Imports: `entity.PhongLuuTru, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L47: dongBoPhongTuDatabase()` | `L60: dongBoVaLamMoiGiaoDien()` | `L73: luuPhongXuongDB(PhongLuuTru p)` | `L94: PetHotelPanel()` | `L252: capNhatSoLieuKPI()` | `L371: mouseClicked(MouseEvent e)` | `L378: mouseEntered(MouseEvent e)` | `L388: mouseExited(MouseEvent e)` | `L840: insertUpdate(javax.swing.event.DocumentEvent e)` | `L841: removeUpdate(javax.swing.event.DocumentEvent e)` | `L842: changedUpdate(javax.swing.event.DocumentEvent e)` | `L1026: hoanTatCheckOutSauThanhToan(String maPhong, String maHoaDon)` (+1 more)
- **`src/gui/QuanLyLichHenPanel.java`** (`751 LOC`, sha:`fa6f34ff`, owner:`Hong Ngoc`, status:`pending`)
  - Imports: `bus.ThuCungBus, entity.ChiTietLichHen, entity.LichHen, utils.IconHelper, utils.ThemeColors, utils.UserSession`
  - Public API: `L58: QuanLyLichHenPanel()` | `L62: QuanLyLichHenPanel(ThuCungBus controller)` | `L155: insertUpdate(DocumentEvent e)` | `L157: removeUpdate(DocumentEvent e)` | `L159: changedUpdate(DocumentEvent e)` | `L253: isCellEditable(int row, int col)` | `L282: getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)` | `L429: moDialogDatLich()` | `L435: tiepNhanLichHen()` | `L439: traCuuLichHen(String keyword)` | `L445: capNhatTienDoDichVu(String trangThai)` | `L449: taiDuLieuLichHen()`
- **`src/gui/QuanLyNhanVienPanel.java`** (`502 LOC`, sha:`0bed6b2c`, owner:`Le Anh Minh`, status:`pending`)
  - Imports: `bus.NhanVienBus, entity.NhanVien, entity.TaiKhoan, utils.IconHelper, utils.MaTuSinhHelper, utils.ThemeColors`
  - Public API: `L42: QuanLyNhanVienPanel()` | `L109: insertUpdate(DocumentEvent e)` | `L111: removeUpdate(DocumentEvent e)` | `L113: changedUpdate(DocumentEvent e)` | `L175: taiDuLieuNhanVien()` | `L328: mouseEntered(MouseEvent e)` | `L337: mouseExited(MouseEvent e)` | `L381: capNhatNhanSu()` | `L385: traCuuNhanVien(String kw)` | `L391: moDialogThemNhanVien()`
- **`src/gui/ThietLapQuyDoiDialog.java`** (`399 LOC`, sha:`2fb9e4fd`, owner:`TDat`, status:`pending`)
  - Imports: `utils.IconHelper, utils.ThemeColors`
  - Public API: `L49: QuyDoiItem(String maSP, String tenSP, String donVi, int tyLe, boolean laCoSo, long giaBan)` | `L61: ThietLapQuyDoiDialog(Frame parent, OnQuyDoiUpdatedListener listener)` | `L264: isCellEditable(int row, int col)`
- **`src/gui/ThuCungDichVuPanel.java`** (`892 LOC`, sha:`de624322`, owner:`Hong Ngoc`, status:`pending` | **FLAGS:** LARGE-FILE (892 LOC - read by line range only))
  - Imports: `bus.BanHangBus, bus.SpaPassBus, bus.ThuCungBus, entity.HoSoSucKhoe, entity.HoSoThuCung, entity.KhachHang, entity.TheSpaPass, entity.ThuCung, utils.IconHelper, utils.ThemeColors`
  - Sub-Tabs: `L69: Hồ sơ Thú cưng & Microchip` | `L71: Hồ sơ Sức khỏe & Thể trạng` | `L73: Lịch hẹn & Phân công KTV` | `L75: Khách hàng Thành viên & Điểm VIP` | `L77: Thẻ Hội Viên & Gói Spa Pass`
  - Public API: `L54: ThuCungDichVuPanel()` | `L83: chonTabHoSoThuCung()` | `L87: chonTabHoSoSucKhoe()` | `L91: chonTabLichHen()` | `L95: chonTabKhachHang()` | `L102: chonTabTheHoiVien()` | `L109: dangKyThuCungMoi()` | `L142: insertUpdate(DocumentEvent e)` | `L143: removeUpdate(DocumentEvent e)` | `L144: changedUpdate(DocumentEvent e)` | `L156: isCellEditable(int row, int col)` | `L258: isCellEditable(int row, int col)` (+16 more)
- **`src/gui/TongQuanPanel.java`** (`1042 LOC`, sha:`70e8ba5d`, owner:`Le Anh Minh`, status:`pending` | **FLAGS:** LARGE-FILE (1042 LOC - read by line range only))
  - Imports: `bus.ThuCungBus, entity.ChiTietLichHen, entity.DichVu, entity.LichHen, entity.NhanVien, entity.ThuCung, utils.IconHelper, utils.ThemeColors`
  - Public API: `L92: TongQuanPanel()` | `L207: componentShown(ComponentEvent e)` | `L219: lamMoiDuLieuDashboardAll()` | `L228: lamMoiDuLieuDashboard()` | `L516: mouseClicked(java.awt.event.MouseEvent e)` | `L580: isCellEditable(int row, int column)` | `L587: mouseClicked(java.awt.event.MouseEvent e)` | `L610: isCellEditable(int row, int column)` | `L617: mouseClicked(java.awt.event.MouseEvent e)` | `L699: isCellEditable(int row, int col)` | `L719: isCellEditable(int row, int col)` | `L797: isCellEditable(int row, int col)` (+6 more)
- **`src/gui/VietQRDialog.java`** (`530 LOC`, sha:`18560687`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.ThemeColors`
  - Public API: `L53: VietQRDialog(Frame parent, String maHoaDon, long tongThanhToan, String tenKhach)` | `L68: xacNhanThanhToanVietQR(Component parentComp, String maHD, long tongTien, String tenKhach)` | `L76: isXacNhanThanhCong()`
- **`src/gui/VNPayDialog.java`** (`480 LOC`, sha:`ed0baa40`, owner:`Minh To`, status:`pending`)
  - Imports: `utils.ThemeColors, utils.VNPayHelper`
  - Public API: `L55: VNPayDialog(Frame parent, String maHoaDon, long tongThanhToan, String tenKhach)` | `L66: xacNhanThanhToanVNPay(Component parentComp, String maHD, long tongTien, String tenKhach)` | `L74: isXacNhanThanhCong()` | `L93: handle(HttpExchange exchange)` | `L189: windowClosing(WindowEvent e)`

### Package `src/utils/` (12 files)

- **`src/utils/BootstrapAdminAccount.java`** (`342 LOC`, sha:`e87a4715`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `entity.TaiKhoan`
  - Public API: `L35: main(String[] args)` | `L83: handleBootstrapAdmin()` | `L172: handleResetPassword(String maTaiKhoan)` | `L321: validatePasswordComplexity(char[] password)`
- **`src/utils/CsvHelper.java`** (`15 LOC`, sha:`353737f8`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L7: cell(Object value)`
- **`src/utils/DBConnection.java`** (`176 LOC`, sha:`1231e57b`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L90: getConnection()` | `L95: getNewConnection()` | `L129: isDatabaseAvailable()` | `L141: isOfflineMode()` | `L145: retryConnection()` | `L152: closeConnection()` | `L166: main(String[] args)`
- **`src/utils/EmailThongBaoHelper.java`** (`312 LOC`, sha:`d70ef68f`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L32: napCauHinh()` | `L64: isSmtpConfigured()` | `L71: guiEmail(String toEmail, String tieuDe, String htmlContent)` | `L148: moHopThoaiGuiEmail(Window owner, String toEmail, String tieuDe, String htmlContent)` | `L292: taoEmailKhoiPhucMatKhau(String hoTen, String sdt, String maTK, String maOtp)`
- **`src/utils/IconHelper.java`** (`854 LOC`, sha:`92f90d3e`, owner:`Shared Kernel`, status:`pending` | **FLAGS:** LARGE-FILE (854 LOC - read by line range only))
  - Public API: `L77: getIcon(String name, int size, Color color)` | `L102: getVectorIcon(String name, int size, Color color)` | `L110: getIcon(String name, int size)` | `L117: getIcon(String name)` | `L124: getPrimaryIcon(String name, int size)` | `L133: loadImage(String relativePath, int width, int height, String fallbackVectorIcon)` | `L232: renderVectorIcon(String name, int size, Color color)` | `L831: main(String[] args)`
- **`src/utils/LichPhanCaExcelExporter.java`** (`123 LOC`, sha:`2d40532b`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L16: export(Path output, String sheetName, List<List<String>> rows)`
- **`src/utils/MaTuSinhHelper.java`** (`235 LOC`, sha:`be6697e9`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L86: sinhMaNhanVien()` | `L93: sinhMaSanPham()` | `L100: sinhMaDichVu()` | `L107: sinhMaQuyDoi()` | `L114: sinhSoLo()` | `L118: sinhSoLo(String maSP)` | `L127: sinhMaGiaoCa()` | `L134: sinhMaPhanCong()` | `L141: sinhMaHoaDon(String maNhanVien)` | `L159: sinhMaPhieuDoiTra()` | `L168: sinhMaLichHen()` | `L177: sinhMaKhachHang()` (+5 more)
- **`src/utils/PasswordHasher.java`** (`161 LOC`, sha:`9ae8408e`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L30: hashPBKDF2(char[] password)` | `L44: hashPBKDF2(String password)` | `L54: hashSHA256(String input)` | `L75: verifyPassword(String rawPassword, String storedHash)` | `L110: needsUpgrade(String storedHash)`
- **`src/utils/ThemeColors.java`** (`273 LOC`, sha:`6882fee7`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L128: RoundedBorder(Color color, int radius, int thickness)` | `L134: RoundedBorder(Color color, int radius)` | `L139: getBorderInsets(Component c)` | `L144: isBorderOpaque()` | `L149: paintBorder(Component c, Graphics g, int x, int y, int width, int height)` | `L162: createCardBorder(int top, int left, int bottom, int right)` | `L172: createCardBorder()` | `L179: createInputBorder()` | `L190: createPrimaryButton(String text, Icon icon)` | `L205: mouseEntered(java.awt.event.MouseEvent e)` | `L211: mouseExited(java.awt.event.MouseEvent e)` | `L222: createSecondaryButton(String text, Icon icon)` (+3 more)
- **`src/utils/TrangThaiCuocHen.java`** (`90 LOC`, sha:`b0f37498`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L26: moTa()` | `L30: getBgColor()` | `L34: getFgColor()` | `L42: fromString(String raw)` | `L71: isCaQuaGio(LocalDateTime thoiGianHen, TrangThaiCuocHen st, int thoiLuongPhut)`
- **`src/utils/UserSession.java`** (`272 LOC`, sha:`89be4b9b`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `entity.NhanVien, entity.TaiKhoan`
  - Public API: `L23: getCode()` | `L27: getDescription()` | `L32: fromString(String roleStr)` | `L73: initSession(NhanVien nhanVien)` | `L84: getCurrentUser()` | `L88: getCurrentRole()` | `L92: getUserId()` | `L96: getFullName()` | `L100: getRoleCode()` | `L104: getRoleDescription()` | `L108: isQuanLy()` | `L112: isBanHang()` (+26 more)
- **`src/utils/VNPayHelper.java`** (`186 LOC`, sha:`f989bd72`, owner:`Shared Kernel`, status:`pending`)
  - Public API: `L35: napCauHinh()` | `L52: getTmnCode()` | `L53: getHashSecret()` | `L54: getPayUrl()` | `L55: getReturnPort()` | `L56: getReturnPath()` | `L61: hmacSHA512(String key, String data)` | `L82: taoUrlThanhToan(String maHD, long soTienVnd, String returnUrl)` | `L152: xacThucChuKy(Map<String, String> fields)`

### Package `src/run/` (1 files)

- **`src/run/Main.java`** (`103 LOC`, sha:`652ec42d`, owner:`Shared Kernel`, status:`pending`)
  - Imports: `gui.LoginForm`
  - Public API: `L13: main(String[] args)`
