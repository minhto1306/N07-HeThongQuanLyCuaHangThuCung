package e2e;

import bus.GiaoCaBus;
import entity.NhanVien;
import gui.MainDashboard;
import utils.UserSession;

import javax.swing.JLabel;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static e2e.E2EAssertions.*;

/**
 * F1 — Schema Invariants, Security Hygiene, UI Cleanliness, Demo Data Reconciliation & Docs Sync.
 * 5 Tier 1 + 5 Tier 2 tests = 10 total.
 */
public final class F1StaticAndSchemaE2ETest {

    private F1StaticAndSchemaE2ETest() {}

    public static List<TestCase> getTests() {
        return List.of(
                // Tier 1 (Happy Path / Core Invariants)
                new TestCase("F1-T1-01", "Tier1", "F1", "SQL-01",
                        "HeThongQuanLyCuaHangThuCung.sql contains no destructive SINGLE_USER or DROP DATABASE",
                        F1StaticAndSchemaE2ETest::testSql01NoDestructiveDrop),
                new TestCase("F1-T1-02", "Tier1", "F1", "SEC-01",
                        "Tracked vnpay.properties and vietqr.properties contain no live secrets",
                        F1StaticAndSchemaE2ETest::testSec01NoTrackedLiveSecrets),
                new TestCase("F1-T1-03", "Tier1", "F1", "R2-NO-DERIVED",
                        "Entity classes and class diagrams contain no derived calculation fields",
                        F1StaticAndSchemaE2ETest::testR2NoDerivedFields),
                new TestCase("F1-T1-04", "Tier1", "F1", "SCHEMA-PK-R2",
                        "All ChiTiet* tables use R2 composite PKs with maQuyDoi/maThuCung/soLo",
                        F1StaticAndSchemaE2ETest::testSchemaCompositePrimaryKeys),
                new TestCase("F1-T1-05", "Tier1", "F1", "GUI-01",
                        "MainDashboard source and rendered status bar contain no Slide 17 internal label",
                        F1StaticAndSchemaE2ETest::testGui01NoSlide17Text),

                // Tier 2 (Boundary / Negative / Alignment)
                new TestCase("F1-T2-01", "Tier2", "F1", "UML-01",
                        "ARCHITECTURE_CLASS_MAPPING.md matches SQL tables and R2 composite PKs",
                        F1StaticAndSchemaE2ETest::testUml01DocsAlignment),
                new TestCase("F1-T2-02", "Tier2", "F1", "SQL-02",
                        "README.md contains no stale build.bat/run.bat/NVKHO/MVC-dir or auto-create claims",
                        F1StaticAndSchemaE2ETest::testSql02ReadmeAccuracy),
                new TestCase("F1-T2-03", "Tier2", "F1", "DEMO-01",
                        "All 24 BangGiaoCa shifts (incl. GC024=30000 & GC021=350000) reconcile with DB & GiaoCaBus",
                        F1StaticAndSchemaE2ETest::testDemo01ShiftReconciliation),
                new TestCase("F1-T2-04", "Tier2", "F1", "R4-DB-ISOLATION",
                        "E2E DBConnection targets QuanLyCuaHangThuCung_Test while config/database.properties remains prod",
                        F1StaticAndSchemaE2ETest::testR4DbIsolation),
                new TestCase("F1-T2-05", "Tier2", "F1", "R2-NO-SURROGATE-CHECK",
                        "ChiTiet* SQL tables have PK column count >= 2, no IDENTITY, no maChiTiet* columns",
                        F1StaticAndSchemaE2ETest::testR2NoSurrogateOnChiTietTables)
        );
    }

    private static void testSql01NoDestructiveDrop() throws Exception {
        String content = Files.readString(Path.of("sql", "HeThongQuanLyCuaHangThuCung.sql"), StandardCharsets.UTF_8);
        String noBlockComments = content.replaceAll("/\\*.*?\\*/", " ");
        String noComments = noBlockComments.replaceAll("(?m)--.*$", "");
        assertFalse(Pattern.compile("(?i)\\bSINGLE_USER\\b").matcher(noComments).find(),
                "SQL-01 violated: SET SINGLE_USER found in sql/HeThongQuanLyCuaHangThuCung.sql");
        assertFalse(Pattern.compile("(?i)\\bDROP\\s+DATABASE\\b").matcher(noComments).find(),
                "SQL-01 violated: DROP DATABASE found in sql/HeThongQuanLyCuaHangThuCung.sql");
    }

    private static void testSec01NoTrackedLiveSecrets() throws Exception {
        Properties vnpay = new Properties();
        try (InputStream is = Files.newInputStream(Path.of("config", "vnpay.properties"))) {
            vnpay.load(is);
        }
        String hashSecret = vnpay.getProperty("vnpay.hashSecret", "").trim();
        assertTrue(isBlankOrPlaceholder(hashSecret),
                "SEC-01 violated: config/vnpay.properties still holds non-placeholder vnpay.hashSecret");

        Properties vietqr = new Properties();
        try (InputStream is = Files.newInputStream(Path.of("config", "vietqr.properties"))) {
            vietqr.load(is);
        }
        String apiToken = vietqr.getProperty("sepay.apiToken", "").trim();
        assertTrue(isBlankOrPlaceholder(apiToken),
                "SEC-01 violated: config/vietqr.properties still holds non-placeholder sepay.apiToken");
    }

    private static boolean isBlankOrPlaceholder(String value) {
        if (value == null || value.isEmpty()) return true;
        String upper = value.toUpperCase();
        return upper.startsWith("YOUR_")
                || upper.startsWith("CHANGE_ME")
                || upper.startsWith("<")
                || upper.contains("PLACEHOLDER");
    }

    private static void testR2NoDerivedFields() throws Exception {
        List<String> forbidden = List.of("thanhTien", "tienCuoiCaHeThong", "tienChenhLech", "soBuoiConLai");
        List<Path> entityFiles = new ArrayList<>();
        try (var stream = Files.list(Path.of("src", "entity"))) {
            stream.filter(p -> p.toString().endsWith(".java")).forEach(entityFiles::add);
        }
        assertFalse(entityFiles.isEmpty(), "Expected entity files under src/entity");

        for (Path p : entityFiles) {
            String fname = p.getFileName().toString();
            // R2 applies to SQL-backed Entity POJOs; UI transfer DTOs are excluded
            if (fname.endsWith("TransferData.java") || fname.endsWith("Snapshot.java")) {
                continue;
            }
            String src = Files.readString(p, StandardCharsets.UTF_8);
            String stripped = src.replaceAll("(?s)/\\*.*?\\*/", " ").replaceAll("(?m)//.*$", "");
            for (String field : forbidden) {
                Pattern fieldDecl = Pattern.compile(
                        "(?m)^\\s*(?:private|protected|public)\\s+[\\w<>\\[\\],\\s]+\\b" + field + "\\b\\s*[;=]");
                assertFalse(fieldDecl.matcher(stripped).find(),
                        "R2 violated: derived field '" + field + "' found in " + p.getFileName());
                String cap = Character.toUpperCase(field.charAt(0)) + field.substring(1);
                Pattern getterDecl = Pattern.compile(
                        "public\\s+[\\w<>\\[\\]]+\\s+get" + cap + "\\s*\\(");
                assertFalse(getterDecl.matcher(stripped).find(),
                        "R2 violated: derived getter 'get" + cap + "()' found in " + p.getFileName());
            }
        }

        String mappingDoc = Files.readString(Path.of("docs", "ARCHITECTURE_CLASS_MAPPING.md"), StandardCharsets.UTF_8);
        Matcher mermaidMatcher = Pattern.compile("(?s)```mermaid\\s*(.*?)```").matcher(mappingDoc);
        while (mermaidMatcher.find()) {
            String diagram = mermaidMatcher.group(1);
            for (String field : forbidden) {
                assertFalse(Pattern.compile("\\b" + field + "\\b").matcher(diagram).find(),
                        "R2 violated: derived field '" + field + "' found in ARCHITECTURE_CLASS_MAPPING.md classDiagram");
            }
        }
    }

    private static void testSchemaCompositePrimaryKeys() throws Exception {
        TestDbHarness.verifyTestDatabaseTarget();
        assertPkColumns("ChiTietHoaDon_SanPham", List.of("maHoaDon", "maSanPham", "maQuyDoi"));
        assertPkColumns("ChiTietXuatLo", List.of("maHoaDon", "maSanPham", "maQuyDoi", "soLo"));
        assertPkColumns("ChiTietHoaDon_DichVu", List.of("maHoaDon", "maDichVu", "maThuCung"));
        assertPkColumns("ChiTietDoiTra", List.of("maPhieuDoiTra", "maSanPham", "maQuyDoi", "soLo"));
    }

    private static void assertPkColumns(String tableName, List<String> expectedCols) {
        List<Map<String, Object>> rows = TestDbHarness.queryRows(
                "SELECT kcu.COLUMN_NAME "
                        + "FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc "
                        + "JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE kcu "
                        + "  ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME "
                        + " AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA "
                        + "WHERE tc.CONSTRAINT_TYPE = 'PRIMARY KEY' AND tc.TABLE_NAME = ? "
                        + "ORDER BY kcu.ORDINAL_POSITION",
                tableName);
        Set<String> actual = new LinkedHashSet<>();
        for (Map<String, Object> r : rows) {
            actual.add(String.valueOf(r.get("COLUMN_NAME")));
        }
        assertEquals(new LinkedHashSet<>(expectedCols), actual,
                "SCHEMA-PK-R2 mismatch on table " + tableName);
    }

    private static void testGui01NoSlide17Text() throws Exception {
        String src = Files.readString(Path.of("src", "gui", "MainDashboard.java"), StandardCharsets.UTF_8);
        assertNotContains(src, "Slide 17 Functional Architecture",
                "GUI-01 violated: MainDashboard.java still contains internal 'Slide 17 Functional Architecture' string");

        NhanVien admin = TestDbHarness.findBaselineActiveEmployee("NV001");
        UserSession.initSession(admin);
        try {
            SwingEdtDriver.runOnEdt(() -> {
                MainDashboard dash = new MainDashboard(admin);
                SwingEdtDriver.forceDisposeOnClose(dash);
                JLabel badLabel = SwingEdtDriver.findLabelContaining(dash, "Slide 17");
                assertNull(badLabel, "GUI-01 violated: rendered MainDashboard status bar still shows Slide 17 label");
                dash.dispose();
            });
        } finally {
            SwingEdtDriver.cleanupWindows();
            UserSession.clearSession();
        }
    }

    private static void testUml01DocsAlignment() throws Exception {
        String doc = Files.readString(Path.of("docs", "ARCHITECTURE_CLASS_MAPPING.md"), StandardCharsets.UTF_8);
        assertNotContains(doc, "PhieuNhapKho",
                "UML-01 violated: ARCHITECTURE_CLASS_MAPPING.md still references nonexistent table PhieuNhapKho");
        assertNotContains(doc, "ChiTietPhieuNhap",
                "UML-01 violated: ARCHITECTURE_CLASS_MAPPING.md still references nonexistent table ChiTietPhieuNhap");
        assertTrue(doc.contains("ChiTietHoaDon_SanPham(maHoaDon, maSanPham, maQuyDoi)"),
                "UML-01 violated: ChiTietHoaDon_SanPham PK in ARCHITECTURE_CLASS_MAPPING.md does not match R2 (maHoaDon, maSanPham, maQuyDoi)");
        assertTrue(doc.contains("ChiTietDoiTra(maPhieuDoiTra, maSanPham, maQuyDoi, soLo)"),
                "UML-01 violated: ChiTietDoiTra PK in ARCHITECTURE_CLASS_MAPPING.md does not match R2 (maPhieuDoiTra, maSanPham, maQuyDoi, soLo)");
    }

    private static void testSql02ReadmeAccuracy() throws Exception {
        String readme = Files.readString(Path.of("README.md"), StandardCharsets.UTF_8);
        assertNotContains(readme, "build.bat", "SQL-02 violated: README.md references nonexistent build.bat");
        assertNotContains(readme, "run.bat", "SQL-02 violated: README.md references nonexistent run.bat");
        assertNotContains(readme, "NVKHO", "SQL-02 violated: README.md references nonexistent role NVKHO");
        assertNotContains(readme, "src/controllers", "SQL-02 violated: README.md references nonexistent src/controllers");
        assertNotContains(readme, "controllers/", "SQL-02 violated: README.md references nonexistent controllers/ directory");
        assertNotContains(readme, "models/", "SQL-02 violated: README.md references nonexistent models/ directory");
        assertNotContains(readme, "views/", "SQL-02 violated: README.md references nonexistent views/ directory");
        assertNotContains(readme, "tự động tạo cơ sở dữ liệu",
                "SQL-02 violated: README.md falsely claims HeThongQuanLyCuaHangThuCung.sql auto-creates database");
    }

    private static void testDemo01ShiftReconciliation() throws Exception {
        TestDbHarness.verifyTestDatabaseTarget();
        List<Map<String, Object>> shifts = TestDbHarness.queryRows(
                "SELECT maGiaoCa, tienDauCa, tienCuoiCaThucTe, tienChenhLech, "
                        + "tienThuTienMat, tienHoanTra, gioBatDauCa, gioKetThucThucTe "
                        + "FROM BangGiaoCa ORDER BY maGiaoCa");
        assertEquals(24, shifts.size(), "Expected 24 baseline BangGiaoCa rows (GC001..GC024)");

        for (Map<String, Object> s : shifts) {
            String maGC = String.valueOf(s.get("maGiaoCa"));
            BigDecimal dauCa = toBigDecimal(s.get("tienDauCa"));
            BigDecimal thucTe = toBigDecimal(s.get("tienCuoiCaThucTe"));
            BigDecimal chenhLech = toBigDecimal(s.get("tienChenhLech"));
            BigDecimal thuMat = toBigDecimal(s.get("tienThuTienMat"));
            BigDecimal hoanTra = toBigDecimal(s.get("tienHoanTra"));
            Timestamp tsStart = (Timestamp) s.get("gioBatDauCa");
            Timestamp tsEnd = (Timestamp) s.get("gioKetThucThucTe");

            BigDecimal expectedHeThong = dauCa.add(thuMat).subtract(hoanTra);
            BigDecimal actualDiff = thucTe.subtract(expectedHeThong);
            assertEquals(0, actualDiff.compareTo(chenhLech),
                    "Shift " + maGC + " arithmetic mismatch: thucTe - (dauCa + thuMat - hoanTra) != tienChenhLech");

            BigDecimal cashSales = TestDbHarness.queryBigDecimal(
                    "SELECT ISNULL(SUM(CASE WHEN netAmt > 0 THEN netAmt ELSE 0 END), 0) FROM ("
                            + "  SELECT (ISNULL(sp.tongSp, 0) + ISNULL(dv.tongDv, 0) "
                            + "          - hd.giamGia - hd.tienDoiDiem - hd.tienBuTruDoiTra) AS netAmt "
                            + "  FROM HoaDon hd "
                            + "  OUTER APPLY (SELECT SUM(soLuong * donGiaLucBan) AS tongSp "
                            + "               FROM ChiTietHoaDon_SanPham WHERE maHoaDon = hd.maHoaDon) sp "
                            + "  OUTER APPLY (SELECT SUM(soLuong * donGiaLucBan) AS tongDv "
                            + "               FROM ChiTietHoaDon_DichVu WHERE maHoaDon = hd.maHoaDon) dv "
                            + "  WHERE hd.phuongThucThanhToan LIKE N'%Tiền mặt%' "
                            + "    AND hd.trangThaiHoaDon = N'Đã thanh toán' "
                            + "    AND hd.thoiGianThanhToan >= ? AND hd.thoiGianThanhToan < ?"
                            + ") t",
                    tsStart, tsEnd);

            BigDecimal extraCashFromExchange = TestDbHarness.queryBigDecimal(
                    "SELECT ISNULL(SUM(tienKhachTraThem), 0) FROM PhieuDoiTra "
                            + "WHERE maHoaDonDoi IS NULL AND tienKhachTraThem > 0 "
                            + "  AND ngayDoiTra >= ? AND ngayDoiTra < ?",
                    tsStart, tsEnd);

            BigDecimal expectedThuMat = cashSales.add(extraCashFromExchange);
            assertEquals(0, expectedThuMat.compareTo(thuMat),
                    "Shift " + maGC + " tienThuTienMat (" + thuMat + ") != cashSales+extraCash (" + expectedThuMat + ")");

            BigDecimal cashRefunds = TestDbHarness.queryBigDecimal(
                    "SELECT ISNULL(SUM(tienHoanThucTe), 0) FROM PhieuDoiTra "
                            + "WHERE phuongThucHoanTien = N'Tiền mặt' "
                            + "  AND ngayDoiTra >= ? AND ngayDoiTra < ?",
                    tsStart, tsEnd);
            assertEquals(0, cashRefunds.compareTo(hoanTra),
                    "Shift " + maGC + " tienHoanTra (" + hoanTra + ") != cashRefunds (" + cashRefunds + ")");
        }

        // Also verify GiaoCaBus runtime query includes GC024's DT002 extra cash (30,000)
        GiaoCaBus bus = new GiaoCaBus();
        long gc024Cash = bus.tinhDoanhThuTrongCa(
                LocalDateTime.of(2026, 11, 7, 15, 30, 0),
                LocalDateTime.of(2026, 11, 7, 19, 30, 0),
                "NV004",
                true);
        assertEquals(30000L, gc024Cash,
                "DEMO-01: GiaoCaBus.tinhDoanhThuTrongCa for GC024 window must include DT002 extra cash = 30000");
    }

    private static BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        return new BigDecimal(val.toString());
    }

    private static void testR4DbIsolation() throws Exception {
        String activeDb = TestDbHarness.queryString("SELECT DB_NAME()");
        assertEquals(TestDbHarness.EXPECTED_TEST_DB, activeDb,
                "R4 violated: E2E DBConnection must target QuanLyCuaHangThuCung_Test");

        Properties prodProps = new Properties();
        try (InputStream is = Files.newInputStream(Path.of("config", "database.properties"))) {
            prodProps.load(is);
        }
        assertEquals("QuanLyCuaHangThuCung", prodProps.getProperty("db.name", "").trim(),
                "R4 violated: config/database.properties on disk must stay on QuanLyCuaHangThuCung");
    }

    private static void testR2NoSurrogateOnChiTietTables() {
        TestDbHarness.verifyTestDatabaseTarget();
        List<Map<String, Object>> chiTietTables = TestDbHarness.queryRows(
                "SELECT name FROM sys.tables WHERE is_ms_shipped = 0 AND name LIKE 'ChiTiet%' ORDER BY name");
        assertTrue(chiTietTables.size() >= 4, "Expected at least 4 ChiTiet* tables");

        for (Map<String, Object> row : chiTietTables) {
            String tbl = String.valueOf(row.get("name"));
            int pkCount = TestDbHarness.queryInt(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc "
                            + "JOIN INFORMATION_SCHEMA.KEY_COLUMN_USAGE kcu "
                            + "  ON tc.CONSTRAINT_NAME = kcu.CONSTRAINT_NAME "
                            + " AND tc.TABLE_SCHEMA = kcu.TABLE_SCHEMA "
                            + "WHERE tc.CONSTRAINT_TYPE = 'PRIMARY KEY' AND tc.TABLE_NAME = ?",
                    tbl);
            assertTrue(pkCount >= 2,
                    "R2-NO-SURROGATE violated: table " + tbl + " has PK column count=" + pkCount + " (< 2)");

            int identityCount = TestDbHarness.queryInt(
                    "SELECT COUNT(*) FROM sys.columns WHERE object_id = OBJECT_ID(?) AND is_identity = 1",
                    "dbo." + tbl);
            assertEquals(0, identityCount,
                    "R2-NO-SURROGATE violated: table " + tbl + " has an IDENTITY surrogate column");

            int maChiTietCols = TestDbHarness.queryInt(
                    "SELECT COUNT(*) FROM sys.columns WHERE object_id = OBJECT_ID(?) AND name LIKE 'maChiTiet%'",
                    "dbo." + tbl);
            assertEquals(0, maChiTietCols,
                    "R2-NO-SURROGATE violated: table " + tbl + " has a maChiTiet* surrogate column");
        }
    }
}
