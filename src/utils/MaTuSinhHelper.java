package utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tiện ích khởi tạo mã tự sinh theo quy luật nghiệp vụ chuẩn cho hệ thống Mio Pet Shop.
 * Cấp số nguyên tử qua bảng tập trung BangCapSo (UPDLOCK, ROWLOCK) trong giao dịch CSDL ngắn,
 * đảm bảo không trùng mã giữa các phiên/máy trạm và không phụ thuộc bộ nhớ JVM.
 */
public final class MaTuSinhHelper {

    private MaTuSinhHelper() {}

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyMMdd");

    private static int capSoTiepTheo(String loaiMa, String moTa, String syncSql, Object... syncParams) {
        try (Connection conn = DBConnection.getNewConnection()) {
            boolean prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psMerge = conn.prepareStatement(
                        "MERGE dbo.BangCapSo WITH (HOLDLOCK) AS t "
                        + "USING (SELECT ? AS loaiMa) AS s ON t.loaiMa = s.loaiMa "
                        + "WHEN NOT MATCHED THEN INSERT (loaiMa, soHienTai, moTa) VALUES (s.loaiMa, 0, ?);")) {
                    psMerge.setString(1, loaiMa);
                    psMerge.setString(2, moTa);
                    psMerge.executeUpdate();
                }

                int maxExisting = 0;
                if (syncSql != null && !syncSql.isBlank()) {
                    try (PreparedStatement psMax = conn.prepareStatement(syncSql)) {
                        for (int i = 0; i < syncParams.length; i++) {
                            psMax.setObject(i + 1, syncParams[i]);
                        }
                        try (ResultSet rs = psMax.executeQuery()) {
                            if (rs.next()) {
                                maxExisting = Math.max(0, rs.getInt(1));
                            }
                        }
                    }
                }

                int allocated;
                try (PreparedStatement psUpd = conn.prepareStatement(
                        "UPDATE dbo.BangCapSo WITH (UPDLOCK, ROWLOCK) "
                        + "SET soHienTai = CASE WHEN soHienTai < ? THEN ? ELSE soHienTai END + 1 "
                        + "OUTPUT INSERTED.soHienTai "
                        + "WHERE loaiMa = ?;")) {
                    psUpd.setInt(1, maxExisting);
                    psUpd.setInt(2, maxExisting);
                    psUpd.setString(3, loaiMa);
                    try (ResultSet rs = psUpd.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Không tìm thấy khóa cấp số " + loaiMa);
                        }
                        allocated = rs.getInt(1);
                    }
                }

                conn.commit();
                return allocated;
            } catch (Exception ex) {
                try { conn.rollback(); } catch (Exception ignored) {}
                throw ex;
            } finally {
                try { conn.setAutoCommit(prevAutoCommit); } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            throw new IllegalStateException("Không thể sinh mã " + loaiMa + " từ BangCapSo", e);
        }
    }

    private static int laySoThuTuTiepTheo(String keyPrefix, String tableName, String columnName, String codePrefix) {
        String syncSql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, SUBSTRING(" + columnName + ", ?, 20))), 0) "
                + "FROM dbo." + tableName + " WHERE " + columnName + " LIKE ?";
        return capSoTiepTheo(keyPrefix, "Mã " + keyPrefix, syncSql, codePrefix.length() + 1, codePrefix + "%");
    }

    private static int laySoThuTuTheoNgay(String loaiMa, String fullPrefix, String tableName, String columnName) {
        String syncSql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, SUBSTRING(" + columnName + ", ?, 20))), 0) "
                + "FROM dbo." + tableName + " WHERE " + columnName + " LIKE ?";
        return capSoTiepTheo(loaiMa, "Mã theo ngày " + loaiMa, syncSql, fullPrefix.length() + 1, fullPrefix + "%");
    }

    /**
     * Sinh mã Nhân Viên & Tài Khoản tự tăng dạng NV001, NV002,...
     */
    public static synchronized String sinhMaNhanVien() {
        return String.format("NV%03d", laySoThuTuTiepTheo("NV", "NhanVien", "maNhanVien", "NV"));
    }

    /**
     * Sinh mã Sản Phẩm tự tăng dạng SP001, SP002,...
     */
    public static synchronized String sinhMaSanPham() {
        return String.format("SP%03d", laySoThuTuTiepTheo("SP", "SanPham", "maSanPham", "SP"));
    }

    /**
     * Sinh mã Dịch Vụ tự tăng dạng DV001, DV002,...
     */
    public static synchronized String sinhMaDichVu() {
        return String.format("DV%03d", laySoThuTuTiepTheo("DV", "DichVu", "maDichVu", "DV"));
    }

    /**
     * Sinh mã Quy Đổi Đơn Vị Tính tự tăng dạng QD001, QD002,...
     */
    public static synchronized String sinhMaQuyDoi() {
        return String.format("QD%03d", laySoThuTuTiepTheo("QD", "QuyDoiDonVi", "maQuyDoi", "QD"));
    }

    /**
     * Sinh số lô hàng tự tăng theo ngày dạng LO-yyMMdd-001,...
     */
    public static synchronized String sinhSoLo() {
        return sinhSoLo("SP001");
    }

    public static synchronized String sinhSoLo(String maSP) {
        String today = LocalDate.now().format(DATE_FMT);
        String loaiMa = "LO-" + today;
        String prefix = loaiMa + "-";
        return String.format("%s%03d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "LoHang", "soLo"));
    }

    /**
     * Sinh mã Bàn Giao Ca tự tăng dạng GC001, GC002,...
     */
    public static synchronized String sinhMaGiaoCa() {
        return String.format("GC%03d", laySoThuTuTiepTheo("GC", "BangGiaoCa", "maGiaoCa", "GC"));
    }

    /**
     * Sinh mã Phân Công Ca tự tăng dạng PC01, PC02,... đồng bộ CSDL qua BangCapSo ('PC') và BangPhanCong.
     */
    public static synchronized String sinhMaPhanCong() {
        int next = capSoTiepTheo(
                "PC",
                "Mã phân công ca trực",
                "SELECT COALESCE(MAX(maPhanCong), 0) FROM dbo.BangPhanCong"
        );
        return String.format("PC%02d", next);
    }

    /**
     * Sinh mã Hóa Đơn theo quy luật: HD + yyMMdd + "-" + MãNV(2 số) + "-" + STT(3 số)
     */
    public static synchronized String sinhMaHoaDon(String maNhanVien) {
        String today = LocalDate.now().format(DATE_FMT);
        String nvPart = "00";
        if (maNhanVien != null && !maNhanVien.trim().isEmpty()) {
            String digits = maNhanVien.replaceAll("[^0-9]", "");
            if (digits.length() >= 2) {
                nvPart = digits.substring(digits.length() - 2);
            } else if (digits.length() == 1) {
                nvPart = "0" + digits;
            }
        }
        String loaiMa = "HD" + today + "-" + nvPart;
        String prefix = loaiMa + "-";
        return String.format("%s%03d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "HoaDon", "maHoaDon"));
    }

    /**
     * Sinh mã Phiếu Đổi Trả theo quy luật: DT + yyMMdd + "-" + STT(3 số)
     */
    public static synchronized String sinhMaPhieuDoiTra() {
        String today = LocalDate.now().format(DATE_FMT);
        String loaiMa = "DT" + today;
        String prefix = loaiMa + "-";
        return String.format("%s%03d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "PhieuDoiTra", "maPhieuDoiTra"));
    }

    /**
     * Sinh mã Lịch Hẹn theo quy luật: LH + yyMMdd + "-" + STT(3 số)
     */
    public static synchronized String sinhMaLichHen() {
        String today = LocalDate.now().format(DATE_FMT);
        String loaiMa = "LH" + today;
        String prefix = loaiMa + "-";
        return String.format("%s%03d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "LichHen", "maLichHen"));
    }

    /**
     * Sinh mã Khách Hàng mới theo quy luật tự tăng: KH + 3 chữ số (ví dụ KH006)
     */
    public static synchronized String sinhMaKhachHang() {
        return String.format("KH%03d", laySoThuTuTiepTheo("KH", "KhachHang", "maKhachHang", "KH"));
    }

    /**
     * Sinh mã Thú Cưng mới theo quy luật tự tăng: TC + 3 chữ số (ví dụ TC006)
     */
    public static synchronized String sinhMaThuCung() {
        return String.format("TC%03d", laySoThuTuTiepTheo("TC", "ThuCung", "maThuCung", "TC"));
    }

    /**
     * Sinh mã Hồ Sơ Thú Cưng tự tăng dạng HS001, HS002,...
     */
    public static synchronized String sinhMaHoSo() {
        return String.format("HS%03d", laySoThuTuTiepTheo("HS", "HoSoThuCung", "maHoSo", "HS"));
    }

    /**
     * Sinh mã Hồ Sơ Sức Khỏe tự tăng dạng SK001, SK002,...
     */
    public static synchronized String sinhMaSucKhoe() {
        return String.format("SK%03d", laySoThuTuTiepTheo("SK", "HoSoSucKhoe", "maSucKhoe", "SK"));
    }

    /**
     * Sinh mã Đơn Vị Tính tự tăng dạng DVT01, DVT02,...
     */
    public static synchronized String sinhMaDonViTinh() {
        return String.format("DVT%02d", laySoThuTuTiepTheo("DVT", "DonViTinh", "maDonVi", "DVT"));
    }

    /**
     * Sinh mã Thẻ Spa Pass: PASS-{SĐT}-{2 số thứ tự thẻ của khách}
     */
    public static synchronized String sinhMaTheSpaPass(String sdt) {
        if (sdt == null || sdt.trim().isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại khách hàng là bắt buộc để sinh mã Spa Pass");
        }
        String cleanSdt = sdt.trim();
        String loaiMa = "PASS-" + cleanSdt;
        String prefix = loaiMa + "-";
        int seq = laySoThuTuTheoNgay(loaiMa, prefix, "TheSpaPass", "maThe");
        return String.format("PASS-%s-%02d", cleanSdt, seq);
    }

    /**
     * Sinh mã Đơn Tạm POS theo ngày: DTAM{yyMMdd}-{3 số tự tăng}
     */
    public static synchronized String sinhMaDonTam() {
        String today = LocalDate.now().format(DATE_FMT);
        String loaiMa = "DTAM" + today;
        String prefix = loaiMa + "-";
        return String.format("%s%03d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "DonTam", "maDonTam"));
    }

    /**
     * Sinh mã Giao Dịch Thanh Toán theo ngày: GDTT{yyMMdd}-{4 số tự tăng}
     */
    public static synchronized String sinhMaGiaoDichThanhToan() {
        String today = LocalDate.now().format(DATE_FMT);
        String loaiMa = "GDTT" + today;
        String prefix = loaiMa + "-";
        return String.format("%s%04d", prefix, laySoThuTuTheoNgay(loaiMa, prefix, "GiaoDichThanhToan", "maGiaoDich"));
    }
}
