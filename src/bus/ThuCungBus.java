package bus;

import dao.DichVuDAO;
import dao.LichHenDAO;
import dao.ThuCungDAO;
import entity.*;
import utils.TrangThaiCuocHen;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Controller điều phối quản lý Thú cưng, Hồ sơ Microchip, Kiểm tra thể trạng & Lịch hẹn dịch vụ.
 * Nạp và lưu trữ 100% dữ liệu thực từ CSDL Microsoft SQL Server qua DAO.
 */
public class ThuCungBus {

    private final ThuCungDAO thuCungDAO;
    private final LichHenDAO lichHenDAO;
    private volatile String lastError = "";

    public ThuCungBus() {
        this.thuCungDAO = new ThuCungDAO();
        this.lichHenDAO = new LichHenDAO();
    }

    public String getLastError() {
        return lastError;
    }

    // Nạp toàn bộ hồ sơ thú cưng từ CSDL lên, nếu lỗi thì trả về danh sách rỗng để UI không bị NullPointerException
    public List<HoSoThuCung> layDanhSachHoSoThuCung() {
        return layDanhSachHoSoThuCung(10);
    }

    public List<HoSoThuCung> layDanhSachHoSoThuCung(int limit) {
        try {
            List<HoSoThuCung> dbList = thuCungDAO.getAllHoSoThuCung(limit);
            return dbList != null ? dbList : Collections.emptyList();
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi lấy HoSoThuCung từ CSDL: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<HoSoThuCung> timKiemHoSoThuCung(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return layDanhSachHoSoThuCung(10);
        }
        try {
            return thuCungDAO.timKiemHoSoThuCung(keyword.trim(), 20);
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi tìm kiếm HoSoThuCung: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public HoSoThuCung layHoSoTheoMaThuCung(String maThuCung) {
        if (maThuCung == null || maThuCung.trim().isEmpty()) {
            return null;
        }
        try {
            return thuCungDAO.getHoSoThuCungByMaThuCung(maThuCung.trim());
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi lấy HoSoThuCung theo mã thú cưng: " + e.getMessage());
            return null;
        }
    }

    public List<HoSoThuCung> timHoSoTheoSoDienThoai(String soDienThoai) {
        if (soDienThoai == null || soDienThoai.isBlank()) return Collections.emptyList();
        String sdt = soDienThoai.trim();
        List<HoSoThuCung> result = new ArrayList<>();
        try {
            List<HoSoThuCung> candidates = thuCungDAO.timKiemHoSoThuCung(sdt, 200);
            for (HoSoThuCung hs : candidates) {
                String sdtKh = hs.getKhachHang() != null && hs.getKhachHang().getSoDienThoai() != null
                        ? hs.getKhachHang().getSoDienThoai().trim()
                        : "";
                if (sdt.equals(sdtKh) && "Đang nuôi".equalsIgnoreCase(hs.getTrangThaiNuoi())) {
                    result.add(hs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi tìm HoSoThuCung theo SĐT: " + e.getMessage());
        }
        return result;
    }

    private boolean validateThuCung(ThuCung tc) {
        if (tc == null) {
            lastError = "Thông tin thú cưng không hợp lệ.";
            return false;
        }
        if (tc.getNgaySinh() != null && tc.getNgaySinh().isAfter(LocalDate.now())) {
            lastError = "Ngày sinh thú cưng không được lớn hơn ngày hiện tại.";
            return false;
        }
        return true;
    }

    // Tiếp nhận thú cưng mới: kiểm tra chủ nuôi trước, nếu là khách mới toanh chưa có hồ sơ thì tự động tạo nhanh khách hàng rồi mới gắn bé vào
    public boolean themThuCung(ThuCung tc, String maKhachHang, String soMicrochip) {
        if (!validateThuCung(tc)) return false;
        try {
            dao.KhachHangDAO khDao = new dao.KhachHangDAO();
            KhachHang kh = khDao.findByMaKhachHang(maKhachHang);
            if (kh == null) {
                String maKhMoi = (maKhachHang != null && !maKhachHang.trim().isEmpty())
                        ? maKhachHang.trim()
                        : utils.MaTuSinhHelper.sinhMaKhachHang();
                kh = new KhachHang(maKhMoi, "Khách hàng " + maKhMoi, "0900000" + maKhMoi.replaceAll("\\D+", ""), 0);
                khDao.insert(kh);
            }
            return thuCungDAO.insertThuCung(tc, kh.getMaKhachHang(), soMicrochip);
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi thêm thú cưng CSDL: " + e.getMessage());
            return false;
        }
    }

    // Tiếp nhận thú cưng mới kèm tra cứu/tạo khách hàng tự động theo SĐT & tên chủ nuôi
    public boolean themThuCungTheoSdtChu(ThuCung tc, String tenChu, String sdtChu, String soMicrochip) {
        if (!validateThuCung(tc)) return false;
        try {
            dao.KhachHangDAO khDao = new dao.KhachHangDAO();
            KhachHang kh = null;
            if (sdtChu != null && !sdtChu.trim().isEmpty()) {
                kh = khDao.findBySoDienThoai(sdtChu.trim());
            }
            if (kh == null) {
                String maKhMoi = utils.MaTuSinhHelper.sinhMaKhachHang();
                String hoTen = (tenChu != null && !tenChu.trim().isEmpty()) ? tenChu.trim() : ("Khách hàng " + maKhMoi);
                String sdt = (sdtChu != null && !sdtChu.trim().isEmpty()) ? sdtChu.trim() : ("0900000" + maKhMoi.replaceAll("\\D+", ""));
                kh = new KhachHang(maKhMoi, hoTen, sdt, 0);
                khDao.insert(kh);
            }
            return thuCungDAO.insertThuCung(tc, kh.getMaKhachHang(), soMicrochip);
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi thêm thú cưng theo SĐT chủ: " + e.getMessage());
            return false;
        }
    }

    public ThuCung layThuCungById(String maThuCung) {
        if (maThuCung == null || maThuCung.isBlank()) return null;
        try {
            return thuCungDAO.getThuCungById(maThuCung.trim());
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi layThuCungById: " + e.getMessage());
            return null;
        }
    }

    public boolean capNhatThuCung(ThuCung tc) {
        if (!validateThuCung(tc)) return false;
        try {
            return thuCungDAO.updateThuCung(tc);
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi cập nhật thú cưng: " + e.getMessage());
            throw new IllegalStateException("Không thể cập nhật thú cưng: " + e.getMessage(), e);
        }
    }

    public boolean xoaThuCung(String maThuCung) {
        if (maThuCung == null || maThuCung.isBlank()) {
            throw new IllegalArgumentException("Mã thú cưng cần xóa không được để trống!");
        }
        try {
            return thuCungDAO.deleteThuCung(maThuCung.trim());
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi xóa thú cưng: " + e.getMessage());
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    // Lấy lịch sử khám, tiêm chủng và theo dõi thể trạng định kỳ của các bé cưng
    public List<HoSoSucKhoe> layDanhSachHoSoSucKhoe() {
        return layDanhSachHoSoSucKhoe(10);
    }

    public List<HoSoSucKhoe> layDanhSachHoSoSucKhoe(int limit) {
        try {
            List<HoSoSucKhoe> dbList = thuCungDAO.getAllHoSoSucKhoe(limit);
            return dbList != null ? dbList : Collections.emptyList();
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi lấy HoSoSucKhoe từ CSDL: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    // Ghi sổ theo dõi sức khỏe: cân nặng, nhiệt độ, lịch tiêm vaccine, triệu chứng bệnh
    public boolean themHoSoSucKhoe(HoSoSucKhoe sk) {
        try {
            // Nếu bé cưng chưa được đăng ký trong CSDL thì tạo trước một mã thú cưng dự phòng
            if (sk.getThuCung() != null && thuCungDAO.getThuCungById(sk.getThuCung().getMaThuCung()) == null) {
                thuCungDAO.insertThuCung(sk.getThuCung(), "KH001", null);
            }
            return thuCungDAO.insertHoSoSucKhoe(sk);
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi thêm HoSoSucKhoe CSDL: " + e.getMessage());
            return false;
        }
    }

    // Lấy toàn bộ danh sách lịch hẹn Spa, Grooming và khám bệnh để hiển thị lên bảng quản lý lịch
    public List<LichHen> layDanhSachLichHen() {
        try {
            List<LichHen> dbList = lichHenDAO.getAllLichHen();
            return dbList != null ? dbList : Collections.emptyList();
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi lấy LichHen từ CSDL: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public LichHen layLichHenTheoMa(String maLichHen) {
        if (maLichHen == null || maLichHen.trim().isEmpty()) {
            return null;
        }
        try {
            return lichHenDAO.getById(maLichHen.trim());
        } catch (SQLException e) {
            System.err.println("[ThuCungBus] Lỗi lấy LichHen theo mã: " + e.getMessage());
            return null;
        }
    }

    public boolean laLichHenDaThanhToan(String maLichHen) {
        LichHen lh = layLichHenTheoMa(maLichHen);
        return lh != null && lh.getMaHoaDon() != null && !lh.getMaHoaDon().trim().isEmpty();
    }

    private int resolveThoiLuongDichVu(DichVu dv) {
        if (dv != null && dv.getThoiLuongPhut() > 0) {
            return Math.max(15, dv.getThoiLuongPhut());
        }
        if (dv != null && dv.getMaDichVu() != null && !dv.getMaDichVu().trim().isEmpty()) {
            try {
                DichVu dbDv = new DichVuDAO().getDichVuById(dv.getMaDichVu().trim());
                if (dbDv != null && dbDv.getThoiLuongPhut() > 0) {
                    dv.setThoiLuongPhut(dbDv.getThoiLuongPhut());
                    return Math.max(15, dbDv.getThoiLuongPhut());
                }
            } catch (SQLException ignored) {}
        }
        return 45;
    }

    // Đặt lịch hẹn mới: kiểm tra giờ hoạt động (08:00-20:00), trùng lịch thú cưng/KTV, và liên kết khách hàng
    public boolean datLichHenMoi(LichHen lh) {
        lastError = "";
        if (lh == null || lh.getNgayHen() == null || lh.getKhachHang() == null) {
            lastError = "Thông tin lịch hẹn, ngày giờ hẹn hoặc khách hàng không hợp lệ!";
            return false;
        }
        LocalDateTime ngayHen = lh.getNgayHen();
        List<ChiTietLichHen> dsChiTiet = lh.getDsChiTiet();

        try {
            // 1. Kiểm tra giờ mở cửa (08:00 - 20:00) & trùng KTV trước khi tạo khách/thú cưng mới
            if (dsChiTiet == null || dsChiTiet.isEmpty()) {
                if (!LichHenDAO.namTrongKhungGioLamViec(ngayHen, 45)) {
                    lastError = "Giờ hẹn phải nằm trong khung giờ phục vụ 08:00 - 20:00!";
                    return false;
                }
            } else {
                Set<String> ktvSet = new HashSet<>();
                for (ChiTietLichHen ct : dsChiTiet) {
                    if (ct == null || ct.getDichVu() == null) {
                        lastError = "Chi tiết lịch hẹn thiếu thông tin dịch vụ!";
                        return false;
                    }
                    int dur = resolveThoiLuongDichVu(ct.getDichVu());
                    if (!LichHenDAO.namTrongKhungGioLamViec(ngayHen, dur)) {
                        lastError = "Khung giờ hẹn (bao gồm thời lượng " + dur + " phút) vượt ngoài giờ đóng cửa 20:00 hoặc trước 08:00!";
                        return false;
                    }
                    if (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien() != null
                            && !ct.getKtvChiDinh().getMaNhanVien().trim().isEmpty()) {
                        String maKtv = ct.getKtvChiDinh().getMaNhanVien().trim();
                        if (!ktvSet.add(maKtv)) {
                            lastError = "Kỹ thuật viên [" + maKtv + "] không thể phục vụ 2 dịch vụ cùng thời điểm!";
                            return false;
                        }
                        if (lichHenDAO.kiemTraTrungLich(maKtv, ngayHen, dur)) {
                            lastError = "Kỹ thuật viên [" + maKtv + "] đã có lịch hẹn trùng khung giờ này!";
                            return false;
                        }
                    }
                }
            }

            dao.KhachHangDAO khDao = new dao.KhachHangDAO();
            KhachHang kh = lh.getKhachHang();
            // Ưu tiên tìm khách hàng theo số điện thoại trước
            KhachHang bySdt = kh.getSoDienThoai() != null ? khDao.findBySoDienThoai(kh.getSoDienThoai()) : null;
            if (bySdt != null) {
                lh.setKhachHang(bySdt);
                kh = bySdt;
            } else if (kh.getMaKhachHang() == null || khDao.findByMaKhachHang(kh.getMaKhachHang()) == null) {
                // Nếu là khách mới thì lưu thông tin liên hệ vào danh mục khách hàng
                khDao.insert(kh);
            }

            if (dsChiTiet != null) {
                // Kiểm tra từng bé cưng trong phiếu hẹn, đảm bảo bé nào cũng có thông tin định danh
                List<ThuCung> thuCungCuaKhach = kh != null
                        ? thuCungDAO.getThuCungByKhachHang(kh.getMaKhachHang())
                        : Collections.emptyList();
                for (ChiTietLichHen ct : dsChiTiet) {
                    ThuCung tc = ct.getThuCung();
                    if (tc == null) continue;
                    ThuCung daCo = thuCungCuaKhach.stream()
                            .filter(x -> x.getTenThuCung() != null && tc.getTenThuCung() != null
                                    && x.getTenThuCung().trim().equalsIgnoreCase(tc.getTenThuCung().trim()))
                            .findFirst().orElse(null);
                    if (daCo != null) {
                        // Dùng lại đúng mã hồ sơ để giữ bệnh án, dị ứng và lịch sử tiêm.
                        ct.setThuCung(daCo);
                    } else if (thuCungDAO.getThuCungById(tc.getMaThuCung()) == null) {
                        String maKH = kh != null ? kh.getMaKhachHang() : "KH001";
                        if (!thuCungDAO.insertThuCung(tc, maKH, null)) {
                            lastError = "Không thể lưu hồ sơ thú cưng mới trước khi đặt lịch!";
                            return false;
                        }
                        thuCungCuaKhach.add(tc);
                    }

                    int dur = resolveThoiLuongDichVu(ct.getDichVu());
                    if (lichHenDAO.kiemTraTrungLichThuCung(ct.getThuCung().getMaThuCung(), ngayHen, dur)) {
                        lastError = "Thú cưng [" + ct.getThuCung().getTenThuCung() + "] đã có lịch hẹn trùng khung giờ này!";
                        return false;
                    }
                }
            }
            return lichHenDAO.insertLichHen(lh);
        } catch (SQLException e) {
            lastError = e.getMessage();
            System.err.println("[ThuCungBus] Lỗi đặt lịch hẹn CSDL: " + e.getMessage());
            return false;
        }
    }

    // Cập nhật tiến độ lịch hẹn (Chờ tiếp nhận -> Đang phục vụ -> Đã hoàn thành; hoặc Hủy khi chưa xuất hóa đơn)
    public boolean capNhatTrangThaiLichHen(String maLichHen, String trangThaiMoi) {
        lastError = "";
        if (maLichHen == null || maLichHen.trim().isEmpty()) {
            lastError = "Mã lịch hẹn không hợp lệ!";
            return false;
        }
        TrangThaiCuocHen target = LichHenDAO.chuanHoaTrangThai(trangThaiMoi);
        if (target == null) {
            lastError = "Trạng thái đích không hợp lệ: " + trangThaiMoi;
            return false;
        }
        if (target == TrangThaiCuocHen.CHO_TIEP_NHAN) {
            lastError = "Không thể chuyển ngược lịch hẹn về trạng thái Chờ tiếp nhận!";
            return false;
        }
        try {
            LichHen current = lichHenDAO.getById(maLichHen.trim());
            if (current == null) {
                lastError = "Không tìm thấy lịch hẹn [" + maLichHen + "] trong CSDL!";
                return false;
            }
            TrangThaiCuocHen curSt = LichHenDAO.chuanHoaTrangThai(current.getTrangThaiLichHen());
            if (curSt == TrangThaiCuocHen.HOAN_THANH || curSt == TrangThaiCuocHen.HUY) {
                lastError = "Lịch hẹn [" + maLichHen + "] đã ở trạng thái kết thúc (" + current.getTrangThaiLichHen() + "), không thể thay đổi!";
                return false;
            }
            if (target == TrangThaiCuocHen.HOAN_THANH && curSt != TrangThaiCuocHen.DANG_THUC_HIEN) {
                lastError = "Lịch hẹn [" + maLichHen + "] phải chuyển sang 'Đang phục vụ' trước khi 'Hoàn thành'!";
                return false;
            }
            if (target == TrangThaiCuocHen.HUY && current.getMaHoaDon() != null && !current.getMaHoaDon().trim().isEmpty()) {
                lastError = "Lịch hẹn [" + maLichHen + "] đã gắn hóa đơn [" + current.getMaHoaDon() + "], không thể hủy!";
                return false;
            }
            boolean ok = lichHenDAO.capNhatTrangThai(maLichHen, trangThaiMoi);
            if (!ok) {
                lastError = "Trạng thái lịch hẹn [" + maLichHen + "] vừa thay đổi bởi phiên làm việc khác, vui lòng tải lại!";
            }
            return ok;
        } catch (Exception e) {
            lastError = e.getMessage();
            System.err.println("[ThuCungBus] Lỗi cập nhật trạng thái lịch hẹn CSDL: " + e.getMessage());
            return false;
        }
    }

    // Chỉ định kỹ thuật viên chăm sóc cho dịch vụ của bé, để lát tính đúng 10% hoa hồng trên hóa đơn
    public boolean phanCongKtv(String maLichHen, String maThuCung, String maDichVu, String maKtv) {
        lastError = "";
        try {
            boolean ok = lichHenDAO.capNhatKtvChiDinh(maLichHen, maThuCung, maDichVu, maKtv);
            if (!ok) {
                lastError = "Không thể phân công KTV cho chi tiết lịch hẹn này!";
            }
            return ok;
        } catch (Exception e) {
            lastError = e.getMessage();
            System.err.println("[ThuCungBus] Lỗi phân công KTV CSDL: " + e.getMessage());
            return false;
        }
    }
}
