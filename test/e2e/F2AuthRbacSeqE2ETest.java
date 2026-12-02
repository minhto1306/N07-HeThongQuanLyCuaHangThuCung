package e2e;

import bus.BanHangBus;
import bus.DangNhapBus;
import bus.DoiTraBus;
import bus.GiaoCaBus;
import bus.PhanCaBus;
import entity.ChiTietDoiTra;
import entity.HoaDon;
import entity.NhanVien;
import entity.PhieuDoiTra;
import entity.QuyDoiDonVi;
import entity.SanPham;
import utils.MaTuSinhHelper;
import utils.PasswordHasher;
import utils.UserSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static e2e.E2EAssertions.*;

/**
 * F2 — Authentication, Account Lockout (ACC-01), RBAC Matrix (RBAC-01) & Atomic Sequence Generation (SEQ-01).
 * Includes shift scheduling regressions for PEND-04.
 */
public final class F2AuthRbacSeqE2ETest {

    private F2AuthRbacSeqE2ETest() {}

    public static List<TestCase> getTests() {
        return List.of(
                // Tier 1 (Happy Path)
                new TestCase("F2-T1-01", "Tier1", "F2", "AUTH-LOGIN",
                        "DangNhapBus logs in active NVQL, NVTN, NVBH, NVCS with PBKDF2 passwords",
                        F2AuthRbacSeqE2ETest::testT1LoginAllFourRoles),
                new TestCase("F2-T1-02", "Tier1", "F2", "RBAC-MATRIX",
                        "UserSession role access matrix enforces module boundaries across all 4 roles",
                        F2AuthRbacSeqE2ETest::testT1UserSessionMatrix),
                new TestCase("F2-T1-03", "Tier1", "F2", "PASS-HASH",
                        "PasswordHasher verifies PBKDF2 and flags legacy SHA-256 for upgrade",
                        F2AuthRbacSeqE2ETest::testT1PasswordHasher),
                new TestCase("F2-T1-04", "Tier1", "F2", "SEQ-01",
                        "MaTuSinhHelper generates valid non-colliding IDs backed by BangCapSo",
                        F2AuthRbacSeqE2ETest::testT1SequenceGenerationBackedByBangCapSo),
                new TestCase("F2-T1-05", "Tier1", "F2", "ACC-01",
                        "Successful login after < 5 failed attempts resets failure counter cleanly",
                        F2AuthRbacSeqE2ETest::testT1FailedAttemptsResetOnSuccess),

                // Tier 2 (Boundary / Negative / Concurrency)
                new TestCase("F2-T2-01", "Tier2", "F2", "ACC-01",
                        "5 consecutive wrong passwords trigger temporary lockout blocking 6th correct password",
                        F2AuthRbacSeqE2ETest::testT2LockoutAfterFiveWrongPasswords),
                new TestCase("F2-T2-02", "Tier2", "F2", "ACC-01",
                        "Inactive account (trangThaiHoatDong=0, NV002) cannot log in even with valid password",
                        F2AuthRbacSeqE2ETest::testT2InactiveAccountBlocked),
                new TestCase("F2-T2-03", "Tier2", "F2", "RBAC-01",
                        "Non-manager roles (NVBH, NVCS, NVTN) cannot modify customer loyalty points via BUS",
                        F2AuthRbacSeqE2ETest::testT2NonManagerBlockedFromLoyaltyEdit),
                new TestCase("F2-T2-04", "Tier2", "F2", "RBAC-01",
                        "Non-allowed roles blocked from DoiTraBus, GiaoCaBus.duyetGiaoCa, and >7-day return",
                        F2AuthRbacSeqE2ETest::testT2PrivilegedOperationsRbacBlocked),
                new TestCase("F2-T2-05", "Tier2", "F2", "SEQ-01",
                        "Concurrent/post-restart MaTuSinhHelper produces zero duplicates and increments BangCapSo",
                        F2AuthRbacSeqE2ETest::testT2ConcurrentAndRestartSequenceGeneration),
                new TestCase("F2-T2-06", "Tier2", "F2", "PEND-04",
                        "An assignment crossing midnight blocks an overlapping shift on the next day",
                        F2AuthRbacSeqE2ETest::testOvernightShiftOverlap),
                new TestCase("F2-T2-07", "Tier2", "F2", "PEND-04",
                        "Two concurrent clients cannot assign non-adjacent shifts to one employee",
                        F2AuthRbacSeqE2ETest::testConcurrentShiftAssignment)
        );
    }

    private static void testT1LoginAllFourRoles() {
        DangNhapBus bus = new DangNhapBus();
        String[][] accounts = {
                {"0901234567", "NV001", "NVQL"},
                {"0912345678", "NV003", "NVTN"},
                {"0956789012", "NV005", "NVBH"},
                {"0945678901", "NV007", "NVCS"}
        };
        for (String[] acc : accounts) {
            DangNhapBus.KetQuaDangNhap res = bus.xuLyDangNhap(acc[0], TestDbHarness.DEFAULT_TEST_PASSWORD);
            assertTrue(res.isThanhCong(), "Login failed for " + acc[1] + " (" + acc[2] + "): " + res.getThongDiep());
            assertNotNull(res.getNhanVien(), "Expected NhanVien in login result for " + acc[1]);
            assertEquals(acc[1], UserSession.getUserId(), "Session userId mismatch");
            assertEquals(acc[2], UserSession.getRoleCode(), "Session role mismatch");
        }
        UserSession.clearSession();
    }

    private static void testT1UserSessionMatrix() {
        // NVQL: full access
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV001"));
        assertTrue(UserSession.isQuanLy(), "NV001 should be NVQL");
        for (String card : List.of("CARD_TONG_QUAN", "CARD_POS", "CARD_DOI_TRA", "CARD_LICH_HEN",
                "CARD_PET_HOTEL", "CARD_THU_CUNG", "CARD_KHO", "CARD_NHAN_VIEN", "CARD_GIAO_CA", "CARD_PHAN_CA")) {
            assertTrue(UserSession.canAccess(card), "NVQL must access " + card);
        }

        // NVBH
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV005"));
        assertTrue(UserSession.isBanHang(), "NV005 should be NVBH");
        assertTrue(UserSession.canAccess("CARD_POS"), "NVBH accesses POS");
        assertTrue(UserSession.canAccess("CARD_DOI_TRA"), "NVBH accesses DOI_TRA");
        assertTrue(UserSession.canAccess("CARD_THU_CUNG"), "NVBH accesses THU_CUNG");
        assertTrue(UserSession.canAccess("CARD_KHO"), "NVBH accesses KHO");
        assertFalse(UserSession.canAccess("CARD_TONG_QUAN"), "NVBH blocked from TONG_QUAN");
        assertFalse(UserSession.canAccess("CARD_NHAN_VIEN"), "NVBH blocked from NHAN_VIEN");
        assertFalse(UserSession.canAccess("CARD_PHAN_CA"), "NVBH blocked from PHAN_CA");
        assertFalse(UserSession.canAccess("CARD_GIAO_CA"), "NVBH blocked from GIAO_CA");
        assertFalse(UserSession.canAccess("CARD_PET_HOTEL"), "NVBH blocked from PET_HOTEL");

        // NVTN
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV003"));
        assertTrue(UserSession.isThuNgan(), "NV003 should be NVTN");
        assertTrue(UserSession.canAccess("CARD_POS"), "NVTN accesses POS");
        assertTrue(UserSession.canAccess("CARD_DOI_TRA"), "NVTN accesses DOI_TRA");
        assertTrue(UserSession.canAccess("CARD_PET_HOTEL"), "NVTN accesses PET_HOTEL");
        assertTrue(UserSession.canAccess("CARD_GIAO_CA"), "NVTN accesses GIAO_CA");
        assertFalse(UserSession.canAccess("CARD_TONG_QUAN"), "NVTN blocked from TONG_QUAN");
        assertFalse(UserSession.canAccess("CARD_NHAN_VIEN"), "NVTN blocked from NHAN_VIEN");
        assertFalse(UserSession.canAccess("CARD_PHAN_CA"), "NVTN blocked from PHAN_CA");

        // NVCS
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV007"));
        assertTrue(UserSession.isChamSoc(), "NV007 should be NVCS");
        assertTrue(UserSession.canAccess("CARD_LICH_HEN"), "NVCS accesses LICH_HEN");
        assertTrue(UserSession.canAccess("CARD_PET_HOTEL"), "NVCS accesses PET_HOTEL");
        assertTrue(UserSession.canAccess("CARD_THU_CUNG"), "NVCS accesses THU_CUNG");
        assertFalse(UserSession.canAccess("CARD_POS"), "NVCS blocked from POS");
        assertFalse(UserSession.canAccess("CARD_DOI_TRA"), "NVCS blocked from DOI_TRA");
        assertFalse(UserSession.canAccess("CARD_KHO"), "NVCS blocked from KHO");
        assertFalse(UserSession.canAccess("CARD_GIAO_CA"), "NVCS blocked from GIAO_CA");
        assertFalse(UserSession.canAccess("CARD_TONG_QUAN"), "NVCS blocked from TONG_QUAN");
        UserSession.clearSession();
    }

    private static void testT1PasswordHasher() {
        String pbkdf2 = PasswordHasher.hashPBKDF2("MatKhau@123");
        assertTrue(pbkdf2.startsWith("PBKDF2$65536$"), "Expected PBKDF2$65536 prefix");
        assertTrue(PasswordHasher.verifyPassword("MatKhau@123", pbkdf2), "PBKDF2 verify must pass for right password");
        assertFalse(PasswordHasher.verifyPassword("WrongPass", pbkdf2), "PBKDF2 verify must fail for wrong password");
        assertFalse(PasswordHasher.needsUpgrade(pbkdf2), "PBKDF2$65536 should not need upgrade");

        String legacySha = PasswordHasher.hashSHA256("123456");
        assertEquals(64, legacySha.length(), "Legacy SHA-256 must be 64 hex chars");
        assertTrue(PasswordHasher.verifyPassword("123456", legacySha), "Legacy SHA-256 verify must pass");
        assertTrue(PasswordHasher.needsUpgrade(legacySha), "Legacy SHA-256 must need upgrade");
    }

    private static void testT1SequenceGenerationBackedByBangCapSo() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String hdKey = "HD" + today + "-01";
        String dtKey = "DT" + today;
        String lhKey = "LH" + today;

        int hdBefore = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", hdKey);
        int dtBefore = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", dtKey);
        int lhBefore = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", lhKey);
        int khBefore = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'KH'");
        int pcBefore = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'PC'");

        TestDbHarness.clearMaTuSinhCache();
        String hd = MaTuSinhHelper.sinhMaHoaDon("NV001");
        String dt = MaTuSinhHelper.sinhMaPhieuDoiTra();
        String lh = MaTuSinhHelper.sinhMaLichHen();
        String kh = MaTuSinhHelper.sinhMaKhachHang();
        String pc = MaTuSinhHelper.sinhMaPhanCong();

        assertNotNull(hd, "sinhMaHoaDon returned null");
        assertNotNull(dt, "sinhMaPhieuDoiTra returned null");
        assertNotNull(lh, "sinhMaLichHen returned null");
        assertNotNull(kh, "sinhMaKhachHang returned null");
        assertNotNull(pc, "sinhMaPhanCong returned null");

        assertTrue(hd.startsWith("HD"), "Invalid HD format: " + hd);
        assertTrue(dt.startsWith("DT"), "Invalid DT format: " + dt);
        assertTrue(lh.startsWith("LH"), "Invalid LH format: " + lh);
        assertTrue(kh.startsWith("KH"), "Invalid KH format: " + kh);
        assertTrue(pc.startsWith("PC"), "Invalid PC format: " + pc);

        int pcNum = Integer.parseInt(pc.substring(2));
        assertTrue(pcNum > 48, "SEQ-01: sinhMaPhanCong() returned " + pc + " which collides with baseline PC01..PC48");

        int hdAfter = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", hdKey);
        int dtAfter = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", dtKey);
        int lhAfter = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", lhKey);
        int khAfter = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'KH'");
        int pcAfter = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'PC'");

        assertTrue(hdAfter > hdBefore, "SEQ-01: BangCapSo " + hdKey + " did not increment (" + hdBefore + " -> " + hdAfter + ")");
        assertTrue(dtAfter > dtBefore, "SEQ-01: BangCapSo " + dtKey + " did not increment (" + dtBefore + " -> " + dtAfter + ")");
        assertTrue(lhAfter > lhBefore, "SEQ-01: BangCapSo " + lhKey + " did not increment (" + lhBefore + " -> " + lhAfter + ")");
        assertTrue(khAfter > khBefore, "SEQ-01: BangCapSo KH did not increment (" + khBefore + " -> " + khAfter + ")");
        assertTrue(pcAfter > pcBefore, "SEQ-01: BangCapSo PC did not increment (" + pcBefore + " -> " + pcAfter + ")");
    }

    private static void testT1FailedAttemptsResetOnSuccess() {
        DangNhapBus bus = new DangNhapBus();
        try {
            // 3 wrong attempts (< 5)
            for (int i = 1; i <= 3; i++) {
                DangNhapBus.KetQuaDangNhap fail = bus.xuLyDangNhap("0956789012", "wrong_" + i);
                assertFalse(fail.isThanhCong(), "Wrong password attempt " + i + " must fail");
            }
            // 4th attempt with correct password must succeed and reset failure counter
            DangNhapBus.KetQuaDangNhap ok1 = bus.xuLyDangNhap("0956789012", TestDbHarness.DEFAULT_TEST_PASSWORD);
            assertTrue(ok1.isThanhCong(), "Login with correct password after 3 failures must succeed: " + ok1.getThongDiep());

            // Now 4 more wrong attempts; if counter was reset, total consecutive failures is 4 (< 5), so 5th correct attempt must succeed!
            for (int i = 1; i <= 4; i++) {
                DangNhapBus.KetQuaDangNhap fail = bus.xuLyDangNhap("0956789012", "wrong_again_" + i);
                assertFalse(fail.isThanhCong(), "Wrong password attempt " + i + " after reset must fail");
            }
            DangNhapBus.KetQuaDangNhap ok2 = bus.xuLyDangNhap("0956789012", TestDbHarness.DEFAULT_TEST_PASSWORD);
            assertTrue(ok2.isThanhCong(),
                    "ACC-01: Failure counter was not reset on prior successful login — locked prematurely after 4 new failures: "
                            + ok2.getThongDiep());
        } finally {
            resetLockoutFor("NV005");
            UserSession.clearSession();
        }
    }

    private static void testT2LockoutAfterFiveWrongPasswords() {
        DangNhapBus bus = new DangNhapBus();
        try {
            for (int i = 1; i <= 5; i++) {
                DangNhapBus.KetQuaDangNhap fail = bus.xuLyDangNhap("0912345678", "bad_pass_" + i);
                assertFalse(fail.isThanhCong(), "Wrong password attempt #" + i + " must fail");
            }
            // 6th attempt with the CORRECT password MUST be rejected by temporary lockout
            DangNhapBus.KetQuaDangNhap sixth = bus.xuLyDangNhap("0912345678", TestDbHarness.DEFAULT_TEST_PASSWORD);
            assertFalse(sixth.isThanhCong(),
                    "ACC-01 violated: account was NOT locked out after 5 consecutive wrong password attempts!");
            String msg = sixth.getThongDiep() != null ? sixth.getThongDiep().toLowerCase() : "";
            assertTrue(msg.contains("khóa") || msg.contains("tạm") || msg.contains("quá") || msg.contains("lock"),
                    "Expected lockout explanation message, got: " + sixth.getThongDiep());
        } finally {
            resetLockoutFor("NV003");
            UserSession.clearSession();
        }
    }

    private static void testT2InactiveAccountBlocked() {
        // NV002 is trangThaiHoatDong=0 in baseline seed; set known PBKDF2 hash while keeping trangThaiHoatDong=0
        String pbkdf2 = PasswordHasher.hashPBKDF2(TestDbHarness.DEFAULT_TEST_PASSWORD);
        TestDbHarness.execSql(
                "UPDATE TaiKhoan SET matKhau = ?, trangThaiHoatDong = 0 WHERE maTaiKhoan = N'NV002'",
                pbkdf2);
        DangNhapBus bus = new DangNhapBus();
        DangNhapBus.KetQuaDangNhap res = bus.xuLyDangNhap("0923456789", TestDbHarness.DEFAULT_TEST_PASSWORD);
        assertFalse(res.isThanhCong(),
                "Inactive account NV002 (trangThaiHoatDong=0) must NOT be allowed to log in");
    }

    private static void testT2NonManagerBlockedFromLoyaltyEdit() {
        int originalPoints = TestDbHarness.queryInt(
                "SELECT diemTichLuy FROM KhachHang WHERE maKhachHang = N'KH001'");
        String originalName = TestDbHarness.queryString(
                "SELECT hoTen FROM KhachHang WHERE maKhachHang = N'KH001'");
        try {
            for (String empId : List.of("NV005", "NV007", "NV003")) {
                NhanVien emp = TestDbHarness.findBaselineActiveEmployee(empId);
                UserSession.initSession(emp);

                boolean threw = false;
                boolean updated = false;
                try {
                    updated = BanHangBus.capNhatThongTinKhachHang("KH001", originalName, "0903112201", 9999);
                } catch (SecurityException se) {
                    threw = true;
                }
                int afterCapNhat = TestDbHarness.queryInt(
                        "SELECT diemTichLuy FROM KhachHang WHERE maKhachHang = N'KH001'");
                assertEquals(originalPoints, afterCapNhat,
                        "RBAC-01 violated: " + empId + " (" + emp.getTaiKhoan().getVaiTro()
                                + ") mutated KH001 loyalty points via capNhatThongTinKhachHang (updated=" + updated + ", threw=" + threw + ")");

                try {
                    BanHangBus.luuHoacCapNhatKhachHang("0903112201", originalName, 8888, null, null);
                } catch (SecurityException ignored) {
                    // Expected
                }
                int afterLuu = TestDbHarness.queryInt(
                        "SELECT diemTichLuy FROM KhachHang WHERE maKhachHang = N'KH001'");
                assertEquals(originalPoints, afterLuu,
                        "RBAC-01 violated: " + empId + " (" + emp.getTaiKhoan().getVaiTro()
                                + ") mutated KH001 loyalty points via luuHoacCapNhatKhachHang");
            }
        } finally {
            TestDbHarness.execSql("UPDATE KhachHang SET diemTichLuy = ? WHERE maKhachHang = N'KH001'", originalPoints);
            BanHangBus.dongBoKhachHangTuDatabase(true);
            UserSession.clearSession();
        }
    }

    private static void testT2PrivilegedOperationsRbacBlocked() {
        // 1. NVCS blocked from DoiTraBus
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV007"));
        DoiTraBus doiTraBus = new DoiTraBus();
        PhieuDoiTra dummyPdt = buildReturnForHd001(TestDbHarness.findBaselineActiveEmployee("NV007"));
        assertThrows(SecurityException.class,
                () -> doiTraBus.luuPhieuDoiTra(dummyPdt),
                "NVCS must be blocked by DoiTraBus with SecurityException");

        // 2. NVBH, NVCS, NVTN blocked from GiaoCaBus.duyetGiaoCa
        GiaoCaBus gcBus = new GiaoCaBus();
        for (String empId : List.of("NV005", "NV007", "NV003")) {
            UserSession.initSession(TestDbHarness.findBaselineActiveEmployee(empId));
            assertThrows(SecurityException.class,
                    () -> gcBus.duyetGiaoCa("GC024", empId, LocalDateTime.now()),
                    empId + " must be blocked from GiaoCaBus.duyetGiaoCa");
        }

        // 3. Non-NVQL (NVBH) blocked from >7-day return on HD001 (2026-10-27)
        NhanVien nvbh = TestDbHarness.findBaselineActiveEmployee("NV005");
        UserSession.initSession(nvbh);
        PhieuDoiTra expiredReturn = buildReturnForHd001(nvbh);
        int countBefore = TestDbHarness.queryInt(
                "SELECT COUNT(*) FROM PhieuDoiTra WHERE maHoaDonGoc = N'HD001'");
        boolean allowed = false;
        try {
            allowed = doiTraBus.luuPhieuDoiTra(expiredReturn);
        } catch (RuntimeException expected) {
            allowed = false;
        }
        int countAfter = TestDbHarness.queryInt(
                "SELECT COUNT(*) FROM PhieuDoiTra WHERE maHoaDonGoc = N'HD001'");
        assertFalse(allowed || countAfter > countBefore,
                "RET-01/RBAC-01 violated: NVBH was allowed to submit >7-day return for HD001");
        UserSession.clearSession();
    }

    private static PhieuDoiTra buildReturnForHd001(NhanVien nv) {
        HoaDon hd = new HoaDon();
        hd.setMaHoaDon("HD001");
        PhieuDoiTra pdt = new PhieuDoiTra(
                MaTuSinhHelper.sinhMaPhieuDoiTra(),
                hd,
                nv,
                LocalDateTime.now(),
                "Test >7 day RBAC",
                new BigDecimal("40000"),
                "Hoàn thành");
        SanPham sp = new SanPham();
        sp.setMaSanPham("SP045");
        QuyDoiDonVi qd = new QuyDoiDonVi();
        qd.setMaQuyDoi("QD045");
        ChiTietDoiTra ct = new ChiTietDoiTra(pdt, sp, qd, "LH2026-067", 1, 1, new BigDecimal("40000"));
        pdt.setDsChiTietDoiTra(List.of(ct));
        pdt.setPhuongThucHoanTien("Tiền mặt");
        return pdt;
    }

    private static void testT2ConcurrentAndRestartSequenceGeneration() throws Exception {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        String hdKey = "HD" + today + "-01";
        int pcBefore = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'PC'");
        int hdBefore = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", hdKey);
        int khBefore = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'KH'");

        TestDbHarness.clearMaTuSinhCache();

        int threads = 4;
        int perThread = 3;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<String> allPc = Collections.synchronizedList(new ArrayList<>());
        List<String> allHd = Collections.synchronizedList(new ArrayList<>());
        List<String> allKh = Collections.synchronizedList(new ArrayList<>());

        try {
            List<Future<Void>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                Callable<Void> task = () -> {
                    ready.countDown();
                    start.await();
                    for (int i = 0; i < perThread; i++) {
                        allPc.add(MaTuSinhHelper.sinhMaPhanCong());
                        allHd.add(MaTuSinhHelper.sinhMaHoaDon("NV001"));
                        allKh.add(MaTuSinhHelper.sinhMaKhachHang());
                    }
                    return null;
                };
                futures.add(pool.submit(task));
            }
            ready.await();
            start.countDown();
            for (Future<Void> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }

        int total = threads * perThread;
        assertEquals(total, new HashSet<>(allPc).size(), "Duplicate PC codes generated under concurrency: " + allPc);
        assertEquals(total, new HashSet<>(allHd).size(), "Duplicate HD codes generated under concurrency: " + allHd);
        assertEquals(total, new HashSet<>(allKh).size(), "Duplicate KH codes generated under concurrency: " + allKh);

        for (String pc : allPc) {
            int num = Integer.parseInt(pc.substring(2));
            assertTrue(num > 48, "SEQ-01: Generated PC code " + pc + " collides with baseline PC01..PC48");
        }
        for (String kh : allKh) {
            int existing = TestDbHarness.queryInt("SELECT COUNT(*) FROM KhachHang WHERE maKhachHang = ?", kh);
            assertEquals(0, existing, "Generated KH code collides with existing KhachHang: " + kh);
        }

        int pcAfter = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'PC'");
        int hdAfter = TestDbHarness.queryInt("SELECT ISNULL(MAX(soHienTai), 0) FROM BangCapSo WHERE loaiMa = ?", hdKey);
        int khAfter = TestDbHarness.queryInt("SELECT soHienTai FROM BangCapSo WHERE loaiMa = N'KH'");
        assertEquals(pcBefore + total, pcAfter, "SEQ-01: BangCapSo PC must increment monotonically by " + total);
        assertEquals(hdBefore + total, hdAfter, "SEQ-01: BangCapSo " + hdKey + " must increment monotonically by " + total);
        assertEquals(khBefore + total, khAfter, "SEQ-01: BangCapSo KH must increment monotonically by " + total);
    }

    private static void testOvernightShiftOverlap() {
        TestDbHarness.verifyTestDatabaseTarget();
        var cashier = TestDbHarness.findBaselineActiveEmployee("NV003");
        var date = LocalDate.of(2039, 12, 31);
        String marker = "G04 F2-T2-06 " + java.util.UUID.randomUUID();
        String overnight = "ZZ" + marker.substring(marker.length() - 12);
        String nextDay = "ZY" + marker.substring(marker.length() - 12);
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV001"));
        try {
            TestDbHarness.execSql("""
                    INSERT CaLamViec(maCa,tenCa,gioBatDau,gioKetThuc)
                    VALUES (?,N'Ca đêm kiểm thử','22:00','02:00'),(?,N'Ca sáng kiểm thử','01:00','03:00')
                    """, overnight, nextDay);
            var bus = new PhanCaBus();
            assertTrue(bus.xepCaLamViec(cashier, bus.timCaTheoMa(overnight), date, marker),
                    "The overnight shift fixture must be inserted");
            assertFalse(bus.xepCaLamViec(cashier, bus.timCaTheoMa(nextDay), date.plusDays(1), marker),
                    "01:00–03:00 overlaps the previous day's 22:00–02:00 shift");
            assertEquals(1, TestDbHarness.queryInt("SELECT COUNT(*) FROM BangPhanCong WHERE ghiChu=?", marker),
                    "Only the overnight assignment may persist");
        } finally {
            TestDbHarness.execSql("DELETE FROM BangPhanCong WHERE ghiChu=?", marker);
            TestDbHarness.execSql("DELETE FROM CaLamViec WHERE maCa IN (?,?)", overnight, nextDay);
            UserSession.clearSession();
        }
    }

    private static void testConcurrentShiftAssignment() throws Exception {
        TestDbHarness.verifyTestDatabaseTarget();
        var cashier = TestDbHarness.findBaselineActiveEmployee("NV003");
        var date = LocalDate.of(2039, 12, 28);
        String marker = "G04 F2-T2-07 " + java.util.UUID.randomUUID();
        var firstClient = new PhanCaBus();
        var secondClient = new PhanCaBus();
        var start = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(2);
        UserSession.initSession(TestDbHarness.findBaselineActiveEmployee("NV001"));
        try {
            var first = pool.submit(() -> {
                start.await();
                return firstClient.xepCaLamViec(cashier, firstClient.timCaTheoMa("CA01"), date, marker);
            });
            var second = pool.submit(() -> {
                start.await();
                return secondClient.xepCaLamViec(cashier, secondClient.timCaTheoMa("CA03"), date, marker);
            });
            start.countDown();
            assertTrue(first.get(10, TimeUnit.SECONDS) != second.get(10, TimeUnit.SECONDS),
                    "Exactly one of the non-adjacent shifts can be assigned");
            assertEquals(1, TestDbHarness.queryInt("SELECT COUNT(*) FROM BangPhanCong WHERE ghiChu=?", marker),
                    "Concurrent assignment persisted the wrong number of rows");
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(10, TimeUnit.SECONDS);
            TestDbHarness.execSql("DELETE FROM BangPhanCong WHERE ghiChu=?", marker);
            UserSession.clearSession();
        }
    }

    private static void resetLockoutFor(String maTaiKhoan) {
        TestDbHarness.execSql("UPDATE TaiKhoan SET trangThaiHoatDong = 1 WHERE maTaiKhoan = ?", maTaiKhoan);
        if (TestDbHarness.columnExists("TaiKhoan", "soLanDangNhapSai")) {
            TestDbHarness.execSql("UPDATE TaiKhoan SET soLanDangNhapSai = 0 WHERE maTaiKhoan = ?", maTaiKhoan);
        }
        if (TestDbHarness.columnExists("TaiKhoan", "khoaDen")) {
            TestDbHarness.execSql("UPDATE TaiKhoan SET khoaDen = NULL WHERE maTaiKhoan = ?", maTaiKhoan);
        }
        if (TestDbHarness.columnExists("TaiKhoan", "thoiGianKhoa")) {
            TestDbHarness.execSql("UPDATE TaiKhoan SET thoiGianKhoa = NULL WHERE maTaiKhoan = ?", maTaiKhoan);
        }
        if (TestDbHarness.columnExists("TaiKhoan", "thoiGianKhoaTam")) {
            TestDbHarness.execSql("UPDATE TaiKhoan SET thoiGianKhoaTam = NULL WHERE maTaiKhoan = ?", maTaiKhoan);
        }
    }
}
