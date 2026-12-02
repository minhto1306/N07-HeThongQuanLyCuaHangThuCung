package utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Tiện ích nạp cấu hình VietQR & SePay theo thứ tự ưu tiên:
 * 1. config/vietqr.properties
 * 2. config/vietqr.local.properties (gitignored)
 * 3. Biến môi trường hệ thống (VIETQR_*, SEPAY_API_TOKEN, SEPAY_API_URL, SEPAY_POLL_INTERVAL_SECONDS)
 */
public final class VietQRConfigHelper {

    private static String bankId = "970422";
    private static String bankName = "Ngân hàng TMCP Quân Đội (MB Bank)";
    private static String accountNo = "";
    private static String accountName = "";
    private static String template = "qr_only";
    private static String sepayApiToken = "";
    private static String sepayApiUrl = "https://my.sepay.vn/userapi/transactions/list";
    private static int sepayPollIntervalSeconds = 3;

    static {
        napCauHinh();
    }

    private VietQRConfigHelper() {}

    private static void applyFile(File f, boolean allowBlankOverwrite) {
        if (!f.isFile()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(reader);
            String v;
            if ((v = p.getProperty("vietqr.bankId")) != null && !v.isBlank()) bankId = v.trim();
            if ((v = p.getProperty("vietqr.bankName")) != null && !v.isBlank()) bankName = v.trim();
            if ((v = p.getProperty("vietqr.accountNo")) != null && (allowBlankOverwrite || !v.isBlank())) accountNo = v.trim();
            if ((v = p.getProperty("vietqr.accountName")) != null && (allowBlankOverwrite || !v.isBlank())) accountName = v.trim();
            if ((v = p.getProperty("vietqr.template")) != null && !v.isBlank()) template = v.trim();
            if ((v = p.getProperty("sepay.apiToken")) != null && (allowBlankOverwrite || !v.isBlank())) sepayApiToken = v.trim();
            if ((v = p.getProperty("sepay.apiUrl")) != null && !v.isBlank()) sepayApiUrl = v.trim();
            if ((v = p.getProperty("sepay.pollIntervalSeconds")) != null && !v.isBlank()) {
                try {
                    sepayPollIntervalSeconds = Math.max(2, Integer.parseInt(v.trim()));
                } catch (NumberFormatException ignored) {
                    sepayPollIntervalSeconds = 3;
                }
            }
        } catch (Exception ex) {
            System.err.println("[VietQRConfigHelper] Không thể đọc " + f.getPath() + ": " + ex.getMessage());
        }
    }

    public static synchronized void napCauHinh() {
        bankId = "970422";
        bankName = "Ngân hàng TMCP Quân Đội (MB Bank)";
        accountNo = "";
        accountName = "";
        template = "qr_only";
        sepayApiToken = "";
        sepayApiUrl = "https://my.sepay.vn/userapi/transactions/list";
        sepayPollIntervalSeconds = 3;

        applyFile(new File("config/vietqr.properties"), true);
        applyFile(new File("config/vietqr.local.properties"), false);

        String env;
        if ((env = System.getenv("VIETQR_BANK_ID")) != null && !env.isBlank()) bankId = env.trim();
        if ((env = System.getenv("VIETQR_BANK_NAME")) != null && !env.isBlank()) bankName = env.trim();
        if ((env = System.getenv("VIETQR_ACCOUNT_NO")) != null && !env.isBlank()) accountNo = env.trim();
        if ((env = System.getenv("VIETQR_ACCOUNT_NAME")) != null && !env.isBlank()) accountName = env.trim();
        if ((env = System.getenv("VIETQR_TEMPLATE")) != null && !env.isBlank()) template = env.trim();
        if ((env = System.getenv("SEPAY_API_TOKEN")) != null && !env.isBlank()) sepayApiToken = env.trim();
        if ((env = System.getenv("SEPAY_API_URL")) != null && !env.isBlank()) sepayApiUrl = env.trim();
        if ((env = System.getenv("SEPAY_POLL_INTERVAL_SECONDS")) != null && !env.isBlank()) {
            try {
                sepayPollIntervalSeconds = Math.max(2, Integer.parseInt(env.trim()));
            } catch (NumberFormatException ignored) {}
        }
    }

    public static String getBankId() { return bankId; }
    public static String getBankName() { return bankName; }
    public static String getAccountNo() { return accountNo; }
    public static String getAccountName() { return accountName; }
    public static String getTemplate() { return template; }
    public static String getSepayApiToken() { return sepayApiToken; }
    public static String getSepayApiUrl() { return sepayApiUrl; }
    public static int getSepayPollIntervalSeconds() { return sepayPollIntervalSeconds; }
}
