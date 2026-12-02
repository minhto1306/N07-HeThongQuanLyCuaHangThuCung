package e2e;

import bus.BanHangBus;
import bus.DoiTraBus;
import entity.*;
import utils.MaTuSinhHelper;
import utils.UserSession;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** R3 (tồn theo ĐV cơ sở) + RET-03 (hàng lỗi không hoàn kho). Chạy trên QuanLyCuaHangThuCung_Test. */
public class R3StockReturnCheck {
    static int pass = 0, fail = 0;

    static void check(boolean ok, String msg) {
        if (ok) { pass++; System.out.println("[PASS] " + msg); }
        else { fail++; System.out.println("[FAIL] " + msg); }
    }

    static PhieuDoiTra pdt(NhanVien nv, QuyDoiDonVi qd, String soLo, int coSoHoan) {
        HoaDon hd = new HoaDon();
        hd.setMaHoaDon("HD001");
        PhieuDoiTra p = new PhieuDoiTra(MaTuSinhHelper.sinhMaPhieuDoiTra(), hd, nv, LocalDateTime.now(),
                "R3 test", new BigDecimal("40000"), "Hoàn thành");
        SanPham sp = new SanPham();
        sp.setMaSanPham("SP045");
        ChiTietDoiTra ct = new ChiTietDoiTra(p, sp, 1, new BigDecimal("40000"));
        ct.setQuyDoiDonVi(qd);
        ct.setSoLo(soLo);
        ct.setSoLuongCoSoHoan(coSoHoan);
        p.setDsChiTietDoiTra(new java.util.ArrayList<>(List.of(ct)));
        p.setPhuongThucHoanTien("Tiền mặt");
        return p;
    }

    public static void main(String[] args) {
        TestDbHarness.verifyTestDatabaseTarget();
        TestDbHarness.resetToBaselineSeed();
        NhanVien ql = TestDbHarness.findBaselineActiveEmployee("NV001");
        UserSession.initSession(ql);
        check(UserSession.isQuanLy(), "NV001 is manager (needed for >7-day HD001 return)");

        String lo = "LH2026-067";
        String tonSql = "SELECT soLuongTon FROM LoHang WHERE soLo = N'" + lo + "'";
        DoiTraBus bus = new DoiTraBus();

        // RET-03: hàng lỗi -> ghi chi tiết (đủ PK kép) nhưng không cộng tồn
        int ton0 = TestDbHarness.queryInt(tonSql);
        QuyDoiDonVi qd = new QuyDoiDonVi();
        qd.setMaQuyDoi("QD045");
        PhieuDoiTra p1 = pdt(ql, qd, lo, 0);
        boolean ok1 = bus.luuPhieuDoiTra(p1);
        int ton1 = TestDbHarness.queryInt(tonSql);
        String qd1 = TestDbHarness.queryString("SELECT maQuyDoi FROM ChiTietDoiTra WHERE maPhieuDoiTra = ?", p1.getMaPhieuDoiTra());
        check(ok1 && ton1 == ton0 && qd1 != null, "RET-03 defective return saved (maQuyDoi=" + qd1 + "), stock unchanged " + ton0 + "->" + ton1);

        // Chống trả vượt số lượng đã mua (HD001 chỉ có 1 SP045, đã trả 1)
        boolean overBlocked;
        try { overBlocked = !bus.luuPhieuDoiTra(pdt(ql, qd, lo, 0)); } catch (RuntimeException e) { overBlocked = true; }
        check(overBlocked, "Over-return beyond purchased quantity is blocked");
        TestDbHarness.resetToBaselineSeed();
        UserSession.initSession(ql);

        // Nguyên tem, không truyền ĐVT/lô -> DAO tự lấy từ ChiTietXuatLo của HĐ gốc, cộng đúng 1 ĐV cơ sở
        String loGoc = TestDbHarness.queryString("SELECT TOP 1 soLo FROM ChiTietXuatLo WHERE maHoaDon = N'HD001' AND maSanPham = N'SP045' ORDER BY soLuongXuatCoSo DESC");
        String tonGocSql = "SELECT soLuongTon FROM LoHang WHERE soLo = N'" + loGoc + "'";
        int tonG0 = TestDbHarness.queryInt(tonGocSql);
        PhieuDoiTra p2 = pdt(ql, null, null, 1);
        boolean ok2 = bus.luuPhieuDoiTra(p2);
        int tonG1 = TestDbHarness.queryInt(tonGocSql);
        check(ok2 && tonG1 == tonG0 + 1, "Intact return auto-resolves lot " + loGoc + " and restocks +1 (" + tonG0 + "->" + tonG1 + ")");

        // R3: kiểm tồn theo tổng đơn vị cơ sở
        BanHangBus bh = new BanHangBus();
        int kd = bh.layTonCoSoKhaDung("SP045");
        boolean okDu;
        try { bh.kiemTraTonKhoGioHang(Map.of("SP045", kd), null); okDu = true; } catch (IllegalStateException e) { okDu = false; }
        boolean blocked;
        try { bh.kiemTraTonKhoGioHang(Map.of("SP045", kd + 1), null); blocked = false; } catch (IllegalStateException e) { blocked = true; }
        check(kd > 0 && okDu && blocked, "R3 base-unit stock gate: " + kd + " allowed, " + (kd + 1) + " blocked");

        UserSession.clearSession();
        TestDbHarness.resetToBaselineSeed();
        System.out.println("R3StockReturnCheck: " + pass + " passed, " + fail + " failed");
        System.exit(fail == 0 ? 0 : 1);
    }
}
