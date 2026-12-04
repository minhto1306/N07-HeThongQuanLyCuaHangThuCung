package bus;

import dao.LoHangDAO;
import dao.NhapKhoDAO;
import dao.SanPhamDAO;
import entity.LoHang;
import entity.QuyDoiDonVi;
import entity.SanPham;
import entity.DanhMucHang;
import entity.DonViTinh;
import entity.NhaCungCap;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controller điều phối toàn bộ nghiệp vụ Quản lý Kho, Lô hàng FEFO, Điểm đặt hàng ROP và Quy đổi đơn vị.
 * Tách biệt hoàn toàn tầng GUI khỏi SanPhamDAO và LoHangDAO.
 */
public class KhoLoHangBus {

    private final LoHangDAO loHangDAO;
    private final SanPhamDAO sanPhamDAO;
    private final NhapKhoDAO nhapKhoDAO;

    public KhoLoHangBus() {
        this.loHangDAO = new LoHangDAO();
        this.sanPhamDAO = new SanPhamDAO();
        this.nhapKhoDAO = new NhapKhoDAO();
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm trong hệ thống.
     */
    public List<SanPham> layDanhSachSanPham() {
        return layDanhSachSanPham(0);
    }

    public List<SanPham> layDanhSachSanPham(int limit) {
        try {
            return sanPhamDAO.getAllSanPham(limit);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi layDanhSachSanPham: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Lấy nhanh danh sách sản phẩm kèm quy đổi (1 query duy nhất, loại bỏ N+1).
     */
    public List<Object[]> layDanhSachSanPhamVaQuyDoi(int limit) {
        try {
            return sanPhamDAO.layDanhSachSanPhamVaQuyDoi(limit);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi layDanhSachSanPhamVaQuyDoi: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<DanhMucHang> layDanhSachDanhMuc() {
        try {
            return sanPhamDAO.getAllDanhMuc();
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi lấy danh mục: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<DonViTinh> layDanhSachDonViTinh() {
        try {
            return sanPhamDAO.getAllDonViTinh();
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi lấy đơn vị tính: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<NhaCungCap> layDanhSachNhaCungCap() {
        try {
            return loHangDAO.getAllNhaCungCap();
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi lấy nhà cung cấp: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Lấy danh sách quy đổi đơn vị theo mã sản phẩm.
     */
    public List<QuyDoiDonVi> layQuyDoiBySanPham(String maSP) {
        try {
            return sanPhamDAO.getQuyDoiBySanPham(maSP);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi layQuyDoiBySanPham: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Lấy toàn bộ quy đổi đơn vị gom theo mã sản phẩm trong 1 truy vấn.
     */
    public java.util.Map<String, List<QuyDoiDonVi>> layTatCaQuyDoiTheoSanPham() {
        try {
            return sanPhamDAO.getAllQuyDoiMap();
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi layTatCaQuyDoiTheoSanPham: " + e.getMessage());
            return Collections.emptyMap();
        }
    }

    /**
     * Lấy sản phẩm theo mã.
     */
    public SanPham laySanPhamById(String maSP) {
        try {
            return sanPhamDAO.getSanPhamById(maSP);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi laySanPhamById: " + e.getMessage());
            return null;
        }
    }

    /**
     * Thêm sản phẩm mới kèm đơn vị quy đổi cơ sở.
     */
    public boolean themSanPham(SanPham sp) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền thêm sản phẩm mới!");
        }
        try {
            return sanPhamDAO.insertSanPham(sp);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi themSanPham: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tìm mã sản phẩm đang sở hữu mã vạch (null nếu chưa tồn tại).
     */
    public String findMaSanPhamByMaVach(String maVach) {
        if (maVach == null || maVach.trim().isEmpty()) {
            return null;
        }
        try {
            return sanPhamDAO.findMaSanPhamByMaVach(maVach.trim());
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi findMaSanPhamByMaVach: " + e.getMessage());
            return null;
        }
    }

    /**
     * Kiểm tra mã vạch đã được gán cho sản phẩm nào chưa.
     */
    public boolean kiemTraMaVachTonTai(String maVach) {
        return findMaSanPhamByMaVach(maVach) != null;
    }

    /**
     * Thêm đơn vị tính mới vào CSDL.
     */
    public boolean themDonViTinh(entity.DonViTinh dvt) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền thêm đơn vị tính!");
        }
        if (dvt == null || dvt.getMaDonVi() == null || dvt.getMaDonVi().isBlank()
                || dvt.getTenDonVi() == null || dvt.getTenDonVi().isBlank()) {
            throw new IllegalArgumentException("Mã và tên đơn vị tính không được để trống!");
        }
        try {
            return sanPhamDAO.insertDonViTinh(dvt);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi themDonViTinh: " + e.getMessage());
            return false;
        }
    }

    /**
     * Thêm đơn vị quy đổi mới cho sản phẩm.
     */
    public boolean themQuyDoi(QuyDoiDonVi qd) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền thêm quy đổi đơn vị!");
        }
        if (qd == null || qd.getMaQuyDoi() == null || qd.getMaQuyDoi().isBlank()
                || qd.getSanPham() == null || qd.getSanPham().getMaSanPham() == null || qd.getSanPham().getMaSanPham().isBlank()
                || qd.getDonViTinh() == null || qd.getDonViTinh().getMaDonVi() == null || qd.getDonViTinh().getMaDonVi().isBlank()) {
            throw new IllegalArgumentException("Thông tin quy đổi đơn vị không đầy đủ (mã quy đổi, mã SP, mã ĐVT)!");
        }
        if (qd.getTyLeQuyDoi() <= 0) {
            throw new IllegalArgumentException("Tỷ lệ quy đổi phải lớn hơn 0!");
        }
        if (qd.isLaDonViCoSo() && qd.getTyLeQuyDoi() != 1) {
            throw new IllegalArgumentException("Đơn vị cơ sở bắt buộc phải có tỷ lệ quy đổi bằng 1!");
        }
        if (qd.getGiaBan() == null || qd.getGiaBan().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá bán quy đổi không được âm!");
        }

        String maSP = qd.getSanPham().getMaSanPham().trim();
        String maDonVi = qd.getDonViTinh().getMaDonVi().trim();
        String tenDonVi = qd.getDonViTinh().getTenDonVi() != null ? qd.getDonViTinh().getTenDonVi().trim() : "";

        try {
            List<QuyDoiDonVi> existingList = sanPhamDAO.getQuyDoiBySanPham(maSP);
            for (QuyDoiDonVi existing : existingList) {
                if (existing.getDonViTinh() != null) {
                    String exMaDvt = existing.getDonViTinh().getMaDonVi();
                    String exTenDvt = existing.getDonViTinh().getTenDonVi();
                    if (exMaDvt != null && maDonVi.equalsIgnoreCase(exMaDvt.trim())) {
                        throw new IllegalArgumentException("Sản phẩm [" + maSP + "] đã có đơn vị tính [" + maDonVi + "]!");
                    }
                    if (!tenDonVi.isEmpty() && exTenDvt != null && tenDonVi.equalsIgnoreCase(exTenDvt.trim())) {
                        throw new IllegalArgumentException("Sản phẩm [" + maSP + "] đã có đơn vị quy đổi [" + tenDonVi + "]!");
                    }
                }
                if (qd.isLaDonViCoSo() && existing.isLaDonViCoSo()) {
                    throw new IllegalArgumentException("Sản phẩm [" + maSP + "] đã có đơn vị cơ sở, không thể thêm đơn vị cơ sở thứ hai!");
                }
            }
            return sanPhamDAO.insertQuyDoi(qd);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi themQuyDoi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Xóa đơn vị quy đổi theo mã (cấm xóa đơn vị cơ sở).
     */
    public boolean xoaQuyDoi(String maQuyDoi) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền xóa quy đổi đơn vị!");
        }
        if (maQuyDoi == null || maQuyDoi.isBlank()) {
            throw new IllegalArgumentException("Mã quy đổi cần xóa không được để trống!");
        }
        try {
            QuyDoiDonVi target = sanPhamDAO.getQuyDoiById(maQuyDoi.trim());
            if (target != null && target.isLaDonViCoSo()) {
                throw new IllegalArgumentException("Không thể xóa đơn vị tính cơ sở của sản phẩm!");
            }
            return sanPhamDAO.deleteQuyDoi(maQuyDoi.trim());
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi xoaQuyDoi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy toàn bộ danh sách lô hàng trong kho.
     */
    public List<LoHang> layDanhSachLoHang() {
        try {
            return loHangDAO.getAllLoHang();
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi layDanhSachLoHang: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Trừ tồn kho lô hàng theo mã số lô (xuất kho bán lẻ FEFO).
     */
    public boolean truTonKho(String soLo, int soLuong) {
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng trừ tồn kho phải lớn hơn 0!");
        }
        try {
            return loHangDAO.truTonKho(soLo.trim(), soLuong);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi truTonKho: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cộng trả tồn kho lô hàng theo mã số lô (đổi trả hoàn hàng vào kho).
     */
    public boolean congTonKho(String soLo, int soLuong) {
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng cộng tồn kho phải lớn hơn 0!");
        }
        try {
            return loHangDAO.congTonKho(soLo.trim(), soLuong);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi congTonKho: " + e.getMessage());
            return false;
        }
    }

    /**
     * Nhập lô hàng mới vào kho.
     */
    public boolean nhapLoHang(LoHang lh) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền nhập lô hàng mới!");
        }
        if (lh == null || lh.getSoLo() == null || lh.getSoLo().isBlank()
                || lh.getSanPham() == null || lh.getSanPham().getMaSanPham() == null || lh.getSanPham().getMaSanPham().isBlank()
                || lh.getNhaCungCap() == null || lh.getNhaCungCap().getMaNhaCungCap() == null || lh.getNhaCungCap().getMaNhaCungCap().isBlank()
                || lh.getNgaySanXuat() == null || lh.getHanSuDung() == null
                || !lh.getHanSuDung().isAfter(lh.getNgaySanXuat())
                || lh.getDonGiaNhapCoSo() == null || lh.getDonGiaNhapCoSo().signum() < 0
                || lh.getSoLuongNhap() <= 0 || lh.getSoLuongTon() < 0) {
            throw new IllegalArgumentException("Thông tin lô hàng nhập kho không hợp lệ!");
        }
        try {
            return loHangDAO.insertLoHang(lh);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi nhapLoHang: " + e.getMessage());
            return false;
        }
    }

    public boolean nhapSanPhamVaLoHang(SanPham sp, QuyDoiDonVi qd, LoHang lo) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền thực hiện nghiệp vụ nhập kho!");
        }
        try {
            boolean ok = nhapKhoDAO.nhapSanPhamVaLoHang(sp, qd, lo);
            if (ok && qd != null) {
                xuatBangTemHtml(null);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Transaction nhập kho thất bại: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cập nhật thông tin sản phẩm (tên, danh mục, mã vạch, đơn vị cơ sở, giá bán cơ sở, mô tả) và đồng bộ bảng tem HTML.
     */
    public boolean capNhatSanPham(SanPham sp) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền sửa thông tin sản phẩm!");
        }
        if (sp == null || sp.getMaSanPham() == null || sp.getMaSanPham().isBlank()
                || sp.getTenSanPham() == null || sp.getTenSanPham().isBlank()
                || sp.getGiaBanCoSo() == null || sp.getGiaBanCoSo().signum() < 0) {
            throw new IllegalArgumentException("Thông tin sản phẩm cập nhật không hợp lệ!");
        }
        try {
            String mv = sp.getMaVach() != null ? sp.getMaVach().trim() : "";
            if (!mv.isEmpty()) {
                String ownerSp = sanPhamDAO.findMaSanPhamByMaVach(mv);
                if (ownerSp != null && !ownerSp.equalsIgnoreCase(sp.getMaSanPham().trim())) {
                    throw new IllegalArgumentException("Mã vạch [" + mv + "] đã thuộc về sản phẩm [" + ownerSp + "]!");
                }
            }
            boolean ok = sanPhamDAO.updateSanPham(sp);
            if (ok) {
                xuatBangTemHtml(null);
            }
            return ok;
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi capNhatSanPham: " + e.getMessage());
            throw new IllegalStateException("Lỗi cập nhật sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa sản phẩm chưa phát sinh lô hàng/hóa đơn và đồng bộ bảng tem HTML.
     */
    public boolean xoaSanPham(String maSanPham) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền xóa sản phẩm!");
        }
        if (maSanPham == null || maSanPham.isBlank()) {
            throw new IllegalArgumentException("Mã sản phẩm cần xóa không được để trống!");
        }
        try {
            boolean ok = sanPhamDAO.deleteSanPham(maSanPham.trim());
            if (ok) {
                xuatBangTemHtml(null);
            }
            return ok;
        } catch (SQLException e) {
            if (e.getErrorCode() == 547 || (e.getMessage() != null && e.getMessage().contains("REFERENCE"))) {
                try {
                    boolean softOk = sanPhamDAO.ngungKinhDoanhSanPham(maSanPham.trim());
                    if (softOk) {
                        xuatBangTemHtml(null);
                    }
                    return softOk;
                } catch (SQLException ex2) {
                    System.err.println("[KhoLoHangBus] Lỗi ngungKinhDoanhSanPham: " + ex2.getMessage());
                    throw new IllegalStateException("Không thể ngừng kinh doanh sản phẩm: " + ex2.getMessage(), ex2);
                }
            }
            System.err.println("[KhoLoHangBus] Lỗi xoaSanPham: " + e.getMessage());
            throw new IllegalStateException("Không thể xóa sản phẩm: " + e.getMessage(), e);
        }
    }

    private static final String[] EAN8_L = {
            "0001101", "0011001", "0010011", "0111101", "0100011",
            "0110001", "0101111", "0111011", "0110111", "0001011"
    };
    private static final String[] EAN8_R = {
            "1110010", "1100110", "1101100", "1000010", "1011100",
            "1001110", "1010000", "1000100", "1001000", "1110100"
    };

    /**
     * Xuất/cập nhật bảng tem mã vạch HTML từ toàn bộ sản phẩm hiện có trong SQL Server.
     */
    public java.nio.file.Path xuatBangTemHtml(java.nio.file.Path outputPath) {
        java.nio.file.Path target = outputPath != null
                ? outputPath
                : java.nio.file.Path.of("docs", "BANG_TEM_MA_VACH_50_SP.html");
        try {
            List<SanPham> ds = sanPhamDAO.getAllSanPham();
            java.util.Map<String, String> catLabels = new java.util.TreeMap<>();
            java.util.Map<String, List<SanPham>> grouped = new java.util.TreeMap<>();
            for (SanPham sp : ds) {
                String maDM = sp.getDanhMucHang() != null && sp.getDanhMucHang().getMaDanhMuc() != null
                        ? sp.getDanhMucHang().getMaDanhMuc().trim() : "KHAC";
                String tenDM = sp.getDanhMucHang() != null && sp.getDanhMucHang().getTenDanhMuc() != null
                        ? sp.getDanhMucHang().getTenDanhMuc().trim() : "Chưa phân loại";
                catLabels.putIfAbsent(maDM, maDM.equals("KHAC") ? tenDM : (maDM + " — " + tenDM));
                grouped.computeIfAbsent(maDM, k -> new java.util.ArrayList<>()).add(sp);
            }

            StringBuilder catOptions = new StringBuilder();
            catOptions.append("<option value=\"\">Tất cả danh mục (").append(ds.size()).append(")</option>");
            StringBuilder sections = new StringBuilder();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,### đ");

            for (java.util.Map.Entry<String, List<SanPham>> entry : grouped.entrySet()) {
                String maDM = entry.getKey();
                List<SanPham> items = entry.getValue();
                String label = catLabels.get(maDM);
                catOptions.append("<option value=\"").append(escapeHtml(maDM)).append("\">")
                        .append(escapeHtml(label)).append(" (").append(items.size()).append(")</option>");

                sections.append("  <section class=\"cat-section\" data-cat=\"").append(escapeHtml(maDM)).append("\">\n")
                        .append("    <h3 class=\"cat-title\"><span>").append(escapeHtml(label))
                        .append("</span><span class=\"cat-count\">").append(items.size()).append(" sản phẩm</span></h3>\n")
                        .append("    <div class=\"grid\">\n");
                for (SanPham sp : items) {
                    String ma = sp.getMaSanPham() != null ? sp.getMaSanPham() : "";
                    String ten = sp.getTenSanPham() != null ? sp.getTenSanPham() : "";
                    String mv = sp.getMaVach() != null ? sp.getMaVach().trim() : "";
                    String tenDM = sp.getDanhMucHang() != null && sp.getDanhMucHang().getTenDanhMuc() != null
                            ? sp.getDanhMucHang().getTenDanhMuc().trim() : "";
                    long gia = sp.getGiaBanCoSo() != null ? sp.getGiaBanCoSo().longValue() : 0L;
                    String search = escapeHtml((ma + " " + ten + " " + mv + " " + maDM + " " + tenDM).toLowerCase());
                    String barcodeSvg = laMaEan8HopLe(mv)
                            ? renderEan8Svg(mv)
                            : ("<div style='padding:18px 0;font-family:Consolas,monospace;font-weight:700'>"
                                + escapeHtml(mv.isEmpty() ? ma : mv) + "</div>");
                    sections.append("      <div class=\"card\" data-search=\"").append(search).append("\">\n")
                            .append("        <div class=\"meta\"><span>").append(escapeHtml(ma))
                            .append(maDM.isEmpty() ? "" : " · " + escapeHtml(maDM))
                            .append("</span><span class=\"price\">").append(escapeHtml(df.format(gia)))
                            .append("</span></div>\n")
                            .append("        <div class=\"name\">").append(escapeHtml(ten)).append("</div>\n")
                            .append("        <div class=\"barcode\">").append(barcodeSvg).append("</div>\n")
                            .append("      </div>\n");
                }
                sections.append("    </div>\n  </section>\n");
            }

            String html = "<!DOCTYPE html>\n<html lang=\"vi\">\n<head>\n<meta charset=\"UTF-8\">\n"
                    + "<title>Bảng Tem Mã Vạch EAN-8 — " + ds.size() + " Sản Phẩm (N07 Pet Shop)</title>\n"
                    + "<style>\n"
                    + "  body { font-family: \"Segoe UI\", Arial, sans-serif; margin: 20px; background: #f8fafc; color: #0f172a; }\n"
                    + "  .toolbar { display: flex; gap: 12px; align-items: center; justify-content: space-between; margin-bottom: 16px; flex-wrap: wrap; }\n"
                    + "  .toolbar input, .toolbar select { padding: 8px 12px; border: 1px solid #cbd5e1; border-radius: 6px; font-size: 14px; background: #fff; }\n"
                    + "  .toolbar input { width: 280px; }\n"
                    + "  .toolbar button { padding: 8px 16px; background: #0f766e; color: #fff; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }\n"
                    + "  .cat-section { margin-bottom: 24px; }\n"
                    + "  .cat-title { display: flex; justify-content: space-between; align-items: center; margin: 0 0 10px 0; padding: 8px 12px; background: #e2e8f0; border-left: 4px solid #0f766e; border-radius: 6px; font-size: 15px; }\n"
                    + "  .cat-count { font-size: 12px; font-weight: 600; color: #0f766e; background: #ccfbf1; padding: 2px 8px; border-radius: 999px; }\n"
                    + "  .grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 12px; }\n"
                    + "  .card { background: #fff; border: 1px solid #cbd5e1; border-radius: 8px; padding: 10px 12px; break-inside: avoid; }\n"
                    + "  .meta { display: flex; justify-content: space-between; font-size: 11px; color: #475569; margin-bottom: 4px; }\n"
                    + "  .price { font-weight: 700; color: #0f766e; }\n"
                    + "  .name { font-size: 13px; font-weight: 600; min-height: 36px; margin-bottom: 6px; }\n"
                    + "  .barcode { text-align: center; }\n"
                    + "  @media print { .toolbar { display: none; } body { background: #fff; margin: 8px; } .cat-title { background: #f1f5f9; } }\n"
                    + "</style>\n</head>\n<body>\n"
                    + "  <div class=\"toolbar\">\n"
                    + "    <div>\n"
                    + "      <h2 style=\"margin:0 0 4px 0\">Bảng Tem Mã Vạch Nội Bộ EAN-8 (DKSSSSSC) — " + ds.size() + " Sản Phẩm</h2>\n"
                    + "      <small style=\"color:#475569\">Quét trực tiếp bằng iPhone Shortcuts, máy quét USB hoặc gõ tay tại ô POS [F2]</small>\n"
                    + "    </div>\n"
                    + "    <div style=\"display:flex;gap:8px;flex-wrap:wrap\">\n"
                    + "      <select id=\"cat\" onchange=\"filterCards()\">" + catOptions + "</select>\n"
                    + "      <input id=\"q\" type=\"search\" placeholder=\"Tìm mã SP, tên SP, danh mục, EAN-8...\" oninput=\"filterCards()\">\n"
                    + "      <button onclick=\"window.print()\">In bảng tem</button>\n"
                    + "    </div>\n"
                    + "  </div>\n"
                    + sections
                    + "  <script>\n"
                    + "    function filterCards() {\n"
                    + "      const q = document.getElementById('q').value.trim().toLowerCase();\n"
                    + "      const cat = document.getElementById('cat').value;\n"
                    + "      document.querySelectorAll('.cat-section').forEach(sec => {\n"
                    + "        const matchCat = !cat || sec.dataset.cat === cat;\n"
                    + "        let visibleCount = 0;\n"
                    + "        sec.querySelectorAll('.card').forEach(c => {\n"
                    + "          const show = matchCat && (!q || c.dataset.search.includes(q));\n"
                    + "          c.style.display = show ? '' : 'none';\n"
                    + "          if (show) visibleCount++;\n"
                    + "        });\n"
                    + "        sec.style.display = visibleCount > 0 ? '' : 'none';\n"
                    + "      });\n"
                    + "    }\n"
                    + "  </script>\n</body>\n</html>\n";
            if (target.getParent() != null) {
                java.nio.file.Files.createDirectories(target.getParent());
            }
            java.nio.file.Files.writeString(target, html, java.nio.charset.StandardCharsets.UTF_8);
            return target;
        } catch (Exception e) {
            System.err.println("[KhoLoHangBus] Không thể xuất bảng tem HTML: " + e.getMessage());
            return null;
        }
    }

    private static boolean laMaEan8HopLe(String code) {
        if (code == null || !code.matches("\\d{8}")) return false;
        int sum = 0;
        for (int i = 0; i < 7; i++) {
            int d = code.charAt(i) - '0';
            sum += (i % 2 == 0) ? (d * 3) : d;
        }
        return (code.charAt(7) - '0') == ((10 - (sum % 10)) % 10);
    }

    private static String renderEan8Svg(String code) {
        StringBuilder bits = new StringBuilder(67).append("101");
        for (int i = 0; i < 4; i++) bits.append(EAN8_L[code.charAt(i) - '0']);
        bits.append("01010");
        for (int i = 4; i < 8; i++) bits.append(EAN8_R[code.charAt(i) - '0']);
        bits.append("101");
        double mw = 2.4, qz = 10 * mw, w = qz * 2 + 67 * mw;
        StringBuilder rects = new StringBuilder();
        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '1') {
                boolean guard = (i < 3) || (i >= 31 && i < 36) || (i >= 64);
                int h = guard ? 62 : 52;
                rects.append(String.format(java.util.Locale.US,
                        "<rect x=\"%.1f\" y=\"4\" width=\"%.1f\" height=\"%d\"/>", qz + i * mw, mw, h));
            }
        }
        return String.format(java.util.Locale.US,
                "<svg viewBox=\"0 0 %.1f 78\" width=\"190\" height=\"72\" xmlns=\"http://www.w3.org/2000/svg\" style=\"background:#fff\">"
                        + "<g fill=\"#000\">%s</g>"
                        + "<text x=\"%.1f\" y=\"74\" text-anchor=\"middle\" font-family=\"Consolas,monospace\" font-size=\"12\" font-weight=\"700\" letter-spacing=\"2\">%s %s</text>"
                        + "</svg>",
                w, rects, w / 2.0, code.substring(0, 4), code.substring(4));
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /**
     * Cập nhật số lượng tồn kho thực tế khi kiểm kê (từ chối số lượng âm < 0).
     */
    public boolean capNhatSoLuongTon(String soLo, int soLuongMoi) {
        if (!utils.UserSession.isQuanLy()) {
            throw new SecurityException("Chỉ Quản lý (NVQL) mới có quyền điều chỉnh số lượng tồn kiểm kê!");
        }
        if (soLo == null || soLo.isBlank()) {
            throw new IllegalArgumentException("Số lô không được để trống!");
        }
        if (soLuongMoi < 0) {
            throw new IllegalArgumentException("Số lượng tồn thực tế không được nhỏ hơn 0!");
        }
        try {
            return loHangDAO.capNhatSoLuongTon(soLo.trim(), soLuongMoi);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Lỗi capNhatSoLuongTon: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lấy danh sách các lô hàng cảnh báo hạn dùng (hết hạn hoặc còn <= 60 ngày).
     */
    public List<LoHang> layDanhSachLoCanhBaoHanDung() {
        List<LoHang> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (LoHang lh : layDanhSachLoHang()) {
            if (lh.getHanSuDung() != null && lh.getSoLuongTon() > 0) {
                long days = ChronoUnit.DAYS.between(today, lh.getHanSuDung());
                if (days <= 60) {
                    result.add(lh);
                }
            }
        }
        return result;
    }

    /**
     * Đếm tổng số lượng lô hàng cảnh báo hạn sử dụng (hạn dùng <= 60 ngày).
     */
    public int demSoLoCanhBaoHanDung() {
        return layDanhSachLoCanhBaoHanDung().size();
    }

    // note lai: may ham nghiep vu kiem tra han FEFO va tinh ton kho chuyen tu entity sang day
    // entity LoHang va SanPham chi thuan chua thuoc tinh khai bao, khong de logic tinh toan
    public static boolean isHetHan(LoHang lo) {
        if (lo == null || lo.getHanSuDung() == null) return false;
        return LocalDate.now().isAfter(lo.getHanSuDung());
    }

    public static String canhBaoHanSuDung(LoHang lo) {
        if (lo == null || lo.getHanSuDung() == null) return "Bình thường";
        LocalDate homNay = LocalDate.now();
        if (homNay.isAfter(lo.getHanSuDung())) return "Đã hết hạn";
        if (homNay.plusDays(30).isAfter(lo.getHanSuDung())) return "Sắp hết hạn (<30 ngày)";
        return "Bình thường";
    }

    public static int tinhTongTonKhaDung(SanPham sp, List<LoHang> dsLoHang) {
        if (dsLoHang == null || dsLoHang.isEmpty()) return 0;
        String maSPFilter = (sp != null && sp.getMaSanPham() != null && !sp.getMaSanPham().isBlank())
                ? sp.getMaSanPham().trim() : null;
        int tong = 0;
        for (LoHang lo : dsLoHang) {
            if (lo != null && !isHetHan(lo) && lo.getSoLuongTon() > 0) {
                if (maSPFilter != null) {
                    if (lo.getSanPham() == null || lo.getSanPham().getMaSanPham() == null
                            || !maSPFilter.equalsIgnoreCase(lo.getSanPham().getMaSanPham().trim())) {
                        continue;
                    }
                }
                tong += lo.getSoLuongTon();
            }
        }
        return tong;
    }
}
