package dao;

import entity.LoHang;
import entity.QuyDoiDonVi;
import entity.SanPham;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Ghi sản phẩm, quy đổi cơ sở và lô nhập trong một transaction duy nhất. */
public class NhapKhoDAO {
    public boolean nhapSanPhamVaLoHang(SanPham sp, QuyDoiDonVi qd, LoHang lo) throws SQLException {
        if (lo == null
                || lo.getSoLo() == null || lo.getSoLo().isBlank()
                || lo.getNhaCungCap() == null || lo.getNhaCungCap().getMaNhaCungCap() == null
                || lo.getNhaCungCap().getMaNhaCungCap().isBlank()
                || lo.getNgaySanXuat() == null || lo.getHanSuDung() == null
                || lo.getDonGiaNhapCoSo() == null || lo.getDonGiaNhapCoSo().signum() < 0
                || lo.getSoLuongNhap() <= 0
                || lo.getSoLuongTon() != lo.getSoLuongNhap()) {
            throw new IllegalArgumentException("Thông tin lô hàng nhập kho không hợp lệ (kiểm tra số lô, NCC, ngày SX/HSD, đơn giá >= 0, số lượng > 0).");
        }
        if (!lo.getHanSuDung().isAfter(lo.getNgaySanXuat())) {
            throw new IllegalArgumentException("Hạn sử dụng phải sau ngày sản xuất!");
        }
        if (lo.getHanSuDung().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Không thể nhập kho lô hàng đã hết hạn sử dụng (" + lo.getHanSuDung() + ")!");
        }

        String maSanPham = (sp != null && sp.getMaSanPham() != null && !sp.getMaSanPham().isBlank())
                ? sp.getMaSanPham().trim()
                : (lo.getSanPham() != null && lo.getSanPham().getMaSanPham() != null ? lo.getSanPham().getMaSanPham().trim() : "");
        if (maSanPham.isEmpty()) {
            throw new IllegalArgumentException("Mã sản phẩm nhập kho không được để trống!");
        }

        String soLo = lo.getSoLo().trim();
        String maNcc = lo.getNhaCungCap().getMaNhaCungCap().trim();
        LocalDateTime ngayNhap = lo.getNgayNhap() != null ? lo.getNgayNhap() : LocalDateTime.now();
        lo.setNgayNhap(ngayNhap);

        String checkSoLo = "SELECT 1 FROM LoHang WHERE soLo = ?";
        String existsSp = "SELECT 1 FROM SanPham WHERE maSanPham = ?";
        String checkMaVach = "SELECT TOP 1 maSanPham FROM SanPham WHERE maVach = ?";
        String insertSp = "INSERT INTO SanPham(maSanPham,maDanhMuc,tenSanPham,maVach,donViCoSo,giaBanCoSo,moTa) VALUES(?,?,?,?,?,?,?)";
        String insertQd = "INSERT INTO QuyDoiDonVi(maQuyDoi,maSanPham,maDonVi,tyLeQuyDoi,laDonViCoSo,giaBan) VALUES(?,?,?,?,?,?)";
        String insertLo = "INSERT INTO LoHang(soLo,maSanPham,maNhaCungCap,ngaySanXuat,hanSuDung,ngayNhap,donGiaNhapCoSo,soLuongNhap,soLuongTon) VALUES(?,?,?,?,?,?,?,?,?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(checkSoLo)) {
                ps.setString(1, soLo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Số lô [" + soLo + "] đã tồn tại trong kho!");
                    }
                }
            }

            boolean daCo;
            try (PreparedStatement ps = conn.prepareStatement(existsSp)) {
                ps.setString(1, maSanPham);
                try (ResultSet rs = ps.executeQuery()) {
                    daCo = rs.next();
                }
            }

            if (!daCo) {
                if (sp == null
                        || sp.getTenSanPham() == null || sp.getTenSanPham().isBlank()
                        || sp.getDanhMucHang() == null || sp.getDanhMucHang().getMaDanhMuc() == null
                        || sp.getDanhMucHang().getMaDanhMuc().isBlank()
                        || sp.getGiaBanCoSo() == null || sp.getGiaBanCoSo().signum() < 0) {
                    throw new IllegalArgumentException("Thông tin sản phẩm mới không hợp lệ (tên sản phẩm, danh mục, giá bán >= 0)!");
                }
                if (qd == null
                        || qd.getMaQuyDoi() == null || qd.getMaQuyDoi().isBlank()
                        || qd.getDonViTinh() == null || qd.getDonViTinh().getMaDonVi() == null
                        || qd.getDonViTinh().getMaDonVi().isBlank()
                        || qd.getTyLeQuyDoi() <= 0
                        || qd.getGiaBan() == null || qd.getGiaBan().signum() < 0) {
                    throw new IllegalArgumentException("Thông tin quy đổi đơn vị cơ sở cho sản phẩm mới không hợp lệ!");
                }

                String maVach = (sp.getMaVach() != null && !sp.getMaVach().trim().isEmpty())
                        ? sp.getMaVach().trim() : null;
                if (maVach != null) {
                    try (PreparedStatement ps = conn.prepareStatement(checkMaVach)) {
                        ps.setString(1, maVach);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                String existingSpId = rs.getString("maSanPham");
                                throw new IllegalArgumentException("Mã vạch [" + maVach + "] đã được gán cho sản phẩm " + existingSpId + "!");
                            }
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(insertSp)) {
                    ps.setString(1, maSanPham);
                    ps.setString(2, sp.getDanhMucHang().getMaDanhMuc().trim());
                    ps.setString(3, sp.getTenSanPham().trim());
                    if (maVach == null) {
                        ps.setNull(4, Types.VARCHAR);
                    } else {
                        ps.setString(4, maVach);
                    }
                    ps.setString(5, sp.getDonViCoSo() != null && !sp.getDonViCoSo().isBlank() ? sp.getDonViCoSo().trim() : "Đơn vị");
                    ps.setBigDecimal(6, sp.getGiaBanCoSo());
                    ps.setString(7, sp.getMoTa());
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = conn.prepareStatement(insertQd)) {
                    ps.setString(1, qd.getMaQuyDoi().trim());
                    ps.setString(2, maSanPham);
                    ps.setString(3, qd.getDonViTinh().getMaDonVi().trim());
                    ps.setInt(4, qd.getTyLeQuyDoi());
                    ps.setBoolean(5, qd.isLaDonViCoSo());
                    ps.setBigDecimal(6, qd.getGiaBan());
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(insertLo)) {
                ps.setString(1, soLo);
                ps.setString(2, maSanPham);
                ps.setString(3, maNcc);
                ps.setDate(4, Date.valueOf(lo.getNgaySanXuat()));
                ps.setDate(5, Date.valueOf(lo.getHanSuDung()));
                ps.setTimestamp(6, Timestamp.valueOf(ngayNhap));
                ps.setBigDecimal(7, lo.getDonGiaNhapCoSo());
                ps.setInt(8, lo.getSoLuongNhap());
                ps.setInt(9, lo.getSoLuongTon());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
