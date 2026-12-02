package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Thực thể Giao dịch thanh toán điện tử (VietQR / VNPay) phục vụ đối soát và khôi phục khi lỗi lưu hóa đơn.
 */
public class GiaoDichThanhToan {
    private String maGiaoDich;
    private String maHoaDonDuKien;
    private HoaDon hoaDon;
    private String kenhThanhToan;
    private BigDecimal soTien;
    private String maThamChieuNganHang;
    private String noiDungChuyenKhoan;
    private String trangThai;
    private LocalDateTime thoiGianTao;
    private LocalDateTime thoiGianXacNhan;
    private NhanVien nhanVien;
    private String ghiChu;

    public GiaoDichThanhToan() {
        this.soTien = BigDecimal.ZERO;
        this.trangThai = "KHOI_TAO";
        this.thoiGianTao = LocalDateTime.now();
    }

    public GiaoDichThanhToan(String maGiaoDich, String maHoaDonDuKien, String kenhThanhToan,
                             BigDecimal soTien, String noiDungChuyenKhoan, NhanVien nhanVien) {
        this();
        this.maGiaoDich = maGiaoDich;
        this.maHoaDonDuKien = maHoaDonDuKien;
        this.kenhThanhToan = kenhThanhToan;
        this.soTien = soTien != null ? soTien : BigDecimal.ZERO;
        this.noiDungChuyenKhoan = noiDungChuyenKhoan;
        this.nhanVien = nhanVien;
    }

    public String getMaGiaoDich() { return maGiaoDich; }
    public void setMaGiaoDich(String maGiaoDich) { this.maGiaoDich = maGiaoDich; }

    public String getMaHoaDonDuKien() { return maHoaDonDuKien; }
    public void setMaHoaDonDuKien(String maHoaDonDuKien) { this.maHoaDonDuKien = maHoaDonDuKien; }

    public HoaDon getHoaDon() { return hoaDon; }
    public void setHoaDon(HoaDon hoaDon) { this.hoaDon = hoaDon; }

    public String getKenhThanhToan() { return kenhThanhToan; }
    public void setKenhThanhToan(String kenhThanhToan) { this.kenhThanhToan = kenhThanhToan; }

    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien != null ? soTien : BigDecimal.ZERO; }

    public String getMaThamChieuNganHang() { return maThamChieuNganHang; }
    public void setMaThamChieuNganHang(String maThamChieuNganHang) { this.maThamChieuNganHang = maThamChieuNganHang; }

    public String getNoiDungChuyenKhoan() { return noiDungChuyenKhoan; }
    public void setNoiDungChuyenKhoan(String noiDungChuyenKhoan) { this.noiDungChuyenKhoan = noiDungChuyenKhoan; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getThoiGianTao() { return thoiGianTao; }
    public void setThoiGianTao(LocalDateTime thoiGianTao) { this.thoiGianTao = thoiGianTao; }

    public LocalDateTime getThoiGianXacNhan() { return thoiGianXacNhan; }
    public void setThoiGianXacNhan(LocalDateTime thoiGianXacNhan) { this.thoiGianXacNhan = thoiGianXacNhan; }

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}
