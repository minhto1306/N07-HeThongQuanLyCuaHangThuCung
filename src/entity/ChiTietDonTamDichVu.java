package entity;

import java.math.BigDecimal;

/**
 * Thực thể Chi tiết đơn tạm - Dịch vụ (khóa chính ghép maDonTam + maDichVu + maThuCung).
 */
public class ChiTietDonTamDichVu {
    private DonTam donTam;
    private DichVu dichVu;
    private ThuCung thuCung;
    private NhanVien ktvThucHien;
    private int soLuong;
    private BigDecimal donGiaLucGiu;
    private String maLichHen;
    private String maPhongHotel;

    public ChiTietDonTamDichVu() {
        this.soLuong = 1;
        this.donGiaLucGiu = BigDecimal.ZERO;
    }

    public ChiTietDonTamDichVu(DonTam donTam, DichVu dichVu, ThuCung thuCung, NhanVien ktvThucHien,
                               int soLuong, BigDecimal donGiaLucGiu, String maLichHen, String maPhongHotel) {
        this.donTam = donTam;
        this.dichVu = dichVu;
        this.thuCung = thuCung;
        this.ktvThucHien = ktvThucHien;
        this.soLuong = Math.max(1, soLuong);
        this.donGiaLucGiu = donGiaLucGiu != null ? donGiaLucGiu : BigDecimal.ZERO;
        this.maLichHen = maLichHen;
        this.maPhongHotel = maPhongHotel;
    }

    public DonTam getDonTam() { return donTam; }
    public void setDonTam(DonTam donTam) { this.donTam = donTam; }

    public DichVu getDichVu() { return dichVu; }
    public void setDichVu(DichVu dichVu) { this.dichVu = dichVu; }

    public ThuCung getThuCung() { return thuCung; }
    public void setThuCung(ThuCung thuCung) { this.thuCung = thuCung; }

    public NhanVien getKtvThucHien() { return ktvThucHien; }
    public void setKtvThucHien(NhanVien ktvThucHien) { this.ktvThucHien = ktvThucHien; }

    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) { this.soLuong = Math.max(1, soLuong); }

    public BigDecimal getDonGiaLucGiu() { return donGiaLucGiu; }
    public void setDonGiaLucGiu(BigDecimal donGiaLucGiu) {
        this.donGiaLucGiu = donGiaLucGiu != null ? donGiaLucGiu : BigDecimal.ZERO;
    }

    public String getMaLichHen() { return maLichHen; }
    public void setMaLichHen(String maLichHen) { this.maLichHen = maLichHen; }

    public String getMaPhongHotel() { return maPhongHotel; }
    public void setMaPhongHotel(String maPhongHotel) { this.maPhongHotel = maPhongHotel; }
}
