package dao;

import entity.BangGiaoCa;
import entity.CaLamViec;
import entity.NhanVien;
import utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho Quản lý Ca làm việc & Biên bản Bàn giao ca (BangGiaoCa).
 * Cung cấp đầy đủ các thao tác CRUD và kiểm soát đối soát quỹ tiền mặt.
 */
public class BangGiaoCaDAO {

    /** Tra theo ngày chốt cho caller cũ. Ngày chốt có thể chứa nhiều phân công. */
    public String timMaCaDaGiao(String maNhanVien, String maCa, java.time.LocalDate ngay) throws SQLException {
        BangGiaoCa bienBan = timGiaoCaTrongNgay(maNhanVien, ngay, maCa);
        return bienBan == null ? null : bienBan.getMaGiaoCa();
    }

    /**
     * Mở ca làm việc mới khi nhân viên bắt đầu ca trực
     */
    public boolean moCaLamViec(BangGiaoCa giaoCa) throws SQLException {
        return insertBangGiaoCa(giaoCa);
    }

    public boolean insertBangGiaoCa(BangGiaoCa giaoCa) throws SQLException {
        return taoBienBanTheoLich(giaoCa, null);
    }

    public boolean taoBienBanTheoLich(BangGiaoCa bienBan, PhanCaDAO.LichGiaoCa lichDaXem) throws SQLException {
        String maNV = bienBan.getNhanVien().getMaNhanVien();
        String maCa = bienBan.getCaLamViec().getMaCa();
        LocalDateTime mocChot = bienBan.getGioKetThucThucTe() != null
                ? bienBan.getGioKetThucThucTe() : bienBan.getGioBatDauCa();
        if (mocChot == null) throw new IllegalArgumentException("Biên bản phải có giờ mở hoặc giờ chốt thực tế.");
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (!PhanCaDAO.khoaNhanVien(conn, maNV)) {
                    throw new IllegalStateException("Nhân viên chốt ca không còn tồn tại.");
                }
                var lich = new PhanCaDAO().docLichGiaoCa(conn, maNV, maCa, mocChot);
                if ((lichDaXem != null && !lich.equals(lichDaXem))
                        || (lich.laCaDemDaPhanCong() && mocChot.isBefore(lich.batDau()))) {
                    throw new IllegalStateException("Phân công đã thay đổi hoặc ca đêm chưa bắt đầu. Hãy tải lại số liệu ca.");
                }
                if (timGiaoCaTheoLich(conn, maNV, maCa, lich) != null) {
                    throw new IllegalStateException("Ca đã được bàn giao. Hãy tải lại biên bản hiện tại.");
                }
                if (!insertBangGiaoCa(conn, bienBan, lich)) {
                    throw new SQLException("Không có bản ghi bàn giao ca nào được lưu.");
                }
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private boolean insertBangGiaoCa(Connection conn, BangGiaoCa giaoCa, PhanCaDAO.LichGiaoCa lich) throws SQLException {
        if (giaoCa == null || giaoCa.getNhanVien() == null
                || giaoCa.getNhanVien().getMaNhanVien() == null
                || giaoCa.getCaLamViec() == null
                || giaoCa.getCaLamViec().getMaCa() == null) {
            throw new IllegalArgumentException("Bàn giao ca phải xác định nhân viên và ca làm việc");
        }
        String sql = "INSERT INTO BangGiaoCa (maGiaoCa, maNhanVien, maCa, tienDauCa, tienCuoiCaThucTe, tienChenhLech, " +
                     "tienThuTienMat, tienChuyenKhoan, tienHoanTra, lyDoChenhLech, gioBatDauCa, gioKetThucThucTe, trangThai, maQuanLyDuyet, thoiGianDuyet, " +
                     "maPhanCong, ngayLamViec, truongHopTrucThay) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, giaoCa.getMaGiaoCa());
            ps.setString(2, giaoCa.getNhanVien().getMaNhanVien());
            ps.setString(3, giaoCa.getCaLamViec().getMaCa());
            ps.setBigDecimal(4, giaoCa.getTienDauCa());
            ps.setBigDecimal(5, giaoCa.getTienCuoiCaThucTe());
            ps.setBigDecimal(6, bus.GiaoCaBus.tinhTienChenhLech(giaoCa));
            ps.setBigDecimal(7, giaoCa.getTienThuTienMat());
            ps.setBigDecimal(8, giaoCa.getTienChuyenKhoan());
            ps.setBigDecimal(9, giaoCa.getTienHoanTra());
            ps.setString(10, giaoCa.getLyDoChenhLech());
            if (giaoCa.getGioBatDauCa() != null) ps.setTimestamp(11, Timestamp.valueOf(giaoCa.getGioBatDauCa()));
            else ps.setNull(11, Types.TIMESTAMP);

            if (giaoCa.getGioKetThucThucTe() != null) {
                ps.setTimestamp(12, Timestamp.valueOf(giaoCa.getGioKetThucThucTe()));
            } else {
                ps.setNull(12, Types.TIMESTAMP);
            }
            ps.setString(13, giaoCa.getTrangThai() != null ? giaoCa.getTrangThai() : "CHO_DUYET");
            if (giaoCa.getQuanLyDuyet() != null) ps.setString(14, giaoCa.getQuanLyDuyet().getMaNhanVien());
            else ps.setNull(14, Types.NVARCHAR);
            if (giaoCa.getThoiGianDuyet() != null) ps.setTimestamp(15, Timestamp.valueOf(giaoCa.getThoiGianDuyet()));
            else ps.setNull(15, Types.TIMESTAMP);
            ps.setObject(16, lich.maPhanCong(), Types.INTEGER);
            ps.setDate(17, Date.valueOf(lich.ngayLamViec()));
            ps.setBoolean(18, !lich.daPhanCong());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Chốt kết ca và ghi nhận đối soát chênh lệch tiền mặt
     */
    public boolean updateBangGiaoCaToanDien(BangGiaoCa giaoCa) throws SQLException {
        String sql = "UPDATE BangGiaoCa SET tienDauCa=?, tienCuoiCaThucTe=?, tienChenhLech=?, " +
                     "tienThuTienMat=?, tienChuyenKhoan=?, tienHoanTra=?, lyDoChenhLech=?, gioBatDauCa=?, " +
                     "gioKetThucThucTe=?, trangThai=? WHERE maGiaoCa=? AND trangThai='DANG_MO' AND gioKetThucThucTe IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, giaoCa.getTienDauCa());
            ps.setBigDecimal(2, giaoCa.getTienCuoiCaThucTe());
            ps.setBigDecimal(3, bus.GiaoCaBus.tinhTienChenhLech(giaoCa));
            ps.setBigDecimal(4, giaoCa.getTienThuTienMat());
            ps.setBigDecimal(5, giaoCa.getTienChuyenKhoan());
            ps.setBigDecimal(6, giaoCa.getTienHoanTra());
            ps.setString(7, giaoCa.getLyDoChenhLech());
            if (giaoCa.getGioBatDauCa() != null) ps.setTimestamp(8, Timestamp.valueOf(giaoCa.getGioBatDauCa()));
            else ps.setNull(8, Types.TIMESTAMP);
            ps.setTimestamp(9, Timestamp.valueOf(giaoCa.getGioKetThucThucTe() != null ? giaoCa.getGioKetThucThucTe() : LocalDateTime.now()));
            ps.setString(10, giaoCa.getTrangThai() != null ? giaoCa.getTrangThai() : "CHO_DUYET");
            ps.setString(11, giaoCa.getMaGiaoCa());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean suaKiemDemChoDuyet(BangGiaoCa ca, String maNhanVien) throws SQLException {
        String sql = "UPDATE BangGiaoCa SET tienCuoiCaThucTe=?, tienChenhLech=?, lyDoChenhLech=? "
                + "WHERE maGiaoCa=? AND maNhanVien=? AND trangThai='CHO_DUYET'";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, ca.getTienCuoiCaThucTe());
            ps.setBigDecimal(2, bus.GiaoCaBus.tinhTienChenhLech(ca));
            ps.setString(3, ca.getLyDoChenhLech());
            ps.setString(4, ca.getMaGiaoCa());
            ps.setString(5, maNhanVien);
            return ps.executeUpdate() == 1;
        }
    }

    public BangGiaoCa timGiaoCaTrongNgay(String maNhanVien, LocalDate ngay, String maCa) throws SQLException {
        if (maNhanVien == null || ngay == null || maCa == null) return null;
        try (Connection conn = DBConnection.getConnection()) {
            return timBienBan(conn, maNhanVien, maCa, ngay, "bgc.ngayGiaoCa");
        }
    }

    public BangGiaoCa timGiaoCaTheoLich(String maNV, String maCa, PhanCaDAO.LichGiaoCa lich) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return timGiaoCaTheoLich(conn, maNV, maCa, lich);
        }
    }

    private BangGiaoCa timGiaoCaTheoLich(Connection conn, String maNV, String maCa, PhanCaDAO.LichGiaoCa lich)
            throws SQLException {
        // The unique work-slot key also finds a manager replacement recorded before a later assignment.
        return timBienBan(conn, maNV, maCa, lich.ngayLamViec(), "bgc.ngayLamViec");
    }

    private BangGiaoCa timBienBan(Connection conn, String maNhanVien, String maCa, LocalDate ngay, String cotNgay)
            throws SQLException {
        String sql = "SELECT TOP 2 bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa bgc " +
                     "LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                     "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "WHERE bgc.maNhanVien = ? AND bgc.maCa = ? " +
                     "AND " + cotNgay + " = ? " +
                     "ORDER BY bgc.gioKetThucThucTe DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            ps.setString(2, maCa);
            ps.setDate(3, Date.valueOf(ngay));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = new NhanVien();
                    nv.setMaNhanVien(rs.getString("maNhanVien"));
                    nv.setHoTen(rs.getString("tenNhanVien"));
                    CaLamViec ca = new CaLamViec();
                    ca.setMaCa(rs.getString("maCa"));
                    ca.setTenCa(rs.getString("tenCa"));
                    Timestamp kt = rs.getTimestamp("gioKetThucThucTe");
                    BangGiaoCa bgc = new BangGiaoCa(
                            rs.getString("maGiaoCa"), nv, ca,
                            rs.getBigDecimal("tienDauCa"),
                            rs.getBigDecimal("tienCuoiCaThucTe"),
                            rs.getString("lyDoChenhLech"),
                            kt != null ? kt.toLocalDateTime() : null);
                    boSungThongTinK80(bgc, rs);
                    if (rs.next()) {
                        throw new SQLException("Có nhiều biên bản cùng ngày chốt. Hãy tra theo phân công.");
                    }
                    return bgc;
                }
            }
        }
        return null;
    }

    public boolean chotKetCa(BangGiaoCa giaoCa) throws SQLException {
        String sql = "UPDATE BangGiaoCa SET tienCuoiCaThucTe=?, tienChenhLech=?, tienThuTienMat=?, " +
                     "tienChuyenKhoan=?, tienHoanTra=?, lyDoChenhLech=?, gioKetThucThucTe=?, trangThai=? "
                     + "WHERE maGiaoCa=? AND maNhanVien=? AND maCa=? AND trangThai='DANG_MO' AND gioKetThucThucTe IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, giaoCa.getTienCuoiCaThucTe());
            ps.setBigDecimal(2, bus.GiaoCaBus.tinhTienChenhLech(giaoCa));
            ps.setBigDecimal(3, giaoCa.getTienThuTienMat());
            ps.setBigDecimal(4, giaoCa.getTienChuyenKhoan());
            ps.setBigDecimal(5, giaoCa.getTienHoanTra());
            ps.setString(6, giaoCa.getLyDoChenhLech());
            ps.setTimestamp(7, Timestamp.valueOf(giaoCa.getGioKetThucThucTe() != null ? giaoCa.getGioKetThucThucTe() : LocalDateTime.now()));
            ps.setString(8, giaoCa.getTrangThai() != null ? giaoCa.getTrangThai() : "CHO_DUYET");
            ps.setString(9, giaoCa.getMaGiaoCa());
            ps.setString(10, giaoCa.getNhanVien().getMaNhanVien());
            ps.setString(11, giaoCa.getCaLamViec().getMaCa());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lấy toàn bộ danh sách biên bản bàn giao ca
     */
    public List<BangGiaoCa> getAllBangGiaoCa() throws SQLException {
        List<BangGiaoCa> list = new ArrayList<>();
        String sql = "SELECT bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa bgc " +
                     "LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                      "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "ORDER BY bgc.gioKetThucThucTe DESC, bgc.maGiaoCa DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNhanVien(rs.getString("maNhanVien"));
                nv.setHoTen(rs.getString("tenNhanVien"));

                CaLamViec ca = new CaLamViec();
                ca.setMaCa(rs.getString("maCa"));
                ca.setTenCa(rs.getString("tenCa"));

                Timestamp kt = rs.getTimestamp("gioKetThucThucTe");
                LocalDateTime gioKT = (kt != null) ? kt.toLocalDateTime() : null;

                BangGiaoCa bgc = new BangGiaoCa(
                        rs.getString("maGiaoCa"),
                        nv,
                        ca,
                        rs.getBigDecimal("tienDauCa"),
                        rs.getBigDecimal("tienCuoiCaThucTe"),
                        rs.getString("lyDoChenhLech"),
                        gioKT
                );
                boSungThongTinK80(bgc, rs);
                list.add(bgc);
            }
        }
        return list;
    }

    /**
     * Lấy số tiền mặt thực tế của ca vừa bàn giao gần nhất để làm tiền đầu ca
     * kế tiếp. Chỉ các ca đã chốt (có giờ kết thúc) mới được sử dụng.
     *
     * @return số tiền bàn giao gần nhất; null nếu chưa từng có ca nào được chốt
     */
    public Long getTienThucTeCaBanGiaoGanNhat() throws SQLException {
        BangGiaoCa caGanNhat = getCaBanGiaoGanNhat();
        return caGanNhat != null && caGanNhat.getTienCuoiCaThucTe() != null
                ? caGanNhat.getTienCuoiCaThucTe().longValue()
                : null;
    }

    /**
     * Lấy ca đã chốt gần nhất để xác định cả số tiền bàn giao và mốc bắt đầu
     * tính doanh thu cho ca kế tiếp.
     */
    public BangGiaoCa getCaBanGiaoGanNhat() throws SQLException {
        String sql = "SELECT TOP 1 bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa " +
                     "bgc LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                      "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "WHERE bgc.gioKetThucThucTe IS NOT NULL " +
                     "ORDER BY bgc.gioKetThucThucTe DESC, bgc.maGiaoCa DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNhanVien(rs.getString("maNhanVien"));
                nv.setHoTen(rs.getString("tenNhanVien"));

                CaLamViec ca = new CaLamViec();
                ca.setMaCa(rs.getString("maCa"));
                ca.setTenCa(rs.getString("tenCa"));

                Timestamp kt = rs.getTimestamp("gioKetThucThucTe");
                BangGiaoCa bgc = new BangGiaoCa(
                        rs.getString("maGiaoCa"), nv, ca,
                        rs.getBigDecimal("tienDauCa"),
                        rs.getBigDecimal("tienCuoiCaThucTe"),
                        rs.getString("lyDoChenhLech"),
                        kt != null ? kt.toLocalDateTime() : null
                );
                boSungThongTinK80(bgc, rs);
                return bgc;
            }
        }
        return null;
    }

    private static final String HOA_DON_CT_CTE =
            "WITH HD_CT AS (" +
            " SELECT maHoaDon, SUM(tong) AS tongCT FROM (" +
            "  SELECT maHoaDon, (soLuong * donGiaLucBan) AS tong FROM ChiTietHoaDon_SanPham" +
            "  UNION ALL" +
            "  SELECT maHoaDon, (soLuong * donGiaLucBan) AS tong FROM ChiTietHoaDon_DichVu" +
            " ) x GROUP BY maHoaDon" +
            ") ";
    private static final String HOA_DON_NET_EXPR =
            "(CASE WHEN (ISNULL(ct.tongCT, 0) - ISNULL(h.giamGia, 0) - ISNULL(h.tienDoiDiem, 0) - ISNULL(h.tienBuTruDoiTra, 0)) > 0 " +
            "THEN (ISNULL(ct.tongCT, 0) - ISNULL(h.giamGia, 0) - ISNULL(h.tienDoiDiem, 0) - ISNULL(h.tienBuTruDoiTra, 0)) ELSE 0 END)";

    /** Tổng thu tiền mặt (hóa đơn tiền mặt + thu thêm đổi trả độc lập) phát sinh từ lần bàn giao gần nhất. */
    public long tinhDoanhThuTienMatTuThoiDiem(LocalDateTime tuThoiDiem) {
        LocalDateTime mocTinh = tuThoiDiem != null
                ? tuThoiDiem
                : java.time.LocalDate.now().atStartOfDay();
        String sql = HOA_DON_CT_CTE +
                     "SELECT (" +
                     "  ISNULL((SELECT SUM(" + HOA_DON_NET_EXPR + ") FROM HoaDon h " +
                     "          LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon " +
                     "          WHERE h.thoiGianThanhToan >= ? " +
                     "            AND (h.trangThaiHoaDon = N'Đã thanh toán' OR h.trangThaiHoaDon IS NULL) " +
                     "            AND (h.phuongThucThanhToan LIKE N'%Tiền mặt%' OR h.phuongThucThanhToan IS NULL)), 0) " +
                     "  + " +
                     "  ISNULL((SELECT SUM(p.tienKhachTraThem) FROM PhieuDoiTra p " +
                     "          WHERE p.ngayDoiTra >= ? AND p.maHoaDonDoi IS NULL AND p.tienKhachTraThem > 0), 0)" +
                     ") AS tongTienMat";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            Timestamp ts = Timestamp.valueOf(mocTinh);
            ps.setTimestamp(1, ts);
            ps.setTimestamp(2, ts);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("tongTienMat") : 0L;
            }
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính doanh thu tiền mặt theo ca: " + e.getMessage());
            return 0L;
        }
    }

    /** Tổng hóa đơn chuyển khoản phát sinh từ lần bàn giao gần nhất (chỉ tham khảo). */
    public long tinhDoanhThuChuyenKhoanTuThoiDiem(LocalDateTime tuThoiDiem) {
        String sql = HOA_DON_CT_CTE +
                     "SELECT ISNULL(SUM(" + HOA_DON_NET_EXPR + "), 0) AS tongCK FROM HoaDon h " +
                     "LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon " +
                     "WHERE h.thoiGianThanhToan >= ? " +
                     "AND (h.trangThaiHoaDon = N'Đã thanh toán' OR h.trangThaiHoaDon IS NULL) " +
                     "AND h.phuongThucThanhToan IS NOT NULL " +
                     "AND h.phuongThucThanhToan NOT LIKE N'%Tiền mặt%'";
        return tinhTongTheoThoiDiem(sql, "tongCK", tuThoiDiem, "doanh thu chuyển khoản theo ca");
    }

    /** Tổng tiền hoàn trả bằng tiền mặt phát sinh từ lần bàn giao gần nhất. */
    public long tinhTongTienHoanTraTuThoiDiem(LocalDateTime tuThoiDiem) {
        String sql = "SELECT ISNULL(SUM(tienHoanThucTe), 0) AS tongHoan FROM PhieuDoiTra " +
                     "WHERE ngayDoiTra >= ? AND tienHoanThucTe > 0 " +
                     "AND (phuongThucHoanTien = N'Tiền mặt' OR phuongThucHoanTien = N'TIEN_MAT')";
        return tinhTongTheoThoiDiem(sql, "tongHoan", tuThoiDiem, "tiền hoàn trả theo ca");
    }

    public long tinhDoanhThuTrongCa(LocalDateTime batDau, LocalDateTime ketThuc,
                                    String maNhanVien, boolean tienMat) {
        if (batDau == null || ketThuc == null || maNhanVien == null) return 0L;
        if (tienMat) {
            String sql = HOA_DON_CT_CTE
                    + "SELECT ("
                    + "  ISNULL((SELECT SUM(" + HOA_DON_NET_EXPR + ") FROM HoaDon h "
                    + "          LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon "
                    + "          WHERE COALESCE(h.thoiGianThanhToan, h.ngayLap) >= ? AND COALESCE(h.thoiGianThanhToan, h.ngayLap) < ? AND h.maNhanVien = ? "
                    + "            AND h.trangThaiHoaDon = N'Đã thanh toán' "
                    + "            AND (h.phuongThucThanhToan LIKE N'%Tiền mặt%' OR h.phuongThucThanhToan IS NULL)), 0) "
                    + "  + "
                    + "  ISNULL((SELECT SUM(p.tienKhachTraThem) FROM PhieuDoiTra p "
                    + "          WHERE p.ngayDoiTra >= ? AND p.ngayDoiTra < ? AND p.maNhanVienTiepNhan = ? "
                    + "            AND p.maHoaDonDoi IS NULL AND p.tienKhachTraThem > 0), 0)"
                    + ") AS tong";
            try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                Timestamp tsStart = Timestamp.valueOf(batDau);
                Timestamp tsEnd = Timestamp.valueOf(ketThuc);
                ps.setTimestamp(1, tsStart);
                ps.setTimestamp(2, tsEnd);
                ps.setString(3, maNhanVien);
                ps.setTimestamp(4, tsStart);
                ps.setTimestamp(5, tsEnd);
                ps.setString(6, maNhanVien);
                try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong("tong") : 0L; }
            } catch (SQLException e) {
                System.err.println("[BangGiaoCaDAO] Lỗi tính doanh thu tiền mặt trong ca: " + e.getMessage());
                throw new RuntimeException("Lỗi CSDL khi tính toán dữ liệu ca trực: " + e.getMessage(), e);
            }
        }
        String sql = HOA_DON_CT_CTE
                + "SELECT ISNULL(SUM(" + HOA_DON_NET_EXPR + "),0) tong FROM HoaDon h "
                + "LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon "
                + "WHERE COALESCE(h.thoiGianThanhToan, h.ngayLap)>=? AND COALESCE(h.thoiGianThanhToan, h.ngayLap)<? AND h.maNhanVien=? "
                + "AND h.trangThaiHoaDon=N'Đã thanh toán' "
                + "AND h.phuongThucThanhToan IS NOT NULL AND h.phuongThucThanhToan NOT LIKE N'%Tiền mặt%'";
        return tinhTongTrongKhoang(sql, batDau, ketThuc, maNhanVien);
    }

    public long tinhHoanTraTrongCa(LocalDateTime batDau, LocalDateTime ketThuc, String maNhanVien) {
        String sql = "SELECT ISNULL(SUM(p.tienHoanThucTe), 0) AS tong FROM PhieuDoiTra p "
                + "WHERE p.ngayDoiTra >= ? AND p.ngayDoiTra < ? AND p.maNhanVienTiepNhan = ? "
                + "AND p.tienHoanThucTe > 0 "
                + "AND (p.phuongThucHoanTien = N'Tiền mặt' OR p.phuongThucHoanTien = N'TIEN_MAT')";
        return tinhTongTrongKhoang(sql, batDau, ketThuc, maNhanVien);
    }

    private long tinhTongTrongKhoang(String sql, LocalDateTime batDau, LocalDateTime ketThuc,
                                     String maNhanVien) {
        if (batDau == null || ketThuc == null || maNhanVien == null) return 0L;
        try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(batDau));
            ps.setTimestamp(2, Timestamp.valueOf(ketThuc));
            ps.setString(3, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong("tong") : 0L; }
        } catch (SQLException e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính doanh thu đúng ca/thu ngân: " + e.getMessage());
            throw new RuntimeException("Lỗi CSDL khi tính toán dữ liệu ca trực: " + e.getMessage(), e);
        }
    }

    private long tinhTongTheoThoiDiem(String sql, String columnName, LocalDateTime tuThoiDiem, String logName) {
        LocalDateTime mocTinh = tuThoiDiem != null
                ? tuThoiDiem
                : java.time.LocalDate.now().atStartOfDay();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(mocTinh));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(columnName) : 0L;
            }
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính " + logName + ": " + e.getMessage());
            return 0L;
        }
    }

    /**
     * Lấy ca làm việc đang mở (chưa kết ca) của một nhân viên
     */
    public BangGiaoCa getCaHienTai(String maNhanVien) throws SQLException {
        String sql = "SELECT TOP 1 bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa bgc " +
                     "LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                      "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "WHERE bgc.maNhanVien = ? AND bgc.gioKetThucThucTe IS NULL " +
                     "ORDER BY bgc.maGiaoCa DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    NhanVien nv = new NhanVien();
                    nv.setMaNhanVien(rs.getString("maNhanVien"));
                    nv.setHoTen(rs.getString("tenNhanVien"));

                    CaLamViec ca = new CaLamViec();
                    ca.setMaCa(rs.getString("maCa"));
                    ca.setTenCa(rs.getString("tenCa"));

                    BangGiaoCa bgc = new BangGiaoCa(
                            rs.getString("maGiaoCa"),
                            nv,
                            ca,
                            rs.getBigDecimal("tienDauCa"),
                            rs.getBigDecimal("tienCuoiCaThucTe"),
                            rs.getString("lyDoChenhLech"),
                            null
                    );
                    boSungThongTinK80(bgc, rs);
                    return bgc;
                }
            }
        }
        return null;
    }

    /**
     * Tính tổng doanh thu Tiền mặt thực thu trong ngày hôm nay từ bảng HoaDon
     */
    public long tinhDoanhThuTienMatTrongNgay() {
        String sql = HOA_DON_CT_CTE +
                     "SELECT ISNULL(SUM(" + HOA_DON_NET_EXPR + "), 0) AS tongTienMat " +
                     "FROM HoaDon h " +
                     "LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon " +
                     "WHERE CAST(h.ngayLap AS DATE) = CAST(GETDATE() AS DATE) " +
                     "  AND (h.trangThaiHoaDon = N'Đã thanh toán' OR h.trangThaiHoaDon IS NULL) " +
                     "  AND (h.phuongThucThanhToan LIKE N'%Tiền mặt%' OR h.phuongThucThanhToan IS NULL)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("tongTienMat");
            }
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính doanh thu tiền mặt: " + e.getMessage());
        }
        return 0L;
    }

    /**
     * Tính tổng doanh thu Chuyển khoản / QR / VNPay / Thẻ trong ngày hôm nay từ bảng HoaDon
     */
    public long tinhDoanhThuChuyenKhoanTrongNgay() {
        String sql = HOA_DON_CT_CTE +
                     "SELECT ISNULL(SUM(" + HOA_DON_NET_EXPR + "), 0) AS tongCK " +
                     "FROM HoaDon h " +
                     "LEFT JOIN HD_CT ct ON ct.maHoaDon = h.maHoaDon " +
                     "WHERE CAST(h.ngayLap AS DATE) = CAST(GETDATE() AS DATE) " +
                     "  AND (h.trangThaiHoaDon = N'Đã thanh toán' OR h.trangThaiHoaDon IS NULL) " +
                     "  AND h.phuongThucThanhToan IS NOT NULL " +
                     "  AND h.phuongThucThanhToan NOT LIKE N'%Tiền mặt%'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("tongCK");
            }
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính doanh thu chuyển khoản: " + e.getMessage());
        }
        return 0L;
    }

    /**
     * Tính tổng tiền hoàn trả khách bằng tiền mặt (Đổi / Trả hàng) trong ngày hôm nay từ bảng PhieuDoiTra
     */
    public long tinhTongTienHoanTraTrongNgay() {
        String sql = "SELECT ISNULL(SUM(tienHoanThucTe), 0) AS tongHoan " +
                     "FROM PhieuDoiTra " +
                     "WHERE CAST(ngayDoiTra AS DATE) = CAST(GETDATE() AS DATE) " +
                     "  AND tienHoanThucTe > 0 " +
                     "  AND (phuongThucHoanTien = N'Tiền mặt' OR phuongThucHoanTien = N'TIEN_MAT')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getLong("tongHoan");
            }
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi tính tiền hoàn trả: " + e.getMessage());
        }
        return 0L;
    }

    /**
     * Cập nhật trạng thái Quản lý duyệt đối soát ca vào cột lyDoChenhLech của BangGiaoCa
     */
    public boolean duyetGiaoCa(String maGiaoCa, String maQuanLy, LocalDateTime thoiGianDuyet) {
        return duyetGiaoCa(maGiaoCa, maQuanLy, thoiGianDuyet, null);
    }

    public boolean duyetGiaoCa(String maGiaoCa, String maQuanLy, LocalDateTime thoiGianDuyet, BangGiaoCa banDaXem) {
        try {
            return ghiDuyetGiaoCa(maGiaoCa, maQuanLy, thoiGianDuyet, banDaXem, false, null);
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi cập nhật duyệt ca: " + e.getMessage());
            return false;
        }
    }

    private boolean ghiDuyetGiaoCa(String maGiaoCa, String maQuanLy, LocalDateTime thoiGianDuyet,
                                  BangGiaoCa banDaXem, boolean capNhatGhiChu, String ghiChu) throws SQLException {
        String sql = """
                UPDATE BangGiaoCa
                SET trangThai='DA_DUYET', maQuanLyDuyet=?, thoiGianDuyet=?,
                    lyDoChenhLech=CASE WHEN ?=1 THEN ? ELSE lyDoChenhLech END
                WHERE maGiaoCa=? AND trangThai='CHO_DUYET' AND maNhanVien<>?
                  AND EXISTS (
                      SELECT 1
                      FROM NhanVien nv WITH (HOLDLOCK)
                      JOIN TaiKhoan tk WITH (HOLDLOCK) ON tk.maTaiKhoan=nv.maTaiKhoan
                      WHERE nv.maNhanVien=? AND tk.vaiTro='NVQL' AND tk.trangThaiHoatDong=1
                  )
                """;
        if (banDaXem != null) {
            sql += " AND tienCuoiCaThucTe=? AND COALESCE(lyDoChenhLech,N'')=?";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maQuanLy);
            ps.setTimestamp(2, Timestamp.valueOf(thoiGianDuyet != null ? thoiGianDuyet : LocalDateTime.now()));
            ps.setBoolean(3, capNhatGhiChu);
            ps.setNString(4, ghiChu);
            ps.setString(5, maGiaoCa);
            ps.setString(6, maQuanLy);
            ps.setString(7, maQuanLy);
            if (banDaXem != null) {
                ps.setBigDecimal(8, banDaXem.getTienCuoiCaThucTe());
                ps.setNString(9, banDaXem.getLyDoChenhLech() == null ? "" : banDaXem.getLyDoChenhLech());
            }
            return ps.executeUpdate() > 0;
        }
    }

    // tương thích ngược cho các unit test kiểm thử duyệt ca cũ
    public boolean capNhatGhiChuDuyetCa(String maGiaoCa, String ghiChuMoi) throws SQLException {
        String maQuanLy = utils.UserSession.getUserId();
        if (maQuanLy == null || !utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý đang đăng nhập mới được duyệt ca");
        }
        return ghiDuyetGiaoCa(maGiaoCa, maQuanLy, LocalDateTime.now(), null, true, ghiChuMoi);
    }

    /**
     * Lấy danh sách các biên bản giao ca đang ở trạng thái chờ Quản lý duyệt
     */
    public List<BangGiaoCa> getDanhSachCaChoDuyet() {
        try {
            return docDanhSachCaChoDuyet();
        } catch (Exception e) {
            System.err.println("[BangGiaoCaDAO] Lỗi lấy danh sách ca chờ duyệt: " + e.getMessage());
            return List.of();
        }
    }

    public List<BangGiaoCa> docDanhSachCaChoDuyet() throws SQLException {
        List<BangGiaoCa> list = new ArrayList<>();
        String sql = "SELECT bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa bgc " +
                     "LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                      "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "WHERE bgc.trangThai = 'CHO_DUYET' " +
                     "ORDER BY bgc.maGiaoCa DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                NhanVien nv = new NhanVien();
                nv.setMaNhanVien(rs.getString("maNhanVien"));
                nv.setHoTen(rs.getString("tenNhanVien"));

                CaLamViec ca = new CaLamViec();
                ca.setMaCa(rs.getString("maCa"));
                ca.setTenCa(rs.getString("tenCa"));

                Timestamp kt = rs.getTimestamp("gioKetThucThucTe");
                LocalDateTime gioKT = (kt != null) ? kt.toLocalDateTime() : null;

                BangGiaoCa bgc = new BangGiaoCa(
                        rs.getString("maGiaoCa"),
                        nv,
                        ca,
                        rs.getBigDecimal("tienDauCa"),
                        rs.getBigDecimal("tienCuoiCaThucTe"),
                        rs.getString("lyDoChenhLech"),
                        gioKT
                );
                boSungThongTinK80(bgc, rs);
                list.add(bgc);
            }
        }
        return list;
    }

    /** Lấy đầy đủ dữ liệu lịch sử của một biên bản để xem/in lại K80. */
    public BangGiaoCa getBangGiaoCaTheoMa(String maGiaoCa) throws SQLException {
        String sql = "SELECT bgc.*, nv.hoTen AS tenNhanVien, c.tenCa, ql.hoTen AS tenQuanLyDuyet " +
                     "FROM BangGiaoCa bgc " +
                     "LEFT JOIN NhanVien nv ON bgc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN CaLamViec c ON bgc.maCa = c.maCa " +
                     "LEFT JOIN NhanVien ql ON bgc.maQuanLyDuyet = ql.maNhanVien " +
                     "WHERE bgc.maGiaoCa = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maGiaoCa);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                NhanVien nv = new NhanVien();
                nv.setMaNhanVien(rs.getString("maNhanVien"));
                nv.setHoTen(rs.getString("tenNhanVien"));
                CaLamViec ca = new CaLamViec();
                ca.setMaCa(rs.getString("maCa"));
                ca.setTenCa(rs.getString("tenCa"));
                Timestamp kt = rs.getTimestamp("gioKetThucThucTe");
                BangGiaoCa bgc = new BangGiaoCa(
                        rs.getString("maGiaoCa"), nv, ca,
                        rs.getBigDecimal("tienDauCa"),
                        rs.getBigDecimal("tienCuoiCaThucTe"),
                        rs.getString("lyDoChenhLech"),
                        kt != null ? kt.toLocalDateTime() : null);
                boSungThongTinK80(bgc, rs);
                return bgc;
            }
        }
    }

    private void boSungThongTinK80(BangGiaoCa bgc, ResultSet rs) throws SQLException {
        BigDecimal tienMat = rs.getBigDecimal("tienThuTienMat");
        BigDecimal chuyenKhoan = rs.getBigDecimal("tienChuyenKhoan");
        BigDecimal hoanTra = rs.getBigDecimal("tienHoanTra");
        bgc.setTienThuTienMat(tienMat != null ? tienMat : BigDecimal.ZERO);
        bgc.setTienChuyenKhoan(chuyenKhoan != null ? chuyenKhoan : BigDecimal.ZERO);
        bgc.setTienHoanTra(hoanTra != null ? hoanTra : BigDecimal.ZERO);
        Timestamp gioBatDau = rs.getTimestamp("gioBatDauCa");
        bgc.setGioBatDauCa(gioBatDau != null ? gioBatDau.toLocalDateTime() : null);
        bgc.setTrangThai(rs.getString("trangThai"));

        String maQuanLy = rs.getString("maQuanLyDuyet");
        if (maQuanLy != null && !maQuanLy.trim().isEmpty()) {
            NhanVien quanLy = new NhanVien();
            quanLy.setMaNhanVien(maQuanLy);
            quanLy.setHoTen(rs.getString("tenQuanLyDuyet"));
            bgc.setQuanLyDuyet(quanLy);
        }
        Timestamp thoiGianDuyet = rs.getTimestamp("thoiGianDuyet");
        bgc.setThoiGianDuyet(thoiGianDuyet != null ? thoiGianDuyet.toLocalDateTime() : null);
    }

    /**
     * Tự động phát sinh mã giao ca tiếp theo dạng GCxxx
     */
    public String phatSinhMaGiaoCa() {
        String sql = "SELECT TOP 1 maGiaoCa FROM BangGiaoCa WHERE maGiaoCa LIKE 'GC%' AND maGiaoCa NOT LIKE 'GC_TEST_%' ORDER BY LEN(maGiaoCa) DESC, maGiaoCa DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String ma = rs.getString("maGiaoCa");
                String numStr = ma.replaceAll("[^0-9]", "");
                if (!numStr.isEmpty()) {
                    int num = Integer.parseInt(numStr) + 1;
                    return String.format("GC%03d", num);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Không thể phát sinh mã giao ca vì CSDL không khả dụng", e);
        }
        return "GC001";
    }
}
