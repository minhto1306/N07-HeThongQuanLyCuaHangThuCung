package bus;

import dao.TheSpaPassDAO;
import entity.TheSpaPass;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller Quản lý Thẻ Gói Spa Pass (Punch Card).
 * Quản lý tra cứu theo SĐT khách, kích hoạt thẻ mới khi mua tại POS, và trừ số buổi khi sử dụng.
 * Lưu trữ bền vững xuống CSDL SQL Server qua TheSpaPassDAO.
 */
public class SpaPassBus {

    private static final List<TheSpaPass> DANH_SACH_THE = new ArrayList<>();
    private static final TheSpaPassDAO dao = new TheSpaPassDAO();
    private static volatile String lastError = "";

    public static String getLastError() {
        return lastError;
    }

    static {
        dongBoDuLieuTuDatabase();
    }

    public static synchronized void dongBoDuLieuTuDatabase() {
        try {
            List<TheSpaPass> dbList = dao.getAllTheSpaPass();
            if (dbList != null && !dbList.isEmpty()) {
                DANH_SACH_THE.clear();
                DANH_SACH_THE.addAll(dbList);
                return;
            }
        } catch (Exception e) {
            System.err.println("[SpaPassBus] Cảnh báo kết nối CSDL TheSpaPass: " + e.getMessage());
        }

        // Không tự tạo thẻ miễn phí khi CSDL rỗng/mất kết nối.
        DANH_SACH_THE.clear();
    }

    /**
     * Tra cứu Thẻ Spa Pass còn hiệu lực của khách hàng theo Số điện thoại.
     */
    public TheSpaPass timTheKhaDung(String sdt) {
        if (sdt == null || sdt.trim().isEmpty()) return null;
        String cleanSdt = sdt.trim();
        for (TheSpaPass the : DANH_SACH_THE) {
            if (the.getSdtKhachHang().equals(cleanSdt) && coTheSuDung(the)) {
                return the;
            }
        }
        try {
            TheSpaPass fromDb = dao.getTheSpaPassBySdt(cleanSdt);
            if (fromDb != null && coTheSuDung(fromDb)) {
                DANH_SACH_THE.removeIf(t -> t.getMaThe().equalsIgnoreCase(fromDb.getMaThe()));
                DANH_SACH_THE.add(0, fromDb);
                return fromDb;
            }
        } catch (Exception ignored) {}
        return null;
    }

    /**
     * Sử dụng 1 buổi trong Thẻ Spa Pass của khách hàng.
     */
    public boolean suDungMotBuoi(String sdt) {
        System.err.println("[SpaPassBus] Từ chối trừ lượt ngoài giao dịch hóa đơn POS");
        return false;
    }

    public boolean suDungMotBuoi(String maTheOrSdt, String maHD, String ghiChu) {
        if (maTheOrSdt == null) return false;
        for (TheSpaPass the : DANH_SACH_THE) {
            if ((maTheOrSdt.equalsIgnoreCase(the.getMaThe()) || maTheOrSdt.equalsIgnoreCase(the.getSdtKhachHang())) && coTheSuDung(the)) {
                try {
                    boolean ok = dao.suDungMotBuoi(the.getMaThe(), maHD,
                            utils.UserSession.getUserId(), ghiChu);
                    if (ok) {
                        dongBoDuLieuTuDatabase();
                        return true;
                    }
                } catch (Exception e) {
                    System.err.println("[SpaPassBus] Lỗi trừ lượt/ghi lịch sử: " + e.getMessage());
                }
                return false;
            }
        }
        return false;
    }

    /**
     * Từ chối phát hành thẻ không gắn hóa đơn đã thanh toán (PASS-01 fail-closed).
     */
    public static synchronized TheSpaPass kichHoatTheMoi(String sdt, String tenKhach, String tenGoi, int soBuoi, long donGia) {
        lastError = "Từ chối kích hoạt Thẻ Spa Pass không gắn mã hóa đơn đã thanh toán (maHoaDonKichHoat)!";
        System.err.println("[SpaPassBus] " + lastError);
        return null;
    }

    /**
     * Kích hoạt Thẻ Spa Pass mới khi khách hàng đã thanh toán gói tại quầy POS (có maHoaDonKichHoat hợp lệ).
     */
    public static synchronized TheSpaPass kichHoatTheMoi(String sdt, String tenKhach, String tenGoi, int soBuoi, long donGia, String maHoaDonKichHoat) {
        lastError = "";
        if (sdt == null || !sdt.trim().matches("^0\\d{9}$")) {
            lastError = "Số điện thoại không hợp lệ (cần 10 chữ số bắt đầu bằng 0)!";
            System.err.println("[SpaPassBus] " + lastError);
            return null;
        }
        if (soBuoi <= 0 || donGia <= 0) {
            lastError = "Số buổi hoặc đơn giá gói không hợp lệ!";
            System.err.println("[SpaPassBus] " + lastError);
            return null;
        }
        if (maHoaDonKichHoat == null || maHoaDonKichHoat.trim().isEmpty()) {
            lastError = "Bắt buộc phải nhập mã hóa đơn đã thanh toán để kích hoạt Thẻ Spa Pass!";
            System.err.println("[SpaPassBus] " + lastError);
            return null;
        }
        String cleanSdt = sdt.trim();
        String maHD = maHoaDonKichHoat.trim();
        String maThe = utils.MaTuSinhHelper.sinhMaTheSpaPass(cleanSdt);
        try {
            while (dao.findByMaThe(maThe) != null) {
                maThe = utils.MaTuSinhHelper.sinhMaTheSpaPass(cleanSdt);
            }
        } catch (Exception ignored) {}

        TheSpaPass the = new TheSpaPass(
                maThe,
                cleanSdt,
                tenKhach != null ? tenKhach.trim() : "",
                tenGoi,
                soBuoi,
                0,
                donGia,
                java.time.LocalDate.now(),
                java.time.LocalDate.now().plusMonths(6)
        );
        the.setSoBuoiDaDung(0);
        the.setTrangThai("ĐANG HOẠT ĐỘNG");
        the.setMaHoaDonKichHoat(maHD);
        try {
            boolean ok = dao.insertTheSpaPass(the);
            if (ok) {
                dongBoDuLieuTuDatabase();
                return the;
            }
            lastError = "Không thể lưu Thẻ Spa Pass xuống CSDL!";
        } catch (Exception e) {
            lastError = e.getMessage();
            System.err.println("[SpaPassBus] Lỗi lưu TheSpaPass xuống CSDL: " + e.getMessage());
        }
        return null;
    }

    /**
     * Lấy toàn bộ danh sách thẻ Spa Pass (phục vụ đối soát và báo cáo).
     */
    public static synchronized List<TheSpaPass> layTatCaThe() {
        return new ArrayList<>(DANH_SACH_THE);
    }

    public static synchronized TheSpaPass timTheTheoMa(String maThe) {
        if (maThe == null || maThe.trim().isEmpty()) return null;
        for (TheSpaPass the : DANH_SACH_THE) {
            if (maThe.trim().equalsIgnoreCase(the.getMaThe())) {
                return the;
            }
        }
        return null;
    }

    public static synchronized boolean napThemBuoiChoThe(String maThe, int soBuoi, int soNgayGiaHan) {
        lastError = "Bắt buộc phải nhập mã hóa đơn đã thanh toán tại POS để nạp thêm buổi / gia hạn Thẻ Spa Pass!";
        System.err.println("[SpaPassBus] " + lastError);
        return false;
    }

    public static synchronized boolean napThemBuoiChoThe(String maThe, int soBuoi, int soNgayGiaHan, String maHoaDon) {
        lastError = "";
        if (maThe == null || maThe.trim().isEmpty()) {
            lastError = "Mã thẻ Spa Pass không được để trống!";
            return false;
        }
        if (maHoaDon == null || maHoaDon.trim().isEmpty()) {
            lastError = "Bắt buộc phải nhập mã hóa đơn đã thanh toán tại POS để nạp thêm buổi / gia hạn!";
            return false;
        }
        if (soBuoi <= 0 && soNgayGiaHan <= 0) {
            lastError = "Số buổi nạp thêm hoặc số ngày gia hạn phải lớn hơn 0!";
            return false;
        }
        if (soBuoi < 0 || soNgayGiaHan < 0) {
            lastError = "Số buổi hoặc số ngày gia hạn không được âm!";
            return false;
        }
        TheSpaPass the = timTheTheoMa(maThe);
        if (the == null) {
            lastError = "Không tìm thấy thẻ [" + maThe + "]!";
            return false;
        }

        int oldTongBuoi = the.getTongSoBuoi();
        java.time.LocalDate oldNgayHetHan = the.getNgayHetHan();
        String oldTrangThai = the.getTrangThai();

        if (soBuoi > 0) {
            the.setTongSoBuoi(the.getTongSoBuoi() + soBuoi);
        }
        if (soNgayGiaHan > 0) {
            the.setNgayHetHan(the.getNgayHetHan() != null ? the.getNgayHetHan().plusDays(soNgayGiaHan) : java.time.LocalDate.now().plusDays(soNgayGiaHan));
        }
        capNhatTrangThai(the);

        try {
            boolean ok = dao.updateTheSpaPassWithInvoice(the, maHoaDon.trim());
            if (ok) {
                dongBoDuLieuTuDatabase();
                return true;
            }
            lastError = "Không thể cập nhật Thẻ Spa Pass xuống CSDL!";
        } catch (Exception e) {
            lastError = e.getMessage();
            System.err.println("[SpaPassBus] Lỗi cập nhật TheSpaPass: " + e.getMessage());
        }

        // Rollback memory if DB update fails
        the.setTongSoBuoi(oldTongBuoi);
        the.setNgayHetHan(oldNgayHetHan);
        the.setTrangThai(oldTrangThai);
        return false;
    }

    public static int tinhSoBuoiConLai(TheSpaPass the) {
        if (the == null) return 0;
        return Math.max(0, the.getTongSoBuoi() - the.getSoBuoiDaDung());
    }

    // note lai: logic trang thai va kiem tra the con dung duoc khong chuyen tu entity sang BUS
    // entity TheSpaPass chi thuan POJO chua data thoi
    public static void capNhatTrangThai(TheSpaPass the) {
        if (the == null) return;
        if (tinhSoBuoiConLai(the) <= 0) {
            the.setTrangThai("ĐÃ HẾT LƯỢT");
        } else if (the.getNgayHetHan() != null && java.time.LocalDate.now().isAfter(the.getNgayHetHan())) {
            the.setTrangThai("HẾT HẠN SỬ DỤNG");
        } else {
            the.setTrangThai("ĐANG HOẠT ĐỘNG");
        }
    }

    public static boolean isKhaDung(TheSpaPass the) {
        return coTheSuDung(the);
    }

    public static boolean coTheSuDung(TheSpaPass the) {
        if (the == null) return false;
        capNhatTrangThai(the);
        return "ĐANG HOẠT ĐỘNG".equalsIgnoreCase(the.getTrangThai()) && tinhSoBuoiConLai(the) > 0;
    }
}
