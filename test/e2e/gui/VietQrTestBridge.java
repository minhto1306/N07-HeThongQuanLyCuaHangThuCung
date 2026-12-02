package gui;

import java.awt.image.BufferedImage;
import java.time.LocalDateTime;

/**
 * Test-only bridge inside package gui to access package-private static helpers on VietQRDialog
 * without modifying src/gui/VietQRDialog.java.
 */
public final class VietQrTestBridge {

    private VietQrTestBridge() {}

    public record SePayResult(
            boolean matched,
            long amountIn,
            String transactionId,
            boolean unauthorized,
            String errorMessage
    ) {}

    public static String taoChuoiEMVCoVietQR(String bankId, String accountNo, long amount, String addInfo) {
        return VietQRDialog.taoChuoiEMVCoVietQR(bankId, accountNo, amount, addInfo);
    }

    public static BufferedImage taoAnhVietQROffline(
            String bankId, String accountNo, long amount, String addInfo, int targetSize) {
        return VietQRDialog.taoAnhVietQROffline(bankId, accountNo, amount, addInfo, targetSize);
    }

    public static String tinhCRC16CCITT(String data) {
        return VietQRDialog.tinhCRC16CCITT(data);
    }

    public static SePayResult timGiaoDichKhopSePay(
            String json, long expectedAmount, String expectedContent, LocalDateTime minTime) {
        VietQRDialog.SePayCheckResult res =
                VietQRDialog.timGiaoDichKhopSePay(json, expectedAmount, expectedContent, minTime);
        if (res == null) {
            return new SePayResult(false, 0L, null, false, "null result");
        }
        return new SePayResult(
                res.matched,
                res.amountIn,
                res.transactionId,
                res.unauthorized,
                res.errorMessage);
    }
}
