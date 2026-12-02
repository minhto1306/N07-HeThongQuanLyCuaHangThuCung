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
            return nhapKhoDAO.nhapSanPhamVaLoHang(sp, qd, lo);
        } catch (SQLException e) {
            System.err.println("[KhoLoHangBus] Transaction nhập kho thất bại: " + e.getMessage());
            return false;
        }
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
