package dao;

import entity.*;
import utils.DBConnection;
import utils.TrangThaiCuocHen;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Data Access Object cho Lịch hẹn và Chi tiết Lịch hẹn dịch vụ.
 */
public class LichHenDAO {

    private static final LocalTime GIO_MO_CUA = LocalTime.of(8, 0);
    private static final LocalTime GIO_DONG_CUA = LocalTime.of(20, 0);

    private static final String BASE_JOIN_SQL =
            "SELECT lh.maLichHen, lh.ngayHen, lh.trangThaiLichHen, lh.ghiChu, lh.maHoaDon, " +
            "kh.maKhachHang, kh.hoTen AS tenKhachHang, kh.soDienThoai, kh.diemTichLuy, " +
            "nv.maNhanVien AS maNvTiepNhan, nv.hoTen AS tenNvTiepNhan, " +
            "ctlh.maThuCung, tc.tenThuCung, tc.giongLoai, " +
            "ctlh.maDichVu, dv.tenDichVu, dv.giaDichVu, dv.thoiLuongPhut, " +
            "ktv.maNhanVien AS maKtv, ktv.hoTen AS tenKtv " +
            "FROM LichHen lh " +
            "JOIN KhachHang kh ON lh.maKhachHang = kh.maKhachHang " +
            "LEFT JOIN NhanVien nv ON lh.maNhanVienTiepNhan = nv.maNhanVien " +
            "LEFT JOIN ChiTietLichHen ctlh ON lh.maLichHen = ctlh.maLichHen " +
            "LEFT JOIN ThuCung tc ON ctlh.maThuCung = tc.maThuCung " +
            "LEFT JOIN DichVu dv ON ctlh.maDichVu = dv.maDichVu " +
            "LEFT JOIN NhanVien ktv ON ctlh.maKtvChiDinh = ktv.maNhanVien ";

    /**
     * Chuẩn hóa chuỗi trạng thái lịch hẹn (xử lý cả "Đã xác nhận" / "Chờ xác nhận" về CHO_TIEP_NHAN).
     */
    public static TrangThaiCuocHen chuanHoaTrangThai(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        TrangThaiCuocHen tt = TrangThaiCuocHen.fromString(raw);
        if (tt != null) {
            return tt;
        }
        String lower = raw.replaceAll("\\s*\\(.*\\)$", "").trim().toLowerCase();
        if (lower.contains("xác nhận") || lower.contains("xac nhan")) {
            return TrangThaiCuocHen.CHO_TIEP_NHAN;
        }
        return null;
    }

    /**
     * Kiểm tra khung giờ hẹn có nằm trọn trong giờ hoạt động 08:00 - 20:00 cùng ngày hay không.
     */
    public static boolean namTrongKhungGioLamViec(LocalDateTime start, int thoiLuongPhut) {
        if (start == null) {
            return false;
        }
        LocalTime startTime = start.toLocalTime();
        if (startTime.isBefore(GIO_MO_CUA) || !startTime.isBefore(GIO_DONG_CUA)) {
            return false;
        }
        int phut = Math.max(15, thoiLuongPhut);
        LocalDateTime end = start.plusMinutes(phut);
        return end.toLocalDate().equals(start.toLocalDate()) && !end.toLocalTime().isAfter(GIO_DONG_CUA);
    }

    /**
     * Lấy toàn bộ danh sách lịch hẹn kèm khách hàng và chi tiết dịch vụ bằng 1 câu truy vấn JOIN duy nhất.
     */
    public List<LichHen> getAllLichHen() throws SQLException {
        String sql = BASE_JOIN_SQL +
                "ORDER BY lh.ngayHen DESC, lh.maLichHen ASC, ctlh.maThuCung ASC, ctlh.maDichVu ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return mapJoinedLichHen(rs);
        }
    }

    /**
     * Lấy thông tin chi tiết 1 lịch hẹn theo mã (bao gồm maHoaDon và dsChiTiet).
     */
    public LichHen getById(String maLichHen) throws SQLException {
        if (maLichHen == null || maLichHen.trim().isEmpty()) {
            return null;
        }
        String sql = BASE_JOIN_SQL +
                "WHERE lh.maLichHen = ? " +
                "ORDER BY ctlh.maThuCung ASC, ctlh.maDichVu ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLichHen.trim());
            try (ResultSet rs = ps.executeQuery()) {
                List<LichHen> list = mapJoinedLichHen(rs);
                return list.isEmpty() ? null : list.get(0);
            }
        }
    }

    private List<LichHen> mapJoinedLichHen(ResultSet rs) throws SQLException {
        Map<String, LichHen> map = new LinkedHashMap<>();
        while (rs.next()) {
            String maLH = rs.getString("maLichHen");
            LichHen lh = map.get(maLH);
            if (lh == null) {
                KhachHang kh = new KhachHang(
                        rs.getString("maKhachHang"),
                        rs.getString("tenKhachHang"),
                        rs.getString("soDienThoai"),
                        rs.getInt("diemTichLuy")
                );

                NhanVien nv = null;
                if (rs.getString("maNvTiepNhan") != null) {
                    nv = new NhanVien();
                    nv.setMaNhanVien(rs.getString("maNvTiepNhan"));
                    nv.setHoTen(rs.getString("tenNvTiepNhan"));
                }

                Timestamp ts = rs.getTimestamp("ngayHen");
                LocalDateTime ngayHen = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

                lh = new LichHen(
                        maLH,
                        kh,
                        nv,
                        ngayHen,
                        rs.getString("trangThaiLichHen"),
                        rs.getString("ghiChu")
                );
                lh.setMaHoaDon(rs.getString("maHoaDon"));
                map.put(maLH, lh);
            }

            String maTC = rs.getString("maThuCung");
            String maDV = rs.getString("maDichVu");
            if (maTC != null && maDV != null) {
                ThuCung tc = new ThuCung();
                tc.setMaThuCung(maTC);
                tc.setTenThuCung(rs.getString("tenThuCung"));
                tc.setGiongLoai(rs.getString("giongLoai"));

                DichVu dv = new DichVu(
                        maDV,
                        rs.getString("tenDichVu"),
                        rs.getBigDecimal("giaDichVu"),
                        rs.getInt("thoiLuongPhut")
                );

                NhanVien ktv = null;
                if (rs.getString("maKtv") != null) {
                    ktv = new NhanVien();
                    ktv.setMaNhanVien(rs.getString("maKtv"));
                    ktv.setHoTen(rs.getString("tenKtv"));
                }

                lh.getDsChiTiet().add(new ChiTietLichHen(lh, tc, dv, ktv));
            }
        }
        return new ArrayList<>(map.values());
    }

    /**
     * Kiểm tra xem kỹ thuật viên đã có lịch hẹn trong khung giờ dự kiến hay chưa.
     * Thuật toán: Hai khoảng thời gian [A, B] và [C, D] giao nhau khi: A < D AND B > C.
     */
    public boolean kiemTraTrungLich(String maKtv, LocalDateTime ngayHen, int thoiLuongPhut) {
        if (maKtv == null || maKtv.trim().isEmpty() || ngayHen == null) return false;
        try (Connection conn = DBConnection.getConnection()) {
            return kiemTraTrungLichKtv(conn, maKtv.trim(), ngayHen, thoiLuongPhut, null, null, null, false);
        } catch (SQLException e) {
            System.err.println("[LichHenDAO] Cảnh báo kiểm tra trùng lịch KTV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Kiểm tra xem thú cưng đã có lịch hẹn trong khung giờ dự kiến hay chưa.
     */
    public boolean kiemTraTrungLichThuCung(String maThuCung, LocalDateTime ngayHen, int thoiLuongPhut) {
        if (maThuCung == null || maThuCung.trim().isEmpty() || ngayHen == null) return false;
        try (Connection conn = DBConnection.getConnection()) {
            return kiemTraTrungLichThuCung(conn, maThuCung.trim(), ngayHen, thoiLuongPhut, null, false);
        } catch (SQLException e) {
            System.err.println("[LichHenDAO] Cảnh báo kiểm tra trùng lịch thú cưng: " + e.getMessage());
            return false;
        }
    }

    private boolean kiemTraTrungLichKtv(Connection conn, String maKtv, LocalDateTime ngayHen, int thoiLuongPhut,
                                        String excludeMaLH, String excludeMaTC, String excludeMaDV,
                                        boolean withLock) throws SQLException {
        if (maKtv == null || maKtv.trim().isEmpty() || ngayHen == null) return false;
        int phut = Math.max(15, thoiLuongPhut);
        LocalDateTime ngayHenKetThuc = ngayHen.plusMinutes(phut);
        String lockHint = withLock ? "WITH (UPDLOCK, HOLDLOCK) " : "";

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM ChiTietLichHen ct ").append(lockHint)
                .append("JOIN LichHen lh ").append(lockHint).append("ON ct.maLichHen = lh.maLichHen ")
                .append("LEFT JOIN DichVu dv ON ct.maDichVu = dv.maDichVu ")
                .append("WHERE ct.maKtvChiDinh = ? ")
                .append("AND lh.trangThaiLichHen NOT IN (N'Đã hủy', N'Hủy', N'Hoàn thành', N'Đã hoàn thành') ")
                .append("AND lh.ngayHen < ? ")
                .append("AND DATEADD(minute, CASE WHEN ISNULL(dv.thoiLuongPhut, 45) < 15 THEN 15 ELSE ISNULL(dv.thoiLuongPhut, 45) END, lh.ngayHen) > ? ");

        boolean hasExcludeDetail = excludeMaLH != null && excludeMaTC != null && excludeMaDV != null;
        if (hasExcludeDetail) {
            sql.append("AND NOT (ct.maLichHen = ? AND ct.maThuCung = ? AND ct.maDichVu = ?) ");
        } else if (excludeMaLH != null) {
            sql.append("AND ct.maLichHen <> ? ");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, maKtv.trim());
            ps.setTimestamp(idx++, Timestamp.valueOf(ngayHenKetThuc));
            ps.setTimestamp(idx++, Timestamp.valueOf(ngayHen));
            if (hasExcludeDetail) {
                ps.setString(idx++, excludeMaLH);
                ps.setString(idx++, excludeMaTC);
                ps.setString(idx++, excludeMaDV);
            } else if (excludeMaLH != null) {
                ps.setString(idx++, excludeMaLH);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean kiemTraTrungLichThuCung(Connection conn, String maThuCung, LocalDateTime ngayHen, int thoiLuongPhut,
                                            String excludeMaLH, boolean withLock) throws SQLException {
        if (maThuCung == null || maThuCung.trim().isEmpty() || ngayHen == null) return false;
        int phut = Math.max(15, thoiLuongPhut);
        LocalDateTime ngayHenKetThuc = ngayHen.plusMinutes(phut);
        String lockHint = withLock ? "WITH (UPDLOCK, HOLDLOCK) " : "";

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM ChiTietLichHen ct ").append(lockHint)
                .append("JOIN LichHen lh ").append(lockHint).append("ON ct.maLichHen = lh.maLichHen ")
                .append("LEFT JOIN DichVu dv ON ct.maDichVu = dv.maDichVu ")
                .append("WHERE ct.maThuCung = ? ")
                .append("AND lh.trangThaiLichHen NOT IN (N'Đã hủy', N'Hủy', N'Hoàn thành', N'Đã hoàn thành') ")
                .append("AND lh.ngayHen < ? ")
                .append("AND DATEADD(minute, CASE WHEN ISNULL(dv.thoiLuongPhut, 45) < 15 THEN 15 ELSE ISNULL(dv.thoiLuongPhut, 45) END, lh.ngayHen) > ? ");

        if (excludeMaLH != null) {
            sql.append("AND ct.maLichHen <> ? ");
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, maThuCung.trim());
            ps.setTimestamp(idx++, Timestamp.valueOf(ngayHenKetThuc));
            ps.setTimestamp(idx++, Timestamp.valueOf(ngayHen));
            if (excludeMaLH != null) {
                ps.setString(idx++, excludeMaLH);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private int resolveThoiLuongPhut(Connection conn, DichVu dv) throws SQLException {
        if (dv != null && dv.getThoiLuongPhut() > 0) {
            return Math.max(15, dv.getThoiLuongPhut());
        }
        if (dv != null && dv.getMaDichVu() != null && !dv.getMaDichVu().trim().isEmpty()) {
            String sql = "SELECT thoiLuongPhut FROM DichVu WHERE maDichVu = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, dv.getMaDichVu().trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int d = rs.getInt("thoiLuongPhut");
                        if (d > 0) return Math.max(15, d);
                    }
                }
            }
        }
        return 45;
    }

    public boolean insertLichHen(LichHen lh) throws SQLException {
        if (lh == null || lh.getMaLichHen() == null || lh.getMaLichHen().trim().isEmpty()
                || lh.getKhachHang() == null || lh.getKhachHang().getMaKhachHang() == null) {
            throw new SQLException("Thông tin lịch hẹn hoặc khách hàng không hợp lệ!");
        }
        LocalDateTime ngayHen = lh.getNgayHen();
        if (ngayHen == null) {
            throw new SQLException("Ngày giờ hẹn không được để trống!");
        }

        List<ChiTietLichHen> dsChiTiet = lh.getDsChiTiet() != null ? lh.getDsChiTiet() : new ArrayList<>();

        String sqlLH = "INSERT INTO LichHen (maLichHen, maKhachHang, maNhanVienTiepNhan, ngayHen, trangThaiLichHen, ghiChu, maHoaDon) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietLichHen (maLichHen, maThuCung, maDichVu, maKtvChiDinh) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Kiểm tra giờ hoạt động (08:00 - 20:00) & trùng KTV nội bộ trong cùng phiếu hẹn
            List<Integer> durations = new ArrayList<>();
            if (dsChiTiet.isEmpty()) {
                if (!namTrongKhungGioLamViec(ngayHen, 45)) {
                    throw new SQLException("Giờ hẹn ngoài khung phục vụ 08:00 - 20:00!");
                }
            } else {
                Set<String> ktvTrongPhieu = new HashSet<>();
                Set<String> detailKeys = new HashSet<>();
                for (ChiTietLichHen ct : dsChiTiet) {
                    if (ct == null || ct.getThuCung() == null || ct.getThuCung().getMaThuCung() == null
                            || ct.getDichVu() == null || ct.getDichVu().getMaDichVu() == null) {
                        throw new SQLException("Chi tiết lịch hẹn thiếu thông tin thú cưng hoặc dịch vụ!");
                    }
                    String maTC = ct.getThuCung().getMaThuCung().trim();
                    String maDV = ct.getDichVu().getMaDichVu().trim();
                    String key = maTC + "|" + maDV;
                    if (!detailKeys.add(key)) {
                        throw new SQLException("Trùng lặp thú cưng [" + maTC + "] và dịch vụ [" + maDV + "] trong cùng lịch hẹn!");
                    }

                    int dur = resolveThoiLuongPhut(conn, ct.getDichVu());
                    durations.add(dur);
                    if (!namTrongKhungGioLamViec(ngayHen, dur)) {
                        throw new SQLException("Khung giờ hẹn (bao gồm thời lượng " + dur + " phút) vượt ngoài giờ mở cửa 08:00 - 20:00!");
                    }

                    if (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien() != null
                            && !ct.getKtvChiDinh().getMaNhanVien().trim().isEmpty()) {
                        String maKtv = ct.getKtvChiDinh().getMaNhanVien().trim();
                        if (!ktvTrongPhieu.add(maKtv)) {
                            throw new SQLException("Một KTV [" + maKtv + "] không thể phục vụ 2 chi tiết cùng thời điểm!");
                        }
                    }
                }
            }

            // 2. Khóa hàng theo thứ tự cố định (ThuCung trước, NhanVien sau) để tránh deadlock
            TreeSet<String> sortedPets = new TreeSet<>();
            TreeSet<String> sortedKtvs = new TreeSet<>();
            for (ChiTietLichHen ct : dsChiTiet) {
                sortedPets.add(ct.getThuCung().getMaThuCung().trim());
                if (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien() != null
                        && !ct.getKtvChiDinh().getMaNhanVien().trim().isEmpty()) {
                    sortedKtvs.add(ct.getKtvChiDinh().getMaNhanVien().trim());
                }
            }

            try (PreparedStatement psLockPet = conn.prepareStatement(
                    "SELECT maThuCung FROM ThuCung WITH (UPDLOCK, HOLDLOCK) WHERE maThuCung = ?")) {
                for (String maTC : sortedPets) {
                    psLockPet.setString(1, maTC);
                    try (ResultSet rs = psLockPet.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy thú cưng [" + maTC + "] trong CSDL!");
                        }
                    }
                }
            }

            try (PreparedStatement psLockNv = conn.prepareStatement(
                    "SELECT maNhanVien FROM NhanVien WITH (UPDLOCK, HOLDLOCK) WHERE maNhanVien = ?")) {
                for (String maKtv : sortedKtvs) {
                    psLockNv.setString(1, maKtv);
                    try (ResultSet rs = psLockNv.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy kỹ thuật viên [" + maKtv + "] trong CSDL!");
                        }
                    }
                }
            }

            // 3. Kiểm tra trùng lịch thú cưng và KTV dưới khóa giao dịch
            for (int i = 0; i < dsChiTiet.size(); i++) {
                ChiTietLichHen ct = dsChiTiet.get(i);
                int dur = durations.get(i);
                String maTC = ct.getThuCung().getMaThuCung().trim();
                if (kiemTraTrungLichThuCung(conn, maTC, ngayHen, dur, null, true)) {
                    throw new SQLException("Thú cưng [" + maTC + "] đã có lịch hẹn trùng khung giờ này!");
                }
                if (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien() != null
                        && !ct.getKtvChiDinh().getMaNhanVien().trim().isEmpty()) {
                    String maKtv = ct.getKtvChiDinh().getMaNhanVien().trim();
                    if (kiemTraTrungLichKtv(conn, maKtv, ngayHen, dur, null, null, null, true)) {
                        throw new SQLException("Kỹ thuật viên [" + maKtv + "] đã có lịch hẹn trùng khung giờ này!");
                    }
                }
            }

            // 4. Lưu lịch hẹn và chi tiết
            try (PreparedStatement psLH = conn.prepareStatement(sqlLH)) {
                psLH.setString(1, lh.getMaLichHen().trim());
                psLH.setString(2, lh.getKhachHang().getMaKhachHang().trim());
                psLH.setString(3, lh.getNhanVienTiepNhan() != null ? lh.getNhanVienTiepNhan().getMaNhanVien() : null);
                psLH.setTimestamp(4, Timestamp.valueOf(ngayHen));
                psLH.setString(5, (lh.getTrangThaiLichHen() != null && !lh.getTrangThaiLichHen().isBlank())
                        ? lh.getTrangThaiLichHen() : "Đã đặt");
                psLH.setString(6, lh.getGhiChu());
                psLH.setString(7, (lh.getMaHoaDon() != null && !lh.getMaHoaDon().isBlank()) ? lh.getMaHoaDon().trim() : null);
                psLH.executeUpdate();
            }

            for (ChiTietLichHen ct : dsChiTiet) {
                try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                    psCT.setString(1, lh.getMaLichHen().trim());
                    psCT.setString(2, ct.getThuCung().getMaThuCung().trim());
                    psCT.setString(3, ct.getDichVu().getMaDichVu().trim());
                    psCT.setString(4, (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien() != null
                            && !ct.getKtvChiDinh().getMaNhanVien().trim().isEmpty())
                            ? ct.getKtvChiDinh().getMaNhanVien().trim() : null);
                    psCT.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Cập nhật trạng thái lịch hẹn theo state machine nguyên tử:
     * - CHO_TIEP_NHAN -> DANG_THUC_HIEN
     * - DANG_THUC_HIEN -> HOAN_THANH
     * - CHO_TIEP_NHAN / DANG_THUC_HIEN -> HUY (chỉ khi maHoaDon IS NULL)
     * - HOAN_THANH và HUY là trạng thái kết thúc (terminal), bị chặn mọi chuyển đổi.
     */
    public boolean capNhatTrangThai(String maLichHen, String trangThaiMoi) throws SQLException {
        if (maLichHen == null || maLichHen.trim().isEmpty()) {
            return false;
        }
        TrangThaiCuocHen target = chuanHoaTrangThai(trangThaiMoi);
        if (target == null || target == TrangThaiCuocHen.CHO_TIEP_NHAN) {
            return false;
        }

        String sql;
        if (target == TrangThaiCuocHen.DANG_THUC_HIEN) {
            sql = "UPDATE LichHen SET trangThaiLichHen = N'Đang phục vụ' " +
                  "WHERE maLichHen = ? AND trangThaiLichHen IN (N'Đã đặt', N'Chờ tiếp nhận', N'Chờ xác nhận', N'Đã xác nhận')";
        } else if (target == TrangThaiCuocHen.HOAN_THANH) {
            sql = "UPDATE LichHen SET trangThaiLichHen = N'Đã hoàn thành' " +
                  "WHERE maLichHen = ? AND trangThaiLichHen IN (N'Đang phục vụ', N'Đang thực hiện')";
        } else {
            // HUY
            sql = "UPDATE LichHen SET trangThaiLichHen = N'Đã hủy' " +
                  "WHERE maLichHen = ? AND maHoaDon IS NULL " +
                  "AND trangThaiLichHen IN (N'Đã đặt', N'Chờ tiếp nhận', N'Chờ xác nhận', N'Đã xác nhận', N'Đang phục vụ', N'Đang thực hiện')";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maLichHen.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Gắn mã hóa đơn đã thanh toán vào lịch hẹn (SPA-03), chỉ thành công khi chưa có hóa đơn và chưa hủy.
     */
    public boolean ganHoaDon(String maLichHen, String maHoaDon) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return ganHoaDon(conn, maLichHen, maHoaDon);
        }
    }

    public boolean ganHoaDon(Connection conn, String maLichHen, String maHoaDon) throws SQLException {
        if (conn == null || maLichHen == null || maLichHen.trim().isEmpty()
                || maHoaDon == null || maHoaDon.trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE LichHen SET maHoaDon = ? " +
                     "WHERE maLichHen = ? AND maHoaDon IS NULL " +
                     "AND trangThaiLichHen NOT IN (N'Đã hủy', N'Hủy')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHoaDon.trim());
            ps.setString(2, maLichHen.trim());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Phân công KTV chỉ định cho chi tiết lịch hẹn (có khóa giao dịch và kiểm tra trùng lịch KTV).
     */
    public boolean capNhatKtvChiDinh(String maLichHen, String maThuCung, String maDichVu, String maKtv) throws SQLException {
        if (maLichHen == null || maThuCung == null || maDichVu == null) return false;
        String cleanKtv = (maKtv != null && !maKtv.trim().isEmpty()) ? maKtv.trim() : null;

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (cleanKtv != null) {
                try (PreparedStatement psLockNv = conn.prepareStatement(
                        "SELECT maNhanVien FROM NhanVien WITH (UPDLOCK, HOLDLOCK) WHERE maNhanVien = ?")) {
                    psLockNv.setString(1, cleanKtv);
                    try (ResultSet rs = psLockNv.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Không tìm thấy kỹ thuật viên [" + cleanKtv + "]!");
                        }
                    }
                }

                LocalDateTime ngayHen = null;
                String trangThai = null;
                int thoiLuong = 45;
                String sqlInfo = "SELECT lh.ngayHen, lh.trangThaiLichHen, ISNULL(dv.thoiLuongPhut, 45) AS thoiLuongPhut " +
                        "FROM ChiTietLichHen ct WITH (UPDLOCK, HOLDLOCK) " +
                        "JOIN LichHen lh WITH (UPDLOCK, HOLDLOCK) ON ct.maLichHen = lh.maLichHen " +
                        "LEFT JOIN DichVu dv ON ct.maDichVu = dv.maDichVu " +
                        "WHERE ct.maLichHen = ? AND ct.maThuCung = ? AND ct.maDichVu = ?";
                try (PreparedStatement psInfo = conn.prepareStatement(sqlInfo)) {
                    psInfo.setString(1, maLichHen.trim());
                    psInfo.setString(2, maThuCung.trim());
                    psInfo.setString(3, maDichVu.trim());
                    try (ResultSet rs = psInfo.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        Timestamp ts = rs.getTimestamp("ngayHen");
                        ngayHen = ts != null ? ts.toLocalDateTime() : null;
                        trangThai = rs.getString("trangThaiLichHen");
                        thoiLuong = Math.max(15, rs.getInt("thoiLuongPhut"));
                    }
                }

                TrangThaiCuocHen curSt = chuanHoaTrangThai(trangThai);
                if (curSt == TrangThaiCuocHen.HOAN_THANH || curSt == TrangThaiCuocHen.HUY) {
                    conn.rollback();
                    return false;
                }

                if (ngayHen != null && kiemTraTrungLichKtv(conn, cleanKtv, ngayHen, thoiLuong,
                        maLichHen.trim(), maThuCung.trim(), maDichVu.trim(), true)) {
                    throw new SQLException("Kỹ thuật viên [" + cleanKtv + "] đã có lịch hẹn trùng khung giờ này!");
                }
            }

            String sql = "UPDATE ChiTietLichHen SET maKtvChiDinh = ? WHERE maLichHen = ? AND maThuCung = ? AND maDichVu = ?";
            int updated;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cleanKtv);
                ps.setString(2, maLichHen.trim());
                ps.setString(3, maThuCung.trim());
                ps.setString(4, maDichVu.trim());
                updated = ps.executeUpdate();
            }

            conn.commit();
            return updated > 0;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
            }
        }
    }

    /**
     * Xóa lịch hẹn kèm toàn bộ chi tiết (Transaction)
     */
    public boolean deleteLichHen(String maLichHen) throws SQLException {
        String sqlCT = "DELETE FROM ChiTietLichHen WHERE maLichHen = ?";
        String sqlLH = "DELETE FROM LichHen WHERE maLichHen = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlCT)) {
                ps1.setString(1, maLichHen);
                ps1.executeUpdate();
            }

            int rows;
            try (PreparedStatement ps2 = conn.prepareStatement(sqlLH)) {
                ps2.setString(1, maLichHen);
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
}
