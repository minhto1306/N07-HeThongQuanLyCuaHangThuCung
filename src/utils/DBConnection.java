package utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    // mấy thông số kết nối mặc định, xíu nạp từ file database.properties đè lên
    private static String host = "localhost";
    private static String port = "1433";
    private static String databaseName = "QuanLyCuaHangThuCung";
    private static String user = "";
    private static String password = "";
    private static String instance = "SQLEXPRESS";
    private static int loginTimeout = 3;

    private static Connection connection = null;
    private static boolean checkedConnection = false;
    private static boolean dbAvailable = false;

    static {
        loadConfig();
    }

    private DBConnection() {}

    private static void applyDbProperties(File file, boolean allowBlankOverwrite) {
        if (!file.isFile()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Properties prop = new Properties();
            prop.load(reader);

            String v;
            if ((v = prop.getProperty("db.host")) != null && (allowBlankOverwrite || !v.isBlank())) host = v.trim();
            if ((v = prop.getProperty("db.port")) != null && (allowBlankOverwrite || !v.isBlank())) port = v.trim();
            if ((v = prop.getProperty("db.name")) != null && (allowBlankOverwrite || !v.isBlank())) databaseName = v.trim();
            if ((v = prop.getProperty("db.user")) != null && (allowBlankOverwrite || !v.isBlank())) user = v.trim();
            if ((v = prop.getProperty("db.password")) != null && (allowBlankOverwrite || !v.isBlank())) password = v.trim();
            if ((v = prop.getProperty("db.instance")) != null && (allowBlankOverwrite || !v.isBlank())) instance = v.trim();
            if ((v = prop.getProperty("db.timeout")) != null && !v.isBlank()) {
                try { loginTimeout = Math.max(1, Integer.parseInt(v.trim())); } catch (NumberFormatException ignored) {}
            }
        } catch (Exception e) {
            System.err.println("ko doc dc file config db (" + file.getPath() + "): " + e.getMessage());
        }
    }

    // đọc file database.properties -> database.local.properties -> biến môi trường hệ thống
    private static void loadConfig() {
        String customPath = System.getProperty("petshop.db.config");
        boolean hasCustomConfig = customPath != null && !customPath.isBlank();
        String configPath = hasCustomConfig ? customPath.trim() : "config/database.properties";
        File configFile = new File(configPath);
        if (!configFile.isFile() && hasCustomConfig) {
            throw new IllegalStateException("Không tìm thấy cấu hình CSDL: " + configFile.getAbsolutePath());
        }
        applyDbProperties(configFile, true);
        if (!hasCustomConfig) {
            applyDbProperties(new File("config/database.local.properties"), false);
            String envHost = System.getenv("DB_HOST");
            if (envHost != null && !envHost.isBlank()) host = envHost.trim();
            String envPort = System.getenv("DB_PORT");
            if (envPort != null && !envPort.isBlank()) port = envPort.trim();
            String envName = System.getenv("DB_NAME");
            if (envName != null && !envName.isBlank()) databaseName = envName.trim();
            String envInst = System.getenv("DB_INSTANCE");
            if (envInst != null && !envInst.isBlank()) instance = envInst.trim();
        }
        // Đọc biến môi trường DB_USER / DB_PASSWORD (ưu tiên nếu chưa có trong file hoặc không dùng custom test config)
        String envUser = System.getenv("DB_USER");
        if (envUser != null && !envUser.isBlank() && (!hasCustomConfig || user == null || user.isBlank())) {
            user = envUser.trim();
        }
        String envPass = System.getenv("DB_PASSWORD");
        if (envPass != null && !envPass.isBlank() && (!hasCustomConfig || password == null || password.isBlank())) {
            password = envPass.trim();
        }
    }

    // hàm tạo chuỗi kết nối
    private static String buildUrl(boolean usePort) {
        return buildUrl(usePort, password);
    }

    private static String buildUrl(boolean usePort, String pass) {
        if (usePort && port != null && !port.isEmpty()) {
            // kết nối qua port 1433
            return String.format(
                    "jdbc:sqlserver://%s:%s;databaseName=%s;user=%s;password=%s;encrypt=true;trustServerCertificate=true;loginTimeout=%d;",
                    host, port, databaseName, user, pass, loginTimeout);
        } else {
            // kết nối qua sqlexpress
            return String.format(
                    "jdbc:sqlserver://%s;instanceName=%s;databaseName=%s;user=%s;password=%s;encrypt=true;trustServerCertificate=true;loginTimeout=%d;",
                    host, instance, databaseName, user, pass, loginTimeout);
        }
    }

    public static Connection getConnection() throws SQLException {
        return getNewConnection();
    }

    // mở kết nối mới (chỉ dùng tài khoản và mật khẩu được cấu hình tường minh, cấm mật khẩu rỗng và cấm tự gán sa)
    public static Connection getNewConnection() throws SQLException {
        if (user == null || user.isBlank()) {
            throw new IllegalStateException("Chưa cấu hình tài khoản (db.user) truy cập CSDL trong config/database.properties hoặc biến môi trường DB_USER!");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Chưa cấu hình mật khẩu (db.password) truy cập CSDL trong config/database.properties hoặc biến môi trường DB_PASSWORD!");
        }
        SQLException lastEx = null;

        // 1. Thử kết nối qua port mặc định 1433
        try {
            String url1 = buildUrl(true, password);
            Connection conn = DriverManager.getConnection(url1);
            dbAvailable = true;
            return conn;
        } catch (SQLException e1) {
            lastEx = e1;
        }

        // 2. Thử kết nối qua Named Instance SQLEXPRESS
        try {
            String url2 = buildUrl(false, password);
            Connection conn = DriverManager.getConnection(url2);
            dbAvailable = true;
            return conn;
        } catch (SQLException e2) {
            lastEx = e2;
        }

        dbAvailable = false;
        throw new SQLException("Không thể kết nối đến máy chủ CSDL SQL Server (" + databaseName + ") với tài khoản [" + user + "]. Vui lòng kiểm tra lại cấu hình trong " + System.getProperty("petshop.db.config", "config/database.properties") + "!", lastEx);
    }

    // check xem có đang online ko
    public static boolean isDatabaseAvailable() {
        if (!checkedConnection) {
            try (Connection conn = getNewConnection()) {
                dbAvailable = (conn != null && !conn.isClosed());
            } catch (Exception e) {
                dbAvailable = false;
            }
            checkedConnection = true;
        }
        return dbAvailable;
    }

    public static boolean isOfflineMode() {
        return !isDatabaseAvailable();
    }

    public static void retryConnection() {
        loadConfig();
        closeConnection();
        checkedConnection = false;
        isDatabaseAvailable();
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException ignored) {
            } finally {
                connection = null;
            }
        }
    }

    // hàm main test thử kết nối
    public static void main(String[] args) {
        System.out.println("Dang test ket noi db...");
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Ket noi ok roi nha: " + databaseName);
            }
        } catch (SQLException e) {
            System.err.println("Ket noi that bai: " + e.getMessage());
        }
    }
}
