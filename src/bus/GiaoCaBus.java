package bus;

import dao.BangGiaoCaDAO;
import dao.PhanCaDAO;
import entity.BangGiaoCa;
import entity.CaLamViec;
import entity.NhanVien;
import utils.MaTuSinhHelper;
import utils.UserSession;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Controller điều phối nghiệp vụ Mở ca, Chốt ca, Bàn giao két tiền và Đối soát doanh thu ca làm việc.
 * Tách 100% tầng GUI khỏi BangGiaoCaDAO.
 */
public class GiaoCaBus {

    private final BangGiaoCaDAO bangGiaoCaDAO;
    private BangGiaoCa caHienTai;

    public GiaoCaBus() {
        this.bangGiaoCaDAO = new BangGiaoCaDAO();
    }

    /**
     * Lấy ca bàn giao gần nhất trong hệ thống.
     */
    public BangGiaoCa layCaBanGiaoGanNhat() {
        try {
            return bangGiaoCaDAO.getCaBanGiaoGanNhat();
        } catch (SQLException e) {
            System.err.println("[GiaoCaBus] Lỗi layCaBanGiaoGanNhat: " + e.getMessage());
            return null;
        }
    }

    /**
     * Tính tổng doanh thu tiền mặt thu được từ mốc thời gian chỉ định.
     */
    public long tinhDoanhThuTienMatTuThoiDiem(LocalDateTime mocThoiGian) {
        try {
            return bangGiaoCaDAO.tinhDoanhThuTienMatTuThoiDiem(mocThoiGian);
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi tinhDoanhThuTienMat: " + e.getMessage());
            throw new IllegalStateException("Không thể đối soát doanh thu tiền mặt; dừng chốt ca", e);
        }
    }

    /**
     * Tính tổng doanh thu chuyển khoản từ mốc thời gian chỉ định.
     */
    public long tinhDoanhThuChuyenKhoanTuThoiDiem(LocalDateTime mocThoiGian) {
        try {
            return bangGiaoCaDAO.tinhDoanhThuChuyenKhoanTuThoiDiem(mocThoiGian);
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi tinhDoanhThuChuyenKhoan: " + e.getMessage());
            throw new IllegalStateException("Không thể đối soát doanh thu chuyển khoản; dừng chốt ca", e);
        }
    }

    /**
     * Tính tổng số tiền hoàn trả cho khách do đổi trả hàng từ mốc thời gian chỉ định.
     */
    public long tinhTongTienHoanTraTuThoiDiem(LocalDateTime mocThoiGian) {
        try {
            return bangGiaoCaDAO.tinhTongTienHoanTraTuThoiDiem(mocThoiGian);
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi tinhTongTienHoanTra: " + e.getMessage());
            throw new IllegalStateException("Không thể đối soát tiền hoàn trả; dừng chốt ca", e);
        }
    }

    public long tinhDoanhThuTrongCa(LocalDateTime batDau, LocalDateTime ketThuc,
                                    String maNhanVien, boolean tienMat) {
        return bangGiaoCaDAO.tinhDoanhThuTrongCa(batDau, ketThuc, maNhanVien, tienMat);
    }

    public long tinhHoanTraTrongCa(LocalDateTime batDau, LocalDateTime ketThuc, String maNhanVien) {
        return bangGiaoCaDAO.tinhHoanTraTrongCa(batDau, ketThuc, maNhanVien);
    }

    public record TrangThaiGiaoCa(BangGiaoCa ganNhat, List<BangGiaoCa> lichSu, BangGiaoCa bienBanHienTai) {}

    public PhanCaDAO.LichGiaoCa docLichGiaoCa(String maNV, String maCa, LocalDateTime mocChot) throws SQLException {
        return new PhanCaDAO().docLichGiaoCa(maNV, maCa, mocChot);
    }

    public TrangThaiGiaoCa docTrangThaiGiaoCa(String maNV, String maCa, PhanCaDAO.LichGiaoCa lich) throws SQLException {
        BangGiaoCa ganNhat = bangGiaoCaDAO.getCaBanGiaoGanNhat();
        List<BangGiaoCa> lichSu = bangGiaoCaDAO.getAllBangGiaoCa();
        BangGiaoCa bienBan = maNV == null ? null : bangGiaoCaDAO.timGiaoCaTheoLich(maNV, maCa, lich);
        return new TrangThaiGiaoCa(ganNhat, lichSu, bienBan);
    }

    /**
     * Lấy toàn bộ lịch sử các ca bàn giao.
     */
    public List<BangGiaoCa> layToanBoLichSuGiaoCa() {
        try {
            return bangGiaoCaDAO.getAllBangGiaoCa();
        } catch (SQLException e) {
            System.err.println("[GiaoCaBus] Lỗi layToanBoLichSuGiaoCa: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Phát sinh mã giao ca tự động tăng (GCxxx).
     */
    public String phatSinhMaGiaoCa() {
        return bangGiaoCaDAO.phatSinhMaGiaoCa();
    }

    public void taoBienBanChoDuyet(BangGiaoCa bienBan, PhanCaDAO.LichGiaoCa lichDaXem) throws SQLException {
        String maNV = UserSession.getUserId();
        if (maNV == null || (!UserSession.isThuNgan() && !UserSession.isQuanLy())
                || !maNV.equals(bienBan.getNhanVien().getMaNhanVien())) {
            throw new SecurityException("Chỉ người trực quầy đang đăng nhập được gửi biên bản của mình.");
        }
        bienBan.setMaGiaoCa(MaTuSinhHelper.sinhMaGiaoCa());
        try {
            bangGiaoCaDAO.taoBienBanTheoLich(bienBan, lichDaXem);
        } catch (SQLException e) {
            if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                throw new IllegalStateException("Ca đã được bàn giao. Hãy tải lại biên bản hiện tại.", e);
            }
            throw e;
        }
    }

    public void chotBienBanDangMo(BangGiaoCa bienBan) throws SQLException {
        String maNV = UserSession.getUserId();
        if (maNV == null || (!UserSession.isThuNgan() && !UserSession.isQuanLy())
                || !maNV.equals(bienBan.getNhanVien().getMaNhanVien())) {
            throw new SecurityException("Chỉ người trực quầy đang đăng nhập được chốt biên bản của mình.");
        }
        if (!bangGiaoCaDAO.chotKetCa(bienBan)) {
            throw new IllegalStateException("Biên bản không còn mở. Hãy tải lại số liệu ca.");
        }
    }

    /**
     * Thêm mới bản ghi bàn giao ca vào CSDL.
     */
    /**
     * Thêm mới hoặc cập nhật bản ghi bàn giao ca vào CSDL.
     * Chống lỗi duplicate key UQ_BangGiaoCa_NhanVien_Ngay_Ca nếu ca đang ở trạng thái CHO_DUYET.
     */
    public boolean luuBangGiaoCa(BangGiaoCa bgc) {
        try {
            if (bgc == null || bgc.getNhanVien() == null || bgc.getCaLamViec() == null) {
                return false;
            }
            String maNV = bgc.getNhanVien().getMaNhanVien();
            String maCa = bgc.getCaLamViec().getMaCa();
            LocalDateTime moc = bgc.getGioKetThucThucTe() != null
                    ? bgc.getGioKetThucThucTe() : bgc.getGioBatDauCa();
            if (moc == null) return false;
            var lich = docLichGiaoCa(maNV, maCa, moc);
            BangGiaoCa daCo = bangGiaoCaDAO.timGiaoCaTheoLich(maNV, maCa, lich);
            if (daCo != null) {
                if ("DA_DUYET".equalsIgnoreCase(daCo.getTrangThai())) {
                    throw new IllegalStateException("Ca " + bgc.getCaLamViec().getMaCa()
                            + " ngày hôm nay đã được Quản lý duyệt két (Mã: "
                            + daCo.getMaGiaoCa() + "). Không thể chốt lại!");
                }
                bgc.setMaGiaoCa(daCo.getMaGiaoCa());
                if ("CHO_DUYET".equals(daCo.getTrangThai())) {
                    return suaKiemDemChoDuyet(bgc.getMaGiaoCa(), bgc.getTienCuoiCaThucTe(), bgc.getLyDoChenhLech());
                }
                return bangGiaoCaDAO.updateBangGiaoCaToanDien(bgc);
            }
            return bangGiaoCaDAO.taoBienBanTheoLich(bgc, lich);
        } catch (SQLException e) {
            if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                throw new IllegalStateException("Ca này đã được bàn giao hôm nay; không tạo biên bản trùng.", e);
            }
            System.err.println("[GiaoCaBus] Lỗi luuBangGiaoCa: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi luuBangGiaoCa: " + e.getMessage());
            if (e instanceof RuntimeException) throw (RuntimeException) e;
            return false;
        }
    }

    public String timMaCaDaGiao(String maNhanVien, String maCa, java.time.LocalDate ngay) {
        try {
            return bangGiaoCaDAO.timMaCaDaGiao(maNhanVien, maCa, ngay);
        } catch (SQLException e) {
            throw new IllegalStateException("Không thể kiểm tra ca đã bàn giao trong CSDL", e);
        }
    }

    public BangGiaoCa timGiaoCaTrongNgay(String maNV, LocalDate ngay, String maCa) {
        try {
            return bangGiaoCaDAO.timGiaoCaTrongNgay(maNV, ngay, maCa);
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi timGiaoCaTrongNgay: " + e.getMessage());
            return null;
        }
    }

    /**
     * Lấy danh sách các ca chờ Quản lý duyệt két.
     */
    public List<BangGiaoCa> layDanhSachCaChoDuyet() {
        try {
            return bangGiaoCaDAO.getDanhSachCaChoDuyet();
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi layDanhSachCaChoDuyet: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<BangGiaoCa> docDanhSachCaChoDuyet() throws SQLException {
        return bangGiaoCaDAO.docDanhSachCaChoDuyet();
    }

    /**
     * Lấy chi tiết thông tin một ca theo mã giao ca.
     */
    public BangGiaoCa layBangGiaoCaTheoMa(String maGC) {
        try {
            return bangGiaoCaDAO.getBangGiaoCaTheoMa(maGC);
        } catch (Exception e) {
            System.err.println("[GiaoCaBus] Lỗi layBangGiaoCaTheoMa: " + e.getMessage());
            return null;
        }
    }

    /**
     * Duyệt ca bàn giao két tiền mặt kèm mốc thời gian duyệt.
     */
    public boolean duyetGiaoCa(String maGC, String maQuanLy, LocalDateTime thoiGianDuyet) {
        return duyetGiaoCa(maGC, maQuanLy, thoiGianDuyet, null);
    }

    public boolean duyetGiaoCa(String maGC, String maQuanLy, LocalDateTime thoiGianDuyet, BangGiaoCa banDaXem) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền duyệt bàn giao ca!");
        }
        String nguoiDangNhap = utils.UserSession.getUserId();
        if (nguoiDangNhap == null || nguoiDangNhap.isBlank()
                || maQuanLy == null || !nguoiDangNhap.equalsIgnoreCase(maQuanLy.trim())) {
            throw new SecurityException("Người duyệt phải đúng tài khoản Quản lý đang đăng nhập");
        }
        if (banDaXem != null && banDaXem.getNhanVien() != null
                && nguoiDangNhap.equalsIgnoreCase(banDaXem.getNhanVien().getMaNhanVien())) {
            throw new SecurityException("Người duyệt phải khác người kiểm đếm.");
        }
        return bangGiaoCaDAO.duyetGiaoCa(maGC, nguoiDangNhap, thoiGianDuyet, banDaXem);
    }

    public boolean suaKiemDemChoDuyet(String maGiaoCa, BigDecimal thucTe, String lyDo) throws SQLException {
        String maNV = utils.UserSession.getUserId();
        if (maNV == null || (!utils.UserSession.isThuNgan() && !utils.UserSession.isQuanLy())) {
            throw new SecurityException("Phiên hiện tại không có quyền sửa biên bản.");
        }
        BangGiaoCa ca = bangGiaoCaDAO.getBangGiaoCaTheoMa(maGiaoCa);
        if (ca == null || !"CHO_DUYET".equals(ca.getTrangThai()) || ca.getNhanVien() == null
                || !maNV.equalsIgnoreCase(ca.getNhanVien().getMaNhanVien())) {
            return false;
        }
        if (thucTe == null || thucTe.signum() < 0) {
            throw new IllegalArgumentException("Tiền kiểm đếm phải từ 0 trở lên.");
        }
        ca.setTienCuoiCaThucTe(thucTe);
        if (tinhTienChenhLech(ca).signum() != 0 && (lyDo == null || lyDo.isBlank())) {
            throw new IllegalArgumentException("Hãy nhập lý do giải trình chênh lệch.");
        }
        ca.setLyDoChenhLech(lyDo);
        return bangGiaoCaDAO.suaKiemDemChoDuyet(ca, maNV);
    }

    /**
     * Duyệt ca bàn giao két tiền mặt.
     */
    public boolean duyetGiaoCa(String maGC, String maNguoiDuyet, String ghiChuDuyet) {
        return duyetGiaoCa(maGC, maNguoiDuyet, LocalDateTime.now());
    }

    /**
     * Bắt đầu một ca làm việc mới: Nhập số tiền mặt đầu ca
     */
    public boolean moCa(String maGiaoCa, NhanVien nv, CaLamViec ca, BigDecimal tienDauCa) {
        if (!utils.UserSession.canAccessNhom1GiaoCa()) {
            throw new SecurityException("Người dùng hiện tại không có quyền thực hiện mở ca làm việc!");
        }
        if (tienDauCa == null || tienDauCa.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Số tiền đầu ca không được âm!");
        }

        this.caHienTai = new BangGiaoCa(
                maGiaoCa,
                nv,
                ca,
                tienDauCa,
                BigDecimal.ZERO,
                "",
                null
        );
        this.caHienTai.setGioBatDauCa(LocalDateTime.now());
        this.caHienTai.setTrangThai("DANG_MO");

        try {
            return bangGiaoCaDAO.moCaLamViec(this.caHienTai);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi mở ca làm việc: " + e.getMessage(), e);
        }
    }

    public static BigDecimal tinhTienCuoiCaHeThong(BangGiaoCa bgc) {
        if (bgc == null) return BigDecimal.ZERO;
        BigDecimal dau = bgc.getTienDauCa() != null ? bgc.getTienDauCa() : BigDecimal.ZERO;
        BigDecimal thu = bgc.getTienThuTienMat() != null ? bgc.getTienThuTienMat() : BigDecimal.ZERO;
        BigDecimal hoan = bgc.getTienHoanTra() != null ? bgc.getTienHoanTra() : BigDecimal.ZERO;
        return dau.add(thu).subtract(hoan);
    }

    public static BigDecimal tinhTienChenhLech(BangGiaoCa bgc) {
        if (bgc == null) return BigDecimal.ZERO;
        BigDecimal thucTe = bgc.getTienCuoiCaThucTe() != null ? bgc.getTienCuoiCaThucTe() : BigDecimal.ZERO;
        return thucTe.subtract(tinhTienCuoiCaHeThong(bgc));
    }

    /**
     * Chốt ca làm việc cuối ngày: Đối soát tiền mặt lý thuyết vs thực tế
     */
    public boolean chotCa(BigDecimal tienHeThong, BigDecimal tienThucTe, String lyDoChenhLech) {
        if (!utils.UserSession.canAccessNhom1GiaoCa()) {
            throw new SecurityException("Người dùng hiện tại không có quyền thực hiện chốt ca làm việc!");
        }
        if (caHienTai == null) {
            throw new IllegalStateException("Chưa có ca làm việc nào đang mở!");
        }
        if (tienHeThong == null || tienHeThong.compareTo(BigDecimal.ZERO) < 0
                || tienThucTe == null || tienThucTe.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tiền hệ thống và tiền kiểm đếm không được âm");
        }

        // tienCuoiCaHeThong is derived dynamically on BangGiaoCa (tienDauCa + tienThuTienMat - tienHoanTra)
        caHienTai.setTienCuoiCaThucTe(tienThucTe);
        // tienChenhLech is derived dynamically in BangGiaoCa.getTienChenhLech()
        caHienTai.setGioKetThucThucTe(LocalDateTime.now());
        caHienTai.setTrangThai("CHO_DUYET");

        if (tinhTienChenhLech(caHienTai).compareTo(BigDecimal.ZERO) != 0) {
            if (lyDoChenhLech == null || lyDoChenhLech.trim().isEmpty()) {
                throw new IllegalArgumentException("Phát hiện chênh lệch két tiền mặt! Bắt buộc phải nhập lý do giải trình.");
            }
            caHienTai.setLyDoChenhLech(lyDoChenhLech);
        }

        try {
            return bangGiaoCaDAO.chotKetCa(this.caHienTai);
        } catch (SQLException e) {
            throw new IllegalStateException("Lỗi chốt ca làm việc: " + e.getMessage(), e);
        }
    }

    public BangGiaoCa getCaHienTai() {
        return caHienTai;
    }

    public static BigDecimal tinhTienMatLyThuyet(BigDecimal tienDauCa,
                                                  BigDecimal thuTienMat,
                                                  BigDecimal hoanTienMat) {
        return TaiChinhHoaDonBus.tinhTienCuoiCa(tienDauCa, thuTienMat, hoanTienMat);
    }
}
