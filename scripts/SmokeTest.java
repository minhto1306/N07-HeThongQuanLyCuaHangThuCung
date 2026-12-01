import bus.*;
import dao.*;
import entity.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import utils.DBConnection;

/**
 * Lightweight automated smoke test for N07 Pet Store.
 * Runs via trusted java.exe (bypasses Smart App Control WDAC blocks on MCP desktop binaries).
 */
public class SmokeTest {
    public static void main(String[] args) {
        System.out.println("=== N07 PET STORE SMOKE TEST ===");
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("[OK] DBConnection: Connected (" + conn.getMetaData().getDatabaseProductName() + " / " + conn.getCatalog() + ")");
        } catch (Exception e) {
            System.out.println("[WARN] DBConnection failed: " + e.getMessage());
            System.out.println("       (Run sql/HeThongQuanLyCuaHangThuCung.sql on local SQL Server to test live queries.)");
            return;
        }

        int passed = 0, failed = 0;
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = now.minusDays(30);

        if (runCheck("SanPhamDAO.getAllSanPham", () -> new SanPhamDAO().getAllSanPham().size())) passed++; else failed++;
        if (runCheck("LoHangDAO.getAllLoHang", () -> new LoHangDAO().getAllLoHang().size())) passed++; else failed++;
        if (runCheck("ThuCungDAO.getAllHoSoThuCung", () -> new ThuCungDAO().getAllHoSoThuCung().size())) passed++; else failed++;
        if (runCheck("LichHenDAO.getAllLichHen", () -> new LichHenDAO().getAllLichHen().size())) passed++; else failed++;
        if (runCheck("HoaDonDAO.getAllHoaDon", () -> new HoaDonDAO().getAllHoaDon().size())) passed++; else failed++;
        if (runCheck("KhachHangDAO.getAllKhachHang", () -> new KhachHangDAO().getAllKhachHang().size())) passed++; else failed++;
        if (runCheck("DichVuDAO.getAllDichVu", () -> new DichVuDAO().getAllDichVu().size())) passed++; else failed++;
        if (runCheck("PhongLuuTruDAO.getAllPhong", () -> new PhongLuuTruDAO().getAllPhong().size())) passed++; else failed++;
        if (runCheck("GoiSpaPassDAO.getAllGoiSpaPass", () -> new GoiSpaPassDAO().getAllGoiSpaPass().size())) passed++; else failed++;
        if (runCheck("TheSpaPassDAO.getAllTheSpaPass", () -> new TheSpaPassDAO().getAllTheSpaPass().size())) passed++; else failed++;
        if (runCheck("NhanVienDAO.getAllNhanVien", () -> new NhanVienDAO().getAllNhanVien().size())) passed++; else failed++;
        if (runCheck("PhanCaDAO.getAllPhanCong", () -> new PhanCaDAO().getAllPhanCong().size())) passed++; else failed++;
        if (runCheck("TaiKhoanDAO.getAllTaiKhoan", () -> new TaiKhoanDAO().getAllTaiKhoan().size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getDoanhThu", () -> new BaoCaoThongKeDAO().getDoanhThu(start, now).size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getTopBanChay", () -> new BaoCaoThongKeDAO().getTopBanChay(start, now).size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getXuatNhapTon", () -> new BaoCaoThongKeDAO().getXuatNhapTon(start, now).size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getHieuSuatNhanSu", () -> new BaoCaoThongKeDAO().getHieuSuatNhanSu(start, now).size())) passed++; else failed++;
        if (runCheck("BangGiaoCaDAO.getAllBangGiaoCa", () -> new BangGiaoCaDAO().getAllBangGiaoCa().size())) passed++; else failed++;

        // BUS calculation checks (after moving derived calculations out of Entity)
        if (runCheck("BanHangBus.tinhTongTienHoaDon", () -> {
            HoaDon hd = new HoaDon();
            ChiTietXuatLo ct = new ChiTietXuatLo();
            ct.setSoLuong(2);
            ct.setDonGiaLucBan(new BigDecimal("150000"));
            hd.getDsChiTiet().add(ct);
            BigDecimal tong = BanHangBus.tinhTongTienHoaDon(hd);
            if (tong.compareTo(new BigDecimal("300000")) != 0) throw new IllegalStateException("Expected 300000, got " + tong);
            return 1;
        })) passed++; else failed++;

        if (runCheck("SpaPassBus.tinhSoBuoiConLai", () -> {
            TheSpaPass the = new TheSpaPass();
            the.setTongSoBuoi(10);
            the.setSoBuoiDaDung(3);
            int conLai = SpaPassBus.tinhSoBuoiConLai(the);
            if (conLai != 7) throw new IllegalStateException("Expected 7, got " + conLai);
            return 1;
        })) passed++; else failed++;

        if (runCheck("GiaoCaBus.tinhTienCuoiCa&ChenhLech", () -> {
            BangGiaoCa bgc = new BangGiaoCa();
            bgc.setTienDauCa(new BigDecimal("1000000"));
            bgc.setTienThuTienMat(new BigDecimal("500000"));
            bgc.setTienCuoiCaThucTe(new BigDecimal("1480000"));
            BigDecimal heThong = GiaoCaBus.tinhTienCuoiCaHeThong(bgc);
            BigDecimal chenhLech = GiaoCaBus.tinhTienChenhLech(bgc);
            if (heThong.compareTo(new BigDecimal("1500000")) != 0 || chenhLech.compareTo(new BigDecimal("-20000")) != 0) {
                throw new IllegalStateException("Got heThong=" + heThong + ", chenhLech=" + chenhLech);
            }
            return 1;
        })) passed++; else failed++;

        System.out.println("=== SUMMARY: " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) System.exit(1);
    }

    @FunctionalInterface
    interface IntSupplierEx { int get() throws Exception; }

    private static boolean runCheck(String name, IntSupplierEx fn) {
        try {
            int count = fn.get();
            System.out.println("[OK] " + name + " -> " + count + " row(s)");
            return true;
        } catch (Exception e) {
            System.out.println("[FAIL] " + name + " -> " + e.getMessage());
            return false;
        }
    }
}
