package dao;

import entity.LoHang;
import entity.NhaCungCap;
import entity.SanPham;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho Lô Hàng & Nhà Cung Cấp.
 * Cung cấp đầy đủ các thao tác CRUD và thuật toán FEFO (First Expired, First Out).
 */
public class LoHangDAO {

    /**
     * Lấy toàn bộ danh sách lô hàng trong kho
     */
    public List<LoHang> getAllLoHang() throws SQLException {
        return getAllLoHang(0);
    }

    /**
     * Lấy danh sách các lô hàng còn tồn khả dụng của một sản phẩm, sắp xếp theo hạn sử dụng tăng dần (FEFO).
     */
    public List<LoHang> layDanhSachLoKhaDungTheoSanPham(String maSanPham) throws SQLException {
        List<LoHang> list = new ArrayList<>();
        if (maSanPham == null || maSanPham.trim().isEmpty()) return list;
        String sql = "SELECT l.*, s.tenSanPham, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "WHERE l.maSanPham = ? AND l.soLuongTon > 0 AND l.hanSuDung >= CAST(GETDATE() AS DATE) " +
                "ORDER BY l.hanSuDung ASC, l.soLuongTon DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToLoHang(rs));
                }
            }
        }
        return list;
    }

    public List<LoHang> getAllLoHang(int limit) throws SQLException {
        List<LoHang> list = new ArrayList<>();
        int safeLimit = Math.max(0, Math.min(limit, 1000));
        String topClause = safeLimit > 0 ? "TOP (" + safeLimit + ") " : "";
        String sql = "SELECT " + topClause + "l.soLo, l.maSanPham, l.maNhaCungCap, l.ngaySanXuat, l.hanSuDung, l.ngayNhap, l.donGiaNhapCoSo, l.soLuongNhap, l.soLuongTon, " +
                "s.tenSanPham, s.donViCoSo, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "ORDER BY l.hanSuDung ASC, l.soLuongTon DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToLoHang(rs));
            }
        }
        return list;
    }

    /**
     * Tìm lô hàng theo số lô
     */
    public LoHang getLoHangBySoLo(String soLo) throws SQLException {
        String sql = "SELECT l.*, s.tenSanPham, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "WHERE l.soLo = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soLo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLoHang(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lấy lô hàng khả dụng theo quy tắc FEFO (Còn hạn sử dụng, còn tồn kho, ưu tiên HSD gần nhất).
     * Không bao giờ trả về lô đã hết hạn hoặc hết tồn kho.
     */
    public LoHang getLoHangFEFOBySanPham(String maSanPham) throws SQLException {
        if (maSanPham == null || maSanPham.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT TOP 1 l.*, s.tenSanPham, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "WHERE l.maSanPham = ? AND l.soLuongTon > 0 AND l.hanSuDung >= CAST(GETDATE() AS DATE) " +
                "ORDER BY l.hanSuDung ASC, l.soLuongTon DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLoHang(rs);
                }
            }
        }
        return null;
    }

    /**
     * Thêm lô hàng mới nhập kho
     */
    public boolean insertLoHang(LoHang lh) throws SQLException {
        if (lh == null || lh.getSoLo() == null || lh.getSoLo().isBlank()
                || lh.getSanPham() == null || lh.getSanPham().getMaSanPham() == null || lh.getSanPham().getMaSanPham().isBlank()
                || lh.getNhaCungCap() == null || lh.getNhaCungCap().getMaNhaCungCap() == null || lh.getNhaCungCap().getMaNhaCungCap().isBlank()
                || lh.getNgaySanXuat() == null || lh.getHanSuDung() == null
                || !lh.getHanSuDung().isAfter(lh.getNgaySanXuat())
                || lh.getDonGiaNhapCoSo() == null || lh.getDonGiaNhapCoSo().signum() < 0
                || lh.getSoLuongNhap() <= 0 || lh.getSoLuongTon() < 0) {
            throw new IllegalArgumentException("Thông tin lô hàng nhập kho không hợp lệ!");
        }
        java.time.LocalDateTime ngayNhap = lh.getNgayNhap() != null ? lh.getNgayNhap() : java.time.LocalDateTime.now();
        lh.setNgayNhap(ngayNhap);
        String sql = "INSERT INTO LoHang (soLo, maSanPham, maNhaCungCap, ngaySanXuat, hanSuDung, ngayNhap, donGiaNhapCoSo, soLuongNhap, soLuongTon) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lh.getSoLo().trim());
            ps.setString(2, lh.getSanPham().getMaSanPham().trim());
            ps.setString(3, lh.getNhaCungCap().getMaNhaCungCap().trim());
            ps.setDate(4, Date.valueOf(lh.getNgaySanXuat()));
            ps.setDate(5, Date.valueOf(lh.getHanSuDung()));
            ps.setTimestamp(6, Timestamp.valueOf(ngayNhap));
            ps.setBigDecimal(7, lh.getDonGiaNhapCoSo());
            ps.setInt(8, lh.getSoLuongNhap());
            ps.setInt(9, lh.getSoLuongTon());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật thông tin lô hàng
     */
    public boolean updateLoHang(LoHang lh) throws SQLException {
        String sql = "UPDATE LoHang SET maSanPham = ?, maNhaCungCap = ?, ngaySanXuat = ?, hanSuDung = ?, " +
                "donGiaNhapCoSo = ?, soLuongNhap = ?, soLuongTon = ? WHERE soLo = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lh.getSanPham() != null ? lh.getSanPham().getMaSanPham() : null);
            ps.setString(2, lh.getNhaCungCap() != null ? lh.getNhaCungCap().getMaNhaCungCap() : null);
            ps.setDate(3, lh.getNgaySanXuat() != null ? Date.valueOf(lh.getNgaySanXuat()) : null);
            ps.setDate(4, Date.valueOf(lh.getHanSuDung()));
            ps.setBigDecimal(5, lh.getDonGiaNhapCoSo());
            ps.setInt(6, lh.getSoLuongNhap());
            ps.setInt(7, lh.getSoLuongTon());
            ps.setString(8, lh.getSoLo());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa lô hàng theo số lô
     */
    public boolean deleteLoHang(String soLo) throws SQLException {
        String sql = "DELETE FROM LoHang WHERE soLo = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soLo);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Trừ tồn kho của một lô hàng cụ thể
     */
    public boolean truTonKho(String soLo, int soLuongXuat) throws SQLException {
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuongXuat <= 0) {
            throw new IllegalArgumentException("Số lượng xuất kho phải lớn hơn 0: " + soLuongXuat);
        }
        String sql = "UPDATE LoHang SET soLuongTon = soLuongTon - ? WHERE soLo = ? AND soLuongTon >= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soLuongXuat);
            ps.setString(2, soLo.trim());
            ps.setInt(3, soLuongXuat);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cộng hoàn trả tồn kho cho một lô hàng cụ thể (khi đổi trả hàng nguyên tem)
     */
    public boolean congTonKho(String soLo, int soLuongCong) throws SQLException {
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuongCong <= 0) {
            throw new IllegalArgumentException("Số lượng cộng tồn kho phải lớn hơn 0: " + soLuongCong);
        }
        String sql = "UPDATE LoHang SET soLuongTon = soLuongTon + ? WHERE soLo = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soLuongCong);
            ps.setString(2, soLo.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật số lượng tồn kho thực tế sau kiểm kê (từ chối giá trị âm < 0, giữ nguyên 0 hợp lệ).
     */
    public boolean capNhatSoLuongTon(String soLo, int soLuongMoi) throws SQLException {
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuongMoi < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho kiểm kê không được âm (< 0): " + soLuongMoi);
        }
        String sql = "UPDATE LoHang SET soLuongTon = ? WHERE soLo = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soLuongMoi);
            ps.setString(2, soLo.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lấy danh sách các lô hàng cận hạn sử dụng (trong vòng N ngày tới)
     */
    public List<LoHang> layDanhSachCanDate(int soNgayCanhBao) throws SQLException {
        List<LoHang> list = new ArrayList<>();
        String sql = "SELECT l.*, s.tenSanPham, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "WHERE DATEDIFF(day, CAST(GETDATE() AS DATE), l.hanSuDung) <= ? AND l.soLuongTon > 0 " +
                "ORDER BY l.hanSuDung ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, soNgayCanhBao);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToLoHang(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lấy danh sách các lô hàng còn tồn kho khả dụng của một sản phẩm,
     * sắp xếp ưu tiên theo hạn sử dụng tăng dần (FEFO).
     */
    public List<LoHang> getAvailableLotsFEFO(String maSanPham) throws SQLException {
        List<LoHang> list = new ArrayList<>();
        String sql = "SELECT l.*, s.tenSanPham, n.tenNhaCungCap " +
                "FROM LoHang l " +
                "JOIN SanPham s ON l.maSanPham = s.maSanPham " +
                "JOIN NhaCungCap n ON l.maNhaCungCap = n.maNhaCungCap " +
                "WHERE l.maSanPham = ? AND l.soLuongTon > 0 AND l.hanSuDung >= CAST(GETDATE() AS DATE) " +
                "ORDER BY l.hanSuDung ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToLoHang(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lấy tổng tồn kho khả dụng của một sản phẩm từ tất cả các lô còn hạn.
     */
    public int getTongTonKhaDung(String maSanPham) throws SQLException {
        String sql = "SELECT SUM(soLuongTon) AS tongTon " +
                "FROM LoHang " +
                "WHERE maSanPham = ? AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("tongTon");
                }
            }
        }
        return 0;
    }

    /**
     * Lấy toàn bộ danh sách nhà cung cấp
     */
    public List<NhaCungCap> getAllNhaCungCap() throws SQLException {
        List<NhaCungCap> list = new ArrayList<>();
        String sql = "SELECT * FROM NhaCungCap ORDER BY tenNhaCungCap ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new NhaCungCap(
                        rs.getString("maNhaCungCap"),
                        rs.getString("tenNhaCungCap"),
                        rs.getString("diaChi"),
                        rs.getString("soDienThoai")
                ));
            }
        }
        return list;
    }

    /**
     * Thêm nhà cung cấp mới
     */
    public boolean insertNhaCungCap(NhaCungCap ncc) throws SQLException {
        String sql = "INSERT INTO NhaCungCap (maNhaCungCap, tenNhaCungCap, diaChi, soDienThoai) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ncc.getMaNhaCungCap());
            ps.setString(2, ncc.getTenNhaCungCap());
            ps.setString(3, ncc.getDiaChi());
            ps.setString(4, ncc.getSoDienThoai());
            return ps.executeUpdate() > 0;
        }
    }
    /**
     * Tự động phát sinh số lô tiếp theo qua MaTuSinhHelper (BangCapSo).
     */
    public String phatSinhSoLoTuDong() {
        return utils.MaTuSinhHelper.sinhSoLo();
    }

    private LoHang mapResultSetToLoHang(ResultSet rs) throws SQLException {
        LoHang lo = new LoHang();
        lo.setSoLo(rs.getString("soLo"));

        SanPham sp = new SanPham();
        sp.setMaSanPham(rs.getString("maSanPham"));
        sp.setTenSanPham(rs.getString("tenSanPham"));
        try {
            String dvc = rs.getString("donViCoSo");
            if (dvc != null && !dvc.isBlank()) {
                sp.setDonViCoSo(dvc);
            }
        } catch (SQLException ignored) {}
        lo.setSanPham(sp);

        NhaCungCap ncc = new NhaCungCap();
        ncc.setMaNhaCungCap(rs.getString("maNhaCungCap"));
        ncc.setTenNhaCungCap(rs.getString("tenNhaCungCap"));
        lo.setNhaCungCap(ncc);

        Date nsx = rs.getDate("ngaySanXuat");
        if (nsx != null) lo.setNgaySanXuat(nsx.toLocalDate());
        lo.setHanSuDung(rs.getDate("hanSuDung").toLocalDate());
        try {
            Timestamp tsNhap = rs.getTimestamp("ngayNhap");
            lo.setNgayNhap(tsNhap != null ? tsNhap.toLocalDateTime() : null);
        } catch (SQLException ignored) {}
        lo.setDonGiaNhapCoSo(rs.getBigDecimal("donGiaNhapCoSo"));
        lo.setSoLuongNhap(rs.getInt("soLuongNhap"));
        lo.setSoLuongTon(rs.getInt("soLuongTon"));

        return lo;
    }
}
