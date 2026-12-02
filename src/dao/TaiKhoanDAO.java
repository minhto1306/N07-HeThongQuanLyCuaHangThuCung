package dao;

import entity.TaiKhoan;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho Tài khoản người dùng (TaiKhoan).
 * Quản lý khóa chính tự động tăng maTaiKhoan (NV001, NV002, ...),
 * đăng nhập bằng số điện thoại (soDienThoai) và mật khẩu băm SHA-256.
 */
public class TaiKhoanDAO {

    /**
     * Tìm tài khoản theo mã tài khoản (khóa chính NVxxx).
     */
    public TaiKhoan findByMaTaiKhoan(String maTaiKhoan) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE maTaiKhoan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm tài khoản theo số điện thoại (dùng để đăng nhập hoặc kiểm tra trùng lặp).
     */
    public TaiKhoan findBySoDienThoai(String soDienThoai) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE soDienThoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Tìm tài khoản theo Số điện thoại và Email (dùng cho chức năng Quên mật khẩu).
     */
    public TaiKhoan findBySoDienThoaiVaEmail(String soDienThoai, String email) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE soDienThoai = ? AND email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai);
            ps.setString(2, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Phương thức tương thích ngược tìm theo tên đăng nhập (hỗ trợ cả mã tài khoản hoặc SĐT).
     */
    public TaiKhoan findByTenDangNhap(String tenDangNhap) throws SQLException {
        TaiKhoan tk = findBySoDienThoai(tenDangNhap);
        if (tk == null) {
            tk = findByMaTaiKhoan(tenDangNhap);
        }
        return tk;
    }

    /**
     * Xác thực thông tin đăng nhập bằng Số điện thoại và mật khẩu đã băm SHA-256.
     * @param soDienThoai Số điện thoại nhân viên
     * @param matKhauHash Mật khẩu băm SHA-256
     * @return TaiKhoan nếu hợp lệ và đang hoạt động, null nếu sai thông tin
     */
    public TaiKhoan kiemTraDangNhap(String soDienThoai, String matKhauHash) throws SQLException {
        String sql = "SELECT * FROM TaiKhoan WHERE soDienThoai = ? AND matKhau = ? AND trangThaiHoatDong = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, soDienThoai);
            ps.setString(2, matKhauHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Lấy số giây khóa tạm còn lại theo đồng hồ CSDL (SYSDATETIME).
     */
    public long laySoGiayKhoaConLai(String maTaiKhoan) throws SQLException {
        String sql = "SELECT CASE WHEN thoiGianKhoaTam IS NOT NULL AND thoiGianKhoaTam > SYSDATETIME() " +
                     "THEN CASE WHEN DATEDIFF(SECOND, SYSDATETIME(), thoiGianKhoaTam) <= 0 THEN 1 " +
                     "ELSE DATEDIFF(SECOND, SYSDATETIME(), thoiGianKhoaTam) END ELSE 0 END AS giayConLai " +
                     "FROM TaiKhoan WHERE maTaiKhoan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Math.max(0L, rs.getLong("giayConLai"));
                }
            }
        }
        return 0L;
    }

    /**
     * Ghi nhận đăng nhập sai nguyên tử (UPDLOCK, ROWLOCK) và khóa tạm khi đạt ngưỡng.
     */
    public TaiKhoan ghiNhanDangNhapSai(String maTaiKhoan, int maxAttempts, int lockMinutes) throws SQLException {
        String sql = "UPDATE TaiKhoan WITH (UPDLOCK, ROWLOCK) " +
                     "SET soLanDangNhapSai = CASE " +
                     "        WHEN thoiGianKhoaTam IS NOT NULL AND thoiGianKhoaTam > SYSDATETIME() THEN soLanDangNhapSai " +
                     "        WHEN thoiGianKhoaTam IS NOT NULL AND thoiGianKhoaTam <= SYSDATETIME() THEN 1 " +
                     "        ELSE soLanDangNhapSai + 1 END, " +
                     "    thoiGianKhoaTam = CASE " +
                     "        WHEN thoiGianKhoaTam IS NOT NULL AND thoiGianKhoaTam > SYSDATETIME() THEN thoiGianKhoaTam " +
                     "        WHEN (CASE WHEN thoiGianKhoaTam IS NOT NULL AND thoiGianKhoaTam <= SYSDATETIME() THEN 1 ELSE soLanDangNhapSai + 1 END) >= ? " +
                     "            THEN DATEADD(MINUTE, ?, SYSDATETIME()) " +
                     "        ELSE NULL END " +
                     "OUTPUT INSERTED.* " +
                     "WHERE maTaiKhoan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maxAttempts);
            ps.setInt(2, lockMinutes);
            ps.setString(3, maTaiKhoan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToTaiKhoan(rs);
                }
            }
        }
        return null;
    }

    /**
     * Đặt lại bộ đếm đăng nhập sai và thời gian khóa tạm về mặc định.
     */
    public boolean resetDangNhapSai(String maTaiKhoan) throws SQLException {
        String sql = "UPDATE TaiKhoan SET soLanDangNhapSai = 0, thoiGianKhoaTam = NULL WHERE maTaiKhoan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Đổi mật khẩu tài khoản theo mã tài khoản (maTaiKhoan).
     */
    public boolean doiMatKhau(String maTaiKhoan, String matKhauMoiHash) throws SQLException {
        String sql = "UPDATE TaiKhoan SET matKhau = ?, soLanDangNhapSai = 0, thoiGianKhoaTam = NULL WHERE maTaiKhoan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matKhauMoiHash);
            ps.setString(2, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Đổi mật khẩu tài khoản theo Số điện thoại (dùng cho Quên mật khẩu).
     */
    public boolean doiMatKhauTheoSoDienThoai(String soDienThoai, String matKhauMoiHash) throws SQLException {
        String sql = "UPDATE TaiKhoan SET matKhau = ?, soLanDangNhapSai = 0, thoiGianKhoaTam = NULL WHERE soDienThoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matKhauMoiHash);
            ps.setString(2, soDienThoai);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật trạng thái hoạt động (Khóa / Mở khóa).
     */
    public boolean toggleTrangThai(String maTaiKhoan, boolean trangThaiMoi) throws SQLException {
        String sql = trangThaiMoi
                ? "UPDATE TaiKhoan SET trangThaiHoatDong = ?, soLanDangNhapSai = 0, thoiGianKhoaTam = NULL WHERE maTaiKhoan = ? OR soDienThoai = ?"
                : "UPDATE TaiKhoan SET trangThaiHoatDong = ? WHERE maTaiKhoan = ? OR soDienThoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, trangThaiMoi);
            ps.setString(2, maTaiKhoan);
            ps.setString(3, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật vai trò phân quyền.
     */
    public boolean updateVaiTro(String maTaiKhoan, String vaiTroMoi) throws SQLException {
        String sql = "UPDATE TaiKhoan SET vaiTro = ? WHERE maTaiKhoan = ? OR soDienThoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, vaiTroMoi);
            ps.setString(2, maTaiKhoan);
            ps.setString(3, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Lấy toàn bộ danh sách tài khoản
     */
    public List<TaiKhoan> getAllTaiKhoan() throws SQLException {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT * FROM TaiKhoan ORDER BY maTaiKhoan ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToTaiKhoan(rs));
            }
        }
        return list;
    }

    /**
     * Thêm tài khoản mới
     */
    public boolean insertTaiKhoan(TaiKhoan tk) throws SQLException {
        String sql = "INSERT INTO TaiKhoan (maTaiKhoan, soDienThoai, email, matKhau, vaiTro, trangThaiHoatDong) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getMaTaiKhoan());
            ps.setString(2, tk.getSoDienThoai());
            ps.setString(3, tk.getEmail());
            ps.setString(4, tk.getMatKhau());
            ps.setString(5, tk.getVaiTro());
            ps.setBoolean(6, tk.isTrangThaiHoatDong());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa tài khoản
     */
    public boolean deleteTaiKhoan(String maTaiKhoan) throws SQLException {
        String sql = "DELETE FROM TaiKhoan WHERE maTaiKhoan = ? OR soDienThoai = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTaiKhoan);
            ps.setString(2, maTaiKhoan);
            return ps.executeUpdate() > 0;
        }
    }

    private TaiKhoan mapResultSetToTaiKhoan(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan(
                rs.getString("maTaiKhoan"),
                rs.getString("soDienThoai"),
                rs.getString("email"),
                rs.getString("matKhau"),
                rs.getString("vaiTro"),
                rs.getBoolean("trangThaiHoatDong")
        );
        tk.setSoLanDangNhapSai(rs.getInt("soLanDangNhapSai"));
        Timestamp lockTs = rs.getTimestamp("thoiGianKhoaTam");
        tk.setThoiGianKhoaTam(lockTs != null ? lockTs.toLocalDateTime() : null);
        return tk;
    }
}
