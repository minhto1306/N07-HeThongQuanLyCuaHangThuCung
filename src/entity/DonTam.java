package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Thực thể Đơn tạm / Đơn chờ thanh toán dùng chung qua CSDL (SPC-01 & HOT-02).
 * Không chứa trường suy dẫn tiền tệ.
 */
public class DonTam {
    private String maDonTam;
    private KhachHang khachHang;
    private String sdtKhachHang;
    private String tenKhachHang;
    private NhanVien nhanVienTao;
    private LocalDateTime ngayTao;
    private LocalDateTime hanGiuCho;
    private BigDecimal giamGia;
    private int diemSuDung;
    private String phuongThucDuKien;
    private String trangThai;
    private String ghiChu;
    private String hotelSnapshotsJson;
    private List<ChiTietDonTamSanPham> dsSanPham;
    private List<ChiTietDonTamDichVu> dsDichVu;

    public DonTam() {
        this.ngayTao = LocalDateTime.now();
        this.hanGiuCho = this.ngayTao.plusHours(2);
        this.giamGia = BigDecimal.ZERO;
        this.diemSuDung = 0;
        this.trangThai = "DANG_GIU";
        this.dsSanPham = new ArrayList<>();
        this.dsDichVu = new ArrayList<>();
    }

    public String getMaDonTam() { return maDonTam; }
    public void setMaDonTam(String maDonTam) { this.maDonTam = maDonTam; }

    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public String getSdtKhachHang() { return sdtKhachHang; }
    public void setSdtKhachHang(String sdtKhachHang) { this.sdtKhachHang = sdtKhachHang; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }

    public NhanVien getNhanVienTao() { return nhanVienTao; }
    public void setNhanVienTao(NhanVien nhanVienTao) { this.nhanVienTao = nhanVienTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getHanGiuCho() { return hanGiuCho; }
    public void setHanGiuCho(LocalDateTime hanGiuCho) { this.hanGiuCho = hanGiuCho; }

    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia != null ? giamGia : BigDecimal.ZERO; }

    public int getDiemSuDung() { return diemSuDung; }
    public void setDiemSuDung(int diemSuDung) { this.diemSuDung = Math.max(0, diemSuDung); }

    public String getPhuongThucDuKien() { return phuongThucDuKien; }
    public void setPhuongThucDuKien(String phuongThucDuKien) { this.phuongThucDuKien = phuongThucDuKien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getHotelSnapshotsJson() { return hotelSnapshotsJson; }
    public void setHotelSnapshotsJson(String hotelSnapshotsJson) { this.hotelSnapshotsJson = hotelSnapshotsJson; }

    public List<ChiTietDonTamSanPham> getDsSanPham() { return dsSanPham; }
    public void setDsSanPham(List<ChiTietDonTamSanPham> dsSanPham) {
        this.dsSanPham = dsSanPham != null ? dsSanPham : new ArrayList<>();
    }

    public List<ChiTietDonTamDichVu> getDsDichVu() { return dsDichVu; }
    public void setDsDichVu(List<ChiTietDonTamDichVu> dsDichVu) {
        this.dsDichVu = dsDichVu != null ? dsDichVu : new ArrayList<>();
    }
}
