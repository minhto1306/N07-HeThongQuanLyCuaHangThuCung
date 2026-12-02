package entity;

import java.math.BigDecimal;

/**
 * Thực thể Chi tiết đơn tạm - Sản phẩm (khóa chính ghép maDonTam + maSanPham + maQuyDoi).
 */
public class ChiTietDonTamSanPham {
    private DonTam donTam;
    private SanPham sanPham;
    private QuyDoiDonVi quyDoiDonVi;
    private int soLuong;
    private BigDecimal donGiaLucGiu;
    private int soLuongCoSoGiu;

    public ChiTietDonTamSanPham() {
        this.soLuong = 1;
        this.donGiaLucGiu = BigDecimal.ZERO;
        this.soLuongCoSoGiu = 1;
    }

    public ChiTietDonTamSanPham(DonTam donTam, SanPham sanPham, QuyDoiDonVi quyDoiDonVi,
                                int soLuong, BigDecimal donGiaLucGiu, int soLuongCoSoGiu) {
        this.donTam = donTam;
        this.sanPham = sanPham;
        this.quyDoiDonVi = quyDoiDonVi;
        this.soLuong = Math.max(1, soLuong);
        this.donGiaLucGiu = donGiaLucGiu != null ? donGiaLucGiu : BigDecimal.ZERO;
        this.soLuongCoSoGiu = Math.max(1, soLuongCoSoGiu);
    }

    public DonTam getDonTam() { return donTam; }
    public void setDonTam(DonTam donTam) { this.donTam = donTam; }

    public SanPham getSanPham() { return sanPham; }
    public void setSanPham(SanPham sanPham) { this.sanPham = sanPham; }

    public QuyDoiDonVi getQuyDoiDonVi() { return quyDoiDonVi; }
    public void setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi) { this.quyDoiDonVi = quyDoiDonVi; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = Math.max(1, soLuong); }

    public BigDecimal getDonGiaLucGiu() { return donGiaLucGiu; }
    public void setDonGiaLucGiu(BigDecimal donGiaLucGiu) {
        this.donGiaLucGiu = donGiaLucGiu != null ? donGiaLucGiu : BigDecimal.ZERO;
    }

    public int getSoLuongCoSoGiu() { return soLuongCoSoGiu; }
    public void setSoLuongCoSoGiu(int soLuongCoSoGiu) { this.soLuongCoSoGiu = Math.max(1, soLuongCoSoGiu); }
}
