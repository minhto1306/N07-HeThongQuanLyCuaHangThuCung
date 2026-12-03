package e2e;

import bus.BanHangBus;
import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import entity.NhanVien;
import entity.TaiKhoan;
import utils.DBConnection;
import utils.MaTuSinhHelper;
import utils.PasswordHasher;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Isolated database harness strictly bound to QuanLyCuaHangThuCung_Test.
 * Resets business tables in reverse FK topological order and re-seeds DEMO_DATA
 * from sql/HeThongQuanLyCuaHangThuCung.sql without ever mutating source files or prod DB.
 */
public final class TestDbHarness {

    public static final String EXPECTED_TEST_DB = "QuanLyCuaHangThuCung_Test";
    public static final String DEFAULT_TEST_PASSWORD = "123456";
    private static final Pattern GO_BATCH_SPLITTER =
            Pattern.compile("(?im)^\\s*GO\\s*(?:--.*)?$");

    private TestDbHarness() {}

    public static String verifyTestDatabaseTarget() {
        String cfgProp = System.getProperty("petshop.db.config");
        if (cfgProp == null || cfgProp.trim().isEmpty()) {
            throw new IllegalStateException(
                    "ABORT: System property -Dpetshop.db.config must be set for E2E execution.");
        }
        String dbName = queryString("SELECT DB_NAME()");
        if (!EXPECTED_TEST_DB.equals(dbName)) {
            throw new IllegalStateException(
                    "ABORT: Refusing to run E2E against DB [" + dbName + "]; expected [" + EXPECTED_TEST_DB + "].");
        }
        return dbName;
    }

    public static void resetToBaselineSeed() {
        verifyTestDatabaseTarget();
        String pbkdf2Pass = PasswordHasher.hashPBKDF2(DEFAULT_TEST_PASSWORD);

        try (Connection conn = DBConnection.getNewConnection()) {
            conn.setAutoCommit(true);

            ensureAdminNv001BeforeSeed(conn, pbkdf2Pass);
            clearBusinessTablesInReverseFkOrder(conn);
            // Pass 1: SCHEMA_ONLY upgrades/creates any new tables & composite PK migrations
            executeSeedSql(conn, false);
            if (tableExists(conn, "BangCapSo")) {
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("UPDATE [dbo].[BangCapSo] SET soHienTai = 0");
                }
            }
            // Pass 2: DEMO_DATA populates deterministic baseline seed
            executeSeedSql(conn, true);
            activateDeterministicTestAccounts(conn, pbkdf2Pass);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to reset " + EXPECTED_TEST_DB + ": " + e.getMessage(), e);
        }

        clearMaTuSinhCache();
        try {
            BanHangBus.dongBoKhachHangTuDatabase(true);
        } catch (Exception ignored) {
            // Non-fatal if caller hasn't initialized BanHangBus yet
        }
    }

    private static void ensureAdminNv001BeforeSeed(Connection conn, String pbkdf2Pass) throws SQLException {
        boolean hasNv001Tk = false;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM TaiKhoan WHERE maTaiKhoan = N'NV001'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                hasNv001Tk = rs.getInt(1) > 0;
            }
        }
        if (!hasNv001Tk) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO TaiKhoan (maTaiKhoan, soDienThoai, email, matKhau, vaiTro, trangThaiHoatDong) "
                            + "VALUES (N'NV001', N'0901234567', N'minh.quanly@miopet.vn', ?, N'NVQL', 1)")) {
                ps.setString(1, pbkdf2Pass);
                ps.executeUpdate();
            }
        } else {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE TaiKhoan SET soDienThoai = N'0901234567', vaiTro = N'NVQL', "
                            + "trangThaiHoatDong = 1, matKhau = ? WHERE maTaiKhoan = N'NV001'")) {
                ps.setString(1, pbkdf2Pass);
                ps.executeUpdate();
            }
        }

        boolean hasNv001Nv = false;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM NhanVien WHERE maNhanVien = N'NV001'");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                hasNv001Nv = rs.getInt(1) > 0;
            }
        }
        if (!hasNv001Nv) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO NhanVien (maNhanVien, hoTen, chucVu, soDienThoai, email, maTaiKhoan) "
                            + "VALUES (N'NV001', N'Lê Khãi Minh', N'Quản lý cửa hàng', N'0901234567', N'minh.quanly@miopet.vn', N'NV001')")) {
                ps.executeUpdate();
            }
        }
    }

    private static void clearBusinessTablesInReverseFkOrder(Connection conn) throws SQLException {
        List<String> allTables = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT name FROM sys.tables WHERE is_ms_shipped = 0 ORDER BY name");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                allTables.add(rs.getString(1));
            }
        }

        String fkSql = "SELECT OBJECT_NAME(fk.parent_object_id) AS childTable, "
                + "OBJECT_NAME(fk.referenced_object_id) AS parentTable "
                + "FROM sys.foreign_keys fk";
        Set<String> uniqueEdges = new LinkedHashSet<>();
        try (PreparedStatement ps = conn.prepareStatement(fkSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String child = rs.getString("childTable");
                String parent = rs.getString("parentTable");
                if (child == null || parent == null || child.equalsIgnoreCase(parent)) {
                    continue;
                }
                uniqueEdges.add(child + "->" + parent);
            }
        }

        // Reverse topological sort: start with tables having 0 children referencing them?
        // Actually: child -> parent edges mean delete children BEFORE parents.
        // Build in-degree = number of children referencing this table.
        Map<String, Set<String>> parentsOf = new HashMap<>();
        Map<String, Integer> childRefCount = new HashMap<>();
        for (String t : allTables) {
            parentsOf.put(t, new LinkedHashSet<>());
            childRefCount.put(t, 0);
        }
        for (String edge : uniqueEdges) {
            String[] parts = edge.split("->", 2);
            String child = parts[0];
            String parent = parts[1];
            if (parentsOf.containsKey(child) && childRefCount.containsKey(parent)) {
                parentsOf.get(child).add(parent);
                childRefCount.put(parent, childRefCount.get(parent) + 1);
            }
        }

        Deque<String> queue = new ArrayDeque<>();
        for (String t : allTables) {
            if (childRefCount.get(t) == 0) {
                queue.add(t);
            }
        }

        List<String> deleteOrder = new ArrayList<>();
        Set<String> visited = new LinkedHashSet<>();
        while (!queue.isEmpty()) {
            String t = queue.poll();
            if (!visited.add(t)) continue;
            deleteOrder.add(t);
            for (String parent : parentsOf.get(t)) {
                int rem = childRefCount.get(parent) - 1;
                childRefCount.put(parent, rem);
                if (rem == 0) {
                    queue.add(parent);
                }
            }
        }
        for (String t : allTables) {
            if (!visited.contains(t)) {
                deleteOrder.add(t);
            }
        }

        // Execute deletes in topological leaf-first order with retry pass for any nullable cycles
        List<String> pending = new ArrayList<>();
        for (String t : deleteOrder) {
            if ("GoiSpaPass".equalsIgnoreCase(t)) continue;
            if ("BangCapSo".equalsIgnoreCase(t)) continue;
            pending.add(t);
        }

        SQLException lastError = null;
        for (int pass = 0; pass < 3 && !pending.isEmpty(); pass++) {
            List<String> nextPending = new ArrayList<>();
            for (String table : pending) {
                String sql;
                if ("NhanVien".equalsIgnoreCase(table)) {
                    sql = "DELETE FROM [dbo].[NhanVien] WHERE maNhanVien <> N'NV001'";
                } else if ("TaiKhoan".equalsIgnoreCase(table)) {
                    sql = "DELETE FROM [dbo].[TaiKhoan] WHERE maTaiKhoan <> N'NV001'";
                } else {
                    sql = "DELETE FROM [dbo].[" + table + "]";
                }
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate(sql);
                } catch (SQLException ex) {
                    lastError = ex;
                    nextPending.add(table);
                }
            }
            if (nextPending.size() == pending.size()) {
                break;
            }
            pending = nextPending;
        }
        if (!pending.isEmpty()) {
            throw new SQLException("Could not clear tables: " + pending
                    + (lastError != null ? " — " + lastError.getMessage() : ""), lastError);
        }

        if (allTables.stream().anyMatch(t -> "BangCapSo".equalsIgnoreCase(t))) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE [dbo].[BangCapSo] SET soHienTai = 0");
            }
        }
    }

    private static void executeSeedSql(Connection conn, boolean demoMode) throws SQLException {
        Path sqlPath = Path.of("sql", "HeThongQuanLyCuaHangThuCung.sql");
        String rawSql;
        try {
            rawSql = Files.readString(sqlPath, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot read " + sqlPath, e);
        }

        // Strip UTF-8 BOM if present
        if (rawSql.startsWith("\uFEFF")) {
            rawSql = rawSql.substring(1);
        }

        String serverName;
        String actualDb;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT CONVERT(NVARCHAR(128), SERVERPROPERTY(N'ServerName')), DB_NAME()");
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Cannot resolve SQL Server instance and database name");
            }
            serverName = rs.getString(1);
            actualDb = rs.getString(2);
        }
        if (!EXPECTED_TEST_DB.equals(actualDb) || serverName == null || serverName.isBlank()) {
            throw new IllegalStateException(
                    "ABORT: Refusing to seed unexpected target [" + serverName + "/" + actualDb + "]");
        }
        String escapedServer = serverName.replace("'", "''");
        String sqlToRun = rawSql
                .replace("DECLARE @InstanceDich SYSNAME = NULL;",
                         "DECLARE @InstanceDich SYSNAME = N'" + escapedServer + "';")
                .replace("DECLARE @DatabaseDich SYSNAME = NULL;",
                         "DECLARE @DatabaseDich SYSNAME = N'" + EXPECTED_TEST_DB + "';");
        if (demoMode) {
            sqlToRun = sqlToRun
                    .replace("DECLARE @CheDoChay NVARCHAR(50) = N'AUTO';",
                             "DECLARE @CheDoChay NVARCHAR(50) = N'DEMO_DATA';")
                    .replace("DECLARE @CheDoChay NVARCHAR(50) = N'SCHEMA_ONLY';",
                             "DECLARE @CheDoChay NVARCHAR(50) = N'DEMO_DATA';")
                    .replace("DECLARE @XacNhanDemo NVARCHAR(100) = NULL;",
                             "DECLARE @XacNhanDemo NVARCHAR(100) = N'PETSHOP_MIO_DEMO_FRESH_ONLY';");
        } else {
            sqlToRun = sqlToRun
                    .replace("DECLARE @CheDoChay NVARCHAR(50) = N'AUTO';",
                             "DECLARE @CheDoChay NVARCHAR(50) = N'SCHEMA_ONLY';");
        }

        String[] batches = GO_BATCH_SPLITTER.split(sqlToRun);
        for (int i = 0; i < batches.length; i++) {
            String batch = batches[i].trim();
            if (batch.isEmpty()) continue;
            try (Statement st = conn.createStatement()) {
                boolean hasRs = st.execute(batch);
                while (true) {
                    if (hasRs) {
                        try (ResultSet rs = st.getResultSet()) {
                            while (rs.next()) { /* drain */ }
                        }
                    } else if (st.getUpdateCount() == -1) {
                        break;
                    }
                    hasRs = st.getMoreResults();
                }
            } catch (SQLException e) {
                String preview = batch.length() > 200 ? batch.substring(0, 200) + "..." : batch;
                throw new SQLException("Seed SQL (" + (demoMode ? "DEMO_DATA" : "SCHEMA_ONLY")
                        + ") batch #" + i + " failed: " + e.getMessage() + "\nBatch: " + preview, e);
            }
        }
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM sys.tables WHERE is_ms_shipped = 0 AND name = ?")) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private static void activateDeterministicTestAccounts(Connection conn, String pbkdf2Pass) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE TaiKhoan SET matKhau = ?, trangThaiHoatDong = 1 "
                        + "WHERE maTaiKhoan IN (N'NV001', N'NV003', N'NV005', N'NV007')")) {
            ps.setString(1, pbkdf2Pass);
            ps.executeUpdate();
        }

        // Reset optional M4 lockout columns if they exist in TaiKhoan
        if (columnExists(conn, "TaiKhoan", "soLanDangNhapSai")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE TaiKhoan SET soLanDangNhapSai = 0");
            }
        }
        if (columnExists(conn, "TaiKhoan", "khoaDen")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE TaiKhoan SET khoaDen = NULL");
            }
        }
        if (columnExists(conn, "TaiKhoan", "thoiGianKhoa")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE TaiKhoan SET thoiGianKhoa = NULL");
            }
        }
        if (columnExists(conn, "TaiKhoan", "thoiGianKhoaTam")) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE TaiKhoan SET thoiGianKhoaTam = NULL");
            }
        }
    }

    public static void clearMaTuSinhCache() {
        try {
            Field f = MaTuSinhHelper.class.getDeclaredField("MAX_CACHE");
            f.setAccessible(true);
            Object val = f.get(null);
            if (val instanceof Map<?, ?> map) {
                map.clear();
            }
        } catch (Exception ignored) {
            // Optional if M1 removes MAX_CACHE completely
        }
    }

    public static boolean tableExists(String tableName) {
        verifyTestDatabaseTarget();
        return queryInt("SELECT COUNT(*) FROM sys.tables WHERE is_ms_shipped = 0 AND name = ?", tableName) > 0;
    }

    public static boolean columnExists(String tableName, String columnName) {
        verifyTestDatabaseTarget();
        try (Connection conn = DBConnection.getConnection()) {
            return columnExists(conn, tableName, columnName);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean columnExists(Connection conn, String tableName, String columnName) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COUNT(*) FROM sys.columns WHERE object_id = OBJECT_ID(?) AND name = ?")) {
            ps.setString(1, "dbo." + tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static int queryInt(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new IllegalStateException("Expected single int row for: " + sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("queryInt failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static long queryLong(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
                throw new IllegalStateException("Expected single long row for: " + sql);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("queryLong failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static BigDecimal queryBigDecimal(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal bd = rs.getBigDecimal(1);
                    return bd != null ? bd : BigDecimal.ZERO;
                }
                return BigDecimal.ZERO;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("queryBigDecimal failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static String queryString(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("queryString failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static List<Map<String, Object>> queryRows(String sql, Object... params) {
        verifyTestDatabaseTarget();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int c = 1; c <= cols; c++) {
                        String label = meta.getColumnLabel(c);
                        if (label == null || label.isEmpty()) label = meta.getColumnName(c);
                        row.put(label, rs.getObject(c));
                    }
                    rows.add(row);
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("queryRows failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static int execSql(String sql, Object... params) {
        verifyTestDatabaseTarget();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("execSql failed: " + sql + " — " + e.getMessage(), e);
        }
    }

    public static NhanVien findBaselineActiveEmployee(String maNhanVien) {
        verifyTestDatabaseTarget();
        try {
            NhanVienDAO nvDao = new NhanVienDAO();
            TaiKhoanDAO tkDao = new TaiKhoanDAO();
            NhanVien nv = nvDao.findByMaNhanVien(maNhanVien);
            if (nv == null) {
                throw new IllegalStateException("Baseline employee not found: " + maNhanVien);
            }
            TaiKhoan tk = tkDao.findByMaTaiKhoan(maNhanVien);
            nv.setTaiKhoan(tk);
            return nv;
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot load employee " + maNhanVien + ": " + e.getMessage(), e);
        }
    }

    private static void bindParams(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) return;
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
