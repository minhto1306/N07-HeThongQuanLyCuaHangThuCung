package bus;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import dao.HoaDonDAO;
import dao.KhachHangDAO;
import dao.LoHangDAO;
import entity.ChiTietDichVu;
import entity.ChiTietHoaDon;
import entity.ChiTietXuatLo;
import entity.DichVu;
import entity.DonTam;
import entity.HoaDon;
import entity.HotelCheckoutSnapshot;
import entity.KhachHang;
import entity.LichHen;
import entity.LoHang;
import entity.NhanVien;
import entity.PhieuDoiTra;
import entity.QuyDoiDonVi;
import entity.SanPham;
import entity.TheSpaPass;
import entity.ThuCung;

//  xử lý bán hàng và khách hàng
public class BanHangBus {

	// Cache khách hàng với Double-Checked Locking và TTL 30 giây (tránh race condition và giảm tải DB)
	private static final long KHACH_HANG_CACHE_TTL_MS = 30_000L;
	private static volatile List<KhachHang> DANH_SACH_KHACH_HANG = Collections.emptyList();
	private static volatile long lastSyncKhachHangTime = 0L;
	private static final KhachHangDAO STATIC_KH_DAO = new KhachHangDAO();

	public static List<KhachHang> getCachedKhachHang() {
		long now = System.currentTimeMillis();
		if (DANH_SACH_KHACH_HANG.isEmpty() || now - lastSyncKhachHangTime > KHACH_HANG_CACHE_TTL_MS) {
			synchronized (BanHangBus.class) {
				if (DANH_SACH_KHACH_HANG.isEmpty() || now - lastSyncKhachHangTime > KHACH_HANG_CACHE_TTL_MS) {
					try {
						List<KhachHang> dbList = STATIC_KH_DAO.getAllKhachHang();
						if (dbList != null) {
							DANH_SACH_KHACH_HANG = Collections.unmodifiableList(new ArrayList<>(dbList));
						} else {
							DANH_SACH_KHACH_HANG = Collections.emptyList();
						}
						lastSyncKhachHangTime = System.currentTimeMillis();
					} catch (SQLException e) {
						lastSyncKhachHangTime = System.currentTimeMillis(); // Tránh dồn dập query khi DB lỗi
						System.err.println("Lỗi nạp cache khách hàng: " + e.getMessage());
					}
				}
			}
		}
		return DANH_SACH_KHACH_HANG;
	}

	public static void dongBoKhachHangTuDatabase() {
		dongBoKhachHangTuDatabase(true);
	}

	public static synchronized void dongBoKhachHangTuDatabase(boolean force) {
		if (force) {
			lastSyncKhachHangTime = 0L;
		}
		getCachedKhachHang();
	}

	private final HoaDonDAO hoaDonDAO;
	private final LoHangDAO loHangDAO;
	private final KhachHangDAO khachHangDAO;
	private HoaDon hoaDonHienTai;
	private String lastErrorMessage = "";

	public BanHangBus() {
		this.hoaDonDAO = new HoaDonDAO();
		this.loHangDAO = new LoHangDAO();
		this.khachHangDAO = new KhachHangDAO();
		// Mặc định khởi tạo ngay một phiên hóa đơn trắng khi mở màn hình POS
		khoiTaoHoaDonMoi(null, null);
	}

	public String getLastErrorMessage() {
		return lastErrorMessage;
	}

	public void kiemTraSchemaThanhToan() throws SQLException {
		hoaDonDAO.kiemTraSchemaThanhToan();
	}

	/**
	 * Khởi tạo một phiên hóa đơn mới tại quầy
	 */
	// Khởi tạo phiên hóa đơn mới tại quầy: gán mã chuẩn, thời gian tạo và nhân viên
	// thu ngân trực ca
	public void khoiTaoHoaDonMoi(String maHoaDon, NhanVien nhanVien) {
		NhanVien nhanVienLap = nhanVien != null ? nhanVien : utils.UserSession.getCurrentUser();
		if (nhanVienLap == null || nhanVienLap.getMaNhanVien() == null) {
			throw new IllegalStateException("Phải đăng nhập trước khi mở phiên bán hàng");
		}
		// chưa có mã thì tự sinh mã theo ngày
		if (maHoaDon == null || maHoaDon.trim().isEmpty()) {
			maHoaDon = utils.MaTuSinhHelper.sinhMaHoaDon(nhanVienLap.getMaNhanVien());
		}
		// khởi tạo hóa đơn mới
		this.hoaDonHienTai = new HoaDon(maHoaDon, null, nhanVienLap, LocalDateTime.now(), BigDecimal.ZERO, "Tiền mặt",
				"Chờ thanh toán");
	}

	public HoaDon getHoaDonHienTai() {
		return hoaDonHienTai;
	}

	/**
	 * DTO đại diện cho một mặt hàng hoặc dịch vụ trên danh mục POS.
	 */
	public static class CatalogItem {
		public String ma;
		public String ten;
		public String moTa;
		public long gia;
		public String dvt;
		public int tyLe;
		public int tonCoSo;
		public int tonTheoQuyCach;
		public String tenHienThi;
		public boolean laDichVu;
		public int thoiLuongPhut;
		public String maVach;
		public String maQuyDoi;
		public boolean laDonViCoSo;
		public String loaiHang;

		public CatalogItem() {
		}
	}

	private static String asStr(Object o) {
		return o != null ? o.toString() : "";
	}

	private static long asLong(Object o) {
		if (o == null) return 0L;
		if (o instanceof BigDecimal) return ((BigDecimal) o).longValue();
		if (o instanceof Number) return ((Number) o).longValue();
		try {
			return new BigDecimal(o.toString().trim()).longValue();
		} catch (Exception e) {
			return 0L;
		}
	}

	private static int asInt(Object o, int fallback) {
		if (o == null) return fallback;
		if (o instanceof Number) return ((Number) o).intValue();
		try {
			return Integer.parseInt(o.toString().trim());
		} catch (Exception e) {
			return fallback;
		}
	}

	private static boolean asBool(Object o, boolean fallback) {
		if (o == null) return fallback;
		if (o instanceof Boolean) return (Boolean) o;
		return Boolean.parseBoolean(o.toString().trim());
	}

	/**
	 * Lấy toàn bộ danh mục sản phẩm (kèm tỷ lệ quy đổi và tồn kho) cùng các dịch vụ
	 * Spa cho POS. Hỗ trợ tương thích cả định dạng 9 cột cũ [0..8] lẫn 10 cột M3 [0..9],
	 * đồng thời phủ tồn kho thực tế còn hạn trừ phần đang giữ chỗ trong DonTam.
	 */
	public List<CatalogItem> layDanhSachMatHangCatalog() {
		List<CatalogItem> result = new ArrayList<>();
		try {
			Map<String, Integer> liveTonMap = null;
			try {
				liveTonMap = hoaDonDAO.layMapTonKhaDungThucTe(null);
			} catch (SQLException ignored) {
			}

			dao.SanPhamDAO spDao = new dao.SanPhamDAO();
			for (Object[] row : spDao.layDanhSachSanPhamCatalogPOS()) {
				if (row == null || row.length < 9) {
					continue;
				}
				CatalogItem item = new CatalogItem();
				if (row.length >= 10 && !(row[3] instanceof String)) {
					// M3 Contract [0..9]: maSanPham, tenSanPham, tenDonVi, giaBan(BigDecimal), maQuyDoi, tonCoSo, tyLeQuyDoi, maVach, laDonViCoSo, loaiHang
					item.ma = asStr(row[0]);
					item.ten = asStr(row[1]);
					item.dvt = asStr(row[2]);
					item.gia = asLong(row[3]);
					item.maQuyDoi = asStr(row[4]);
					item.tonCoSo = Math.max(0, asInt(row[5], 0));
					item.tyLe = Math.max(1, asInt(row[6], 1));
					item.maVach = asStr(row[7]);
					item.laDonViCoSo = asBool(row[8], item.tyLe == 1);
					item.loaiHang = asStr(row[9]);
					item.moTa = !item.loaiHang.isEmpty() ? item.loaiHang : "Sản phẩm chính hãng";
				} else if (row.length >= 10 && row[3] instanceof String && (row[5] instanceof Number)) {
					// Defensive fallback if M3 appended [9] after legacy [0..8]
					item.ma = asStr(row[0]);
					item.ten = asStr(row[1]);
					item.moTa = asStr(row[2]);
					item.maVach = asStr(row[3]);
					item.maQuyDoi = asStr(row[4]);
					item.gia = asLong(row[5]);
					item.dvt = asStr(row[6]);
					item.tyLe = Math.max(1, asInt(row[7], 1));
					item.tonCoSo = Math.max(0, asInt(row[8], 0));
					item.laDonViCoSo = asBool(row[9], item.tyLe == 1);
					item.loaiHang = row.length >= 11 ? asStr(row[10]) : "";
				} else {
					// Legacy 9-column [0..8]: maSP, tenSP, moTa, maVach, maQuyDoi, giaBan, tenDonVi, tyLe, tonKhoCoSo
					item.ma = asStr(row[0]);
					item.ten = asStr(row[1]);
					item.moTa = asStr(row[2]);
					item.maVach = asStr(row[3]);
					item.maQuyDoi = asStr(row[4]);
					item.gia = asLong(row[5]);
					item.dvt = asStr(row[6]);
					item.tyLe = Math.max(1, asInt(row[7], 1));
					item.tonCoSo = Math.max(0, asInt(row[8], 0));
					item.laDonViCoSo = item.tyLe == 1;
					item.loaiHang = "";
				}

				if (liveTonMap != null && !item.ma.isEmpty()) {
					item.tonCoSo = Math.max(0, liveTonMap.getOrDefault(item.ma.trim().toUpperCase(), 0));
				}
				item.tonTheoQuyCach = item.tyLe > 0 ? (item.tonCoSo / item.tyLe) : item.tonCoSo;
				item.tenHienThi = item.tyLe > 1 ? (item.ten + " (" + item.dvt + ")") : item.ten;
				item.laDichVu = false;
				result.add(item);
			}

			dao.DichVuDAO dvDao = new dao.DichVuDAO();
			for (DichVu dv : dvDao.getAllDichVu()) {
				CatalogItem item = new CatalogItem();
				item.ma = dv.getMaDichVu();
				item.ten = dv.getTenDichVu();
				item.moTa = "Dịch vụ Grooming / Spa / Khách sạn thú cưng";
				item.gia = dv.getGiaDichVu() != null ? dv.getGiaDichVu().longValue() : 0L;
				item.dvt = "Lượt";
				item.tyLe = 1;
				item.tonCoSo = 999;
				item.tonTheoQuyCach = 999;
				item.tenHienThi = item.ten;
				item.laDichVu = true;
				item.thoiLuongPhut = dv.getThoiLuongPhut();
				result.add(item);
			}

			for (entity.GoiSpaPass goi : new dao.GoiSpaPassDAO().getAllGoiSpaPass()) {
				CatalogItem item = new CatalogItem();
				item.ma = goi.getMaGoi();
				item.ten = goi.getTenGoi();
				item.moTa = "Gói Spa Pass " + goi.getSoBuoi() + " buổi (" + goi.getThoiHanNgay() + " ngày)";
				item.gia = goi.getDonGiaGoi() != null ? goi.getDonGiaGoi().longValue() : 0L;
				item.dvt = goi.getSoBuoi() + " buổi";
				item.tyLe = 1;
				item.tonCoSo = 999;
				item.tonTheoQuyCach = 999;
				item.tenHienThi = item.ten;
				item.laDichVu = true;
				result.add(item);
			}
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi đọc danh mục hàng hóa POS: " + e.getMessage());
		}
		return result;
	}

	public List<CatalogItem> timCacDonViTheoMaVachHoacMaSP(String maInput) {
		List<CatalogItem> matches = new ArrayList<>();
		if (maInput == null || maInput.trim().isEmpty()) {
			return matches;
		}
		String kw = maInput.trim();
		try {
			dao.SanPhamDAO spDao = new dao.SanPhamDAO();
			SanPham sp = spDao.findByMaVachHoacMaSP(kw);
			if (sp == null) {
				return matches;
			}
			List<QuyDoiDonVi> conversions = spDao.getQuyDoiBySanPham(sp.getMaSanPham());
			int tonCoSo = layTonCoSoKhaDung(sp.getMaSanPham());
			String loaiHang = sp.getDanhMucHang() != null && sp.getDanhMucHang().getTenDanhMuc() != null
					? sp.getDanhMucHang().getTenDanhMuc().trim()
					: "Hàng hóa";
			String maVach = sp.getMaVach() != null ? sp.getMaVach().trim() : null;
			if (maVach != null && maVach.isEmpty()) {
				maVach = null;
			}
			for (QuyDoiDonVi qd : conversions) {
				CatalogItem item = new CatalogItem();
				item.ma = asStr(sp.getMaSanPham());
				item.ten = asStr(sp.getTenSanPham());
				item.dvt = qd.getDonViTinh() != null ? asStr(qd.getDonViTinh().getTenDonVi()) : "Đơn vị";
				if (item.dvt.isEmpty()) {
					item.dvt = "Đơn vị";
				}
				BigDecimal giaBd = qd.getGiaBan() != null ? qd.getGiaBan() : sp.getGiaBanCoSo();
				item.gia = giaBd != null ? giaBd.longValue() : 0L;
				item.maQuyDoi = asStr(qd.getMaQuyDoi());
				item.tyLe = Math.max(1, qd.getTyLeQuyDoi());
				item.tonCoSo = Math.max(0, tonCoSo);
				item.tonTheoQuyCach = item.tonCoSo / item.tyLe;
				item.maVach = maVach;
				item.laDonViCoSo = qd.isLaDonViCoSo();
				item.loaiHang = loaiHang;
				item.moTa = !loaiHang.isEmpty() ? loaiHang : "Sản phẩm chính hãng";
				item.tenHienThi = item.tyLe > 1 ? (item.ten + " (" + item.dvt + ")") : item.ten;
				item.laDichVu = false;
				matches.add(item);
			}
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi tìm nhanh theo mã vạch/mã SP: " + e.getMessage());
		}
		matches.sort(Comparator.comparingInt(c -> Math.max(1, c.tyLe)));
		return matches;
	}

	public int layTonCoSoKhaDung(String maSanPham) {
		return layTonCoSoKhaDung(maSanPham, null);
	}

	public int layTonCoSoKhaDung(String maSanPham, String excludeMaDonTam) {
		if (maSanPham == null || maSanPham.isBlank()) {
			return 0;
		}
		try {
			return hoaDonDAO.layTonCoSoKhaDung(maSanPham, excludeMaDonTam);
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi layTonCoSoKhaDung: " + e.getMessage());
			return 0;
		}
	}

	public void kiemTraTonKhoGioHang(Map<String, Integer> coSoTheoSanPham, String excludeMaDonTam) {
		if (coSoTheoSanPham == null || coSoTheoSanPham.isEmpty()) {
			return;
		}
		for (Map.Entry<String, Integer> entry : coSoTheoSanPham.entrySet()) {
			String maSP = entry.getKey();
			int req = entry.getValue() != null ? entry.getValue() : 0;
			if (maSP == null || maSP.isBlank() || req <= 0) continue;
			int khaDung = layTonCoSoKhaDung(maSP, excludeMaDonTam);
			if (req > khaDung) {
				throw new IllegalStateException("Sản phẩm [" + maSP + "] vượt quá tồn kho khả dụng còn hạn ("
						+ khaDung + " đơn vị cơ sở, yêu cầu: " + req + ")!");
			}
		}
	}

	/**
	 * Lấy toàn bộ danh sách hóa đơn từ CSDL.
	 */
	public List<HoaDon> layTatCaHoaDon() {
		try {
			return hoaDonDAO.getAllHoaDon();
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi layTatCaHoaDon: " + e.getMessage());
			return Collections.emptyList();
		}
	}

	/**
	 * Thực hiện thanh toán và lưu hóa đơn POS cùng chi tiết xuất lô, trừ kho FEFO.
	 */
	public boolean luuHoaDonPOS(HoaDon hd) {
		try {
			return hoaDonDAO.thanhToanHoaDon(hd);
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi luuHoaDonPOS: " + e.getMessage());
			return false;
		}
	}

	/**
	 * Lưu phiếu đổi trả liên kết với đơn POS.
	 */
	public boolean luuPhieuDoiTra(PhieuDoiTra pdt) {
		try {
			return hoaDonDAO.luuPhieuDoiTra(pdt);
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi luuPhieuDoiTra: " + e.getMessage());
			return false;
		}
	}

	/** Lưu phiếu đổi hàng và hóa đơn mới trong cùng một transaction CSDL. */
	public boolean luuHoaDonKemDoiTra(HoaDon hd, PhieuDoiTra pdt) {
		try {
			return hoaDonDAO.thanhToanHoaDonKemDoiTra(hd, pdt);
		} catch (SQLException | RuntimeException e) {
			System.err.println("[BanHangBus] Lỗi luuHoaDonKemDoiTra: " + e.getMessage());
			return false;
		}
	}

	public boolean luuGiaoDichPosDayDu(HoaDon hd, PhieuDoiTra pdt, String maTheSuDung, entity.TheSpaPass theMoi,
			List<String> dsMaPhongHotel, List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel, int diemSuDung,
			int diemThuHoiDoTraHang) {
		return luuGiaoDichPosDayDu(hd, pdt, maTheSuDung, theMoi, dsMaPhongHotel, dsSnapshotsHotel,
				diemSuDung, diemThuHoiDoTraHang, null, null);
	}

	public boolean luuGiaoDichPosDayDu(HoaDon hd, PhieuDoiTra pdt, String maTheSuDung, entity.TheSpaPass theMoi,
			List<String> dsMaPhongHotel, List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel, int diemSuDung,
			int diemThuHoiDoTraHang, String maLichHen, String maDonTamDangXuLy) {
		return luuGiaoDichPosDayDu(hd, pdt, maTheSuDung, theMoi, dsMaPhongHotel, dsSnapshotsHotel,
				diemSuDung, diemThuHoiDoTraHang, maLichHen, maDonTamDangXuLy, null, null);
	}

	public boolean luuGiaoDichPosDayDu(HoaDon hd, PhieuDoiTra pdt, String maTheSuDung, entity.TheSpaPass theMoi,
			List<String> dsMaPhongHotel, List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel, int diemSuDung,
			int diemThuHoiDoTraHang, String maLichHen, String maDonTamDangXuLy, BigDecimal buTruDaBao,
			String maGiaoDich) {
		lastErrorMessage = "";
		if (diemSuDung < 0) {
			throw new IllegalArgumentException("Điểm sử dụng không được là số âm: " + diemSuDung);
		}
		if (hd != null && hd.getDsChiTiet() != null) {
			for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
				if (ct == null)
					continue;
				if (ct.getDonGiaLucBan() == null)
					ct.setDonGiaLucBan(BigDecimal.ZERO);
			}
		}
		if (diemThuHoiDoTraHang < 0) {
			throw new IllegalArgumentException("Điểm thu hồi do trả hàng không được là số âm: " + diemThuHoiDoTraHang);
		}
		if (maTheSuDung != null && !maTheSuDung.isBlank()) {
			String sdtHd = (hd != null && hd.getKhachHang() != null && hd.getKhachHang().getSoDienThoai() != null)
					? hd.getKhachHang().getSoDienThoai().trim()
					: "";
			if (sdtHd.isEmpty()) {
				throw new IllegalArgumentException(
						"Sử dụng thẻ Spa Pass bắt buộc phải chọn khách hàng thành viên có số điện thoại!");
			}
			try {
				TheSpaPass theDb = new dao.TheSpaPassDAO().findByMaThe(maTheSuDung.trim());
				if (theDb == null) {
					throw new IllegalArgumentException("Không tìm thấy thẻ Spa Pass [" + maTheSuDung + "]!");
				}
				String sdtThe = theDb.getSdtKhachHang() != null ? theDb.getSdtKhachHang().trim() : "";
				if (!sdtThe.equals(sdtHd)) {
					throw new IllegalArgumentException("Thẻ Spa Pass [" + maTheSuDung + "] thuộc SĐT [" + sdtThe
							+ "], không khớp khách hàng hóa đơn [" + sdtHd + "]!");
				}
			} catch (SQLException e) {
				lastErrorMessage = e.getMessage();
				throw new IllegalStateException("Lỗi kiểm tra thẻ Spa Pass: " + e.getMessage(), e);
			}
		}
		if (theMoi != null && hd != null && hd.getKhachHang() != null && hd.getKhachHang().getSoDienThoai() != null
				&& !hd.getKhachHang().getSoDienThoai().isBlank()) {
			String sdtHd = hd.getKhachHang().getSoDienThoai().trim();
			String sdtTheMoi = theMoi.getSdtKhachHang() != null ? theMoi.getSdtKhachHang().trim() : "";
			if (!sdtTheMoi.equals(sdtHd)) {
				throw new IllegalArgumentException("Số điện thoại kích hoạt Spa Pass không khớp khách hàng hóa đơn!");
			}
		}
		if (hd != null && hd.getKhachHang() != null && diemSuDung > 0) {
			KhachHang kh = timKhachHang(hd.getKhachHang().getMaKhachHang());
			if (kh == null)
				kh = timKhachHang(hd.getKhachHang().getSoDienThoai());
			if (kh != null && diemSuDung > kh.getDiemTichLuy()) {
				throw new IllegalArgumentException("Điểm sử dụng (" + diemSuDung + ") vượt quá điểm tích lũy hiện có ("
						+ kh.getDiemTichLuy() + ")");
			}
		}
		try {
			return hoaDonDAO.thanhToanHoaDonDayDu(hd, pdt, maTheSuDung, theMoi, dsMaPhongHotel, dsSnapshotsHotel,
					diemSuDung, diemThuHoiDoTraHang, maLichHen, maDonTamDangXuLy, buTruDaBao, maGiaoDich);
		} catch (SQLException e) {
			lastErrorMessage = e.getErrorCode() == 207
					? "Cấu trúc CSDL chưa khớp phiên bản Java (SQL Server 207). Hãy kiểm tra lại schema trước khi bán hàng."
					: e.getErrorCode() == 0 ? e.getMessage()
					: "SQL Server từ chối lưu giao dịch (mã " + e.getErrorCode() + "). Xem chi tiết trong Console.";
			System.err.printf("[BanHangBus] Không lưu được hóa đơn %s. SQLState=%s, code=%d%n",
					hd.getMaHoaDon(), e.getSQLState(), e.getErrorCode());
			e.printStackTrace(System.err);
			return false;
		} catch (RuntimeException e) {
			lastErrorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
			System.err.println("[BanHangBus] Lỗi luuGiaoDichPosDayDu: " + lastErrorMessage);
			return false;
		}
	}

	public boolean luuGiaoDichPosDayDu(HoaDon hd, PhieuDoiTra pdt, String maTheSuDung, entity.TheSpaPass theMoi,
			List<String> dsMaPhongHotel, int diemSuDung, int diemThuHoiDoTraHang) {
		return luuGiaoDichPosDayDu(hd, pdt, maTheSuDung, theMoi, dsMaPhongHotel, Collections.emptyList(), diemSuDung,
				diemThuHoiDoTraHang, null, null);
	}

	/**
	 * Lấy danh sách lô hàng FEFO cho một sản phẩm.
	 */
	public List<LoHang> layDanhSachLoHangFEFO(String maSP) {
		try {
			return loHangDAO.getAvailableLotsFEFO(maSP);
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi layDanhSachLoHangFEFO: " + e.getMessage());
			return Collections.emptyList();
		}
	}

	/**
	 * Lấy toàn bộ danh sách lô hàng trong hệ thống.
	 */
	public List<LoHang> layTatCaLoHang() {
		try {
			return loHangDAO.getAllLoHang();
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi layTatCaLoHang: " + e.getMessage());
			return Collections.emptyList();
		}
	}

	/**
	 * Tra cứu khách hàng thành viên theo số điện thoại, mã KH hoặc tên trực tiếp từ
	 * CSDL
	 */
	// Tra cứu nhanh khách hàng khi thu ngân nhập thông tin vào ô tìm kiếm trên quầy POS (Null-safe 100%)
	public KhachHang timKhachHang(String tuKhoa) {
		if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
			return null;
		}
		String kw = tuKhoa.trim();
		String kwLower = kw.toLowerCase();
		List<KhachHang> list = getCachedKhachHang();

		// 1. Tìm chính xác theo SĐT hoặc Mã KH
		for (KhachHang kh : list) {
			if (kh == null) continue;
			if (Objects.equals(kh.getSoDienThoai(), kw)
					|| kw.equalsIgnoreCase(Objects.toString(kh.getMaKhachHang(), ""))) {
				if (this.hoaDonHienTai != null) {
					this.hoaDonHienTai.setKhachHang(kh);
				}
				return kh;
			}
		}

		// 2. Gõ từ 3 ký tự trở lên thì tìm mờ theo SĐT hoặc Họ tên
		if (kw.length() >= 3) {
			for (KhachHang kh : list) {
			if (kh == null) continue;
				String sdt = Objects.toString(kh.getSoDienThoai(), "");
				String hoTen = Objects.toString(kh.getHoTen(), "").toLowerCase();
				if (sdt.contains(kw) || hoTen.contains(kwLower)) {
					if (this.hoaDonHienTai != null) {
						this.hoaDonHienTai.setKhachHang(kh);
					}
					return kh;
				}
			}
		}
		return null;
	}

	// Lọc danh sách khách hàng gợi ý (Autocomplete) theo từ khóa SĐT, Họ tên hoặc Mã KH (Null-safe 100%)
	public static List<KhachHang> timKiemGoiYKhachHang(String tuKhoa) {
		List<KhachHang> kq = new ArrayList<>();
		List<KhachHang> list = getCachedKhachHang();
		if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
			kq.addAll(list);
			return kq;
		}
		String kw = tuKhoa.trim().toLowerCase();
		for (KhachHang kh : list) {
			if (kh == null) continue;
			String sdt = Objects.toString(kh.getSoDienThoai(), "").toLowerCase();
			String hoTen = Objects.toString(kh.getHoTen(), "").toLowerCase();
			String maKH = Objects.toString(kh.getMaKhachHang(), "").toLowerCase();
			if (sdt.contains(kw) || hoTen.contains(kw) || maKH.contains(kw)) {
				kq.add(kh);
			}
		}
		return kq;
	}

	// Lưu mới hoặc cập nhật thông tin khách hàng và điểm tích lũy xuống SQL Server
	public static KhachHang luuHoacCapNhatKhachHang(String soDienThoai, String hoTen, int diemMoi) {
		if (soDienThoai == null || soDienThoai.trim().isEmpty()) {
			return null;
		}
		dongBoKhachHangTuDatabase(true);
		String sdt = soDienThoai.trim();
		// Cắt chuỗi an toàn nếu quá 15 ký tự để tránh lỗi tràn cột CSDL (Data
		// Truncation)
		if (sdt.length() > 15) {
			sdt = sdt.substring(0, 15);
		}

		// Trường hợp 1: Nếu khách đã tồn tại trong hệ thống -> Cập nhật tên và điểm
		// tích lũy
		for (KhachHang kh : DANH_SACH_KHACH_HANG) {
			if (kh.getSoDienThoai().equalsIgnoreCase(sdt)) {
				if (hoTen != null && !hoTen.trim().isEmpty() && !hoTen.trim().equalsIgnoreCase("Khách vãng lai")) {
					kh.setHoTen(hoTen.trim());
				}
				// Đảm bảo điểm tích lũy không bao giờ bị âm
				kh.setDiemTichLuy(Math.max(0, diemMoi));
				try {
					if (!STATIC_KH_DAO.update(kh)) return null;
					lastSyncKhachHangTime = 0L;
					return kh;
				} catch (SQLException e) {
					System.err.println("[BanHangBus] Lỗi update KhachHang CSDL: " + e.getMessage());
					return null;
				}
			}
		}

		// Trường hợp 2: Khách hàng mới toanh -> Tự động sinh mã KH mới và thêm vào CSDL
		String tenMoi = (hoTen == null || hoTen.trim().isEmpty() || hoTen.trim().equalsIgnoreCase("Khách vãng lai"))
				? "Khách hàng mới"
				: hoTen.trim();
		String maMoi = sinhMaKhachHangMoi();
		KhachHang khMoi = new KhachHang(maMoi, tenMoi, sdt, Math.max(0, diemMoi));
		try {
			if (!STATIC_KH_DAO.insert(khMoi)) return null;
			dongBoKhachHangTuDatabase(true); // cache is unmodifiable: reload from DB
			return khMoi;
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi insert KhachHang CSDL: " + e.getMessage());
			return null;
		}
	}

	public static KhachHang timHoacTaoKhachChoThanhToan(String soDienThoai, String hoTen) throws SQLException {
		KhachHang hienCo = STATIC_KH_DAO.findBySoDienThoai(soDienThoai);
		if (hienCo != null) {
			return hienCo;
		}
		KhachHang moi = new KhachHang(sinhMaKhachHangMoi(), hoTen, soDienThoai, 0);
		if (!STATIC_KH_DAO.insert(moi)) {
			throw new SQLException("Không thể lưu khách hàng trong giao dịch POS.");
		}
		lastSyncKhachHangTime = 0L;
		return moi;
	}

	// Gọi MaTuSinhHelper để sinh mã khách hàng tự tăng dạng KH0001 dựa trên mã lớn
	// nhất trong CSDL
	public static String sinhMaKhachHangMoi() {
		return utils.MaTuSinhHelper.sinhMaKhachHang();
	}

	// Cập nhật thông tin chi tiết khách hàng: chuẩn hóa dữ liệu đầu vào và lưu
	// xuống CSDL
	public static boolean capNhatThongTinKhachHang(String maKH, String hoTenMoi, String sdtMoi, int diemMoi) {
		return capNhatThongTinKhachHang(maKH, hoTenMoi, sdtMoi, diemMoi, "", "");
	}

	// overload cập nhật thông tin khách hàng có cả email và địa chỉ để gửi mail
	// thông báo
	public static boolean capNhatThongTinKhachHang(String maKH, String hoTenMoi, String sdtMoi, int diemMoi,
			String emailMoi, String diaChiMoi) {
		dongBoKhachHangTuDatabase();
		for (KhachHang kh : DANH_SACH_KHACH_HANG) {
			if (kh.getMaKhachHang().equalsIgnoreCase(maKH)) {
				kh.setHoTen(hoTenMoi.trim());
				kh.setSoDienThoai(sdtMoi.trim());
				// RBAC-01: chỉ Quản lý được chỉnh điểm tích lũy thủ công
				if (utils.UserSession.isQuanLy()) {
					kh.setDiemTichLuy(Math.max(0, diemMoi));
				}
				kh.setEmail(emailMoi != null ? emailMoi.trim() : "");
				kh.setDiaChi(diaChiMoi != null ? diaChiMoi.trim() : "");
				try {
					if (!STATIC_KH_DAO.update(kh)) return false;
					lastSyncKhachHangTime = 0L;
					return true;
				} catch (SQLException e) {
					System.err.println("[BanHangBus] Lỗi capNhatThongTinKhachHang CSDL: " + e.getMessage());
					return false;
				}
			}
		}
		return false;
	}

	// thêm khách hàng mới hoặc cập nhật kèm cả email và địa chỉ nhà
	public static KhachHang luuHoacCapNhatKhachHang(String soDienThoai, String hoTen, int diemMoi, String email,
			String diaChi) {
		if (soDienThoai == null || soDienThoai.trim().isEmpty()) {
			return null;
		}
		dongBoKhachHangTuDatabase(true);
		String sdt = soDienThoai.trim();
		if (sdt.length() > 15) {
			sdt = sdt.substring(0, 15);
		}

		for (KhachHang kh : DANH_SACH_KHACH_HANG) {
			if (kh.getSoDienThoai().equalsIgnoreCase(sdt)) {
				if (hoTen != null && !hoTen.trim().isEmpty() && !hoTen.trim().equalsIgnoreCase("Khách vãng lai")) {
					kh.setHoTen(hoTen.trim());
				}
				// RBAC-01: chỉ Quản lý được chỉnh điểm tích lũy thủ công
				if (utils.UserSession.isQuanLy()) {
					kh.setDiemTichLuy(Math.max(0, diemMoi));
				}
				if (email != null && !email.trim().isEmpty())
					kh.setEmail(email.trim());
				if (diaChi != null && !diaChi.trim().isEmpty())
					kh.setDiaChi(diaChi.trim());
				try {
					if (!STATIC_KH_DAO.update(kh)) return null;
					lastSyncKhachHangTime = 0L;
					return kh;
				} catch (SQLException e) {
					System.err.println("[BanHangBus] Lỗi update KhachHang CSDL: " + e.getMessage());
					return null;
				}
			}
		}

		String rawTen = (hoTen == null) ? "" : hoTen.replace("<", "").replace(">", "").trim();
		String tenMoi = (rawTen.isEmpty() || rawTen.equalsIgnoreCase("Khách vãng lai"))
				? "Khách hàng mới"
				: rawTen;
		String maMoi = sinhMaKhachHangMoi();
		int initDiem = utils.UserSession.isQuanLy() ? Math.max(0, Math.min(5000, diemMoi)) : 0;
		KhachHang khMoi = new KhachHang(maMoi, tenMoi, sdt, initDiem, email, diaChi);
		try {
			if (!STATIC_KH_DAO.insert(khMoi)) return null;
			dongBoKhachHangTuDatabase(true); // cache is unmodifiable: reload from DB
			return khMoi;
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi insert KhachHang CSDL: " + e.getMessage());
			return null;
		}
	}

	// Xóa khách hàng khỏi CSDL và loại bỏ luôn khỏi danh sách tạm trên RAM để tránh
	// sai lệch dữ liệu
	public static boolean xoaKhachHang(String maKH) {
		try {
			if (!STATIC_KH_DAO.delete(maKH)) return false;
			lastSyncKhachHangTime = 0L;
		} catch (SQLException e) {
			System.err.println("[BanHangBus] Lỗi xoaKhachHang CSDL: " + e.getMessage());
			return false;
		}
		dongBoKhachHangTuDatabase(true); // cache is unmodifiable: reload from DB
		return true;
	}

	// Xếp hạng thành viên tự động dựa trên tổng điểm tích lũy
	public static String xepHangThanhVien(int diem) {
		if (diem >= 100)
			return "VIP Kim Cương";
		if (diem >= 50)
			return "Hạng Vàng";
		if (diem >= 20)
			return "Hạng Bạc";
		return "Thành viên Mới";
	}

	// Lấy toàn bộ danh sách khách hàng đang có để đổ lên bảng hiển thị trên giao
	// diện
	public static List<KhachHang> getDanhSachKhachHang() {
		dongBoKhachHangTuDatabase();
		return DANH_SACH_KHACH_HANG;
	}

	/**
	 * Thêm sản phẩm vào giỏ hàng: Tự động tìm Lô hàng có hạn sử dụng gần nhất
	 * (FEFO)
	 */
	// Xuất kho theo chiến lược FEFO (First Expired, First Out): kiểm tra tồn kho và
	// phân bổ đa lô tự động (BH01)
	public boolean themSanPhamXuatLo(SanPham sp, QuyDoiDonVi qd, int soLuong) throws Exception {
		// kiểm tra dữ liệu truyền vào
		if (sp == null || qd == null || soLuong <= 0) {
			throw new IllegalArgumentException("Thông tin sản phẩm hoặc số lượng không hợp lệ!");
		}

		// kiểm tra tỷ lệ quy đổi (fail fast: không chấp nhận <= 0)
		if (qd.getTyLeQuyDoi() <= 0) {
			throw new IllegalArgumentException("Tỷ lệ quy đổi không hợp lệ!");
		}
		int tyLe = qd.getTyLeQuyDoi();

		// đổi ra số lượng cơ sở (kiểm tra chống tràn số nguyên)
		long soLuongCoSoCanXuatLong = (long) soLuong * tyLe;
		if (soLuongCoSoCanXuatLong > Integer.MAX_VALUE || soLuongCoSoCanXuatLong <= 0) {
			throw new IllegalArgumentException("Số lượng xuất kho vượt quá giới hạn cho phép của hệ thống!");
		}
		int soLuongCoSoCanXuat = (int) soLuongCoSoCanXuatLong;

		// lấy các lô còn hạn theo thứ tự FEFO (cận date nhất lên trước)
		List<LoHang> dsLoHang = loHangDAO.getAvailableLotsFEFO(sp.getMaSanPham());
		if (dsLoHang.isEmpty()) {
			throw new IllegalStateException("Sản phẩm [" + sp.getTenSanPham() + "] đã hết hàng hoặc hết hạn sử dụng!");
		}

		long tongTonKhaDungLong = dsLoHang.stream().mapToLong(LoHang::getSoLuongTon).sum();
		if (tongTonKhaDungLong < soLuongCoSoCanXuatLong) {
			throw new IllegalStateException(
					"Sản phẩm [" + sp.getTenSanPham() + "] chỉ còn tổng tồn " + tongTonKhaDungLong
							+ " đơn vị cơ sở, không đủ xuất số lượng yêu cầu (" + soLuongCoSoCanXuat + ")!");
		}

		ChiTietXuatLo dongBan = new ChiTietXuatLo(hoaDonHienTai, soLuong, qd.getGiaBan(), null, qd);
		dongBan.setSanPham(sp);
		hoaDonHienTai.getDsChiTiet().add(dongBan);
		return true;
	}

	/**
	 * Thêm dịch vụ thú cưng vào hóa đơn
	 */
	// Thêm dịch vụ chăm sóc thú cưng vào hóa đơn và tự động trích hoa hồng 10% cho
	// kỹ thuật viên
	public boolean themDichVu(DichVu dv, ThuCung tc, NhanVien ktv) {
		if (dv == null || tc == null) {
			throw new IllegalArgumentException("Vui lòng chọn dịch vụ và thú cưng hợp lệ!");
		}

		// trích 10% hoa hồng cho bạn làm spa
		BigDecimal hoaHong = dv.getGiaDichVu().multiply(BigDecimal.valueOf(0.10));

		// thêm vào bill
		ChiTietDichVu ctDv = new ChiTietDichVu(hoaDonHienTai, 1, dv.getGiaDichVu(), dv, tc, ktv, hoaHong);

		hoaDonHienTai.getDsChiTiet().add(ctDv);
		return true;
	}

	// Áp dụng số tiền giảm giá (từ Voucher khuyến mãi hoặc chiết khấu điểm tích
	// lũy)
	public void apDungGiamGia(BigDecimal giamGia) {
		this.hoaDonHienTai.setGiamGia(giamGia);
	}

	/**
	 * Xác nhận thanh toán hóa đơn
	 */
	// Xác nhận thanh toán: ghi nhận phương thức, cập nhật thời gian và kích hoạt
	// ACID transaction lưu CSDL
	public boolean thanhToan(String phuongThucThanhToan) {
		// lưu phương thức thanh toán với giờ
		this.hoaDonHienTai.setPhuongThucThanhToan(phuongThucThanhToan);
		this.hoaDonHienTai.setThoiGianThanhToan(LocalDateTime.now());

		// gọi dao lưu xuống db
		try {
			boolean ok = hoaDonDAO.thanhToanHoaDon(this.hoaDonHienTai);
			if (ok) {
				dongBoKhachHangTuDatabase();
			}
			return ok;
		} catch (SQLException e) {
			throw new IllegalStateException("Lỗi thanh toán hóa đơn: " + e.getMessage(), e);
		}
	}

	/** Lấy danh sách nhân viên phục vụ phân bổ KTV tại quầy POS (tránh GUI gọi chéo NhanVienBus). */
	public List<NhanVien> layDanhSachNhanVien() {
		try {
			return new dao.NhanVienDAO().getAllNhanVien();
		} catch (Exception e) {
			System.err.println("[BanHangBus] Lỗi lấy danh sách nhân viên: " + e.getMessage());
			return new ArrayList<>();
		}
	}

	/**
	 * Tra cứu nhanh sản phẩm bán lẻ theo Mã vạch (Barcode EAN-13) hoặc Mã sản phẩm
	 * (VD: SP001).
	 */
	public CatalogItem timSanPhamTheoMaVachHoacMaSP(String maInput) {
		if (maInput == null || maInput.trim().isEmpty()) {
			return null;
		}
		List<CatalogItem> exact = timCacDonViTheoMaVachHoacMaSP(maInput);
		for (CatalogItem item : exact) {
			if (item.tyLe == 1) {
				return item;
			}
		}
		if (!exact.isEmpty()) {
			return exact.get(0);
		}
		String kwLower = maInput.trim().toLowerCase();
		for (CatalogItem item : layDanhSachMatHangCatalog()) {
			if (!item.laDichVu) {
				if ((item.maVach != null && item.maVach.toLowerCase().contains(kwLower))
						|| (item.ma != null && item.ma.toLowerCase().contains(kwLower))
						|| (item.ten != null && item.ten.toLowerCase().contains(kwLower))) {
					return item;
				}
			}
		}
		return null;
	}

	public KhachHang timKhachHangTheoSDT(String sdt) {
		return timKhachHang(sdt);
	}

	public static long tinhThanhTienTungDong(int soLuong, long donGia) {
		if (soLuong <= 0 || donGia < 0)
			return 0L;
		return (long) soLuong * donGia;
	}

	public static long tinhGiamGiaVIP(long tongTienHang, boolean isVIP) {
		if (!isVIP || tongTienHang <= 0)
			return 0L;
		return BigDecimal.valueOf(tongTienHang).multiply(new BigDecimal("0.05"))
				.setScale(0, java.math.RoundingMode.HALF_UP).longValueExact();
	}

	public static long tinhTienGiamTuDiem(int soDiemMuonDung, int diemHienCo, long tongTienSauVIP) {
		if (soDiemMuonDung <= 0 || diemHienCo <= 0 || tongTienSauVIP <= 0)
			return 0L;
		int diemHopLe = Math.max(0, Math.min(soDiemMuonDung, diemHienCo));
		return Math.min(tongTienSauVIP, diemHopLe * 1000L);
	}

	public static long tinhTongThanhToan(long tongTienHang, long tienGiamVIP, long tienDoiDiem,
			long tienKhauTruDoiTra) {
		return TaiChinhHoaDonBus
				.tinhThanhToan(BigDecimal.valueOf(tongTienHang), BigDecimal.valueOf(tienGiamVIP),
						BigDecimal.valueOf(tienDoiDiem), BigDecimal.valueOf(tienKhauTruDoiTra))
				.getTienPhaiThanhToan().longValueExact();
	}

	public static TaiChinhHoaDonBus.KetQuaThanhToan tinhKetQuaThanhToan(long tongTienHang, long tienGiamGia,
			long tienKhauTruDoiTra) {
		return TaiChinhHoaDonBus.tinhThanhToan(BigDecimal.valueOf(tongTienHang), BigDecimal.valueOf(tienGiamGia),
				BigDecimal.ZERO, BigDecimal.valueOf(tienKhauTruDoiTra));
	}

	public static int tinhDiemThuongMoi(long tongThanhToan) {
		if (tongThanhToan <= 0)
			return 0;
		return (int) (tongThanhToan / 100000L);
	}

	private void unusedEndMarker() {
	}

	// note lại: tính thành tiền chi tiết (đơn giá x số lượng), tách khỏi entity
	// ChiTietDichVu và ChiTietHoaDon
	public static java.math.BigDecimal tinhThanhTien(java.math.BigDecimal donGia, int soLuong) {
		if (donGia == null || soLuong <= 0)
			return java.math.BigDecimal.ZERO;
		return donGia.multiply(java.math.BigDecimal.valueOf(soLuong));
	}

	public static java.math.BigDecimal tinhThanhTien(entity.ChiTietHoaDon ct) {
		if (ct == null) return java.math.BigDecimal.ZERO;
		return tinhThanhTien(ct.getDonGiaLucBan(), ct.getSoLuong());
	}

	// note lại: tính số lượng quy đổi ra đơn vị cơ sở để trừ tồn kho, tách khỏi
	// entity ChiTietXuatLo
	public static int tinhSoLuongXuatCoSo(int soLuong, int tyLeQuyDoi) {
		return Math.max(0, soLuong) * Math.max(1, tyLeQuyDoi);
	}

	// note lại: tính tổng tiền hóa đơn sau khi trừ giảm giá, đổi điểm và bù trừ đổi
	// trả
	public static java.math.BigDecimal tinhTongTienHoaDon(entity.HoaDon hd) {
		if (hd == null) return java.math.BigDecimal.ZERO;
		java.math.BigDecimal tong = java.math.BigDecimal.ZERO;
		if (hd.getDsChiTiet() != null) {
			for (entity.ChiTietHoaDon ct : hd.getDsChiTiet()) {
				tong = tong.add(tinhThanhTien(ct));
			}
		}
		java.math.BigDecimal giam = hd.getGiamGia() != null ? hd.getGiamGia() : java.math.BigDecimal.ZERO;
		java.math.BigDecimal doiDiem = hd.getTienDoiDiem() != null ? hd.getTienDoiDiem() : java.math.BigDecimal.ZERO;
		java.math.BigDecimal buTru = hd.getTienBuTruDoiTra() != null ? hd.getTienBuTruDoiTra() : java.math.BigDecimal.ZERO;
		java.math.BigDecimal net = tong.subtract(giam).subtract(doiDiem).subtract(buTru);
		return net.compareTo(java.math.BigDecimal.ZERO) < 0 ? java.math.BigDecimal.ZERO : net;
	}

	// HttpServer nội bộ nhận mã vạch offline từ điện thoại (iPhone Shortcuts / LAN)
	public static final int BARCODE_HTTP_PORT = 8765;
	private static volatile java.util.function.Consumer<String> barcodeScanHandler;
	private static com.sun.net.httpserver.HttpServer barcodeHttpServer;

	public static synchronized void dangKyNhanBarcodeTuXa(java.util.function.Consumer<String> handler) {
		barcodeScanHandler = handler;
		if (barcodeHttpServer != null) {
			return;
		}
		try {
			com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer
					.create(new java.net.InetSocketAddress(BARCODE_HTTP_PORT), 0);
			server.createContext("/scan", exchange -> {
				String code = trichXuatMaQuet(exchange.getRequestURI().getRawQuery());
				if (code == null || code.isEmpty()) {
					guiPhanHoiHttp(exchange, 400, "{\"ok\":false,\"error\":\"missing code\"}");
					return;
				}
				java.util.function.Consumer<String> h = barcodeScanHandler;
				if (h != null) {
					h.accept(code);
				}
				guiPhanHoiHttp(exchange, 200, "{\"ok\":true,\"code\":\"" + code.replace("\"", "") + "\"}");
			});
			server.setExecutor(java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "pos-barcode-http");
				t.setDaemon(true);
				return t;
			}));
			server.start();
			barcodeHttpServer = server;
			System.out.println("[BanHangBus] Barcode HTTP receiver listening on port " + BARCODE_HTTP_PORT);
		} catch (Exception e) {
			System.err.println("[BanHangBus] Không thể mở cổng nhận barcode " + BARCODE_HTTP_PORT + ": " + e.getMessage());
		}
	}

	private static String trichXuatMaQuet(String rawQuery) {
		if (rawQuery == null || rawQuery.isEmpty()) {
			return null;
		}
		for (String pair : rawQuery.split("&")) {
			int eq = pair.indexOf('=');
			if (eq > 0 && "code".equalsIgnoreCase(pair.substring(0, eq))) {
				String val = java.net.URLDecoder.decode(pair.substring(eq + 1), java.nio.charset.StandardCharsets.UTF_8);
				return val.replaceAll("[\\r\\n\\t]", "").trim();
			}
		}
		return null;
	}

	private static void guiPhanHoiHttp(com.sun.net.httpserver.HttpExchange exchange, int status, String body)
			throws java.io.IOException {
		byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
		exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
		exchange.sendResponseHeaders(status, bytes.length);
		try (java.io.OutputStream os = exchange.getResponseBody()) {
			os.write(bytes);
		}
	}

	public static boolean isBarcodeReceiverRunning() {
		return barcodeHttpServer != null;
	}

	public static List<String> layDanhSachUrlQuetBarcode() {
		List<String> urls = new ArrayList<>();
		try {
			String host = java.net.InetAddress.getLocalHost().getHostName();
			if (host != null && !host.isBlank()) {
				urls.add("http://" + host.trim() + ".local:" + BARCODE_HTTP_PORT + "/scan?code=");
			}
		} catch (Exception ignored) {
		}
		try {
			java.util.Enumeration<java.net.NetworkInterface> nics = java.net.NetworkInterface.getNetworkInterfaces();
			while (nics != null && nics.hasMoreElements()) {
				java.net.NetworkInterface nic = nics.nextElement();
				if (!nic.isUp() || nic.isLoopback() || nic.isVirtual()) {
					continue;
				}
				String name = (nic.getDisplayName() + " " + nic.getName()).toLowerCase();
				if (name.contains("wsl") || name.contains("vethernet") || name.contains("hyper-v")
						|| name.contains("vmware") || name.contains("virtualbox")) {
					continue;
				}
				java.util.Enumeration<java.net.InetAddress> addrs = nic.getInetAddresses();
				while (addrs.hasMoreElements()) {
					java.net.InetAddress addr = addrs.nextElement();
					if (addr instanceof java.net.Inet4Address && addr.isSiteLocalAddress()) {
						urls.add("http://" + addr.getHostAddress() + ":" + BARCODE_HTTP_PORT + "/scan?code=");
					}
				}
			}
		} catch (Exception ignored) {
		}
		return urls;
	}

	public static boolean moCongFirewallBarcode() {
		String os = System.getProperty("os.name", "").toLowerCase();
		if (!os.contains("win")) {
			return false;
		}
		String ruleName = "N07 PetShop Barcode " + BARCODE_HTTP_PORT;
		String psInner = "Remove-NetFirewallRule -DisplayName '" + ruleName + "' -ErrorAction SilentlyContinue; "
				+ "New-NetFirewallRule -DisplayName '" + ruleName + "' -Direction Inbound -Protocol TCP -LocalPort "
				+ BARCODE_HTTP_PORT + " -Action Allow -Profile Any | Out-Null";
		String b64 = java.util.Base64.getEncoder()
				.encodeToString(psInner.getBytes(java.nio.charset.StandardCharsets.UTF_16LE));
		String psOuter = "$p = Start-Process powershell -Verb RunAs -Wait -PassThru -WindowStyle Hidden "
				+ "-ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-EncodedCommand','" + b64
				+ "'; exit $p.ExitCode";
		try {
			Process proc = new ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command",
					psOuter).redirectErrorStream(true).start();
			int code = proc.waitFor();
			return code == 0;
		} catch (Exception e) {
			System.err.println("[BanHangBus] Không thể mở cổng Firewall: " + e.getMessage());
			return false;
		}
	}
}
