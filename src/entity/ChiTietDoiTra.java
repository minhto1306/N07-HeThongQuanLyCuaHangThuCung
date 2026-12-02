package entity;

import java.math.BigDecimal;

/**
 * Thực thể Chi tiết đổi trả mặt hàng
 */
public class ChiTietDoiTra {
    private PhieuDoiTra phieuDoiTra;
    private SanPham sanPham;
    private QuyDoiDonVi quyDoiDonVi;
    private int soLuongDoiTra;
    private BigDecimal tienHoanLai;
    private String soLo;
    private int soLuongCoSoHoan;
    private Integer soLuong;
    private BigDecimal donGiaHoan;
    private String lyDoChiTiet;


    public ChiTietDoiTra() {
        this.soLuongDoiTra = 1;
        this.tienHoanLai = BigDecimal.ZERO;
    }

    public ChiTietDoiTra(PhieuDoiTra phieuDoiTra, SanPham sanPham, int soLuongDoiTra, BigDecimal tienHoanLai) {
        this.phieuDoiTra = phieuDoiTra;
        this.sanPham = sanPham;
        this.soLuongDoiTra = soLuongDoiTra;
        this.tienHoanLai = tienHoanLai != null ? tienHoanLai : BigDecimal.ZERO;
    }

    public ChiTietDoiTra(PhieuDoiTra phieuDoiTra, SanPham sanPham, QuyDoiDonVi quyDoiDonVi, String soLo,
                         int soLuongDoiTra, int soLuongCoSoHoan, BigDecimal tienHoanLai) {
        this(phieuDoiTra, sanPham, soLuongDoiTra, tienHoanLai);
        this.quyDoiDonVi = quyDoiDonVi;
        this.soLo = soLo;
        this.soLuongCoSoHoan = soLuongCoSoHoan;
        this.soLuong = soLuongDoiTra;
    }

    public PhieuDoiTra getPhieuDoiTra() {
        return phieuDoiTra;
    }

    public void setPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
        this.phieuDoiTra = phieuDoiTra;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public QuyDoiDonVi getQuyDoiDonVi() {
        return quyDoiDonVi;
    }

    public void setQuyDoiDonVi(QuyDoiDonVi quyDoiDonVi) {
        this.quyDoiDonVi = quyDoiDonVi;
    }

    public int getSoLuongDoiTra() {
        return soLuongDoiTra;
    }

    public void setSoLuongDoiTra(int soLuongDoiTra) {
        this.soLuongDoiTra = soLuongDoiTra;
    }

    public BigDecimal getTienHoanLai() {
        return tienHoanLai;
    }

    public void setTienHoanLai(BigDecimal tienHoanLai) {
        this.tienHoanLai = tienHoanLai;
    }

    public String getSoLo() { return soLo; }
    public void setSoLo(String soLo) { this.soLo = soLo; }
    public Integer getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(Integer soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getDonGiaHoan() {
        return donGiaHoan;
    }

    public void setDonGiaHoan(BigDecimal donGiaHoan) {
        this.donGiaHoan = donGiaHoan;
    }

    public String getLyDoChiTiet() {
        return lyDoChiTiet;
    }

    public void setLyDoChiTiet(String lyDoChiTiet) {
        this.lyDoChiTiet = lyDoChiTiet;
    }

    public int getSoLuongCoSoHoan() { return soLuongCoSoHoan; }
    public void setSoLuongCoSoHoan(int soLuongCoSoHoan) { this.soLuongCoSoHoan = soLuongCoSoHoan; }

    @Override
    public String toString() {
        return "ChiTietDoiTra{" +
                "phieuDoiTra=" + (phieuDoiTra != null ? phieuDoiTra.getMaPhieuDoiTra() : "null") +
                ", sanPham=" + (sanPham != null ? sanPham.getTenSanPham() : "null") +
                ", soLuongDoiTra=" + soLuongDoiTra +
                ", tienHoanLai=" + tienHoanLai +
                '}';
    }
}
