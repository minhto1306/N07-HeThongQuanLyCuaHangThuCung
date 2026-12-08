package dao;

import entity.*;
import utils.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object cho Hóa Đơn và các Chi Tiết Đa Hình.
 * Áp dụng nghiêm ngặt JDBC Transaction (ACID) đảm bảo an toàn tuyệt đối khi thanh toán và trừ kho.
 */
public class HoaDonDAO {

    /**
     * Lưu và thanh toán hóa đơn với giao dịch phân tán trên nhiều bảng:
     * 1. Thêm bản ghi HoaDon
     * 2. Duyệt từng dòng đa hình:
     *    - Nếu là ChiTietXuatLo: thêm ChiTietHoaDon, ChiTietXuatLo, và TRỪ TỒN KHO LÔ HÀNG (FEFO).
     *    - Nếu là ChiTietDichVu: thêm ChiTietHoaDon, ChiTietDichVu, ghi nhận hoa hồng KTV.
     * 3. Tích điểm cho khách hàng (100.000đ = 1 điểm).
     * Bắt buộc rollback nếu có bất kỳ lỗi nào hoặc kho không đủ tồn.
     */
    // Thực thi giao dịch thanh toán: lưu thông tin hóa đơn, chi tiết xuất lô, trừ tồn kho và tích lũy điểm thưởng
    public boolean thanhToanHoaDon(HoaDon hoaDon) throws SQLException {
        return thucThiThanhToan(hoaDon, null, null, null, null, Collections.emptyList(), 0, 0, null, null, null, null);
    }

    /** Lưu hóa đơn đổi hàng và phiếu trả trong cùng một transaction. */
    public boolean thanhToanHoaDonKemDoiTra(HoaDon hoaDon, PhieuDoiTra phieuDoiTra) throws SQLException {
        if (phieuDoiTra == null) {
            throw new IllegalArgumentException("Phiếu đổi trả không được để trống");
        }
        return thucThiThanhToan(hoaDon, phieuDoiTra, null, null, null, Collections.emptyList(), 0, 0, null, null, null, null);
    }

    /** Giao dịch POS đầy đủ, bao gồm đổi trả và/hoặc biến động Spa Pass, Pet Hotel snapshot. */
    public boolean thanhToanHoaDonDayDu(HoaDon hoaDon, PhieuDoiTra phieuDoiTra,
                                        String maTheSuDung, TheSpaPass theMoi,
                                        List<String> dsMaPhongHotel,
                                        List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel,
                                        int diemSuDung, int diemThuHoiDoTraHang) throws SQLException {
        return thucThiThanhToan(hoaDon, phieuDoiTra, maTheSuDung, theMoi,
                dsMaPhongHotel, dsSnapshotsHotel, diemSuDung, diemThuHoiDoTraHang, null, null, null, null);
    }

    public boolean thanhToanHoaDonDayDu(HoaDon hoaDon, PhieuDoiTra phieuDoiTra,
                                        String maTheSuDung, TheSpaPass theMoi,
                                        List<String> dsMaPhongHotel, int diemSuDung,
                                        int diemThuHoiDoTraHang) throws SQLException {
        return thanhToanHoaDonDayDu(hoaDon, phieuDoiTra, maTheSuDung, theMoi,
                dsMaPhongHotel, Collections.emptyList(), diemSuDung, diemThuHoiDoTraHang, null, null);
    }

    public boolean thanhToanHoaDonDayDu(HoaDon hoaDon, PhieuDoiTra phieuDoiTra,
                                        String maTheSuDung, TheSpaPass theMoi,
                                        List<String> dsMaPhongHotel,
                                        List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel,
                                        int diemSuDung, int diemThuHoiDoTraHang,
                                        String maLichHen, String maDonTamDangXuLy) throws SQLException {
        return thanhToanHoaDonDayDu(hoaDon, phieuDoiTra, maTheSuDung, theMoi, dsMaPhongHotel,
                dsSnapshotsHotel, diemSuDung, diemThuHoiDoTraHang, maLichHen, maDonTamDangXuLy, null, null);
    }

    public boolean thanhToanHoaDonDayDu(HoaDon hoaDon, PhieuDoiTra phieuDoiTra, String maTheSuDung,
                                        TheSpaPass theMoi, List<String> dsMaPhongHotel,
                                        List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel,
                                        int diemSuDung, int diemThuHoiDoTraHang, String maLichHen,
                                        String maDonTamDangXuLy, BigDecimal buTruDaBao, String maGiaoDich)
            throws SQLException {
        return thucThiThanhToan(hoaDon, phieuDoiTra, maTheSuDung, theMoi, dsMaPhongHotel,
                dsSnapshotsHotel, diemSuDung, diemThuHoiDoTraHang, maLichHen, maDonTamDangXuLy, buTruDaBao, maGiaoDich);
    }

    private boolean thucThiThanhToan(HoaDon hoaDon, PhieuDoiTra phieuDoiTra,
                                     String maTheSuDung, TheSpaPass theMoi,
                                     List<String> dsMaPhongHotel,
                                     List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel,
                                     int diemSuDung, int diemThuHoiDoTraHang,
                                     String maLichHen, String maDonTamDangXuLy, BigDecimal buTruDaBao,
                                     String maGiaoDich) throws SQLException {
        kiemTraHoaDonHopLe(hoaDon);
        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(false);
            try {
                yeuCauSchemaTaiChinhPhase2(conn);
                GiaoDichThanhToanDAO.kiemTraHoaDonChoDoiSoat(conn, hoaDon.getMaHoaDon(), maGiaoDich);
                if (phieuDoiTra != null) {
                    luuPhieuDoiTraTrongTransaction(conn, phieuDoiTra, hoaDon, diemSuDung, buTruDaBao);
                }
                luuHoaDonTrongTransaction(conn, hoaDon, maDonTamDangXuLy);
                if (phieuDoiTra != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE PhieuDoiTra SET maHoaDonDoi=? WHERE maPhieuDoiTra=?")) {
                        ps.setString(1, hoaDon.getMaHoaDon());
                        ps.setString(2, phieuDoiTra.getMaPhieuDoiTra());
                        if (ps.executeUpdate() != 1) throw new SQLException("Không thể liên kết hóa đơn đổi với phiếu trả.");
                    }
                }
                truDiemTrongTransaction(conn, hoaDon, diemSuDung, phieuDoiTra == null ? diemThuHoiDoTraHang : 0);
                xuLySpaPassTrongTransaction(conn, hoaDon, maTheSuDung, theMoi);
                hoanTatHotelTrongTransaction(conn, hoaDon, dsMaPhongHotel, dsSnapshotsHotel);
                capNhatLichHenTrongTransaction(conn, hoaDon, maLichHen);
                chotDonTamTrongTransaction(conn, maDonTamDangXuLy);
                if (maGiaoDich != null) GiaoDichThanhToanDAO.ganHoaDon(conn, maGiaoDich, hoaDon);
                conn.commit();
                hoaDon.setTrangThaiHoaDon("Đã thanh toán");
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private void capNhatLichHenTrongTransaction(Connection conn, HoaDon hoaDon, String maLichHen) throws SQLException {
        if (maLichHen == null || maLichHen.isBlank()) {
            return;
        }
        String sql = "UPDATE LichHen SET maHoaDon = ?, trangThaiLichHen = N'Đã hoàn thành' "
                + "WHERE maLichHen = ? AND maHoaDon IS NULL "
                + "AND trangThaiLichHen IN (N'Chờ tiếp nhận', N'Chờ xác nhận', N'Đã xác nhận', "
                + "N'Đã đặt', N'Đang phục vụ', N'Đang thực hiện', N'Hoàn thành', N'Đã hoàn thành')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hoaDon.getMaHoaDon());
            ps.setString(2, maLichHen.trim());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Lịch hẹn [" + maLichHen.trim()
                        + "] đã được lập hóa đơn trước đó, đã hủy hoặc không tồn tại!");
            }
        }
    }

    private void chotDonTamTrongTransaction(Connection conn, String maDonTamDangXuLy) throws SQLException {
        if (maDonTamDangXuLy == null || maDonTamDangXuLy.isBlank()) {
            return;
        }
        String sql = "UPDATE DonTam SET trangThai = N'DA_CHOT' "
                + "WHERE maDonTam = ? AND trangThai IN (N'DANG_GIU', N'DANG_XU_LY')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDonTamDangXuLy.trim());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Đơn tạm [" + maDonTamDangXuLy.trim()
                        + "] không còn ở trạng thái khả dụng để chốt thanh toán!");
            }
        }
    }

    private void truDiemTrongTransaction(Connection conn, HoaDon hoaDon,
                                         int diemSuDung, int diemThuHoiDoTraHang) throws SQLException {
        if (diemSuDung <= 0 && diemThuHoiDoTraHang <= 0) return;
        if (hoaDon.getKhachHang() == null || hoaDon.getKhachHang().getMaKhachHang() == null) {
            throw new SQLException("Không thể trừ điểm khi hóa đơn chưa liên kết khách hàng");
        }
        int diemVuaCong = bus.BanHangBus.tinhTongTienHoaDon(hoaDon)
                .divide(new BigDecimal("100000"), 0, RoundingMode.DOWN).intValue();
        String sql = "UPDATE KhachHang SET diemTichLuy="
                + "CASE WHEN diemTichLuy-?-?-?<0 THEN ? ELSE diemTichLuy-?-? END "
                + "WHERE maKhachHang=? AND diemTichLuy>=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, diemVuaCong);
            ps.setInt(2, Math.max(0, diemSuDung));
            ps.setInt(3, Math.max(0, diemThuHoiDoTraHang));
            ps.setInt(4, diemVuaCong);
            ps.setInt(5, Math.max(0, diemSuDung));
            ps.setInt(6, Math.max(0, diemThuHoiDoTraHang));
            ps.setString(7, hoaDon.getKhachHang().getMaKhachHang());
            ps.setInt(8, diemVuaCong + Math.max(0, diemSuDung));
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Điểm dùng thanh toán không đủ hoặc vừa thay đổi ở giao dịch khác; vui lòng tải lại khách hàng");
            }
        }
    }

    private boolean hoaDonGocCoThanhVien(Connection conn, String maHoaDon) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT maKhachHang FROM HoaDon WHERE maHoaDon=?")) {
            ps.setString(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString(1) != null;
            }
        }
    }

    public boolean hoaDonGocCoThanhVien(String maHoaDon) throws SQLException {
        try (Connection conn = DBConnection.getNewConnection()) {
            return hoaDonGocCoThanhVien(conn, maHoaDon);
        }
    }

    private void hoanTatHotelTrongTransaction(Connection conn, HoaDon hoaDon,
                                               List<String> dsMaPhongHotel,
                                               List<entity.HotelCheckoutSnapshot> dsSnapshotsHotel) throws SQLException {
        if ((dsMaPhongHotel == null || dsMaPhongHotel.isEmpty()) && (dsSnapshotsHotel == null || dsSnapshotsHotel.isEmpty())) {
            return;
        }

        java.util.Map<String, entity.HotelCheckoutSnapshot> mapSnapshots = new java.util.HashMap<>();
        if (dsSnapshotsHotel != null) {
            for (entity.HotelCheckoutSnapshot snap : dsSnapshotsHotel) {
                if (snap != null && snap.getMaPhong() != null) {
                    mapSnapshots.put(snap.getMaPhong().trim().toUpperCase(), snap);
                }
            }
        }

        java.util.Set<String> allRooms = new java.util.LinkedHashSet<>();
        if (dsMaPhongHotel != null) {
            for (String mp : dsMaPhongHotel) {
                if (mp != null && !mp.isBlank()) allRooms.add(mp.trim());
            }
        }
        for (String mp : mapSnapshots.keySet()) {
            allRooms.add(mp);
        }

        String sqlInsertSnapshot = "INSERT INTO LichSuLuuTru (maPhong, tenThuCung, tenChu, sdtChu, thoiGianCheckIn, "
                + "thoiGianCheckOut, soNgayLuuTru, donGiaNgay, phiPhatSinh, ghiChu, maHoaDon, trangThaiThanhToan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, N'DA_THANH_TOAN')";

        String sqlPhong = "UPDATE PhongLuuTru SET trangThai=N'ĐANG DỌN DẸP' "
                + "WHERE maPhong=? AND trangThai=N'ĐANG CÓ KHÁCH' AND thoiGianCheckIn=?";

        try (PreparedStatement psSnap = conn.prepareStatement(sqlInsertSnapshot);
             PreparedStatement psPhong = conn.prepareStatement(sqlPhong)) {

            for (String maPhong : allRooms) {
                entity.HotelCheckoutSnapshot snap = mapSnapshots.get(maPhong.toUpperCase());
                if (snap != null && snap.getThoiGianCheckIn() != null) {
                    // Dùng đúng snapshot thanh toán chốt lúc check-out (Lỗi B03: Không tính lại ngày hay GETDATE)
                    psSnap.setString(1, snap.getMaPhong());
                    psSnap.setString(2, snap.getTenThuCung());
                    psSnap.setString(3, snap.getTenChu());
                    psSnap.setString(4, snap.getSdtChu());
                    psSnap.setTimestamp(5, snap.getThoiGianCheckIn() != null ? Timestamp.valueOf(snap.getThoiGianCheckIn()) : null);
                    psSnap.setTimestamp(6, Timestamp.valueOf(snap.getThoiGianCheckOut() != null ? snap.getThoiGianCheckOut() : LocalDateTime.now()));
                    psSnap.setInt(7, snap.getSoNgayLuuTru());
                    psSnap.setLong(8, snap.getDonGiaNgay());
                    psSnap.setLong(9, snap.getPhiPhatSinh());
                    psSnap.setString(10, snap.getGhiChu());
                    psSnap.setString(11, hoaDon != null ? hoaDon.getMaHoaDon() : null);
                    if (psSnap.executeUpdate() != 1) {
                        throw new SQLException("Không thể ghi nhận lịch sử lưu trú cho phòng [" + maPhong + "]");
                    }
                } else {
                    // Bắt buộc phải có snapshot chốt check-out từ Pet Hotel để đảm bảo minh bạch (TC13)
                    throw new SQLException("Thiếu thông tin snapshot thanh toán của phòng Pet Hotel [" + maPhong
                            + "]. Vui lòng check-out phòng lại từ giao diện Quản lý Khách sạn Thú cưng để chốt thời gian và bảng kê chi phí chính xác.");
                }

                psPhong.setString(1, maPhong);
                psPhong.setTimestamp(2, Timestamp.valueOf(snap.getThoiGianCheckIn()));
                if (psPhong.executeUpdate() != 1) {
                    throw new SQLException("Lượt lưu trú của phòng [" + maPhong + "] đã thay đổi hoặc đã được thanh toán.");
                }
            }
        }
    }

    private void xuLySpaPassTrongTransaction(Connection conn, HoaDon hoaDon,
                                              String maTheSuDung, TheSpaPass theMoi) throws SQLException {
        String sdtHoaDon = null;
        if (hoaDon != null && hoaDon.getKhachHang() != null) {
            sdtHoaDon = hoaDon.getKhachHang().getSoDienThoai();
            if ((sdtHoaDon == null || sdtHoaDon.isBlank()) && hoaDon.getKhachHang().getMaKhachHang() != null) {
                KhachHang khDb = new KhachHangDAO().findByMaKhachHang(conn, hoaDon.getKhachHang().getMaKhachHang());
                if (khDb != null) {
                    sdtHoaDon = khDb.getSoDienThoai();
                }
            }
        }
        String sdtHoaDonTrim = sdtHoaDon != null ? sdtHoaDon.trim() : "";

        if (maTheSuDung != null && !maTheSuDung.isBlank()) {
            if (hoaDon == null || hoaDon.getKhachHang() == null || sdtHoaDonTrim.isEmpty()) {
                throw new IllegalArgumentException(
                        "Sử dụng thẻ Spa Pass bắt buộc phải liên kết khách hàng thành viên có số điện thoại!");
            }

            String sqlLock = "SELECT sdtKhachHang, trangThai, ngayHetHan, soBuoiDaDung, tongSoBuoi "
                    + "FROM TheSpaPass WITH (UPDLOCK, ROWLOCK) WHERE maThe = ?";
            try (PreparedStatement psLock = conn.prepareStatement(sqlLock)) {
                psLock.setString(1, maTheSuDung.trim());
                try (ResultSet rs = psLock.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Không tìm thấy thẻ Spa Pass [" + maTheSuDung + "]!");
                    }
                    String sdtChuThe = rs.getString("sdtKhachHang");
                    String sdtChuTheTrim = sdtChuThe != null ? sdtChuThe.trim() : "";
                    if (!sdtChuTheTrim.equals(sdtHoaDonTrim)) {
                        throw new SQLException("Thẻ Spa Pass [" + maTheSuDung + "] thuộc khách hàng SĐT ["
                                + sdtChuTheTrim + "], không khớp khách hàng hóa đơn [" + sdtHoaDonTrim + "]!");
                    }
                }
            }

            String sqlUpdate = "UPDATE TheSpaPass SET soBuoiDaDung = soBuoiDaDung + 1, "
                    + "trangThai = CASE WHEN soBuoiDaDung + 1 >= tongSoBuoi THEN N'ĐÃ HẾT LƯỢT' ELSE trangThai END "
                    + "WHERE maThe = ? AND LTRIM(RTRIM(sdtKhachHang)) = ? AND trangThai = N'ĐANG HOẠT ĐỘNG' "
                    + "AND ngayHetHan >= CAST(GETDATE() AS DATE) AND soBuoiDaDung < tongSoBuoi";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, maTheSuDung.trim());
                ps.setString(2, sdtHoaDonTrim);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Thẻ Spa Pass không còn lượt, đã hết hạn hoặc vừa được sử dụng ở giao dịch khác");
                }
            }
            String sqlHistory = "INSERT INTO LichSuSuDungSpaPass(maThe,maHoaDon,maNhanVien,thoiGianSuDung,ghiChu) VALUES(?,?,?,SYSDATETIME(),?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlHistory)) {
                ps.setString(1, maTheSuDung.trim());
                ps.setString(2, hoaDon.getMaHoaDon());
                ps.setString(3, hoaDon.getNhanVien().getMaNhanVien());
                ps.setString(4, "Thanh toán tại POS đơn " + hoaDon.getMaHoaDon());
                ps.executeUpdate();
            }
        }

        if (theMoi != null) {
            if (theMoi.getSdtKhachHang() == null || theMoi.getSdtKhachHang().isBlank()) {
                throw new IllegalArgumentException("Mua Spa Pass bắt buộc phải chọn khách hàng có số điện thoại");
            }
            if (!sdtHoaDonTrim.isEmpty() && !theMoi.getSdtKhachHang().trim().equals(sdtHoaDonTrim)) {
                throw new IllegalArgumentException("Số điện thoại kích hoạt Spa Pass [" + theMoi.getSdtKhachHang()
                        + "] không khớp khách hàng trên hóa đơn [" + sdtHoaDonTrim + "]!");
            }
            String sqlInsert = "INSERT INTO TheSpaPass (maThe,sdtKhachHang,tenKhachHang,tenGoi,tongSoBuoi,soBuoiDaDung,donGiaGoi,ngayKichHoat,ngayHetHan,trangThai,maHoaDonKichHoat) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setString(1, theMoi.getMaThe());
                ps.setString(2, theMoi.getSdtKhachHang().trim());
                ps.setString(3, theMoi.getTenKhachHang());
                ps.setString(4, theMoi.getTenGoi());
                ps.setInt(5, theMoi.getTongSoBuoi());
                ps.setInt(6, theMoi.getSoBuoiDaDung());
                ps.setBigDecimal(7, BigDecimal.valueOf(theMoi.getDonGiaGoi()));
                ps.setDate(8, Date.valueOf(theMoi.getNgayKichHoat()));
                ps.setDate(9, Date.valueOf(theMoi.getNgayHetHan()));
                ps.setString(10, theMoi.getTrangThai());
                ps.setString(11, hoaDon.getMaHoaDon());
                ps.executeUpdate();
            }
        }
    }

    private void kiemTraHoaDonHopLe(HoaDon hoaDon) {
        if (hoaDon == null || hoaDon.getDsChiTiet() == null || hoaDon.getDsChiTiet().isEmpty()) {
            throw new IllegalArgumentException("Hóa đơn phải có ít nhất một khoản mục chi tiết để thanh toán!");
        }
        if (hoaDon.getNhanVien() == null || hoaDon.getNhanVien().getMaNhanVien() == null
                || hoaDon.getNhanVien().getMaNhanVien().isBlank()) {
            throw new IllegalArgumentException("Hóa đơn phải xác định nhân viên đang đăng nhập");
        }
        if (hoaDon.getGiamGia() != null && hoaDon.getGiamGia().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giảm giá không được âm");
        }
        if (hoaDon.getTienDoiDiem() != null && hoaDon.getTienDoiDiem().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tiền đổi điểm không được âm");
        }
        if (hoaDon.getTienBuTruDoiTra() != null && hoaDon.getTienBuTruDoiTra().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tiền bù trừ đổi trả không được âm");
        }
        for (int i = 0; i < hoaDon.getDsChiTiet().size(); i++) {
            ChiTietHoaDon ct = hoaDon.getDsChiTiet().get(i);
            if (ct == null || ct.getSoLuong() <= 0) {
                throw new IllegalArgumentException("Số lượng chi tiết hóa đơn phải lớn hơn 0");
            }
            if (ct.getDonGiaLucBan() == null) {
                ct.setDonGiaLucBan(BigDecimal.ZERO);
            }
            if (ct.getDonGiaLucBan().compareTo(BigDecimal.ZERO) < 0
                    || bus.BanHangBus.tinhThanhTien(ct).compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Dòng hóa đơn " + (i + 1)
                        + " [" + ct.getTenKhoanMuc() + "]: đơn giá và thành tiền không được âm"
                        + " (đơn giá=" + ct.getDonGiaLucBan() + ", thành tiền=" + bus.BanHangBus.tinhThanhTien(ct) + ")");
            }
        }
    }

    public void kiemTraSchemaThanhToan() throws SQLException {
        try (Connection conn = DBConnection.getNewConnection()) {
            yeuCauSchemaTaiChinhPhase2(conn);
        }
    }

    private void yeuCauSchemaTaiChinhPhase2(Connection conn) throws SQLException {
        String sql = """
                SELECT CASE WHEN COL_LENGTH('dbo.HoaDon','tienDoiDiem') IS NOT NULL
                    AND COL_LENGTH('dbo.HoaDon','tienBuTruDoiTra') IS NOT NULL
                    AND (SELECT COUNT(*) FROM sys.key_constraints k
                        JOIN sys.index_columns ic ON ic.object_id=k.parent_object_id AND ic.index_id=k.unique_index_id
                        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
                        WHERE k.type='PK' AND ic.key_ordinal>0 AND c.name='maQuyDoi'
                        AND k.parent_object_id IN (OBJECT_ID('dbo.ChiTietHoaDon_SanPham'),OBJECT_ID('dbo.ChiTietXuatLo'),
                                                     OBJECT_ID('dbo.ChiTietDoiTra'))) = 3
                    THEN 1 ELSE 0 END
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (!rs.next() || rs.getInt(1) != 1) {
                throw new SQLException("CSDL chưa có khóa ghép theo mã quy đổi hoặc cột tiền của phiên bản hiện tại. "
                        + "Kiểm tra catalog và nâng cấp schema trước khi thanh toán.");
            }
        }
    }

    private static final String DEFAULT_WALK_IN_PET_ID = "TC000";

    private static class ProductOrderGroup {
        final String maSanPham;
        final String maQuyDoi;
        int qtyAll;
        BigDecimal unitPrice;
        int totalCoSoNeeded = 0;
        boolean allPinned = true;
        final Map<String, Integer> pinnedCoSoByLot = new LinkedHashMap<>();

        ProductOrderGroup(String maSanPham, String maQuyDoi) {
            this.maSanPham = maSanPham;
            this.maQuyDoi = maQuyDoi;
        }

        void addLine(int sl, BigDecimal donGia, int coSo, String soLo) {
            if (unitPrice != null && unitPrice.compareTo(donGia) != 0) {
                throw new IllegalArgumentException("Cùng quy cách " + maQuyDoi + " có đơn giá mâu thuẫn trong giỏ.");
            }
            unitPrice = donGia;
            qtyAll = Math.addExact(qtyAll, sl);
            totalCoSoNeeded = Math.addExact(totalCoSoNeeded, coSo);
            if (soLo == null || soLo.isBlank()) {
                allPinned = false;
            } else {
                pinnedCoSoByLot.merge(soLo.trim(), coSo, Integer::sum);
            }
        }

    }

    private static class ServiceOrderGroup {
        final String maDichVu;
        final String maThuCung;
        String maKtv;
        int sumSoLuong = 0;
        BigDecimal sumTienHoaHong = BigDecimal.ZERO;
        BigDecimal sumThanhTien = BigDecimal.ZERO;
        BigDecimal uniformPrice = null;
        boolean priceUniform = true;

        ServiceOrderGroup(String maDichVu, String maThuCung) {
            this.maDichVu = maDichVu;
            this.maThuCung = maThuCung;
        }

        void addLine(int sl, BigDecimal donGia, String ktvId, BigDecimal hoaHong) {
            int safeSl = Math.max(1, sl);
            BigDecimal safeDg = donGia != null ? donGia : BigDecimal.ZERO;
            BigDecimal safeHh = hoaHong != null ? hoaHong : BigDecimal.ZERO;
            if ((this.maKtv == null || this.maKtv.isBlank()) && ktvId != null && !ktvId.isBlank()) {
                this.maKtv = ktvId.trim();
            }
            this.sumSoLuong += safeSl;
            this.sumTienHoaHong = this.sumTienHoaHong.add(safeHh);
            this.sumThanhTien = this.sumThanhTien.add(safeDg.multiply(BigDecimal.valueOf(safeSl)));
            if (this.uniformPrice == null) {
                this.uniformPrice = safeDg;
            } else if (this.uniformPrice.compareTo(safeDg) != 0) {
                this.priceUniform = false;
            }
        }

        int getStoredSoLuong() {
            if (priceUniform) {
                return Math.max(1, sumSoLuong);
            }
            BigDecimal[] divRem = sumThanhTien.divideAndRemainder(BigDecimal.valueOf(Math.max(1, sumSoLuong)));
            if (divRem[1].compareTo(BigDecimal.ZERO) == 0) {
                return Math.max(1, sumSoLuong);
            }
            return 1;
        }

        BigDecimal getStoredDonGia() {
            if (priceUniform && uniformPrice != null) {
                return uniformPrice;
            }
            BigDecimal[] divRem = sumThanhTien.divideAndRemainder(BigDecimal.valueOf(Math.max(1, sumSoLuong)));
            if (divRem[1].compareTo(BigDecimal.ZERO) == 0) {
                return divRem[0];
            }
            return sumThanhTien;
        }
    }

    private QuyDoiDonVi resolveQuyDoiTrongTransaction(Connection conn, String maSP, QuyDoiDonVi qdHint) throws SQLException {
        if (qdHint != null && qdHint.getMaQuyDoi() != null && !qdHint.getMaQuyDoi().isBlank()
                && !qdHint.getMaQuyDoi().startsWith("QD_CS_")) {
            String sqlCheck = "SELECT maQuyDoi, tyLeQuyDoi FROM QuyDoiDonVi WHERE maQuyDoi = ? AND maSanPham = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                ps.setString(1, qdHint.getMaQuyDoi().trim());
                ps.setString(2, maSP);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        QuyDoiDonVi resolved = new QuyDoiDonVi();
                        resolved.setMaQuyDoi(rs.getString("maQuyDoi"));
                        resolved.setTyLeQuyDoi(Math.max(1, rs.getInt("tyLeQuyDoi")));
                        return resolved;
                    }
                }
            }
            throw new SQLException("Quy cách [" + qdHint.getMaQuyDoi() + "] không thuộc sản phẩm [" + maSP + "].");
        }
        String sqlFallback = "SELECT TOP 1 maQuyDoi, tyLeQuyDoi FROM QuyDoiDonVi "
                + "WHERE maSanPham = ? ORDER BY laDonViCoSo DESC, tyLeQuyDoi ASC";
        try (PreparedStatement ps = conn.prepareStatement(sqlFallback)) {
            ps.setString(1, maSP);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    QuyDoiDonVi resolved = new QuyDoiDonVi();
                    resolved.setMaQuyDoi(rs.getString("maQuyDoi"));
                    resolved.setTyLeQuyDoi(Math.max(1, rs.getInt("tyLeQuyDoi")));
                    return resolved;
                }
            }
        }
        throw new SQLException("Sản phẩm [" + maSP + "] chưa có cấu hình đơn vị quy đổi hợp lệ trong QuyDoiDonVi!");
    }

    private void luuHoaDonTrongTransaction(Connection conn, HoaDon hoaDon, String maDonTamDangXuLy) throws SQLException {
        String sqlHoaDon = "INSERT INTO HoaDon (maHoaDon, maKhachHang, maNhanVien, ngayLap, thoiGianThanhToan, giamGia, tienDoiDiem, tienBuTruDoiTra, phuongThucThanhToan, trangThaiHoaDon) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpsertCTSP = "IF EXISTS (SELECT 1 FROM ChiTietHoaDon_SanPham WHERE maHoaDon = ? AND maSanPham = ? AND maQuyDoi = ?) "
                + "UPDATE ChiTietHoaDon_SanPham SET soLuong = soLuong + ? WHERE maHoaDon = ? AND maSanPham = ? AND maQuyDoi = ? "
                + "ELSE INSERT INTO ChiTietHoaDon_SanPham (maHoaDon, maSanPham, maQuyDoi, soLuong, donGiaLucBan) VALUES (?, ?, ?, ?, ?)";
        String sqlUpsertCTXuatLo = "IF EXISTS (SELECT 1 FROM ChiTietXuatLo WHERE maHoaDon = ? AND maSanPham = ? AND maQuyDoi = ? AND soLo = ?) "
                + "UPDATE ChiTietXuatLo SET soLuongXuatCoSo = soLuongXuatCoSo + ? WHERE maHoaDon = ? AND maSanPham = ? AND maQuyDoi = ? AND soLo = ? "
                + "ELSE INSERT INTO ChiTietXuatLo (maHoaDon, maSanPham, maQuyDoi, soLo, soLuongXuatCoSo) VALUES (?, ?, ?, ?, ?)";
        String sqlTruKho = "UPDATE LoHang SET soLuongTon = soLuongTon - ? "
                + "WHERE soLo = ? AND maSanPham = ? AND soLuongTon >= ? AND hanSuDung >= CAST(GETDATE() AS DATE)";
        String sqlUpsertCTDV = "IF EXISTS (SELECT 1 FROM ChiTietHoaDon_DichVu WHERE maHoaDon = ? AND maDichVu = ? AND maThuCung = ?) "
                + "UPDATE ChiTietHoaDon_DichVu SET soLuong = soLuong + ?, donGiaLucBan = ?, tienHoaHong = tienHoaHong + ? "
                + "WHERE maHoaDon = ? AND maDichVu = ? AND maThuCung = ? "
                + "ELSE INSERT INTO ChiTietHoaDon_DichVu (maHoaDon, maDichVu, soLuong, donGiaLucBan, maThuCung, maKtvThucHien, tienHoaHong) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlTichDiem = "UPDATE KhachHang SET diemTichLuy = diemTichLuy + ? WHERE maKhachHang = ?";

        bus.BanHangBus.tinhTongTienHoaDon(hoaDon);
        try (PreparedStatement ps = conn.prepareStatement(sqlHoaDon)) {
            ps.setString(1, hoaDon.getMaHoaDon());
            if (hoaDon.getKhachHang() != null && hoaDon.getKhachHang().getMaKhachHang() != null) {
                ps.setString(2, hoaDon.getKhachHang().getMaKhachHang());
            } else {
                ps.setNull(2, Types.NVARCHAR);
            }
            ps.setString(3, hoaDon.getNhanVien().getMaNhanVien());
            ps.setTimestamp(4, Timestamp.valueOf(hoaDon.getNgayLap() != null ? hoaDon.getNgayLap() : LocalDateTime.now()));
            ps.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            ps.setBigDecimal(6, hoaDon.getGiamGia() != null ? hoaDon.getGiamGia() : BigDecimal.ZERO);
            ps.setBigDecimal(7, hoaDon.getTienDoiDiem() != null ? hoaDon.getTienDoiDiem() : BigDecimal.ZERO);
            ps.setBigDecimal(8, hoaDon.getTienBuTruDoiTra() != null ? hoaDon.getTienBuTruDoiTra() : BigDecimal.ZERO);
            ps.setString(9, hoaDon.getPhuongThucThanhToan() != null ? hoaDon.getPhuongThucThanhToan() : "Tiền mặt");
            ps.setString(10, "Đã thanh toán");
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không thể ghi hóa đơn " + hoaDon.getMaHoaDon());
            }
        }

        // Pre-aggregate product lines by (maSanPham, maQuyDoi) and service lines by (maDichVu, maThuCung)
        Map<String, ProductOrderGroup> productGroups = new LinkedHashMap<>();
        Map<String, Integer> totalCoSoBySp = new LinkedHashMap<>();
        Map<String, ServiceOrderGroup> serviceGroups = new LinkedHashMap<>();

        for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
            if (ct instanceof ChiTietXuatLo) {
                ChiTietXuatLo xuatLo = (ChiTietXuatLo) ct;
                String maSP = ct.getSanPham() != null ? ct.getSanPham().getMaSanPham() : null;
                if ((maSP == null || maSP.isBlank()) && xuatLo.getLoHang() != null && xuatLo.getLoHang().getSanPham() != null) {
                    maSP = xuatLo.getLoHang().getSanPham().getMaSanPham();
                }
                if ((maSP == null || maSP.isBlank()) && xuatLo.getQuyDoiDonVi() != null && xuatLo.getQuyDoiDonVi().getSanPham() != null) {
                    maSP = xuatLo.getQuyDoiDonVi().getSanPham().getMaSanPham();
                }
                if (maSP == null || maSP.isBlank()) {
                    throw new SQLException("Chi tiết xuất kho chưa xác định mã sản phẩm");
                }
                maSP = maSP.trim();

                QuyDoiDonVi qdResolved = resolveQuyDoiTrongTransaction(conn, maSP, xuatLo.getQuyDoiDonVi());
                String maQuyDoi = qdResolved.getMaQuyDoi();
                int tyLe = Math.max(1, qdResolved.getTyLeQuyDoi());
                int coSoLine = xuatLo.getSoLuongXuatCoSo() > 0
                        ? xuatLo.getSoLuongXuatCoSo()
                        : Math.multiplyExact(Math.max(1, ct.getSoLuong()), tyLe);

                String soLo = (xuatLo.getLoHang() != null && xuatLo.getLoHang().getSoLo() != null)
                        ? xuatLo.getLoHang().getSoLo().trim()
                        : null;
                QuyDoiDonVi quyCachDaChon = xuatLo.getQuyDoiDonVi();
                if (soLo == null && quyCachDaChon != null && quyCachDaChon.getTyLeQuyDoi() > 0
                        && quyCachDaChon.getTyLeQuyDoi() != tyLe) {
                    throw new IllegalArgumentException("Tỷ lệ quy đổi [" + maQuyDoi + "] đã thay đổi. Hãy tải lại giỏ.");
                }

                String key = maSP.toUpperCase() + "|" + maQuyDoi.toUpperCase();
                final String maSPFinal = maSP;
                ProductOrderGroup grp = productGroups.computeIfAbsent(key, k -> new ProductOrderGroup(maSPFinal, maQuyDoi));
                grp.addLine(ct.getSoLuong(), ct.getDonGiaLucBan(), coSoLine, soLo);
                totalCoSoBySp.merge(maSP, coSoLine, Math::addExact);
            } else if (ct instanceof ChiTietDichVu) {
                ChiTietDichVu dv = (ChiTietDichVu) ct;
                if (dv.getDichVu() == null || dv.getDichVu().getMaDichVu() == null
                        || dv.getDichVu().getMaDichVu().isBlank()) {
                    throw new SQLException("Chi tiết dịch vụ chưa xác định mã dịch vụ");
                }
                String maDV = dv.getDichVu().getMaDichVu().trim();
                String maTC = (dv.getThuCung() != null && dv.getThuCung().getMaThuCung() != null
                        && !dv.getThuCung().getMaThuCung().isBlank())
                        ? dv.getThuCung().getMaThuCung().trim()
                        : DEFAULT_WALK_IN_PET_ID;
                String maKtv = (dv.getKtvThucHien() != null && dv.getKtvThucHien().getMaNhanVien() != null
                        && !dv.getKtvThucHien().getMaNhanVien().isBlank())
                        ? dv.getKtvThucHien().getMaNhanVien().trim()
                        : null;

                String key = maDV.toUpperCase() + "|" + maTC.toUpperCase();
                ServiceOrderGroup grp = serviceGroups.computeIfAbsent(key, k -> new ServiceOrderGroup(maDV, maTC));
                grp.addLine(ct.getSoLuong(), ct.getDonGiaLucBan(), maKtv, dv.getTienHoaHong());
            }
        }

        // Lock non-expired LoHang rows & enforce live stock minus active DonTam reservations per maSanPham
        String sqlLockNonExpired = "SELECT soLo, soLuongTon FROM LoHang WITH (UPDLOCK, ROWLOCK) "
                + "WHERE maSanPham = ? AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE) "
                + "ORDER BY hanSuDung ASC, soLo ASC";
        for (Map.Entry<String, Integer> entry : totalCoSoBySp.entrySet()) {
            String maSP = entry.getKey();
            int needed = entry.getValue();
            int nonExpiredSum = 0;
            try (PreparedStatement psLock = conn.prepareStatement(sqlLockNonExpired)) {
                psLock.setString(1, maSP);
                try (ResultSet rs = psLock.executeQuery()) {
                    while (rs.next()) {
                        nonExpiredSum += Math.max(0, rs.getInt("soLuongTon"));
                    }
                }
            }
            int reservedByDonTam = getTongSoLuongGiuChoTheoSanPham(conn, maSP, maDonTamDangXuLy);
            int available = Math.max(0, nonExpiredSum - reservedByDonTam);
            if (available < needed) {
                throw new SQLException("Sản phẩm [" + maSP + "] không đủ tồn kho khả dụng (còn khả dụng: "
                        + available + ", đơn tạm khác đang giữ: " + reservedByDonTam + ", cần xuất: " + needed + ")!");
            }
        }

        try (PreparedStatement psSP = conn.prepareStatement(sqlUpsertCTSP);
             PreparedStatement psXuat = conn.prepareStatement(sqlUpsertCTXuatLo);
             PreparedStatement psTruKho = conn.prepareStatement(sqlTruKho);
             PreparedStatement psDV = conn.prepareStatement(sqlUpsertCTDV)) {

            for (ProductOrderGroup grp : productGroups.values()) {
                int slCom = grp.qtyAll;
                BigDecimal dgCom = grp.unitPrice;

                psSP.setString(1, hoaDon.getMaHoaDon());
                psSP.setString(2, grp.maSanPham);
                psSP.setString(3, grp.maQuyDoi);
                psSP.setInt(4, slCom);
                psSP.setString(5, hoaDon.getMaHoaDon());
                psSP.setString(6, grp.maSanPham);
                psSP.setString(7, grp.maQuyDoi);
                psSP.setString(8, hoaDon.getMaHoaDon());
                psSP.setString(9, grp.maSanPham);
                psSP.setString(10, grp.maQuyDoi);
                psSP.setInt(11, slCom);
                psSP.setBigDecimal(12, dgCom);
                psSP.executeUpdate();

                if (grp.allPinned && !grp.pinnedCoSoByLot.isEmpty()) {
                    for (Map.Entry<String, Integer> lotEntry : grp.pinnedCoSoByLot.entrySet()) {
                        String soLo = lotEntry.getKey();
                        int qtyCoSo = lotEntry.getValue();

                        psTruKho.setInt(1, qtyCoSo);
                        psTruKho.setString(2, soLo);
                        psTruKho.setString(3, grp.maSanPham);
                        psTruKho.setInt(4, qtyCoSo);
                        if (psTruKho.executeUpdate() != 1) {
                            throw new SQLException("Lô hàng [" + soLo + "] của sản phẩm [" + grp.maSanPham
                                    + "] không đủ số lượng tồn còn hạn để xuất kho!");
                        }

                        upsertChiTietXuatLoRow(psXuat, hoaDon.getMaHoaDon(), grp.maSanPham, grp.maQuyDoi, soLo, qtyCoSo);
                    }
                } else {
                    int remainingCoSo = grp.totalCoSoNeeded;
                    try (PreparedStatement psLots = conn.prepareStatement(sqlLockNonExpired)) {
                        psLots.setString(1, grp.maSanPham);
                        try (ResultSet rsLots = psLots.executeQuery()) {
                            while (remainingCoSo > 0 && rsLots.next()) {
                                String soLo = rsLots.getString("soLo");
                                int tonLo = rsLots.getInt("soLuongTon");
                                if (tonLo <= 0) continue;
                                int take = Math.min(remainingCoSo, tonLo);

                                psTruKho.setInt(1, take);
                                psTruKho.setString(2, soLo);
                                psTruKho.setString(3, grp.maSanPham);
                                psTruKho.setInt(4, take);
                                if (psTruKho.executeUpdate() != 1) {
                                    throw new SQLException("Lô hàng [" + soLo + "] không đủ số lượng tồn còn hạn để xuất kho!");
                                }

                                upsertChiTietXuatLoRow(psXuat, hoaDon.getMaHoaDon(), grp.maSanPham, grp.maQuyDoi, soLo, take);
                                remainingCoSo -= take;
                            }
                        }
                    }
                    if (remainingCoSo > 0) {
                        throw new SQLException("Sản phẩm [" + grp.maSanPham + "] thiếu " + remainingCoSo
                                + " đơn vị cơ sở trong các lô hàng còn hạn sử dụng!");
                    }
                }
            }

            for (ServiceOrderGroup grp : serviceGroups.values()) {
                int slDv = grp.getStoredSoLuong();
                BigDecimal dgDv = grp.getStoredDonGia();

                psDV.setString(1, hoaDon.getMaHoaDon());
                psDV.setString(2, grp.maDichVu);
                psDV.setString(3, grp.maThuCung);
                psDV.setInt(4, slDv);
                psDV.setBigDecimal(5, dgDv);
                psDV.setBigDecimal(6, grp.sumTienHoaHong);
                psDV.setString(7, hoaDon.getMaHoaDon());
                psDV.setString(8, grp.maDichVu);
                psDV.setString(9, grp.maThuCung);
                psDV.setString(10, hoaDon.getMaHoaDon());
                psDV.setString(11, grp.maDichVu);
                psDV.setInt(12, slDv);
                psDV.setBigDecimal(13, dgDv);
                psDV.setString(14, grp.maThuCung);
                if (grp.maKtv != null) {
                    psDV.setString(15, grp.maKtv);
                } else {
                    psDV.setNull(15, Types.NVARCHAR);
                }
                psDV.setBigDecimal(16, grp.sumTienHoaHong);
                psDV.executeUpdate();
            }
        }

        if (hoaDon.getKhachHang() != null && hoaDon.getKhachHang().getMaKhachHang() != null) {
            int diemCong = bus.BanHangBus.tinhTongTienHoaDon(hoaDon).divide(new BigDecimal("100000"), 0, RoundingMode.DOWN).intValue();
            if (diemCong > 0) {
                try (PreparedStatement ps = conn.prepareStatement(sqlTichDiem)) {
                    ps.setInt(1, diemCong);
                    ps.setString(2, hoaDon.getKhachHang().getMaKhachHang());
                    ps.executeUpdate();
                }
            }
        }
    }

    private void upsertChiTietXuatLoRow(PreparedStatement psXuat, String maHoaDon, String maSanPham,
                                        String maQuyDoi, String soLo, int soLuongCoSo) throws SQLException {
        psXuat.setString(1, maHoaDon);
        psXuat.setString(2, maSanPham);
        psXuat.setString(3, maQuyDoi);
        psXuat.setString(4, soLo);
        psXuat.setInt(5, soLuongCoSo);
        psXuat.setString(6, maHoaDon);
        psXuat.setString(7, maSanPham);
        psXuat.setString(8, maQuyDoi);
        psXuat.setString(9, soLo);
        psXuat.setString(10, maHoaDon);
        psXuat.setString(11, maSanPham);
        psXuat.setString(12, maQuyDoi);
        psXuat.setString(13, soLo);
        psXuat.setInt(14, soLuongCoSo);
        psXuat.executeUpdate();
    }

    /**
     * Lấy toàn bộ danh sách hóa đơn trong hệ thống kèm chi tiết (Tối ưu hóa: Chỉ 2 câu lệnh SQL, xóa bỏ hoàn toàn N+1 queries)
     */
    public List<HoaDon> getAllHoaDon() throws SQLException {
        List<HoaDon> list = new ArrayList<>();
        java.util.Map<String, HoaDon> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT h.*, kh.hoTen AS tenKhachHang, kh.soDienThoai, nv.hoTen AS tenNhanVien " +
                "FROM HoaDon h " +
                "LEFT JOIN KhachHang kh ON h.maKhachHang = kh.maKhachHang " +
                "LEFT JOIN NhanVien nv ON h.maNhanVien = nv.maNhanVien " +
                "ORDER BY h.ngayLap DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HoaDon hd = mapResultSetToHoaDon(rs);
                map.put(hd.getMaHoaDon(), hd);
                list.add(hd);
            }
        }

        if (map.isEmpty()) return list;

        String sqlAllCT = "SELECT CONCAT(sp.maHoaDon, '_', sp.maSanPham, '_', sp.maQuyDoi) AS maChiTiet, sp.maHoaDon, 'SAN_PHAM' AS loaiChiTiet, " +
                "sp.soLuong, sp.donGiaLucBan, (sp.soLuong * sp.donGiaLucBan) AS thanhTien, " +
                "xl.soLo, sp.maQuyDoi, ISNULL(xl.soLuongXuatCoSo, 0) AS soLuongXuatCoSo, sp.maSanPham, s.tenSanPham, dvt.tenDonVi, ISNULL(qd.tyLeQuyDoi, 1) AS tyLeQuyDoi, " +
                "NULL AS maDichVu, NULL AS tenDichVu, 0 AS thoiLuongPhut, NULL AS maThuCung, NULL AS tenThuCung, NULL AS maKtvThucHien, CAST(0 AS DECIMAL(18,2)) AS tienHoaHong " +
                "FROM ChiTietHoaDon_SanPham sp " +
                "OUTER APPLY ( " +
                "    SELECT MIN(x.soLo) AS soLo, SUM(x.soLuongXuatCoSo) AS soLuongXuatCoSo " +
                "    FROM ChiTietXuatLo x " +
                "    WHERE x.maHoaDon = sp.maHoaDon AND x.maSanPham = sp.maSanPham AND x.maQuyDoi = sp.maQuyDoi " +
                ") xl " +
                "LEFT JOIN SanPham s ON sp.maSanPham = s.maSanPham " +
                "LEFT JOIN QuyDoiDonVi qd ON sp.maQuyDoi = qd.maQuyDoi " +
                "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                "UNION ALL " +
                "SELECT CONCAT(dv.maHoaDon, '_', dv.maDichVu, '_', dv.maThuCung) AS maChiTiet, dv.maHoaDon, 'DICH_VU' AS loaiChiTiet, " +
                "dv.soLuong, dv.donGiaLucBan, (dv.soLuong * dv.donGiaLucBan) AS thanhTien, " +
                "NULL AS soLo, NULL AS maQuyDoi, 0 AS soLuongXuatCoSo, NULL AS maSanPham, NULL AS tenSanPham, NULL AS tenDonVi, 1 AS tyLeQuyDoi, " +
                "dv.maDichVu, d.tenDichVu, d.thoiLuongPhut, dv.maThuCung, tc.tenThuCung, dv.maKtvThucHien, dv.tienHoaHong " +
                "FROM ChiTietHoaDon_DichVu dv " +
                "LEFT JOIN DichVu d ON dv.maDichVu = d.maDichVu " +
                "LEFT JOIN ThuCung tc ON dv.maThuCung = tc.maThuCung " +
                "ORDER BY maHoaDon ASC, maChiTiet ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlAllCT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String maHD = rs.getString("maHoaDon");
                HoaDon hd = map.get(maHD);
                if (hd != null) {
                    ChiTietHoaDon ct = mapResultSetToChiTiet(rs);
                    if (ct != null) {
                        ct.setHoaDon(hd);
                        hd.getDsChiTiet().add(ct);
                    }
                }
            }
        }
        return list;
    }

    /**
     * Tìm kiếm hóa đơn theo mã và nạp đầy đủ danh sách chi tiết đa hình
     */
    public HoaDon findById(String maHoaDon) throws SQLException {
        String sql = "SELECT h.*, kh.hoTen AS tenKhachHang, kh.soDienThoai, nv.hoTen AS tenNhanVien " +
                "FROM HoaDon h " +
                "LEFT JOIN KhachHang kh ON h.maKhachHang = kh.maKhachHang " +
                "LEFT JOIN NhanVien nv ON h.maNhanVien = nv.maNhanVien " +
                "WHERE h.maHoaDon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HoaDon hd = mapResultSetToHoaDon(rs);
                    hd.setDsChiTiet(getChiTietByHoaDon(hd.getMaHoaDon()));
                    return hd;
                }
            }
        }
        return null;
    }

    /**
     * Lấy danh sách chi tiết đa hình của một hóa đơn
     */
    public List<ChiTietHoaDon> getChiTietByHoaDon(String maHoaDon) throws SQLException {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT CONCAT(sp.maHoaDon, '_', sp.maSanPham, '_', sp.maQuyDoi) AS maChiTiet, sp.maHoaDon, 'SAN_PHAM' AS loaiChiTiet, " +
                "sp.soLuong, sp.donGiaLucBan, (sp.soLuong * sp.donGiaLucBan) AS thanhTien, " +
                "xl.soLo, sp.maQuyDoi, ISNULL(xl.soLuongXuatCoSo, 0) AS soLuongXuatCoSo, sp.maSanPham, s.tenSanPham, dvt.tenDonVi, ISNULL(qd.tyLeQuyDoi, 1) AS tyLeQuyDoi, " +
                "NULL AS maDichVu, NULL AS tenDichVu, 0 AS thoiLuongPhut, NULL AS maThuCung, NULL AS tenThuCung, NULL AS maKtvThucHien, CAST(0 AS DECIMAL(18,2)) AS tienHoaHong " +
                "FROM ChiTietHoaDon_SanPham sp " +
                "OUTER APPLY ( " +
                "    SELECT MIN(x.soLo) AS soLo, SUM(x.soLuongXuatCoSo) AS soLuongXuatCoSo " +
                "    FROM ChiTietXuatLo x " +
                "    WHERE x.maHoaDon = sp.maHoaDon AND x.maSanPham = sp.maSanPham AND x.maQuyDoi = sp.maQuyDoi " +
                ") xl " +
                "LEFT JOIN SanPham s ON sp.maSanPham = s.maSanPham " +
                "LEFT JOIN QuyDoiDonVi qd ON sp.maQuyDoi = qd.maQuyDoi " +
                "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                "WHERE sp.maHoaDon = ? " +
                "UNION ALL " +
                "SELECT CONCAT(dv.maHoaDon, '_', dv.maDichVu, '_', dv.maThuCung) AS maChiTiet, dv.maHoaDon, 'DICH_VU' AS loaiChiTiet, " +
                "dv.soLuong, dv.donGiaLucBan, (dv.soLuong * dv.donGiaLucBan) AS thanhTien, " +
                "NULL AS soLo, NULL AS maQuyDoi, 0 AS soLuongXuatCoSo, NULL AS maSanPham, NULL AS tenSanPham, NULL AS tenDonVi, 1 AS tyLeQuyDoi, " +
                "dv.maDichVu, d.tenDichVu, d.thoiLuongPhut, dv.maThuCung, tc.tenThuCung, dv.maKtvThucHien, dv.tienHoaHong " +
                "FROM ChiTietHoaDon_DichVu dv " +
                "LEFT JOIN DichVu d ON dv.maDichVu = d.maDichVu " +
                "LEFT JOIN ThuCung tc ON dv.maThuCung = tc.maThuCung " +
                "WHERE dv.maHoaDon = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            ps.setString(2, maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = mapResultSetToChiTiet(rs);
                    if (ct != null) {
                        list.add(ct);
                    }
                }
            }
        }
        return list;
    }

    /**
     * Lấy danh sách xuất lô chi tiết theo từng (maSanPham, maQuyDoi, soLo) của một hóa đơn (phục vụ RET-02).
     */
    public List<ChiTietXuatLo> getChiTietXuatLoByHoaDon(String maHoaDon) throws SQLException {
        List<ChiTietXuatLo> list = new ArrayList<>();
        if (maHoaDon == null || maHoaDon.isBlank()) {
            return list;
        }
        String sql = "SELECT xl.maHoaDon, xl.maSanPham, xl.maQuyDoi, xl.soLo, xl.soLuongXuatCoSo, " +
                "sp.soLuong, sp.donGiaLucBan, s.tenSanPham, dvt.maDonVi, dvt.tenDonVi, SUM(CONVERT(bigint,xl.soLuongXuatCoSo)) OVER (PARTITION BY xl.maHoaDon,xl.maSanPham,xl.maQuyDoi) AS totalBase " +
                "FROM ChiTietXuatLo xl " +
                "JOIN ChiTietHoaDon_SanPham sp ON xl.maHoaDon = sp.maHoaDon AND xl.maSanPham = sp.maSanPham AND xl.maQuyDoi = sp.maQuyDoi " +
                "LEFT JOIN SanPham s ON xl.maSanPham = s.maSanPham " +
                "LEFT JOIN QuyDoiDonVi qd ON xl.maQuyDoi = qd.maQuyDoi " +
                "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                "WHERE xl.maHoaDon = ? " +
                "ORDER BY xl.maSanPham ASC, xl.maQuyDoi ASC, xl.soLo ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SanPham sp = new SanPham();
                    sp.setMaSanPham(rs.getString("maSanPham"));
                    sp.setTenSanPham(rs.getString("tenSanPham"));

                    LoHang lo = new LoHang();
                    lo.setSoLo(rs.getString("soLo"));
                    lo.setSanPham(sp);

                    DonViTinh dvt = new DonViTinh(
                            rs.getString("maDonVi") != null ? rs.getString("maDonVi") : "",
                            rs.getString("tenDonVi") != null ? rs.getString("tenDonVi") : "Đơn vị"
                    );
                    QuyDoiDonVi qd = new QuyDoiDonVi();
                    qd.setMaQuyDoi(rs.getString("maQuyDoi"));
                    qd.setSanPham(sp);
                    qd.setDonViTinh(dvt);
                    int slBan = rs.getInt("soLuong");
                    long totalBase = rs.getLong("totalBase");
                    if (slBan <= 0 || totalBase < slBan || totalBase % slBan != 0) {
                        throw new SQLException("Không xác định được tỷ lệ quy đổi của hóa đơn " + maHoaDon);
                    }
                    qd.setTyLeQuyDoi(Math.toIntExact(totalBase / slBan));

                    ChiTietXuatLo c = new ChiTietXuatLo(null, rs.getInt("soLuong"), rs.getBigDecimal("donGiaLucBan"), lo, qd);
                    c.setSanPham(sp);
                    c.setSoLuongXuatCoSo(rs.getInt("soLuongXuatCoSo"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    private ChiTietHoaDon mapResultSetToChiTiet(ResultSet rs) throws SQLException {
        String loai = rs.getString("loaiChiTiet");
        if ("SAN_PHAM".equalsIgnoreCase(loai) || "ChiTietXuatLo".equalsIgnoreCase(loai) || "XUAT_LO".equalsIgnoreCase(loai)) {
            SanPham sp = new SanPham();
            sp.setMaSanPham(rs.getString("maSanPham") != null ? rs.getString("maSanPham") : "SP001");
            sp.setTenSanPham(rs.getString("tenSanPham") != null ? rs.getString("tenSanPham") : "Sản phẩm");

            LoHang lo = new LoHang();
            lo.setSoLo(rs.getString("soLo"));
            lo.setSanPham(sp);

            QuyDoiDonVi qd = null;
            String maQuyDoi = rs.getString("maQuyDoi");
            String tenDonVi = rs.getString("tenDonVi");
            if (maQuyDoi != null || tenDonVi != null) {
                DonViTinh dvt = new DonViTinh("", tenDonVi != null ? tenDonVi : "Đơn vị");
                qd = new QuyDoiDonVi();
                qd.setMaQuyDoi(maQuyDoi);
                qd.setSanPham(sp);
                qd.setDonViTinh(dvt);
                int tyLe = 1;
                try {
                    tyLe = rs.getInt("tyLeQuyDoi");
                } catch (SQLException ignored) {
                }
                qd.setTyLeQuyDoi(tyLe > 0 ? tyLe : 1);
            }

            ChiTietXuatLo c = new ChiTietXuatLo(
                    null,
                    rs.getInt("soLuong"),
                    rs.getBigDecimal("donGiaLucBan"),
                    lo,
                    qd
            );
            c.setSanPham(sp);
            c.setSoLuongXuatCoSo(rs.getInt("soLuongXuatCoSo"));
            return c;
        } else if ("DICH_VU".equalsIgnoreCase(loai) || "ChiTietDichVu".equalsIgnoreCase(loai)) {
            DichVu d = new DichVu();
            d.setMaDichVu(rs.getString("maDichVu") != null ? rs.getString("maDichVu") : "DV001");
            d.setTenDichVu(rs.getString("tenDichVu") != null ? rs.getString("tenDichVu") : "Dịch vụ");
            d.setThoiLuongPhut(rs.getInt("thoiLuongPhut") > 0 ? rs.getInt("thoiLuongPhut") : 60);

            ThuCung tc = null;
            if (rs.getString("maThuCung") != null) {
                tc = new ThuCung();
                tc.setMaThuCung(rs.getString("maThuCung"));
                tc.setTenThuCung(rs.getString("tenThuCung"));
            }

            NhanVien ktv = new NhanVien();
            ktv.setMaNhanVien(rs.getString("maKtvThucHien"));

            return new ChiTietDichVu(
                    null,
                    rs.getInt("soLuong"),
                    rs.getBigDecimal("donGiaLucBan"),
                    d,
                    tc,
                    ktv,
                    rs.getBigDecimal("tienHoaHong")
            );
        }
        return null;
    }

    // ==================== TỒN KHO KHẢ DỤNG & ĐƠN TẠM (SPC-01 & HOT-02) ====================

    public int getTongSoLuongGiuChoTheoSanPham(Connection conn, String maSanPham, String excludeMaDonTam) throws SQLException {
        if (maSanPham == null || maSanPham.isBlank()) {
            return 0;
        }
        String sql = "SELECT ISNULL(SUM(ct.soLuongCoSoGiu), 0) "
                + "FROM ChiTietDonTam_SanPham ct "
                + "JOIN DonTam dt ON ct.maDonTam = dt.maDonTam "
                + "WHERE ct.maSanPham = ? "
                + "  AND dt.trangThai IN (N'DANG_GIU', N'DANG_XU_LY') "
                + "  AND dt.hanGiuCho >= SYSDATETIME() "
                + "  AND (? IS NULL OR dt.maDonTam <> ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham.trim());
            if (excludeMaDonTam != null && !excludeMaDonTam.isBlank()) {
                ps.setString(2, excludeMaDonTam.trim());
                ps.setString(3, excludeMaDonTam.trim());
            } else {
                ps.setNull(2, Types.NVARCHAR);
                ps.setNull(3, Types.NVARCHAR);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Math.max(0, rs.getInt(1)) : 0;
            }
        }
    }

    public int layTongSoLuongGiuChoTheoSanPham(String maSanPham, String excludeMaDonTam) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return getTongSoLuongGiuChoTheoSanPham(conn, maSanPham, excludeMaDonTam);
        }
    }

    public Map<String, Integer> layMapTonKhaDungThucTe(String excludeMaDonTam) throws SQLException {
        Map<String, Integer> mapTon = new HashMap<>();
        String sqlTon = "SELECT maSanPham, ISNULL(SUM(soLuongTon), 0) AS tonCoSo "
                + "FROM LoHang "
                + "WHERE soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE) "
                + "GROUP BY maSanPham";
        String sqlGiu = "SELECT ct.maSanPham, ISNULL(SUM(ct.soLuongCoSoGiu), 0) AS dangGiu "
                + "FROM ChiTietDonTam_SanPham ct "
                + "JOIN DonTam dt ON ct.maDonTam = dt.maDonTam "
                + "WHERE dt.trangThai IN (N'DANG_GIU', N'DANG_XU_LY') "
                + "  AND dt.hanGiuCho >= SYSDATETIME() "
                + "  AND (? IS NULL OR dt.maDonTam <> ?) "
                + "GROUP BY ct.maSanPham";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlTon);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maSP = rs.getString("maSanPham");
                    if (maSP != null) {
                        mapTon.put(maSP.trim().toUpperCase(), Math.max(0, rs.getInt("tonCoSo")));
                    }
                }
            }
            try (PreparedStatement psGiu = conn.prepareStatement(sqlGiu)) {
                if (excludeMaDonTam != null && !excludeMaDonTam.isBlank()) {
                    psGiu.setString(1, excludeMaDonTam.trim());
                    psGiu.setString(2, excludeMaDonTam.trim());
                } else {
                    psGiu.setNull(1, Types.NVARCHAR);
                    psGiu.setNull(2, Types.NVARCHAR);
                }
                try (ResultSet rs = psGiu.executeQuery()) {
                    while (rs.next()) {
                        String maSP = rs.getString("maSanPham");
                        if (maSP != null) {
                            String key = maSP.trim().toUpperCase();
                            int current = mapTon.getOrDefault(key, 0);
                            mapTon.put(key, Math.max(0, current - Math.max(0, rs.getInt("dangGiu"))));
                        }
                    }
                }
            }
        }
        return mapTon;
    }

    public int layTonCoSoKhaDung(String maSanPham, String excludeMaDonTam) throws SQLException {
        if (maSanPham == null || maSanPham.isBlank()) {
            return 0;
        }
        String sqlTon = "SELECT ISNULL(SUM(soLuongTon), 0) FROM LoHang "
                + "WHERE maSanPham = ? AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)";
        try (Connection conn = DBConnection.getConnection()) {
            int ton = 0;
            try (PreparedStatement ps = conn.prepareStatement(sqlTon)) {
                ps.setString(1, maSanPham.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ton = Math.max(0, rs.getInt(1));
                    }
                }
            }
            int dangGiu = getTongSoLuongGiuChoTheoSanPham(conn, maSanPham.trim(), excludeMaDonTam);
            return Math.max(0, ton - dangGiu);
        }
    }

    public boolean luuDonTam(DonTam donTam) throws SQLException {
        if (donTam == null) {
            throw new IllegalArgumentException("Đơn tạm không được để trống!");
        }
        if ((donTam.getDsSanPham() == null || donTam.getDsSanPham().isEmpty())
                && (donTam.getDsDichVu() == null || donTam.getDsDichVu().isEmpty())) {
            throw new IllegalArgumentException("Đơn tạm phải có ít nhất 1 sản phẩm hoặc dịch vụ!");
        }
        if (donTam.getNhanVienTao() == null || donTam.getNhanVienTao().getMaNhanVien() == null
                || donTam.getNhanVienTao().getMaNhanVien().isBlank()) {
            throw new IllegalArgumentException("Phải xác định nhân viên lập đơn tạm!");
        }
        if (donTam.getMaDonTam() == null || donTam.getMaDonTam().isBlank()) {
            donTam.setMaDonTam(utils.MaTuSinhHelper.sinhMaDonTam());
        }
        LocalDateTime now = donTam.getNgayTao() != null ? donTam.getNgayTao() : LocalDateTime.now();
        donTam.setNgayTao(now);
        if (donTam.getHanGiuCho() == null || !donTam.getHanGiuCho().isAfter(now)) {
            donTam.setHanGiuCho(now.plusHours(2));
        }

        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(false);
            try {
                // Pre-aggregate products by (maSanPham, maQuyDoi) & sum base qty per maSanPham
                Map<String, ChiTietDonTamSanPham> aggSP = new LinkedHashMap<>();
                Map<String, Integer> coSoBySp = new LinkedHashMap<>();
                if (donTam.getDsSanPham() != null) {
                    for (ChiTietDonTamSanPham spLine : donTam.getDsSanPham()) {
                        if (spLine == null || spLine.getSanPham() == null || spLine.getSanPham().getMaSanPham() == null) {
                            continue;
                        }
                        String maSP = spLine.getSanPham().getMaSanPham().trim();
                        QuyDoiDonVi qd = resolveQuyDoiTrongTransaction(conn, maSP, spLine.getQuyDoiDonVi());
                        int tyLe = Math.max(1, qd.getTyLeQuyDoi());
                        int sl = Math.max(1, spLine.getSoLuong());
                        int coSoGiu = spLine.getSoLuongCoSoGiu() > 0 ? spLine.getSoLuongCoSoGiu() : Math.multiplyExact(sl, tyLe);

                        String key = maSP.toUpperCase() + "|" + qd.getMaQuyDoi().toUpperCase();
                        ChiTietDonTamSanPham existing = aggSP.get(key);
                        if (existing == null) {
                            SanPham spRef = new SanPham();
                            spRef.setMaSanPham(maSP);
                            existing = new ChiTietDonTamSanPham(donTam, spRef, qd, sl, spLine.getDonGiaLucGiu(), coSoGiu);
                            aggSP.put(key, existing);
                        } else {
                            existing.setSoLuong(existing.getSoLuong() + sl);
                            existing.setSoLuongCoSoGiu(existing.getSoLuongCoSoGiu() + coSoGiu);
                        }
                        coSoBySp.merge(maSP, coSoGiu, Integer::sum);
                    }
                }

                // Lock & verify live non-expired stock minus active DonTam reservations
                String sqlLockTon = "SELECT ISNULL(SUM(soLuongTon), 0) FROM LoHang WITH (UPDLOCK, ROWLOCK) "
                        + "WHERE maSanPham = ? AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)";
                for (Map.Entry<String, Integer> entry : coSoBySp.entrySet()) {
                    String maSP = entry.getKey();
                    int needed = entry.getValue();
                    int nonExpiredTon = 0;
                    try (PreparedStatement psLock = conn.prepareStatement(sqlLockTon)) {
                        psLock.setString(1, maSP);
                        try (ResultSet rs = psLock.executeQuery()) {
                            if (rs.next()) {
                                nonExpiredTon = Math.max(0, rs.getInt(1));
                            }
                        }
                    }
                    int dangGiuKhac = getTongSoLuongGiuChoTheoSanPham(conn, maSP, null);
                    int khaDung = Math.max(0, nonExpiredTon - dangGiuKhac);
                    if (khaDung < needed) {
                        throw new SQLException("Sản phẩm [" + maSP + "] chỉ còn " + khaDung
                                + " đơn vị cơ sở khả dụng (đã trừ " + dangGiuKhac + " đang giữ chỗ), không đủ lưu tạm " + needed + "!");
                    }
                }

                // Pre-aggregate services by (maDichVu, maThuCung) & check LichHen billing lock
                Map<String, ChiTietDonTamDichVu> aggDV = new LinkedHashMap<>();
                if (donTam.getDsDichVu() != null) {
                    for (ChiTietDonTamDichVu dvLine : donTam.getDsDichVu()) {
                        if (dvLine == null || dvLine.getDichVu() == null || dvLine.getDichVu().getMaDichVu() == null) {
                            continue;
                        }
                        String maDV = dvLine.getDichVu().getMaDichVu().trim();
                        String maTC = (dvLine.getThuCung() != null && dvLine.getThuCung().getMaThuCung() != null
                                && !dvLine.getThuCung().getMaThuCung().isBlank())
                                ? dvLine.getThuCung().getMaThuCung().trim()
                                : DEFAULT_WALK_IN_PET_ID;
                        String maLH = (dvLine.getMaLichHen() != null && !dvLine.getMaLichHen().isBlank())
                                ? dvLine.getMaLichHen().trim()
                                : null;
                        if (maLH != null) {
                            try (PreparedStatement psLh = conn.prepareStatement(
                                    "SELECT maHoaDon, trangThaiLichHen FROM LichHen WITH (UPDLOCK, ROWLOCK) WHERE maLichHen = ?")) {
                                psLh.setString(1, maLH);
                                try (ResultSet rs = psLh.executeQuery()) {
                                    if (!rs.next()) {
                                        throw new SQLException("Không tìm thấy lịch hẹn [" + maLH + "]!");
                                    }
                                    if (rs.getString("maHoaDon") != null) {
                                        throw new SQLException("Lịch hẹn [" + maLH + "] đã được lập hóa đơn trước đó!");
                                    }
                                    if ("Hủy".equalsIgnoreCase(rs.getString("trangThaiLichHen"))) {
                                        throw new SQLException("Lịch hẹn [" + maLH + "] đã hủy, không thể lưu tạm!");
                                    }
                                }
                            }
                        }

                        String key = maDV.toUpperCase() + "|" + maTC.toUpperCase();
                        ChiTietDonTamDichVu existing = aggDV.get(key);
                        if (existing == null) {
                            DichVu dvRef = new DichVu();
                            dvRef.setMaDichVu(maDV);
                            ThuCung tcRef = new ThuCung();
                            tcRef.setMaThuCung(maTC);
                            aggDV.put(key, new ChiTietDonTamDichVu(
                                    donTam, dvRef, tcRef, dvLine.getKtvThucHien(),
                                    dvLine.getSoLuong(), dvLine.getDonGiaLucGiu(),
                                    maLH, dvLine.getMaPhongHotel()));
                        } else {
                            BigDecimal prevTotal = existing.getDonGiaLucGiu().multiply(BigDecimal.valueOf(existing.getSoLuong()));
                            BigDecimal addTotal = dvLine.getDonGiaLucGiu().multiply(BigDecimal.valueOf(Math.max(1, dvLine.getSoLuong())));
                            int newQty = existing.getSoLuong() + Math.max(1, dvLine.getSoLuong());
                            BigDecimal sumTotal = prevTotal.add(addTotal);
                            BigDecimal[] divRem = sumTotal.divideAndRemainder(BigDecimal.valueOf(newQty));
                            if (divRem[1].compareTo(BigDecimal.ZERO) == 0) {
                                existing.setSoLuong(newQty);
                                existing.setDonGiaLucGiu(divRem[0]);
                            } else {
                                existing.setSoLuong(1);
                                existing.setDonGiaLucGiu(sumTotal);
                            }
                            if (existing.getMaLichHen() == null && maLH != null) {
                                existing.setMaLichHen(maLH);
                            }
                            if (existing.getMaPhongHotel() == null && dvLine.getMaPhongHotel() != null) {
                                existing.setMaPhongHotel(dvLine.getMaPhongHotel());
                            }
                        }
                    }
                }

                String sqlInsertDonTam = "INSERT INTO DonTam (maDonTam, maKhachHang, sdtKhachHang, tenKhachHang, maNhanVienTao, "
                        + "ngayTao, hanGiuCho, giamGia, diemSuDung, phuongThucDuKien, trangThai, ghiChu, hotelSnapshotsJson) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, N'DANG_GIU', ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertDonTam)) {
                    ps.setString(1, donTam.getMaDonTam());
                    if (donTam.getKhachHang() != null && donTam.getKhachHang().getMaKhachHang() != null
                            && !donTam.getKhachHang().getMaKhachHang().isBlank()) {
                        ps.setString(2, donTam.getKhachHang().getMaKhachHang());
                    } else {
                        ps.setNull(2, Types.NVARCHAR);
                    }
                    ps.setString(3, donTam.getSdtKhachHang());
                    ps.setString(4, donTam.getTenKhachHang());
                    ps.setString(5, donTam.getNhanVienTao().getMaNhanVien());
                    ps.setTimestamp(6, Timestamp.valueOf(donTam.getNgayTao()));
                    ps.setTimestamp(7, Timestamp.valueOf(donTam.getHanGiuCho()));
                    ps.setBigDecimal(8, donTam.getGiamGia() != null ? donTam.getGiamGia() : BigDecimal.ZERO);
                    ps.setInt(9, Math.max(0, donTam.getDiemSuDung()));
                    ps.setString(10, donTam.getPhuongThucDuKien());
                    ps.setString(11, donTam.getGhiChu());
                    ps.setString(12, donTam.getHotelSnapshotsJson());
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Không thể lưu đơn tạm " + donTam.getMaDonTam());
                    }
                }

                String sqlInsertSP = "INSERT INTO ChiTietDonTam_SanPham (maDonTam, maSanPham, maQuyDoi, soLuong, donGiaLucGiu, soLuongCoSoGiu) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psSP = conn.prepareStatement(sqlInsertSP)) {
                    for (ChiTietDonTamSanPham item : aggSP.values()) {
                        psSP.setString(1, donTam.getMaDonTam());
                        psSP.setString(2, item.getSanPham().getMaSanPham());
                        psSP.setString(3, item.getQuyDoiDonVi().getMaQuyDoi());
                        psSP.setInt(4, item.getSoLuong());
                        psSP.setBigDecimal(5, item.getDonGiaLucGiu());
                        psSP.setInt(6, item.getSoLuongCoSoGiu());
                        psSP.executeUpdate();
                    }
                }

                String sqlInsertDV = "INSERT INTO ChiTietDonTam_DichVu (maDonTam, maDichVu, maThuCung, maKtvThucHien, soLuong, donGiaLucGiu, maLichHen, maPhongHotel) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement psDV = conn.prepareStatement(sqlInsertDV)) {
                    for (ChiTietDonTamDichVu item : aggDV.values()) {
                        psDV.setString(1, donTam.getMaDonTam());
                        psDV.setString(2, item.getDichVu().getMaDichVu());
                        psDV.setString(3, item.getThuCung().getMaThuCung());
                        if (item.getKtvThucHien() != null && item.getKtvThucHien().getMaNhanVien() != null
                                && !item.getKtvThucHien().getMaNhanVien().isBlank()) {
                            psDV.setString(4, item.getKtvThucHien().getMaNhanVien());
                        } else {
                            psDV.setNull(4, Types.NVARCHAR);
                        }
                        psDV.setInt(5, item.getSoLuong());
                        psDV.setBigDecimal(6, item.getDonGiaLucGiu());
                        if (item.getMaLichHen() != null && !item.getMaLichHen().isBlank()) {
                            psDV.setString(7, item.getMaLichHen());
                        } else {
                            psDV.setNull(7, Types.NVARCHAR);
                        }
                        if (item.getMaPhongHotel() != null && !item.getMaPhongHotel().isBlank()) {
                            psDV.setString(8, item.getMaPhongHotel());
                        } else {
                            psDV.setNull(8, Types.NVARCHAR);
                        }
                        psDV.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<DonTam> getDanhSachDonTamDangGiu() throws SQLException {
        List<DonTam> list = new ArrayList<>();
        Map<String, DonTam> map = new LinkedHashMap<>();
        String sql = "SELECT dt.*, kh.hoTen AS khHoTen, kh.soDienThoai AS khSdt, kh.diemTichLuy, nv.hoTen AS nvHoTen "
                + "FROM DonTam dt "
                + "LEFT JOIN KhachHang kh ON dt.maKhachHang = kh.maKhachHang "
                + "LEFT JOIN NhanVien nv ON dt.maNhanVienTao = nv.maNhanVien "
                + "WHERE dt.trangThai = N'DANG_GIU' AND dt.hanGiuCho >= SYSDATETIME() "
                + "ORDER BY dt.ngayTao DESC";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DonTam dt = mapResultSetToDonTam(rs);
                    map.put(dt.getMaDonTam(), dt);
                    list.add(dt);
                }
            }
            if (!map.isEmpty()) {
                napChiTietChoDanhSachDonTam(conn, map);
            }
        }
        return list;
    }

    public DonTam khoiPhucDonTam(String maDonTam) throws SQLException {
        if (maDonTam == null || maDonTam.isBlank()) {
            throw new IllegalArgumentException("Mã đơn tạm không hợp lệ!");
        }
        String key = maDonTam.trim();
        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(false);
            try {
                String sqlClaim = "UPDATE DonTam SET trangThai = N'DANG_XU_LY' "
                        + "WHERE maDonTam = ? AND trangThai = N'DANG_GIU' AND hanGiuCho >= SYSDATETIME()";
                try (PreparedStatement psClaim = conn.prepareStatement(sqlClaim)) {
                    psClaim.setString(1, key);
                    if (psClaim.executeUpdate() != 1) {
                        throw new SQLException("Đơn tạm [" + key + "] đã được quầy khác khôi phục, đã chốt hoặc đã hết hạn giữ chỗ!");
                    }
                }

                DonTam dt = null;
                String sqlHeader = "SELECT dt.*, kh.hoTen AS khHoTen, kh.soDienThoai AS khSdt, kh.diemTichLuy, nv.hoTen AS nvHoTen "
                        + "FROM DonTam dt "
                        + "LEFT JOIN KhachHang kh ON dt.maKhachHang = kh.maKhachHang "
                        + "LEFT JOIN NhanVien nv ON dt.maNhanVienTao = nv.maNhanVien "
                        + "WHERE dt.maDonTam = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                    ps.setString(1, key);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            dt = mapResultSetToDonTam(rs);
                        }
                    }
                }
                if (dt == null) {
                    throw new SQLException("Không tìm thấy đơn tạm [" + key + "]!");
                }

                Map<String, DonTam> singleMap = new LinkedHashMap<>();
                singleMap.put(dt.getMaDonTam(), dt);
                napChiTietChoDanhSachDonTam(conn, singleMap);

                // Re-validate live non-expired stock minus OTHER active DonTam holds
                Map<String, Integer> coSoBySp = new LinkedHashMap<>();
                for (ChiTietDonTamSanPham spLine : dt.getDsSanPham()) {
                    if (spLine.getSanPham() != null && spLine.getSanPham().getMaSanPham() != null) {
                        coSoBySp.merge(spLine.getSanPham().getMaSanPham().trim(), spLine.getSoLuongCoSoGiu(), Integer::sum);
                    }
                }
                String sqlTon = "SELECT ISNULL(SUM(soLuongTon), 0) FROM LoHang WITH (UPDLOCK, ROWLOCK) "
                        + "WHERE maSanPham = ? AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)";
                for (Map.Entry<String, Integer> entry : coSoBySp.entrySet()) {
                    String maSP = entry.getKey();
                    int needed = entry.getValue();
                    int nonExpiredTon = 0;
                    try (PreparedStatement psTon = conn.prepareStatement(sqlTon)) {
                        psTon.setString(1, maSP);
                        try (ResultSet rs = psTon.executeQuery()) {
                            if (rs.next()) {
                                nonExpiredTon = Math.max(0, rs.getInt(1));
                            }
                        }
                    }
                    int reservedOther = getTongSoLuongGiuChoTheoSanPham(conn, maSP, key);
                    int available = Math.max(0, nonExpiredTon - reservedOther);
                    if (available < needed) {
                        throw new SQLException("Sản phẩm [" + maSP + "] trong đơn tạm không còn đủ tồn kho còn hạn "
                                + "(khả dụng: " + available + ", cần: " + needed + ")!");
                    }
                }

                conn.commit();
                dt.setTrangThai("DANG_XU_LY");
                return dt;
            } catch (SQLException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public boolean giaiPhongDonTam(String maDonTam) throws SQLException {
        if (maDonTam == null || maDonTam.isBlank()) return false;
        String sql = "UPDATE DonTam SET trangThai = N'DANG_GIU' WHERE maDonTam = ? AND trangThai = N'DANG_XU_LY'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDonTam.trim());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean huyDonTam(String maDonTam) throws SQLException {
        if (maDonTam == null || maDonTam.isBlank()) return false;
        String sql = "UPDATE DonTam SET trangThai = N'DA_HUY' WHERE maDonTam = ? AND trangThai IN (N'DANG_GIU', N'DANG_XU_LY')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDonTam.trim());
            return ps.executeUpdate() == 1;
        }
    }

    public boolean capNhatGhiChuDonTam(String maDonTam, String ghiChu) throws SQLException {
        if (maDonTam == null || maDonTam.isBlank()) return false;
        String sql = "UPDATE DonTam SET ghiChu = ? WHERE maDonTam = ? AND trangThai IN (N'DANG_GIU', N'DANG_XU_LY')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ghiChu);
            ps.setString(2, maDonTam.trim());
            return ps.executeUpdate() == 1;
        }
    }

    private DonTam mapResultSetToDonTam(ResultSet rs) throws SQLException {
        DonTam dt = new DonTam();
        dt.setMaDonTam(rs.getString("maDonTam"));
        String maKH = rs.getString("maKhachHang");
        if (maKH != null) {
            dt.setKhachHang(new KhachHang(maKH, rs.getString("khHoTen"), rs.getString("khSdt"), rs.getInt("diemTichLuy")));
        }
        dt.setSdtKhachHang(rs.getString("sdtKhachHang"));
        dt.setTenKhachHang(rs.getString("tenKhachHang"));

        NhanVien nv = new NhanVien();
        nv.setMaNhanVien(rs.getString("maNhanVienTao"));
        nv.setHoTen(rs.getString("nvHoTen"));
        dt.setNhanVienTao(nv);

        Timestamp tsTao = rs.getTimestamp("ngayTao");
        dt.setNgayTao(tsTao != null ? tsTao.toLocalDateTime() : LocalDateTime.now());
        Timestamp tsHan = rs.getTimestamp("hanGiuCho");
        dt.setHanGiuCho(tsHan != null ? tsHan.toLocalDateTime() : LocalDateTime.now().plusHours(2));
        dt.setGiamGia(rs.getBigDecimal("giamGia"));
        dt.setDiemSuDung(rs.getInt("diemSuDung"));
        dt.setPhuongThucDuKien(rs.getString("phuongThucDuKien"));
        dt.setTrangThai(rs.getString("trangThai"));
        dt.setGhiChu(rs.getString("ghiChu"));
        dt.setHotelSnapshotsJson(rs.getString("hotelSnapshotsJson"));
        return dt;
    }

    private void napChiTietChoDanhSachDonTam(Connection conn, Map<String, DonTam> map) throws SQLException {
        final int batchSize = 500;
        List<String> keys = new ArrayList<>(map.keySet());
        for (int start = 0; start < keys.size(); start += batchSize) {
            List<String> chunk = keys.subList(start, Math.min(start + batchSize, keys.size()));
            napChiTietDonTamBatch(conn, map, chunk);
        }
    }

    private void napChiTietDonTamBatch(Connection conn, Map<String, DonTam> map, List<String> keys) throws SQLException {
        if (keys.isEmpty()) return;
        StringBuilder placeholders = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) placeholders.append(',');
            placeholders.append('?');
        }
        String inClause = placeholders.toString();

        String sqlSP = "SELECT ct.*, s.tenSanPham, s.maVach, qd.tyLeQuyDoi, qd.laDonViCoSo, qd.giaBan, dvt.maDonVi, dvt.tenDonVi "
                + "FROM ChiTietDonTam_SanPham ct "
                + "LEFT JOIN SanPham s ON ct.maSanPham = s.maSanPham "
                + "LEFT JOIN QuyDoiDonVi qd ON ct.maQuyDoi = qd.maQuyDoi "
                + "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi "
                + "WHERE ct.maDonTam IN (" + inClause + ") "
                + "ORDER BY ct.maDonTam, ct.maSanPham, ct.maQuyDoi";
        try (PreparedStatement ps = conn.prepareStatement(sqlSP)) {
            for (int i = 0; i < keys.size(); i++) {
                ps.setString(i + 1, keys.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DonTam parent = map.get(rs.getString("maDonTam"));
                    if (parent == null) continue;
                    SanPham sp = new SanPham();
                    sp.setMaSanPham(rs.getString("maSanPham"));
                    sp.setTenSanPham(rs.getString("tenSanPham"));
                    sp.setMaVach(rs.getString("maVach"));

                    DonViTinh dvt = new DonViTinh(
                            rs.getString("maDonVi") != null ? rs.getString("maDonVi") : "",
                            rs.getString("tenDonVi") != null ? rs.getString("tenDonVi") : "Đơn vị");
                    QuyDoiDonVi qd = new QuyDoiDonVi();
                    qd.setMaQuyDoi(rs.getString("maQuyDoi"));
                    qd.setSanPham(sp);
                    qd.setDonViTinh(dvt);
                    qd.setTyLeQuyDoi(Math.max(1, rs.getInt("tyLeQuyDoi")));
                    qd.setLaDonViCoSo(rs.getBoolean("laDonViCoSo"));
                    qd.setGiaBan(rs.getBigDecimal("giaBan"));

                    parent.getDsSanPham().add(new ChiTietDonTamSanPham(
                            parent, sp, qd,
                            rs.getInt("soLuong"),
                            rs.getBigDecimal("donGiaLucGiu"),
                            rs.getInt("soLuongCoSoGiu")));
                }
            }
        }

        String sqlDV = "SELECT ct.*, d.tenDichVu, d.giaDichVu, d.thoiLuongPhut, tc.tenThuCung, nv.hoTen AS tenKtv "
                + "FROM ChiTietDonTam_DichVu ct "
                + "LEFT JOIN DichVu d ON ct.maDichVu = d.maDichVu "
                + "LEFT JOIN ThuCung tc ON ct.maThuCung = tc.maThuCung "
                + "LEFT JOIN NhanVien nv ON ct.maKtvThucHien = nv.maNhanVien "
                + "WHERE ct.maDonTam IN (" + inClause + ") "
                + "ORDER BY ct.maDonTam, ct.maDichVu, ct.maThuCung";
        try (PreparedStatement ps = conn.prepareStatement(sqlDV)) {
            for (int i = 0; i < keys.size(); i++) {
                ps.setString(i + 1, keys.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DonTam parent = map.get(rs.getString("maDonTam"));
                    if (parent == null) continue;
                    DichVu dv = new DichVu();
                    dv.setMaDichVu(rs.getString("maDichVu"));
                    dv.setTenDichVu(rs.getString("tenDichVu"));
                    dv.setGiaDichVu(rs.getBigDecimal("giaDichVu"));
                    dv.setThoiLuongPhut(rs.getInt("thoiLuongPhut"));

                    ThuCung tc = new ThuCung();
                    tc.setMaThuCung(rs.getString("maThuCung"));
                    tc.setTenThuCung(rs.getString("tenThuCung"));

                    NhanVien ktv = null;
                    if (rs.getString("maKtvThucHien") != null) {
                        ktv = new NhanVien();
                        ktv.setMaNhanVien(rs.getString("maKtvThucHien"));
                        ktv.setHoTen(rs.getString("tenKtv"));
                    }

                    parent.getDsDichVu().add(new ChiTietDonTamDichVu(
                            parent, dv, tc, ktv,
                            rs.getInt("soLuong"),
                            rs.getBigDecimal("donGiaLucGiu"),
                            rs.getString("maLichHen"),
                            rs.getString("maPhongHotel")));
                }
            }
        }
    }

    /**
     * Lấy tổng số lượng đã đổi/trả trước đó của từng mã sản phẩm thuộc một Hóa đơn gốc
     * giúp chặn triệt để việc trả lố hoặc trả trùng nhiều lần trên cùng 1 hóa đơn.
     */
    public java.util.Map<String, Integer> layMapSoLuongDaTra(String maHoaDonGoc) {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        if (maHoaDonGoc == null || maHoaDonGoc.trim().isEmpty()) return map;
        String sql = "SELECT ct.maSanPham, SUM(ct.soLuongDoiTra) AS tongDaTra " +
                     "FROM ChiTietDoiTra ct " +
                     "JOIN PhieuDoiTra p ON ct.maPhieuDoiTra = p.maPhieuDoiTra " +
                     "WHERE p.maHoaDonGoc = ? " +
                     "GROUP BY ct.maSanPham";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDonGoc.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maSP = rs.getString("maSanPham");
                    int daTra = rs.getInt("tongDaTra");
                    if (maSP != null) {
                        map.put(maSP.trim().toUpperCase(), daTra);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[HoaDonDAO] Lỗi tra cứu số lượng đã trả: " + e.getMessage());
        }
        return map;
    }

    public java.util.Map<String, Integer> layMapSoLuongDaTraTheoQuyCach(String maHoaDonGoc) throws SQLException {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        if (maHoaDonGoc == null || maHoaDonGoc.trim().isEmpty()) return map;
        String sql = "SELECT ct.maSanPham, ct.maQuyDoi, SUM(ct.soLuongDoiTra) AS tongDaTra " +
                     "FROM ChiTietDoiTra ct " +
                     "JOIN PhieuDoiTra p ON ct.maPhieuDoiTra = p.maPhieuDoiTra " +
                     "WHERE p.maHoaDonGoc = ? " +
                     "GROUP BY ct.maSanPham, ct.maQuyDoi";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDonGoc.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maSP = rs.getString("maSanPham");
                    int daTra = rs.getInt("tongDaTra");
                    if (maSP != null) {
                        map.put(khoaDongTra(maSP, rs.getString("maQuyDoi")), daTra);
                    }
                }
            }
        }
        return map;
    }

    public static String khoaDongTra(String maSP, String maQuyDoi) {
        return (maSP + "|" + maQuyDoi).toUpperCase(java.util.Locale.ROOT);
    }

    /**
     * Lưu phiếu đổi trả hàng hóa vào CSDL (Transaction JDBC an toàn kèm khấu trừ điểm tích lũy nguyên tử)
     */
    public boolean luuPhieuDoiTra(PhieuDoiTra pdt, String sdtKhachHang, int diemKhauTru) throws SQLException {
        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(false);
            try {
                luuPhieuDoiTraTrongTransaction(conn, pdt, null, 0, null);
                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                try { conn.rollback(); } catch (SQLException rollbackEx) { e.addSuppressed(rollbackEx); }
                throw e;
            } finally {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    public boolean luuPhieuDoiTra(PhieuDoiTra pdt) throws SQLException {
        return luuPhieuDoiTra(pdt, null, 0);
    }

    private static volatile Boolean hasPhieuDoiTraExtendedColumns = null;

    private static synchronized boolean coCotMoRongPhieuDoiTra(Connection conn) {
        if (hasPhieuDoiTraExtendedColumns != null) {
            return hasPhieuDoiTraExtendedColumns;
        }
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'PhieuDoiTra' AND COLUMN_NAME = 'tienHoanThucTe'")) {
            hasPhieuDoiTraExtendedColumns = rs.next();
            return hasPhieuDoiTraExtendedColumns;
        } catch (Exception e) {
            hasPhieuDoiTraExtendedColumns = false;
            return false;
        }
    }

    private record ReturnQuote(String customer, int pointsToRecover, BigDecimal credit) {}

    public BigDecimal xemBuTruDoiTra(String maHoaDonGoc, BigDecimal giaTriHangTra, int diemDung)
            throws SQLException {
        try (Connection conn = DBConnection.getNewConnection()) {
            return tinhBuTruDoiTra(conn, maHoaDonGoc, giaTriHangTra, diemDung, false).credit();
        }
    }

    private ReturnQuote tinhBuTruDoiTra(Connection conn, String maHoaDonGoc, BigDecimal giaTriHangTra,
                                         int diemDung, boolean lock) throws SQLException {
        String sql = """
                SELECT h.maKhachHang,h.giamGia,h.tienDoiDiem,h.tienBuTruDoiTra,
                    COALESCE(sp.tong,0)+COALESCE(dv.tong,0) AS gross,
                    COALESCE(ret.tong,0) AS returnedBefore
                FROM HoaDon h
                OUTER APPLY (SELECT SUM(soLuong*donGiaLucBan) AS tong FROM ChiTietHoaDon_SanPham
                    WHERE maHoaDon=h.maHoaDon) sp
                OUTER APPLY (SELECT SUM(soLuong*donGiaLucBan) AS tong FROM ChiTietHoaDon_DichVu
                    WHERE maHoaDon=h.maHoaDon) dv
                OUTER APPLY (SELECT SUM(giaTriHangTra) AS tong FROM PhieuDoiTra
                    WHERE maHoaDonGoc=h.maHoaDon) ret
                WHERE h.maHoaDon=?
                """;
        int points;
        String maKhach;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDonGoc);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy hóa đơn gốc để đối soát tiền hoàn.");
                maKhach = rs.getString("maKhachHang");
                BigDecimal paid = bus.TaiChinhHoaDonBus.tinhThanhToan(rs.getBigDecimal("gross"),
                        rs.getBigDecimal("giamGia"), rs.getBigDecimal("tienDoiDiem"),
                        rs.getBigDecimal("tienBuTruDoiTra")).getTienPhaiThanhToan();
                BigDecimal returnedBefore = rs.getBigDecimal("returnedBefore");
                BigDecimal returnedTotal = returnedBefore.add(giaTriHangTra);
                if (returnedTotal.compareTo(paid) > 0) {
                    throw new IllegalArgumentException("Tổng giá trị hàng trả vượt số tiền đã thanh toán của hóa đơn gốc.");
                }
                points = bus.BanHangBus.tinhDiemThuongMoi(returnedTotal.longValue())
                        - bus.BanHangBus.tinhDiemThuongMoi(returnedBefore.longValue());
            }
        }
        if (maKhach == null || maKhach.isBlank() || points <= 0) {
            return new ReturnQuote(maKhach, 0, giaTriHangTra);
        }

        int balance;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT diemTichLuy FROM KhachHang " + (lock ? "WITH (UPDLOCK, HOLDLOCK) " : "") + "WHERE maKhachHang=?")) {
            ps.setString(1, maKhach);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy khách của hóa đơn gốc.");
                balance = rs.getInt(1);
            }
        }
        int thuHoi = Math.min(Math.max(0, balance - diemDung), points);
        int thieu = points - thuHoi;
        BigDecimal deduction = BigDecimal.valueOf(bus.BanHangBus.tinhTienGiamTuDiem(thieu, thieu, giaTriHangTra.longValue()));
        return new ReturnQuote(maKhach, thuHoi, giaTriHangTra.subtract(deduction));
    }

    private void truDiemTraHang(Connection conn, ReturnQuote quote) throws SQLException {
        if (quote.pointsToRecover() == 0) return;
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE KhachHang SET diemTichLuy=diemTichLuy-? WHERE maKhachHang=?")) {
            ps.setInt(1, quote.pointsToRecover());
            ps.setString(2, quote.customer());
            if (ps.executeUpdate() != 1) throw new SQLException("Không thể thu hồi điểm cho hóa đơn gốc.");
        }
    }

    private record ReturnAllocation(String maQuyDoi, String soLo, long tyLe, long conLai,
                                    BigDecimal donGiaLucBan, boolean conHan) {}
    private record RestockAllocation(String soLo, int daTra, int hoanKho) {}

    private List<ReturnAllocation> resolveReturnAllocations(Connection conn, String invoice, ChiTietDoiTra line)
            throws SQLException {
        String conversion = line.getQuyDoiDonVi() == null ? null : line.getQuyDoiDonVi().getMaQuyDoi();
        String lot = line.getSoLo();
        boolean hasConversion = conversion != null && !conversion.isBlank();
        boolean hasLot = lot != null && !lot.isBlank();
        String sql = """
                SELECT x.maQuyDoi, x.soLo, x.soLuongXuatCoSo, sold.soLuong, sold.donGiaLucBan,
                    allocation.totalBase, COALESCE(r.returnedBase,0) AS returnedBase,
                    COALESCE(legacy.returnedQty,0) AS legacyQty,
                    CASE WHEN l.hanSuDung >= CAST(GETDATE() AS date) THEN 1 ELSE 0 END AS conHan
                FROM ChiTietXuatLo x
                JOIN ChiTietHoaDon_SanPham sold ON sold.maHoaDon=x.maHoaDon
                    AND sold.maSanPham=x.maSanPham AND sold.maQuyDoi=x.maQuyDoi
                JOIN LoHang l ON l.soLo=x.soLo AND l.maSanPham=x.maSanPham
                CROSS APPLY (
                    SELECT SUM(CONVERT(bigint,y.soLuongXuatCoSo)) AS totalBase FROM ChiTietXuatLo y
                    WHERE y.maHoaDon=x.maHoaDon AND y.maSanPham=x.maSanPham AND y.maQuyDoi=x.maQuyDoi
                ) allocation
                OUTER APPLY (
                    SELECT SUM(CONVERT(bigint,b.soLuongCoSoDaTra)) AS returnedBase
                    FROM PhanBoDoiTra b
                    WHERE b.maHoaDonGoc=x.maHoaDon AND b.maSanPham=x.maSanPham
                        AND b.maQuyDoi=x.maQuyDoi AND b.soLo=x.soLo
                ) r
                OUTER APPLY (
                    SELECT SUM(CONVERT(bigint,d.soLuongDoiTra)) AS returnedQty
                    FROM ChiTietDoiTra d JOIN PhieuDoiTra p ON p.maPhieuDoiTra=d.maPhieuDoiTra
                    WHERE p.maHoaDonGoc=x.maHoaDon AND d.maSanPham=x.maSanPham
                        AND d.maQuyDoi=x.maQuyDoi AND d.soLo=x.soLo
                        AND NOT EXISTS (SELECT 1 FROM PhanBoDoiTra b
                            WHERE b.maPhieuDoiTra=d.maPhieuDoiTra AND b.maSanPham=d.maSanPham
                              AND b.maQuyDoi=d.maQuyDoi AND b.soLoDongTra=d.soLo)
                ) legacy
                WHERE x.maHoaDon=? AND x.maSanPham=?
                """;
        if (hasConversion) sql += " AND x.maQuyDoi=?";
        if (hasLot) sql += " AND x.soLo=?";
        sql += " ORDER BY l.hanSuDung, x.soLo";
        List<ReturnAllocation> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoice);
            ps.setString(2, line.getSanPham().getMaSanPham());
            int parameter = 3;
            if (hasConversion) ps.setString(parameter++, conversion);
            if (hasLot) ps.setString(parameter, lot);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long sold = rs.getLong("soLuong");
                    long total = rs.getLong("totalBase");
                    if (sold <= 0 || total < sold || total % sold != 0) {
                        throw new IllegalArgumentException("Không xác định được tỷ lệ quy đổi lúc bán. Cần đối soát hóa đơn.");
                    }
                    long factor = total / sold;
                    long remaining = rs.getLong("soLuongXuatCoSo") - rs.getLong("returnedBase")
                            - Math.multiplyExact(rs.getLong("legacyQty"), factor);
                    if (remaining < 0) {
                        throw new IllegalArgumentException("Lịch sử trả hàng của lô vượt lượng xuất. Cần đối soát hóa đơn.");
                    }
                    result.add(new ReturnAllocation(rs.getString("maQuyDoi"), rs.getString("soLo"), factor,
                            remaining, rs.getBigDecimal("donGiaLucBan"), rs.getBoolean("conHan")));
                }
            }
        }
        if (result.isEmpty()) throw new IllegalArgumentException("Không tìm thấy dòng xuất gốc của hàng trả.");
        if (!hasConversion && result.size() != 1) {
            throw new IllegalArgumentException("Có nhiều dòng xuất gốc. Hãy chọn đúng quy cách và lô.");
        }
        return result;
    }

    private void luuPhieuDoiTraTrongTransaction(Connection conn, PhieuDoiTra pdt, HoaDon hoaDonDoi,
                                                  int diemDung, BigDecimal buTruDaBao) throws SQLException {
        if (pdt == null || pdt.getHoaDonGoc() == null || pdt.getHoaDonGoc().getMaHoaDon() == null) {
            throw new IllegalArgumentException("Phiếu đổi trả phải liên kết hóa đơn gốc");
        }
        if (pdt.getNhanVien() == null || pdt.getNhanVien().getMaNhanVien() == null
                || pdt.getNhanVien().getMaNhanVien().isBlank()) {
            throw new IllegalArgumentException("Phiếu đổi trả phải xác định nhân viên tiếp nhận");
        }
        if (pdt.getDsChiTietDoiTra() == null || pdt.getDsChiTietDoiTra().isEmpty()) {
            throw new IllegalArgumentException("Phiếu đổi trả phải có ít nhất một mặt hàng");
        }

        // Khóa hàng hóa đơn gốc trong transaction để chống concurrency race (TC05)
        String maKhachGoc;
        String sqlLockHoaDon = "SELECT trangThaiHoaDon, maKhachHang FROM HoaDon WITH (UPDLOCK, ROWLOCK) WHERE maHoaDon = ?";
        try (PreparedStatement psLock = conn.prepareStatement(sqlLockHoaDon)) {
            psLock.setString(1, pdt.getHoaDonGoc().getMaHoaDon());
            try (ResultSet rsLock = psLock.executeQuery()) {
                if (!rsLock.next()) {
                    throw new IllegalArgumentException("Hóa đơn gốc [" + pdt.getHoaDonGoc().getMaHoaDon() + "] không tồn tại trong hệ thống");
                }
                String trangThai = rsLock.getString("trangThaiHoaDon");
                maKhachGoc = rsLock.getString("maKhachHang");
                if (trangThai == null || !trangThai.trim().equalsIgnoreCase("Đã thanh toán")) {
                    throw new IllegalArgumentException("Chỉ được đổi trả hóa đơn đã thanh toán; trạng thái hiện tại: " + trangThai);
                }
            }
        }

        // Gom nhóm tổng số lượng đổi trả theo sản phẩm trước khi kiểm tra (TC06)
        BigDecimal tongGiaTriChiTiet = BigDecimal.ZERO;
        for (ChiTietDoiTra ct : pdt.getDsChiTietDoiTra()) {
            if (ct.getSanPham() == null || ct.getSanPham().getMaSanPham() == null) {
                throw new IllegalArgumentException("Chi tiết đổi trả chưa xác định sản phẩm");
            }
            String maSP = ct.getSanPham().getMaSanPham();
            if (ct.getSoLuongDoiTra() <= 0) {
                throw new IllegalArgumentException("Số lượng đổi trả phải lớn hơn 0 cho sản phẩm " + maSP);
            }
            if (ct.getSoLuongCoSoHoan() < 0) {
                throw new IllegalArgumentException("Số lượng cơ sở hoàn kho không được âm cho sản phẩm " + maSP);
            }
            if (ct.getTienHoanLai() == null || ct.getTienHoanLai().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Tiền hoàn chi tiết không được âm cho sản phẩm " + maSP);
            }
            tongGiaTriChiTiet = tongGiaTriChiTiet.add(ct.getTienHoanLai());
        }

        BigDecimal giaTriHangTra = pdt.getGiaTriHangTra() != null ? pdt.getGiaTriHangTra() : BigDecimal.ZERO;
        BigDecimal giaTriHangDoi = pdt.getGiaTriHangDoi() != null ? pdt.getGiaTriHangDoi() : BigDecimal.ZERO;
        if (giaTriHangTra.compareTo(tongGiaTriChiTiet) != 0) {
            throw new IllegalArgumentException("Giá trị hàng trả không khớp tổng tiền các chi tiết đổi trả");
        }
        if (giaTriHangDoi.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá trị hàng đổi không được âm");
        }
        BigDecimal chenhLech = giaTriHangTra.subtract(giaTriHangDoi);
        BigDecimal tienHoanDung = chenhLech.max(BigDecimal.ZERO);
        BigDecimal tienTraThemDung = chenhLech.negate().max(BigDecimal.ZERO);
        if (pdt.getTienHoanThucTe() == null || pdt.getTienHoanThucTe().compareTo(tienHoanDung) != 0
                || pdt.getTienKhachTraThem() == null || pdt.getTienKhachTraThem().compareTo(tienTraThemDung) != 0) {
            throw new IllegalArgumentException("Tiền hoàn/khách trả thêm không khớp chênh lệch hàng trả và hàng đổi");
        }
        if (pdt.getTongTienHoan() == null || pdt.getTongTienHoan().compareTo(tienHoanDung) != 0) {
            throw new IllegalArgumentException("Tổng tiền hoàn lưu tương thích phải khớp tiền hoàn thực tế");
        }
        pdt.setPhuongThucHoanTien(bus.TaiChinhHoaDonBus.chuanHoaPhuongThucHoan(
                pdt.getPhuongThucHoanTien(), tienHoanDung.compareTo(BigDecimal.ZERO) > 0));

        boolean coCotMoRong = coCotMoRongPhieuDoiTra(conn);
        if (!coCotMoRong) {
            throw new SQLException("CSDL chưa có schema đổi trả Phase 1/2. Hãy tạo lại CSDL bằng sql/HeThongQuanLyThuCung.sql; không thể ghi thiếu phương thức và tiền hoàn thực tế.");
        }
        if (hoaDonDoi != null && maKhachGoc != null
                && (hoaDonDoi.getKhachHang() == null
                    || !maKhachGoc.equalsIgnoreCase(hoaDonDoi.getKhachHang().getMaKhachHang()))) {
            throw new IllegalArgumentException("Hóa đơn đổi hàng phải dùng đúng khách của hóa đơn gốc.");
        }
        ReturnQuote quote = tinhBuTruDoiTra(conn, pdt.getHoaDonGoc().getMaHoaDon(), giaTriHangTra, diemDung, true);
        if (buTruDaBao != null && quote.credit().compareTo(buTruDaBao) != 0) {
            throw new IllegalStateException("Số dư điểm hoặc tiền bù trừ đã thay đổi. Hãy đối soát lại trước khi thu/hoàn tiền.");
        }
        BigDecimal net = quote.credit().subtract(giaTriHangDoi);
        BigDecimal refund = net.max(BigDecimal.ZERO);
        pdt.setTienHoanThucTe(refund);
        pdt.setTongTienHoan(refund);
        pdt.setTienKhachTraThem(net.negate().max(BigDecimal.ZERO));
        pdt.setPhuongThucHoanTien(bus.TaiChinhHoaDonBus.chuanHoaPhuongThucHoan(
                pdt.getPhuongThucHoanTien(), refund.signum() > 0));
        if (hoaDonDoi != null) hoaDonDoi.setTienBuTruDoiTra(quote.credit());
        truDiemTraHang(conn, quote);
        String sqlPhieu = "INSERT INTO PhieuDoiTra (maPhieuDoiTra, maHoaDonGoc, maNhanVienTiepNhan, ngayDoiTra, lyDoDoiTra, tongTienHoan, trangThaiDoiTra, giaTriHangTra, giaTriHangDoi, tienHoanThucTe, tienKhachTraThem, phuongThucHoanTien) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietDoiTra (maPhieuDoiTra, maSanPham, soLuongDoiTra, tienHoanLai, soLo, soLuongCoSoHoan, maQuyDoi, lyDoChiTiet) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlHoanLo = "UPDATE LoHang SET soLuongTon = soLuongTon + ? WHERE soLo = ? AND maSanPham = ?";

        try (PreparedStatement ps = conn.prepareStatement(sqlPhieu)) {
            ps.setString(1, pdt.getMaPhieuDoiTra());
            ps.setString(2, pdt.getHoaDonGoc().getMaHoaDon());
            ps.setString(3, pdt.getNhanVien().getMaNhanVien());
            ps.setTimestamp(4, Timestamp.valueOf(pdt.getNgayDoiTra() != null ? pdt.getNgayDoiTra() : LocalDateTime.now()));
            ps.setString(5, pdt.getLyDoDoiTra());
            BigDecimal tongHoan = pdt.getTongTienHoan() != null ? pdt.getTongTienHoan() : BigDecimal.ZERO;
            ps.setBigDecimal(6, tongHoan);
            ps.setString(7, pdt.getTrangThaiDoiTra() != null ? pdt.getTrangThaiDoiTra() : "Hoàn thành");
            ps.setBigDecimal(8, pdt.getGiaTriHangTra());
            ps.setBigDecimal(9, pdt.getGiaTriHangDoi());
            ps.setBigDecimal(10, pdt.getTienHoanThucTe());
            ps.setBigDecimal(11, pdt.getTienKhachTraThem());
            ps.setString(12, pdt.getPhuongThucHoanTien());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không thể ghi phiếu đổi trả " + pdt.getMaPhieuDoiTra());
            }
        }

        if (pdt.getDsChiTietDoiTra() == null || pdt.getDsChiTietDoiTra().isEmpty()) {
            throw new IllegalArgumentException("Phiếu đổi trả phải có ít nhất một mặt hàng");
        }
        String sqlPhanBo = """
                INSERT INTO PhanBoDoiTra(maPhieuDoiTra,maSanPham,maQuyDoi,soLoDongTra,
                    maHoaDonGoc,soLo,soLuongCoSoDaTra,soLuongCoSoHoan) VALUES (?,?,?,?,?,?,?,?)
                """;
        try (PreparedStatement psCT = conn.prepareStatement(sqlCT);
             PreparedStatement psKho = conn.prepareStatement(sqlHoanLo);
             PreparedStatement psPhanBo = conn.prepareStatement(sqlPhanBo)) {
            for (ChiTietDoiTra ct : pdt.getDsChiTietDoiTra()) {
                String maSP = ct.getSanPham().getMaSanPham().trim();
                String invoice = pdt.getHoaDonGoc().getMaHoaDon();
                List<ReturnAllocation> lots = resolveReturnAllocations(conn, invoice, ct);
                ReturnAllocation original = lots.get(0);
                int requested = Math.toIntExact(Math.multiplyExact((long) ct.getSoLuongDoiTra(), original.tyLe()));
                boolean restock = ct.getSoLuongCoSoHoan() > 0;
                if (restock && ct.getSoLuongCoSoHoan() != requested) {
                    throw new IllegalArgumentException("Số lượng hoàn kho không khớp quy cách gốc " + original.maQuyDoi());
                }
                if (ct.getTienHoanLai().compareTo(original.donGiaLucBan()
                        .multiply(BigDecimal.valueOf(ct.getSoLuongDoiTra()))) > 0) {
                    throw new IllegalArgumentException("Tiền hoàn vượt giá đã bán của quy cách " + original.maQuyDoi());
                }
                if (restock && bus.DoiTraBus.khongDuDieuKienNhapKho(ct.getLyDoChiTiet())) {
                    throw new IllegalArgumentException("Sản phẩm lỗi/hỏng không được nhập lại vào tồn bán được.");
                }

                var allocations = new ArrayList<RestockAllocation>();
                int remaining = requested;
                int totalRestocked = 0;
                for (ReturnAllocation lot : lots) {
                    int taken = (int) Math.min(remaining, lot.conLai());
                    if (taken == 0) continue;
                    int returned = restock && lot.conHan() ? taken : 0;
                    allocations.add(new RestockAllocation(lot.soLo(), taken, returned));
                    totalRestocked += returned;
                    remaining -= taken;
                    if (remaining == 0) break;
                }
                if (remaining != 0) {
                    throw new IllegalArgumentException("Số lượng trả vượt phần còn lại của quy cách " + original.maQuyDoi());
                }
                String anchor = allocations.get(0).soLo();
                psCT.setString(1, pdt.getMaPhieuDoiTra());
                psCT.setString(2, maSP);
                psCT.setInt(3, ct.getSoLuongDoiTra());
                psCT.setBigDecimal(4, ct.getTienHoanLai());
                psCT.setString(5, anchor);
                psCT.setInt(6, totalRestocked);
                psCT.setString(7, original.maQuyDoi());
                psCT.setString(8, ct.getLyDoChiTiet());
                if (psCT.executeUpdate() != 1) {
                    throw new SQLException("Không thể ghi chi tiết đổi trả " + pdt.getMaPhieuDoiTra() + "/" + maSP);
                }
                for (RestockAllocation allocation : allocations) {
                    psPhanBo.setString(1, pdt.getMaPhieuDoiTra());
                    psPhanBo.setString(2, maSP);
                    psPhanBo.setString(3, original.maQuyDoi());
                    psPhanBo.setString(4, anchor);
                    psPhanBo.setString(5, invoice);
                    psPhanBo.setString(6, allocation.soLo());
                    psPhanBo.setInt(7, allocation.daTra());
                    psPhanBo.setInt(8, allocation.hoanKho());
                    if (psPhanBo.executeUpdate() != 1) {
                        throw new SQLException("Không lưu được phân bổ trả cho lô " + allocation.soLo());
                    }
                    if (allocation.hoanKho() > 0) {
                        psKho.setInt(1, allocation.hoanKho());
                        psKho.setString(2, allocation.soLo());
                        psKho.setString(3, maSP);
                        if (psKho.executeUpdate() != 1) {
                            throw new SQLException("Không tìm thấy đúng lô gốc " + allocation.soLo() + " để hoàn kho");
                        }
                    }
                }
            }
        }
    }

    /**
     * Hủy hóa đơn
     */
    public boolean huyHoaDon(String maHoaDon) throws SQLException {
        if (!utils.UserSession.isQuanLy() && !utils.UserSession.isThuNgan()) {
            throw new SecurityException("Người dùng hiện tại không có quyền hủy hóa đơn!");
        }
        if (maHoaDon == null || maHoaDon.isBlank()) {
            return false;
        }

        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(false);
            try {
            String sqlCheck = "SELECT trangThaiHoaDon FROM HoaDon WITH (UPDLOCK, ROWLOCK) WHERE maHoaDon = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                psCheck.setString(1, maHoaDon);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next()) return false;
                    String trangThai = rs.getString("trangThaiHoaDon");
                    if (trangThai != null && trangThai.equalsIgnoreCase("Đã hủy")) {
                        return false;
                    }
                    if (trangThai != null && (trangThai.equalsIgnoreCase("Đã thanh toán")
                            || trangThai.equalsIgnoreCase("HOÀN THÀNH")
                            || trangThai.equalsIgnoreCase("ĐÃ THANH TOÁN"))) {
                        throw new UnsupportedOperationException(
                                "Hóa đơn [" + maHoaDon + "] đã thanh toán hoàn tất, không được hủy trực tiếp! "
                                + "Vui lòng sử dụng quy trình Đổi trả / Hoàn tiền để đảm bảo tính toàn vẹn tồn kho và tài chính.");
                    }
                }
            }

            String sql = "UPDATE HoaDon SET trangThaiHoaDon = N'Đã hủy' "
                    + "WHERE maHoaDon = ? AND trangThaiHoaDon <> N'Đã hủy'";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, maHoaDon);
                boolean updated = ps.executeUpdate() == 1;
                if (updated) conn.commit(); else conn.rollback();
                return updated;
            }
            } catch (SQLException | RuntimeException ex) {
                try { conn.rollback(); } catch (SQLException rollbackEx) { ex.addSuppressed(rollbackEx); }
                throw ex;
            } finally {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
            }
        }
    }

    private HoaDon mapResultSetToHoaDon(ResultSet rs) throws SQLException {
        KhachHang kh = null;
        if (rs.getString("maKhachHang") != null) {
            kh = new KhachHang(
                    rs.getString("maKhachHang"),
                    rs.getString("tenKhachHang"),
                    rs.getString("soDienThoai"),
                    0
            );
        }

        NhanVien nv = null;
        if (rs.getString("maNhanVien") != null) {
            nv = new NhanVien();
            nv.setMaNhanVien(rs.getString("maNhanVien"));
            nv.setHoTen(rs.getString("tenNhanVien"));
        }

        Timestamp nl = rs.getTimestamp("ngayLap");
        LocalDateTime ngayLap = (nl != null) ? nl.toLocalDateTime() : LocalDateTime.now();

        Timestamp tt = rs.getTimestamp("thoiGianThanhToan");
        LocalDateTime thoiGianTT = (tt != null) ? tt.toLocalDateTime() : null;

        HoaDon hd = new HoaDon();
        hd.setMaHoaDon(rs.getString("maHoaDon"));
        hd.setKhachHang(kh);
        hd.setNhanVien(nv);
        hd.setNgayLap(ngayLap);
        hd.setThoiGianThanhToan(thoiGianTT);
        hd.setGiamGia(rs.getBigDecimal("giamGia"));
        hd.setTienDoiDiem(getBigDecimalNeuCo(rs, "tienDoiDiem"));
        hd.setTienBuTruDoiTra(getBigDecimalNeuCo(rs, "tienBuTruDoiTra"));
        hd.setPhuongThucThanhToan(rs.getString("phuongThucThanhToan"));
        hd.setTrangThaiHoaDon(rs.getString("trangThaiHoaDon"));

        return hd;
    }

    private BigDecimal getBigDecimalNeuCo(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            if (columnName.equalsIgnoreCase(meta.getColumnLabel(i))) {
                BigDecimal value = rs.getBigDecimal(columnName);
                return value != null ? value : BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }
}
