package dao;

import bus.BanHangBus;
import entity.HoaDon;
import utils.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Durable POS transfer state. Invoice and transfer attachment share one transaction. */
public final class GiaoDichThanhToanDAO {
    public record GiaoDich(String ma, long soTien, String trangThai, String maHoaDon, String noiDung) {
        public boolean daCoTien() {
            return "DA_XAC_NHAN".equals(trangThai) || "CAN_HOAN_XU_LY".equals(trangThai);
        }
    }

    public GiaoDich timTheoHoaDon(String maHoaDon) throws SQLException {
        try (Connection conn = DBConnection.getNewConnection()) {
            return tim(conn, maHoaDon, false);
        }
    }

    private static GiaoDich tim(Connection conn, String maHoaDon, boolean lock) throws SQLException {
        String sql = "SELECT maGiaoDich,soTien,trangThai,maHoaDon,noiDungChuyenKhoan "
                + "FROM GiaoDichThanhToan " + (lock ? "WITH (UPDLOCK, HOLDLOCK) " : "") + "WHERE maGiaoDich=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "VIETQR:" + maHoaDon);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new GiaoDich(rs.getString(1), rs.getBigDecimal(2).longValueExact(),
                        rs.getString(3), rs.getString(4), rs.getString(5)) : null;
            }
        }
    }

    public String khoiTao(String maHoaDon, long soTien, String maNhanVien, String noiDung) throws SQLException {
        String id = "VIETQR:" + maHoaDon;
        String sql = "INSERT INTO GiaoDichThanhToan(maGiaoDich,maHoaDonDuKien,kenhThanhToan,soTien,"
                + "noiDungChuyenKhoan,maNhanVien) VALUES (?,?,N'VIETQR',?,?,?)";
        try (Connection conn = DBConnection.getNewConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, maHoaDon);
            ps.setLong(3, soTien);
            ps.setString(4, noiDung);
            ps.setString(5, maNhanVien);
            ps.executeUpdate();
        }
        return id;
    }

    public boolean xacNhan(String id, String thamChieu, boolean quaSePay) throws SQLException {
        String reference = thamChieu == null ? "" : thamChieu.trim();
        if (reference.isEmpty() || reference.length() > 100) {
            throw new IllegalArgumentException("Mã tham chiếu ngân hàng phải có từ 1 đến 100 ký tự.");
        }
        String sql = "UPDATE GiaoDichThanhToan SET trangThai=N'DA_XAC_NHAN',"
                + "maThamChieuNganHang=?, thoiGianXacNhan=SYSDATETIME(), ghiChu=? "
                + "WHERE maGiaoDich=? AND trangThai=N'KHOI_TAO'";
        try (Connection conn = DBConnection.getNewConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            ps.setString(2, quaSePay ? "SEPAY" : "THU_NGAN_DOI_CHIEU");
            ps.setString(3, id);
            return ps.executeUpdate() == 1;
        }
    }

    public void choDoiSoat(String id) throws SQLException {
        String sql = "UPDATE GiaoDichThanhToan SET trangThai=N'CAN_HOAN_XU_LY' "
                + "WHERE maGiaoDich=? AND trangThai=N'DA_XAC_NHAN' AND maHoaDon IS NULL";
        try (Connection conn = DBConnection.getNewConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    /** Xóa bản ghi KHOI_TAO chưa xác nhận tiền khi thu ngân hủy popup VietQR hoặc đổi món/phương thức. */
    public boolean huyKhoiTao(String maHoaDon) throws SQLException {
        if (maHoaDon == null || maHoaDon.isBlank()) return false;
        String sql = "DELETE FROM GiaoDichThanhToan "
                + "WHERE maGiaoDich=? AND trangThai=N'KHOI_TAO' AND maHoaDon IS NULL";
        try (Connection conn = DBConnection.getNewConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "VIETQR:" + maHoaDon);
            return ps.executeUpdate() == 1;
        }
    }

    static void kiemTraHoaDonChoDoiSoat(Connection conn, String maHoaDon, String maGiaoDich) throws SQLException {
        GiaoDich giaoDich = tim(conn, maHoaDon, true);
        if (giaoDich != null && !giaoDich.ma().equals(maGiaoDich)) {
            throw new SQLException("Hóa đơn có chuyển khoản chưa đối soát. Hãy tiếp tục qua giao dịch đã lưu.");
        }
    }

    static void ganHoaDon(Connection conn, String id, HoaDon hoaDon) throws SQLException {
        if (!"Chuyển khoản".equalsIgnoreCase(hoaDon.getPhuongThucThanhToan())) {
            throw new SQLException("Khoản chuyển chỉ có thể gắn với hóa đơn chuyển khoản.");
        }
        String sql = "UPDATE GiaoDichThanhToan SET maHoaDon=?,trangThai=N'DA_GAN_HOA_DON' "
                + "WHERE maGiaoDich=? AND maHoaDonDuKien=? AND maHoaDon IS NULL AND soTien=? "
                + "AND maThamChieuNganHang IS NOT NULL AND trangThai IN (N'DA_XAC_NHAN',N'CAN_HOAN_XU_LY')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, hoaDon.getMaHoaDon());
            ps.setString(2, id);
            ps.setString(3, hoaDon.getMaHoaDon());
            ps.setBigDecimal(4, BanHangBus.tinhTongTienHoaDon(hoaDon));
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Khoản chuyển chưa xác nhận, đã dùng hoặc lệch số tiền hóa đơn.");
            }
        }
    }
}
