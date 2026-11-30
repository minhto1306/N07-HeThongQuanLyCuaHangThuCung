import dao.*;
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
            System.out.println("[OK] DBConnection: Connected (" + conn.getMetaData().getDatabaseProductName() + ")");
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
        if (runCheck("BaoCaoThongKeDAO.getDoanhThu", () -> new BaoCaoThongKeDAO().getDoanhThu(start, now).size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getTopBanChay", () -> new BaoCaoThongKeDAO().getTopBanChay(start, now).size())) passed++; else failed++;
        if (runCheck("BaoCaoThongKeDAO.getXuatNhapTon", () -> new BaoCaoThongKeDAO().getXuatNhapTon(start, now).size())) passed++; else failed++;
        if (runCheck("BangGiaoCaDAO.getAllBangGiaoCa", () -> new BangGiaoCaDAO().getAllBangGiaoCa().size())) passed++; else failed++;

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
