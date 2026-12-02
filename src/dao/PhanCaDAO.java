package dao;

import entity.BangPhanCong;
import entity.CaLamViec;
import entity.NhanVien;
import entity.TaiKhoan;
import utils.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO quản lý Ca làm việc (CaLamViec) và Bảng phân công (BangPhanCong) trên SQL Server.
 */
public class PhanCaDAO {

    public List<CaLamViec> getAllCaLamViec() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return getAllCaLamViec(conn);
        }
    }

    private List<CaLamViec> getAllCaLamViec(Connection conn) throws SQLException {
        List<CaLamViec> list = new ArrayList<>();
        String sql = "SELECT * FROM CaLamViec ORDER BY maCa ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Time bd = rs.getTime("gioBatDau");
                Time kt = rs.getTime("gioKetThuc");
                list.add(new CaLamViec(
                        rs.getString("maCa"),
                        rs.getString("tenCa"),
                        bd != null ? bd.toLocalTime() : LocalTime.of(7, 0),
                        kt != null ? kt.toLocalTime() : LocalTime.of(11, 30)
                ));
            }
        }
        return list;
    }

    public List<BangPhanCong> getAllPhanCong() throws SQLException {
        List<BangPhanCong> list = new ArrayList<>();
        String sql = "SELECT pc.*, nv.hoTen, nv.chucVu, nv.soDienThoai, nv.email, nv.maTaiKhoan, " +
                     "tk.vaiTro, tk.trangThaiHoatDong, c.tenCa, c.gioBatDau, c.gioKetThuc " +
                     "FROM BangPhanCong pc " +
                     "JOIN NhanVien nv ON pc.maNhanVien = nv.maNhanVien " +
                     "LEFT JOIN TaiKhoan tk ON nv.maTaiKhoan = tk.maTaiKhoan " +
                     "JOIN CaLamViec c ON pc.maCa = c.maCa " +
                     "ORDER BY pc.ngayLamViec ASC, pc.maCa ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String maTK = null;
                try { maTK = rs.getString("maTaiKhoan"); } catch (SQLException ignored) {}
                String email = "";
                try { email = rs.getString("email"); } catch (SQLException ignored) {}
                TaiKhoan tk = maTK != null
                        ? new TaiKhoan(maTK, rs.getString("soDienThoai"), email != null ? email : "", "", rs.getString("vaiTro"), rs.getBoolean("trangThaiHoatDong"))
                        : null;
                NhanVien nv = new NhanVien(
                        rs.getString("maNhanVien"),
                        rs.getString("hoTen"),
                        rs.getString("chucVu"),
                        rs.getString("soDienThoai"),
                        email != null ? email : "",
                        tk
                );
                Time bd = rs.getTime("gioBatDau");
                Time kt = rs.getTime("gioKetThuc");
                CaLamViec ca = new CaLamViec(
                        rs.getString("maCa"),
                        rs.getString("tenCa"),
                        bd != null ? bd.toLocalTime() : LocalTime.of(7, 0),
                        kt != null ? kt.toLocalTime() : LocalTime.of(11, 30)
                );
                Date d = rs.getDate("ngayLamViec");
                String ghiChu = "";
                try { ghiChu = rs.getString("ghiChu"); } catch (SQLException ignored) {}
                list.add(new BangPhanCong(
                        rs.getString("maPhanCong"),
                        nv,
                        ca,
                        d != null ? d.toLocalDate() : LocalDate.now(),
                        rs.getString("trangThaiCa"),
                        ghiChu != null ? ghiChu : ""
                ));
            }
        }
        return list;
    }

    public record LichGiaoCa(Integer maPhanCong, LocalDate ngayLamViec, LocalDateTime batDau, LocalDateTime ketThuc) {
        public boolean daPhanCong() {
            return maPhanCong != null;
        }

        boolean laCaDemDaPhanCong() {
            return daPhanCong() && ketThuc.toLocalDate().isAfter(ngayLamViec);
        }

    }

    public LichGiaoCa docLichGiaoCa(String maNV, String maCa, LocalDateTime mocChot) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return docLichGiaoCa(conn, maNV, maCa, mocChot);
        }
    }

    LichGiaoCa docLichGiaoCa(Connection conn, String maNV, String maCa, LocalDateTime mocChot) throws SQLException {
        String sql = """
                SELECT c.gioBatDau, c.gioKetThuc, homNay.maPhanCong AS caHomNay, homQua.maPhanCong AS caHomQua
                FROM CaLamViec c WITH (HOLDLOCK)
                LEFT JOIN BangPhanCong homNay WITH (HOLDLOCK) ON homNay.maCa=c.maCa AND homNay.maNhanVien=? AND homNay.ngayLamViec=?
                LEFT JOIN BangPhanCong homQua WITH (HOLDLOCK) ON homQua.maCa=c.maCa AND homQua.maNhanVien=? AND homQua.ngayLamViec=?
                WHERE c.maCa=?
                """;
        LocalDate ngay = mocChot.toLocalDate();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.setDate(2, Date.valueOf(ngay));
            ps.setString(3, maNV);
            ps.setDate(4, Date.valueOf(ngay.minusDays(1)));
            ps.setString(5, maCa);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy ca làm việc " + maCa);
                LocalTime batDau = rs.getTime("gioBatDau").toLocalTime();
                LocalTime ketThuc = rs.getTime("gioKetThuc").toLocalTime();
                Integer caHomQua = rs.getObject("caHomQua", Integer.class);
                boolean quaDem = ketThuc.isBefore(batDau);
                // Giữ ca đêm hôm trước khi chốt trễ trước lúc ca cùng mã hôm nay bắt đầu.
                boolean dungCaHomQua = quaDem && mocChot.toLocalTime().isBefore(batDau) && caHomQua != null;
                LocalDate ngayLamViec = dungCaHomQua ? ngay.minusDays(1) : ngay;
                Integer maPhanCong = dungCaHomQua ? caHomQua : rs.getObject("caHomNay", Integer.class);
                LocalDate ngayKetThuc = quaDem ? ngayLamViec.plusDays(1) : ngayLamViec;
                return new LichGiaoCa(maPhanCong, ngayLamViec, ngayLamViec.atTime(batDau), ngayKetThuc.atTime(ketThuc));
            }
        }
    }

    public boolean insertPhanCong(BangPhanCong pc) throws SQLException {
        String sql = "INSERT INTO BangPhanCong (maNhanVien, maCa, ngayLamViec, trangThaiCa, ghiChu) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String maNhanVien = pc.getNhanVien().getMaNhanVien();
                String maCa = pc.getCaLamViec().getMaCa();
                if (!coTheXepCa(conn, maNhanVien, pc.getNgayLamViec(), maCa, null)) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, maNhanVien);
                    ps.setString(2, maCa);
                    ps.setDate(3, Date.valueOf(pc.getNgayLamViec()));
                    ps.setString(4, pc.getTrangThaiCa() != null ? pc.getTrangThaiCa() : "Đã phân công");
                    ps.setString(5, pc.getGhiChu() != null ? pc.getGhiChu() : "");
                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("Không đọc được mã phân công vừa tạo.");
                        String maPhanCong = String.valueOf(rs.getInt(1));
                        conn.commit();
                        pc.setMaPhanCong(maPhanCong);
                        return true;
                    }
                }
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    private static void rollback(Connection conn, Exception error) {
        try {
            conn.rollback();
        } catch (SQLException failure) {
            error.addSuppressed(failure);
        }
    }

    private record KhungCa(LocalDateTime batDau, LocalDateTime ketThuc) {
        static KhungCa taiNgay(CaLamViec ca, LocalDate ngay) {
            LocalDate ngayKetThuc = ca.getGioKetThuc().isBefore(ca.getGioBatDau()) ? ngay.plusDays(1) : ngay;
            return new KhungCa(ngay.atTime(ca.getGioBatDau()), ngayKetThuc.atTime(ca.getGioKetThuc()));
        }

        boolean chongGio(KhungCa caKhac) {
            return batDau.isBefore(caKhac.ketThuc()) && caKhac.batDau().isBefore(ketThuc);
        }
    }

    private int thuTuCa(List<CaLamViec> danhMuc, String maCa) {
        for (int i = 0; i < danhMuc.size(); i++) {
            if (danhMuc.get(i).getMaCa().equalsIgnoreCase(maCa)) return i;
        }
        return -1;
    }

    // Serialize assignment and handover changes for the same employee across workstations.
    static boolean khoaNhanVien(Connection conn, String maNhanVien) throws SQLException {
        try (PreparedStatement lock = conn.prepareStatement(
                "SELECT maNhanVien FROM NhanVien WITH (UPDLOCK,HOLDLOCK) WHERE maNhanVien=?")) {
            lock.setString(1, maNhanVien);
            try (ResultSet rs = lock.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean coTheXepCa(Connection conn, String maNhanVien, LocalDate ngay, String maCa, String boQua)
            throws SQLException {
        if (!khoaNhanVien(conn, maNhanVien)) return false;
        List<CaLamViec> danhMuc = getAllCaLamViec(conn);
        int thuTu = thuTuCa(danhMuc, maCa);
        if (thuTu < 0) return false;
        KhungCa khungMoi = KhungCa.taiNgay(danhMuc.get(thuTu), ngay);
        if (!khungMoi.batDau().isBefore(khungMoi.ketThuc())) return false;

        String sql = "SELECT maPhanCong, maCa, ngayLamViec FROM BangPhanCong "
                + "WHERE maNhanVien=? AND ngayLamViec BETWEEN ? AND ?";
        int caCungNgay = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNhanVien);
            ps.setDate(2, Date.valueOf(ngay.minusDays(1)));
            ps.setDate(3, Date.valueOf(ngay.plusDays(1)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (rs.getString("maPhanCong").equals(boQua)) continue;
                    LocalDate ngayDaXep = rs.getDate("ngayLamViec").toLocalDate();
                    int thuTuDaXep = thuTuCa(danhMuc, rs.getString("maCa"));
                    if (thuTuDaXep < 0 || khungMoi.chongGio(KhungCa.taiNgay(danhMuc.get(thuTuDaXep), ngayDaXep))) {
                        return false;
                    }
                    if (ngay.equals(ngayDaXep) && (++caCungNgay >= 2 || Math.abs(thuTu - thuTuDaXep) != 1)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean updateCaPhanCong(String maPhanCong, String maCaMoi) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String maNhanVien;
                LocalDate ngay;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT maNhanVien, ngayLamViec FROM BangPhanCong WHERE maPhanCong=?")) {
                    ps.setString(1, maPhanCong);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        maNhanVien = rs.getString("maNhanVien");
                        ngay = rs.getDate("ngayLamViec").toLocalDate();
                    }
                }
                if (!coTheXepCa(conn, maNhanVien, ngay, maCaMoi, maPhanCong)) {
                    conn.rollback();
                    return false;
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE BangPhanCong SET maCa=? WHERE maPhanCong=? AND maNhanVien=?")) {
                    ps.setString(1, maCaMoi);
                    ps.setString(2, maPhanCong);
                    ps.setString(3, maNhanVien);
                    boolean updated = ps.executeUpdate() == 1;
                    conn.commit();
                    return updated;
                }
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                throw e;
            }
        }
    }

    public boolean updateGhiChu(String maPhanCong, String ghiChuMoi) throws SQLException {
        String sql = "UPDATE BangPhanCong SET ghiChu = ? WHERE maPhanCong = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ghiChuMoi);
            ps.setString(2, maPhanCong);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePhanCong(String maPhanCong) throws SQLException {
        String sql = "DELETE FROM BangPhanCong WHERE maPhanCong = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maPhanCong);
            return ps.executeUpdate() > 0;
        }
    }
}
