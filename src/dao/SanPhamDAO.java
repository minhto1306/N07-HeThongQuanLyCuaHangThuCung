package dao;

import entity.*;
import utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho Sản Phẩm, Danh Mục Hàng & Quy Đổi Đơn Vị Tính.
 * Cung cấp đầy đủ các thao tác CRUD (Thêm, Xóa, Sửa, Lấy danh sách, Tìm kiếm theo ID).
 */
public class SanPhamDAO {

    private SanPham mapResultSetToSanPham(ResultSet rs) throws SQLException {
        DanhMucHang dm = new DanhMucHang(
                rs.getString("maDanhMuc"),
                rs.getString("tenDanhMuc"),
                rs.getString("moTaDM")
        );
        String maVach = "";
        String donViCoSo = "Đơn vị";
        java.math.BigDecimal giaBanCoSo = java.math.BigDecimal.ZERO;
        try {
            String mv = rs.getString("maVach");
            if (mv != null) maVach = mv;
        } catch (SQLException ignored) {}
        try {
            String dv = rs.getString("donViCoSo");
            if (dv != null && !dv.isEmpty()) donViCoSo = dv;
        } catch (SQLException ignored) {}
        try {
            java.math.BigDecimal gb = rs.getBigDecimal("giaBanCoSo");
            if (gb != null) giaBanCoSo = gb;
        } catch (SQLException ignored) {}

        return new SanPham(
                rs.getString("maSanPham"),
                dm,
                rs.getString("tenSanPham"),
                maVach,
                donViCoSo,
                giaBanCoSo,
                rs.getString("moTa")
        );
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm kèm danh mục
     */
    public List<SanPham> getAllSanPham() throws SQLException {
        return getAllSanPham(0);
    }

    /**
     * Lấy danh sách sản phẩm có giới hạn an toàn
     */
    public List<SanPham> getAllSanPham(int limit) throws SQLException {
        List<SanPham> list = new ArrayList<>();
        int safeLimit = Math.max(0, Math.min(limit, 1000));
        String topClause = safeLimit > 0 ? "TOP (" + safeLimit + ") " : "";
        String sql = "SELECT " + topClause + "s.*, d.tenDanhMuc, d.moTa AS moTaDM " +
                     "FROM SanPham s LEFT JOIN DanhMucHang d ON s.maDanhMuc = d.maDanhMuc " +
                     "WHERE ISNULL(s.trangThai, N'Đang kinh doanh') = N'Đang kinh doanh' " +
                     "ORDER BY s.maSanPham ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToSanPham(rs));
            }
        }
        return list;
    }

    /**
     * Lấy nhanh danh sách sản phẩm kèm quy đổi (1 query duy nhất, loại bỏ N+1).
     */
    public List<Object[]> layDanhSachSanPhamVaQuyDoi(int limit) throws SQLException {
        List<Object[]> list = new ArrayList<>();
        int safeLimit = Math.max(0, Math.min(limit, 1000));
        String sql;
        if (safeLimit > 0) {
            sql = "WITH TopSP AS ( " +
                    "    SELECT TOP (" + safeLimit + ") maSanPham, tenSanPham, maDanhMuc, donViCoSo, giaBanCoSo, moTa, maVach " +
                    "    FROM SanPham " +
                    "    WHERE ISNULL(trangThai, N'Đang kinh doanh') = N'Đang kinh doanh' " +
                    "    ORDER BY maSanPham ASC " +
                    ") " +
                    "SELECT sp.maSanPham, sp.tenSanPham, ISNULL(dm.tenDanhMuc, N'Hàng hóa') AS tenDanhMuc, " +
                    "       ISNULL(dvt.tenDonVi, ISNULL(sp.donViCoSo, N'Đơn vị')) AS tenDonVi, ISNULL(qd.tyLeQuyDoi, 1) AS tyLe, " +
                    "       ISNULL(qd.laDonViCoSo, CAST(1 AS BIT)) AS laDonViCoSo, " +
                    "       ISNULL(qd.giaBan, sp.giaBanCoSo) AS giaBan, " +
                    "       ISNULL(sp.moTa, '') AS moTa, " +
                    "       ISNULL(sp.maVach, '') AS maVach " +
                    "FROM TopSP sp " +
                    "LEFT JOIN DanhMucHang dm ON sp.maDanhMuc = dm.maDanhMuc " +
                    "LEFT JOIN QuyDoiDonVi qd ON sp.maSanPham = qd.maSanPham " +
                    "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                    "ORDER BY sp.maSanPham ASC, qd.tyLeQuyDoi ASC";
        } else {
            sql = "SELECT sp.maSanPham, sp.tenSanPham, ISNULL(dm.tenDanhMuc, N'Hàng hóa') AS tenDanhMuc, " +
                    "       ISNULL(dvt.tenDonVi, ISNULL(sp.donViCoSo, N'Đơn vị')) AS tenDonVi, ISNULL(qd.tyLeQuyDoi, 1) AS tyLe, " +
                    "       ISNULL(qd.laDonViCoSo, CAST(1 AS BIT)) AS laDonViCoSo, " +
                    "       ISNULL(qd.giaBan, sp.giaBanCoSo) AS giaBan, " +
                    "       ISNULL(sp.moTa, '') AS moTa, " +
                    "       ISNULL(sp.maVach, '') AS maVach " +
                    "FROM SanPham sp " +
                    "LEFT JOIN DanhMucHang dm ON sp.maDanhMuc = dm.maDanhMuc " +
                    "LEFT JOIN QuyDoiDonVi qd ON sp.maSanPham = qd.maSanPham " +
                    "LEFT JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                    "WHERE ISNULL(sp.trangThai, N'Đang kinh doanh') = N'Đang kinh doanh' " +
                    "ORDER BY sp.maSanPham ASC, qd.tyLeQuyDoi ASC";
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.math.BigDecimal gb = rs.getBigDecimal("giaBan");
                long giaLong = (gb != null) ? gb.longValue() : 0L;
                list.add(new Object[]{
                        rs.getString("maSanPham"),
                        rs.getString("tenSanPham"),
                        rs.getString("tenDanhMuc"),
                        rs.getString("tenDonVi"),
                        rs.getInt("tyLe"),
                        rs.getBoolean("laDonViCoSo"),
                        giaLong,
                        rs.getString("moTa"),
                        rs.getString("maVach")
                });
            }
        }
        return list;
    }

    /**
     * Tìm sản phẩm theo mã ID
     */
    public SanPham getSanPhamById(String maSanPham) throws SQLException {
        String sql = "SELECT s.*, d.tenDanhMuc, d.moTa AS moTaDM " +
                     "FROM SanPham s LEFT JOIN DanhMucHang d ON s.maDanhMuc = d.maDanhMuc WHERE s.maSanPham = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSanPham(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm sản phẩm nhanh theo Mã vạch (Barcode) hoặc Mã sản phẩm (hỗ trợ máy quét POS).
     * Tách truy vấn đơn cột để tận dụng Index Seek trên UQ_SanPham_MaVach và PK_SanPham.
     */
    public SanPham findByMaVachHoacMaSP(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) return null;
        String kw = keyword.trim();
        String sqlByBarcode = "SELECT TOP 1 s.*, d.tenDanhMuc, d.moTa AS moTaDM " +
                              "FROM SanPham s LEFT JOIN DanhMucHang d ON s.maDanhMuc = d.maDanhMuc " +
                              "WHERE s.maVach = ? AND ISNULL(s.trangThai, N'Đang kinh doanh') = N'Đang kinh doanh'";
        String sqlByMaSp = "SELECT TOP 1 s.*, d.tenDanhMuc, d.moTa AS moTaDM " +
                           "FROM SanPham s LEFT JOIN DanhMucHang d ON s.maDanhMuc = d.maDanhMuc " +
                           "WHERE s.maSanPham = ? AND ISNULL(s.trangThai, N'Đang kinh doanh') = N'Đang kinh doanh'";
        try (Connection conn = DBConnection.getConnection()) {
            for (String sql : new String[]{sqlByBarcode, sqlByMaSp}) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kw);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return mapResultSetToSanPham(rs);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("[SanPhamDAO] Lỗi findByMaVachHoacMaSP: " + e.getMessage());
            return getSanPhamById(kw);
        }
        return null;
    }

    /**
     * Tìm mã sản phẩm đang sở hữu mã vạch (phục vụ kiểm tra trùng UQ_SanPham_MaVach).
     */
    public String findMaSanPhamByMaVach(String maVach) throws SQLException {
        if (maVach == null || maVach.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT TOP 1 maSanPham FROM SanPham WHERE maVach = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maVach.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("maSanPham");
                }
            }
        }
        return null;
    }

    /**
     * Thêm sản phẩm mới vào CSDL
     */
    public boolean insertSanPham(SanPham sp) throws SQLException {
        if (sp == null || sp.getMaSanPham() == null || sp.getMaSanPham().isBlank()
                || sp.getTenSanPham() == null || sp.getTenSanPham().isBlank()
                || sp.getDanhMucHang() == null || sp.getDanhMucHang().getMaDanhMuc() == null
                || sp.getDanhMucHang().getMaDanhMuc().isBlank()
                || sp.getGiaBanCoSo() == null || sp.getGiaBanCoSo().signum() < 0) {
            throw new IllegalArgumentException("Thông tin sản phẩm không hợp lệ!");
        }
        String sql = "INSERT INTO SanPham (maSanPham, maDanhMuc, tenSanPham, maVach, donViCoSo, giaBanCoSo, moTa) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getMaSanPham().trim());
            ps.setString(2, sp.getDanhMucHang().getMaDanhMuc().trim());
            ps.setString(3, sp.getTenSanPham().trim());
            if (sp.getMaVach() != null && !sp.getMaVach().trim().isEmpty()) {
                ps.setString(4, sp.getMaVach().trim());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setString(5, sp.getDonViCoSo());
            ps.setBigDecimal(6, sp.getGiaBanCoSo());
            ps.setString(7, sp.getMoTa());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật thông tin sản phẩm
     */
    public boolean updateSanPham(SanPham sp) throws SQLException {
        String sql = "UPDATE SanPham SET maDanhMuc = ?, tenSanPham = ?, maVach = ?, donViCoSo = ?, giaBanCoSo = ?, moTa = ? WHERE maSanPham = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sp.getDanhMucHang() != null ? sp.getDanhMucHang().getMaDanhMuc() : null);
            ps.setString(2, sp.getTenSanPham());
            if (sp.getMaVach() != null && !sp.getMaVach().trim().isEmpty()) {
                ps.setString(3, sp.getMaVach().trim());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setString(4, sp.getDonViCoSo());
            ps.setBigDecimal(5, sp.getGiaBanCoSo());
            ps.setString(6, sp.getMoTa());
            ps.setString(7, sp.getMaSanPham());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa mềm sản phẩm (Ngừng kinh doanh) khi đã phát sinh lô hàng/hóa đơn.
     */
    public boolean ngungKinhDoanhSanPham(String maSanPham) throws SQLException {
        String sql = "UPDATE SanPham SET trangThai = N'Ngừng kinh doanh' WHERE maSanPham = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa sản phẩm theo mã
     */
    public boolean deleteSanPham(String maSanPham) throws SQLException {
        // Xóa các bảng phụ thuộc trước (QuyDoiDonVi)
        String sqlDelQuyDoi = "DELETE FROM QuyDoiDonVi WHERE maSanPham = ?";
        String sqlDelSP = "DELETE FROM SanPham WHERE maSanPham = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlDelQuyDoi)) {
                ps1.setString(1, maSanPham);
                ps1.executeUpdate();
            }

            int rows;
            try (PreparedStatement ps2 = conn.prepareStatement(sqlDelSP)) {
                ps2.setString(1, maSanPham);
                rows = ps2.executeUpdate();
            }

            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                try { conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Lấy danh sách quy đổi đơn vị tính & giá bán của một sản phẩm
     */
    private QuyDoiDonVi mapQuyDoiRow(ResultSet rs) throws SQLException {
        DonViTinh dvt = new DonViTinh(rs.getString("maDonVi"), rs.getString("tenDonVi"));
        SanPham spRef = new SanPham();
        spRef.setMaSanPham(rs.getString("maSanPham"));
        QuyDoiDonVi qd = new QuyDoiDonVi();
        qd.setMaQuyDoi(rs.getString("maQuyDoi"));
        qd.setSanPham(spRef);
        qd.setDonViTinh(dvt);
        qd.setTyLeQuyDoi(rs.getInt("tyLeQuyDoi"));
        qd.setLaDonViCoSo(rs.getBoolean("laDonViCoSo"));
        qd.setGiaBan(rs.getBigDecimal("giaBan"));
        return qd;
    }

    /**
     * Lấy toàn bộ quy đổi đơn vị gom nhóm theo maSanPham trong 1 truy vấn duy nhất.
     */
    public java.util.Map<String, List<QuyDoiDonVi>> getAllQuyDoiMap() throws SQLException {
        java.util.Map<String, List<QuyDoiDonVi>> map = new java.util.HashMap<>();
        String sql = "SELECT q.*, dv.tenDonVi " +
                     "FROM QuyDoiDonVi q JOIN DonViTinh dv ON q.maDonVi = dv.maDonVi " +
                     "ORDER BY q.maSanPham ASC, q.tyLeQuyDoi ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                QuyDoiDonVi qd = mapQuyDoiRow(rs);
                map.computeIfAbsent(qd.getSanPham().getMaSanPham(), k -> new ArrayList<>()).add(qd);
            }
        }
        return map;
    }

    public List<QuyDoiDonVi> getQuyDoiBySanPham(String maSanPham) throws SQLException {
        List<QuyDoiDonVi> list = new ArrayList<>();
        String sql = "SELECT q.*, dv.tenDonVi " +
                     "FROM QuyDoiDonVi q JOIN DonViTinh dv ON q.maDonVi = dv.maDonVi " +
                     "WHERE q.maSanPham = ? ORDER BY q.tyLeQuyDoi ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSanPham);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapQuyDoiRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Lấy một quy đổi đơn vị theo mã quy đổi.
     */
    public QuyDoiDonVi getQuyDoiById(String maQuyDoi) throws SQLException {
        if (maQuyDoi == null || maQuyDoi.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT q.*, dv.tenDonVi " +
                     "FROM QuyDoiDonVi q JOIN DonViTinh dv ON q.maDonVi = dv.maDonVi " +
                     "WHERE q.maQuyDoi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maQuyDoi.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DonViTinh dvt = new DonViTinh(rs.getString("maDonVi"), rs.getString("tenDonVi"));
                    SanPham spRef = new SanPham();
                    spRef.setMaSanPham(rs.getString("maSanPham"));
                    QuyDoiDonVi qd = new QuyDoiDonVi();
                    qd.setMaQuyDoi(rs.getString("maQuyDoi"));
                    qd.setSanPham(spRef);
                    qd.setDonViTinh(dvt);
                    qd.setTyLeQuyDoi(rs.getInt("tyLeQuyDoi"));
                    qd.setLaDonViCoSo(rs.getBoolean("laDonViCoSo"));
                    qd.setGiaBan(rs.getBigDecimal("giaBan"));
                    return qd;
                }
            }
        }
        return null;
    }

    /**
     * Thêm mới một quy đổi đơn vị tính
     */
    public boolean insertQuyDoi(QuyDoiDonVi qd) throws SQLException {
        String sql = "INSERT INTO QuyDoiDonVi (maQuyDoi, maSanPham, maDonVi, tyLeQuyDoi, laDonViCoSo, giaBan) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, qd.getMaQuyDoi());
            ps.setString(2, qd.getSanPham() != null ? qd.getSanPham().getMaSanPham() : null);
            ps.setString(3, qd.getDonViTinh() != null ? qd.getDonViTinh().getMaDonVi() : null);
            ps.setInt(4, qd.getTyLeQuyDoi());
            ps.setBoolean(5, qd.isLaDonViCoSo());
            ps.setBigDecimal(6, qd.getGiaBan());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật thông tin quy đổi đơn vị tính
     */
    public boolean updateQuyDoi(QuyDoiDonVi qd) throws SQLException {
        String sql = "UPDATE QuyDoiDonVi SET tyLeQuyDoi = ?, laDonViCoSo = ?, giaBan = ? WHERE maQuyDoi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qd.getTyLeQuyDoi());
            ps.setBoolean(2, qd.isLaDonViCoSo());
            ps.setBigDecimal(3, qd.getGiaBan());
            ps.setString(4, qd.getMaQuyDoi());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa một quy đổi đơn vị tính
     */
    public boolean deleteQuyDoi(String maQuyDoi) throws SQLException {
        String sql = "DELETE FROM QuyDoiDonVi WHERE maQuyDoi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maQuyDoi);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lấy toàn bộ danh mục hàng hóa
     */
    public List<DanhMucHang> getAllDanhMuc() throws SQLException {
        List<DanhMucHang> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhMucHang ORDER BY tenDanhMuc ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DanhMucHang(
                        rs.getString("maDanhMuc"),
                        rs.getString("tenDanhMuc"),
                        rs.getString("moTa")
                ));
            }
        }
        return list;
    }

    /**
     * Lấy toàn bộ đơn vị tính
     */
    public List<DonViTinh> getAllDonViTinh() throws SQLException {
        List<DonViTinh> list = new ArrayList<>();
        String sql = "SELECT * FROM DonViTinh ORDER BY tenDonVi ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DonViTinh(
                        rs.getString("maDonVi"),
                        rs.getString("tenDonVi")
                ));
            }
        }
        return list;
    }

    /**
     * Thêm danh mục hàng mới
     */
    public boolean insertDanhMuc(DanhMucHang dm) throws SQLException {
        String sql = "INSERT INTO DanhMucHang (maDanhMuc, tenDanhMuc, moTa) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dm.getMaDanhMuc());
            ps.setString(2, dm.getTenDanhMuc());
            ps.setString(3, dm.getMoTa());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Thêm đơn vị tính mới
     */
    public boolean insertDonViTinh(DonViTinh dvt) throws SQLException {
        String sql = "INSERT INTO DonViTinh (maDonVi, tenDonVi) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dvt.getMaDonVi());
            ps.setString(2, dvt.getTenDonVi());
            return ps.executeUpdate() > 0;
        }
    }
    /**
     * Tự động sinh mã sản phẩm qua MaTuSinhHelper (BangCapSo).
     */
    public String phatSinhMaSanPham() {
        return utils.MaTuSinhHelper.sinhMaSanPham();
    }

    /**
     * Lấy danh sách sản phẩm kèm quy đổi đơn vị tính và tồn kho cơ sở khả dụng (không tính lô hết hạn) phục vụ Catalog bán hàng POS.
     * Mỗi phần tử Object[10] gồm: [0] maSanPham (String), [1] tenSanPham (String), [2] tenDonVi (String),
     * [3] giaBan (BigDecimal), [4] maQuyDoi (String), [5] tonCoSo (int), [6] tyLeQuyDoi (int >= 1),
     * [7] maVach (String, nullable), [8] laDonViCoSo (boolean), [9] loaiHang (String).
     */
    public List<Object[]> layDanhSachSanPhamCatalogPOS() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sqlSP = "SELECT sp.maSanPham, sp.tenSanPham, dvt.tenDonVi, " +
                "       ISNULL(qd.giaBan, sp.giaBanCoSo) AS giaBan, " +
                "       qd.maQuyDoi, " +
                "       ISNULL((SELECT SUM(soLuongTon) FROM LoHang WHERE maSanPham = sp.maSanPham AND soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)), 0) AS tonCoSo, " +
                "       CASE WHEN qd.tyLeQuyDoi > 0 THEN qd.tyLeQuyDoi ELSE 1 END AS tyLeQuyDoi, " +
                "       sp.maVach, qd.laDonViCoSo, " +
                "       ISNULL(dm.tenDanhMuc, N'Hàng hóa') AS loaiHang " +
                "FROM SanPham sp " +
                "LEFT JOIN DanhMucHang dm ON sp.maDanhMuc = dm.maDanhMuc " +
                "INNER JOIN QuyDoiDonVi qd ON sp.maSanPham = qd.maSanPham " +
                "INNER JOIN DonViTinh dvt ON qd.maDonVi = dvt.maDonVi " +
                "WHERE ISNULL(sp.trangThai, N'Đang kinh doanh') = N'Đang kinh doanh' " +
                "ORDER BY sp.maSanPham ASC, qd.tyLeQuyDoi ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlSP);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.math.BigDecimal giaBan = rs.getBigDecimal("giaBan");
                String maVach = rs.getString("maVach");
                if (maVach != null) {
                    maVach = maVach.trim();
                    if (maVach.isEmpty()) {
                        maVach = null;
                    }
                }
                list.add(new Object[]{
                        rs.getString("maSanPham"),
                        rs.getString("tenSanPham"),
                        rs.getString("tenDonVi"),
                        giaBan != null ? giaBan : java.math.BigDecimal.ZERO,
                        rs.getString("maQuyDoi"),
                        rs.getInt("tonCoSo"),
                        Math.max(1, rs.getInt("tyLeQuyDoi")),
                        maVach,
                        rs.getBoolean("laDonViCoSo"),
                        rs.getString("loaiHang")
                });
            }
        }
        return list;
    }
}

