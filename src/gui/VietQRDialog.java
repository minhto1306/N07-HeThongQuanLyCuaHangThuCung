package gui;

import utils.ThemeColors;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hộp thoại hiển thị mã VietQR động chuẩn NAPAS 24/7 dành cho Quầy Thu Ngân POS (Nhóm 07).
 * - TỰ ĐỘNG KHÓA CỨNG SỐ TIỀN ĐƠN HÀNG (Khách quét mã là màn hình ngân hàng tự động điền đúng số tiền,
 *   không cho phép sửa, chống tuyệt đối việc khách chuyển thiếu hoặc chuyển dư).
 * - Tự động chuẩn hóa và điền Mã hóa đơn vào nội dung chuyển khoản để đối soát chính xác 100%.
 * - Hỗ trợ nạp cấu hình UTF-8 từ `config/vietqr.properties`.
 * - Gọi trực tiếp VietQR JSON API v2 (/v2/generate) với template qr_only sắc nét.
 */
public class VietQRDialog extends JDialog {

    private static final DecimalFormat df = new DecimalFormat("#,### đ");

    static final class VietQRResult {
        final BufferedImage image;
        final String qrCodePayload;
        final String errorMessage;

        VietQRResult(BufferedImage image, String qrCodePayload, String errorMessage) {
            this.image = image;
            this.qrCodePayload = qrCodePayload;
            this.errorMessage = errorMessage;
        }
    }

    // Thông tin tài khoản mặc định (MB Bank - Mã BIN: 970422)
    private String bankId = "970422";
    private String bankName = "Ngân hàng TMCP Quân Đội (MB Bank)";
    private String accountNo = "0349445392";
    private String accountName = "LE KHAI MINH";
    private String template = "qr_only";

    // Cấu hình tự động đối soát qua SePay (tùy chọn)
    private String sepayApiToken = "";
    private String sepayApiUrl = "https://my.sepay.vn/userapi/transactions/list";
    private int sepayPollIntervalSeconds = 3;

    private final String maHoaDon;
    private final String noiDungCK;
    private final long tongThanhToan;
    private final String tenKhach;
    private final LocalDateTime thoiDiemMoDialog = LocalDateTime.now();

    private boolean xacNhanThanhCong = false;
    private ScheduledExecutorService sepayScheduler;
    private final AtomicBoolean dangKiemTraSePay = new AtomicBoolean(false);
    private final AtomicBoolean daTuDongXacNhan = new AtomicBoolean(false);

    private JLabel lblQRCode;
    private JLabel lblTrangThaiKetNoi;
    private JButton btnXacNhan;
    private JButton btnHuy;

    public VietQRDialog(Frame parent, String maHoaDon, long tongThanhToan, String tenKhach) {
        super(parent, "THANH TOÁN VIETQR 24/7 - ĐƠN HÀNG " + maHoaDon, true);
        this.maHoaDon = maHoaDon != null ? maHoaDon : "HD000000";
        this.noiDungCK = chuanHoaNoiDungCK(this.maHoaDon);
        this.tongThanhToan = Math.max(0, tongThanhToan);
        this.tenKhach = (tenKhach != null && !tenKhach.trim().isEmpty()) ? tenKhach : "Khách vãng lai";

        napCauHinhVietQR();
        khoiTaoGiaoDien();
        taiMaVietQRBatDongBo();
        batDauTuDongKiemTraSePay();
    }

    /**
     * Phương thức tiện ích tĩnh mở hộp thoại VietQR và chờ Thu ngân bấm xác nhận nhận tiền.
     * @return true nếu đã nhận tiền và xác nhận in hóa đơn, false nếu hủy.
     */
    public static boolean xacNhanThanhToanVietQR(Component parentComp, String maHD, long tongTien, String tenKhach) {
        Window window = SwingUtilities.getWindowAncestor(parentComp);
        Frame parentFrame = (window instanceof Frame) ? (Frame) window : null;
        VietQRDialog dlg = new VietQRDialog(parentFrame, maHD, tongTien, tenKhach);
        dlg.setVisible(true);
        return dlg.isXacNhanThanhCong();
    }

    public boolean isXacNhanThanhCong() {
        return xacNhanThanhCong;
    }

    /**
     * Nạp thông tin tài khoản từ file `config/vietqr.properties`
     */
    // nạp stk với ngân hàng từ file properties (UTF-8)
    void napCauHinhVietQR() {
        File propFile = new File("config/vietqr.properties");
        if (propFile.exists()) {
            try (Reader reader = new InputStreamReader(new FileInputStream(propFile), StandardCharsets.UTF_8)) {
                Properties p = new Properties();
                p.load(reader);
                if (p.getProperty("vietqr.bankId") != null) bankId = p.getProperty("vietqr.bankId").trim();
                if (p.getProperty("vietqr.bankName") != null) bankName = p.getProperty("vietqr.bankName").trim();
                if (p.getProperty("vietqr.accountNo") != null) accountNo = p.getProperty("vietqr.accountNo").trim();
                if (p.getProperty("vietqr.accountName") != null) accountName = p.getProperty("vietqr.accountName").trim();
                if (p.getProperty("vietqr.template") != null) template = p.getProperty("vietqr.template").trim();
                if (p.getProperty("sepay.apiToken") != null) sepayApiToken = p.getProperty("sepay.apiToken").trim();
                if (p.getProperty("sepay.apiUrl") != null && !p.getProperty("sepay.apiUrl").trim().isEmpty()) {
                    sepayApiUrl = p.getProperty("sepay.apiUrl").trim();
                }
                if (p.getProperty("sepay.pollIntervalSeconds") != null) {
                    try {
                        sepayPollIntervalSeconds = Math.max(2, Integer.parseInt(p.getProperty("sepay.pollIntervalSeconds").trim()));
                    } catch (NumberFormatException ignored) {
                        sepayPollIntervalSeconds = 3;
                    }
                }
            } catch (Exception ex) {
                System.err.println("[VietQRDialog] Không thể đọc config/vietqr.properties: " + ex.getMessage());
            }
        }
        if (sepayApiToken == null || sepayApiToken.isEmpty()) {
            String envToken = System.getenv("SEPAY_API_TOKEN");
            if (envToken != null && !envToken.trim().isEmpty()) {
                sepayApiToken = envToken.trim();
            }
        }
    }

    @Override
    public void dispose() {
        dungTuDongKiemTraSePay();
        super.dispose();
    }

    String getBankName() { return bankName; }
    String getBankId() { return bankId; }
    String getAccountNo() { return accountNo; }
    String getAccountName() { return accountName; }
    String getTemplate() { return template; }

    private void khoiTaoGiaoDien() {
        setSize(480, 720);
        setResizable(false);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0xF8, 0xFA, 0xFC));

        // Chỉ ESC được dùng làm phím tắt. Không cho xác nhận tiền bằng một phím
        // tắt vô tình; thu ngân phải chủ động đối chiếu ứng dụng ngân hàng.
        getRootPane().registerKeyboardAction(e -> {
            xacNhanThanhCong = false;
            dispose();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        // 1. HEADER BANNER
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0x1E, 0x3A, 0x8A)); // Xanh Navy MB Bank sang trọng
        pnlHeader.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lblTitle = new JLabel("THANH TOÁN VIETQR ĐỘNG (NAPAS 247)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Mã QR đã gắn cố định số tiền: " + df.format(tongThanhToan) + " • Khách không cần nhập tay");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(0x93, 0xC5, 0xFD));

        JPanel pnlHeaderTitle = new JPanel(new GridLayout(2, 1, 0, 3));
        pnlHeaderTitle.setOpaque(false);
        pnlHeaderTitle.add(lblTitle);
        pnlHeaderTitle.add(lblSubtitle);

        pnlHeader.add(pnlHeaderTitle, BorderLayout.CENTER);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. NỘI DUNG CHÍNH (CENTER)
        JPanel pnlBody = new JPanel();
        pnlBody.setLayout(new BoxLayout(pnlBody, BoxLayout.Y_AXIS));
        pnlBody.setOpaque(false);
        pnlBody.setBorder(new EmptyBorder(12, 20, 12, 20));

        // Khung hiển thị ảnh QR Code
        JPanel pnlQRWrapper = new JPanel(new BorderLayout());
        pnlQRWrapper.setBackground(Color.WHITE);
        pnlQRWrapper.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xE2, 0xE8, 0xF0), 1, true),
                new EmptyBorder(8, 8, 8, 8)
        ));
        pnlQRWrapper.setMaximumSize(new Dimension(320, 320));
        pnlQRWrapper.setPreferredSize(new Dimension(320, 320));
        pnlQRWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblQRCode = new JLabel("<html><center>Đang kết nối cổng VietQR Napas...<br><small>Khởi tạo mã QR động gắn số tiền " + df.format(tongThanhToan) + "</small></center></html>", SwingConstants.CENTER);
        lblQRCode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblQRCode.setForeground(ThemeColors.TEXT_MUTED);
        pnlQRWrapper.add(lblQRCode, BorderLayout.CENTER);

        // Trạng thái kết nối + Nút tải lại QR
        JPanel pnlStatusRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        pnlStatusRow.setOpaque(false);
        pnlStatusRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblTrangThaiKetNoi = new JLabel("Đang tạo mã VietQR động đính kèm số tiền...", SwingConstants.CENTER);
        lblTrangThaiKetNoi.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTrangThaiKetNoi.setForeground(new Color(0x02, 0x84, 0xC7));

        JButton btnTaiLaiQR = new JButton("Tải lại QR");
        btnTaiLaiQR.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnTaiLaiQR.setMargin(new Insets(2, 8, 2, 8));
        btnTaiLaiQR.setBackground(new Color(0xEFF6FF));
        btnTaiLaiQR.setForeground(new Color(0x1D, 0x4E, 0xD8));
        btnTaiLaiQR.setFocusPainted(false);
        btnTaiLaiQR.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTaiLaiQR.setBorder(new LineBorder(new Color(0xBF, 0xDB, 0xFE), 1, true));
        btnTaiLaiQR.addActionListener(e -> taiMaVietQRBatDongBo());

        pnlStatusRow.add(lblTrangThaiKetNoi);
        pnlStatusRow.add(btnTaiLaiQR);

        // Khung thông tin chi tiết hóa đơn & tài khoản nhận
        JPanel pnlDetails = new JPanel(new GridBagLayout());
        pnlDetails.setBackground(Color.WHITE);
        pnlDetails.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xCB, 0xD5, 0xE1), 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));
        pnlDetails.setMaximumSize(new Dimension(420, 185));
        pnlDetails.setPreferredSize(new Dimension(420, 185));
        pnlDetails.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 4, 3, 4);

        themDongThongTin(pnlDetails, gbc, 0, "Ngân hàng nhận:", bankName, null);
        themDongThongTin(pnlDetails, gbc, 1, "Chủ tài khoản:", accountName, null);
        themDongThongTin(pnlDetails, gbc, 2, "Số tài khoản:", accountNo, accountNo);
        themDongThongTin(pnlDetails, gbc, 3, "Số tiền cần chuyển:", df.format(tongThanhToan), null, true);
        themDongThongTin(pnlDetails, gbc, 4, "Nội dung chuyển khoản:", noiDungCK, noiDungCK);

        pnlBody.add(pnlQRWrapper);
        pnlBody.add(Box.createVerticalStrut(6));
        pnlBody.add(pnlStatusRow);
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(pnlDetails);

        add(pnlBody, BorderLayout.CENTER);

        // 3. THANH ĐIỀU KHIỂN DƯỚI CÙNG (ACTIONS)
        JPanel pnlActions = new JPanel(new BorderLayout(12, 0));
        pnlActions.setBackground(Color.WHITE);
        pnlActions.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE2, 0xE8, 0xF0)),
                new EmptyBorder(12, 20, 14, 20)
        ));

        btnHuy = new JButton("Hủy / Đóng (ESC)");
        btnHuy.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnHuy.setPreferredSize(new Dimension(140, 42));
        btnHuy.setBackground(new Color(0xF1, 0xF5, 0xF9));
        btnHuy.setForeground(ThemeColors.TEXT_MUTED);
        btnHuy.setFocusPainted(false);
        btnHuy.setBorder(new LineBorder(new Color(0xCB, 0xD5, 0xE1), 1, true));
        btnHuy.addActionListener(e -> {
            xacNhanThanhCong = false;
            dispose();
        });

        btnXacNhan = new JButton("ĐÃ ĐỐI CHIẾU NGÂN HÀNG");
        btnXacNhan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnXacNhan.setPreferredSize(new Dimension(280, 42));
        btnXacNhan.setBackground(new Color(0x10, 0xB9, 0x81)); // Xanh Emerald thành công
        btnXacNhan.setForeground(Color.WHITE);
        btnXacNhan.setFocusPainted(false);
        btnXacNhan.setBorder(new LineBorder(new Color(0x05, 0x96, 0x69), 1, true));
        btnXacNhan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnXacNhan.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Chỉ xác nhận khi giao dịch có nội dung " + noiDungCK + " đã xuất hiện trong ứng dụng ngân hàng\n"
                    + "với đúng số tiền " + df.format(tongThanhToan) + ".\n\nBạn đã đối chiếu đủ hai thông tin trên?",
                    "Xác nhận đối chiếu chuyển khoản",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                xacNhanThanhCong = true;
                dispose();
            }
        });

        pnlActions.add(btnHuy, BorderLayout.WEST);
        pnlActions.add(btnXacNhan, BorderLayout.CENTER);

        add(pnlActions, BorderLayout.SOUTH);
    }

    private void themDongThongTin(JPanel pnl, GridBagConstraints gbc, int row, String label, String value, String copyVal) {
        themDongThongTin(pnl, gbc, row, label, value, copyVal, false);
    }

    private void themDongThongTin(JPanel pnl, GridBagConstraints gbc, int row, String label, String value, String copyVal, boolean highlight) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0.34;
        JLabel lblL = new JLabel(label);
        lblL.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblL.setForeground(new Color(0x64, 0x74, 0x8B));
        pnl.add(lblL, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.56;
        JLabel lblV = new JLabel(value);
        if (highlight) {
            lblV.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblV.setForeground(new Color(0xDC, 0x26, 0x26)); // Màu đỏ số tiền nổi bật
        } else {
            lblV.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblV.setForeground(ThemeColors.TEXT_PRIMARY);
        }
        pnl.add(lblV, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.10;
        if (copyVal != null && !copyVal.isEmpty()) {
            JButton btnCopy = new JButton("Copy");
            btnCopy.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            btnCopy.setMargin(new Insets(1, 4, 1, 4));
            btnCopy.setBackground(new Color(0xF1, 0xF5, 0xF9));
            btnCopy.setForeground(new Color(0x02, 0x84, 0xC7));
            btnCopy.setFocusPainted(false);
            btnCopy.setBorder(new LineBorder(new Color(0xBA, 0xE6, 0xFD), 1, true));
            btnCopy.setToolTipText("Sao chép");
            btnCopy.addActionListener(e -> {
                try {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(copyVal), null);
                    btnCopy.setText("Đã chép");
                    Timer t = new Timer(1500, evt -> btnCopy.setText("Copy"));
                    t.setRepeats(false);
                    t.start();
                } catch (Exception ignored) { System.err.println("[VietQRDialog] " + ignored.getMessage()); }
            });
            pnl.add(btnCopy, gbc);
        } else {
            pnl.add(Box.createHorizontalStrut(1), gbc);
        }
    }

    // tải ảnh qr ngầm ko làm đơ giao diện
    private void taiMaVietQRBatDongBo() {
        if (lblTrangThaiKetNoi != null) {
            lblTrangThaiKetNoi.setText("Đang kết nối máy chủ VietQR Napas 247...");
            lblTrangThaiKetNoi.setForeground(new Color(0x02, 0x84, 0xC7));
        }

        SwingWorker<VietQRResult, Void> worker = new SwingWorker<>() {
            @Override
            protected VietQRResult doInBackground() {
                return taiMaVietQR(bankId, accountNo, accountName, tongThanhToan, noiDungCK, template);
            }

            @Override
            protected void done() {
                try {
                    VietQRResult res = get();
                    if (res != null && res.image != null) {
                        BufferedImage scaled = scaleQRImage(res.image, 300, 300);
                        lblQRCode.setText(null);
                        lblQRCode.setIcon(new ImageIcon(scaled));

                        if (!daTuDongXacNhan.get()) {
                            if (sepayApiToken != null && !sepayApiToken.isEmpty()) {
                                lblTrangThaiKetNoi.setText("ĐÃ KHÓA SỐ TIỀN " + df.format(tongThanhToan)
                                        + " - Tự động kiểm tra SePay mỗi " + sepayPollIntervalSeconds + "s");
                            } else {
                                lblTrangThaiKetNoi.setText("ĐÃ KHÓA CỐ ĐỊNH SỐ TIỀN " + df.format(tongThanhToan));
                            }
                            lblTrangThaiKetNoi.setForeground(new Color(0x15, 0x80, 0x3D));
                        }
                    } else {
                        String msg = (res != null && res.errorMessage != null)
                                ? res.errorMessage
                                : "Không tải được mã VietQR.";
                        lblQRCode.setIcon(null);
                        lblQRCode.setText("<html><center>" + msg
                                + "<br>Khách có thể chuyển khoản bằng thông tin bên dưới;<br>thu ngân phải đối chiếu ứng dụng ngân hàng.</center></html>");
                        lblTrangThaiKetNoi.setText("Cảnh báo: Mất kết nối VietQR - đối chiếu thủ công");
                        lblTrangThaiKetNoi.setForeground(new Color(0xD9, 0x77, 0x06));
                    }
                } catch (Exception ex) {
                    lblQRCode.setIcon(null);
                    lblQRCode.setText("Không thể tải mã VietQR. Vui lòng chuyển khoản thủ công và đối chiếu ngân hàng.");
                    lblTrangThaiKetNoi.setText("Lỗi: Không thể tạo mã VietQR hợp lệ");
                    lblTrangThaiKetNoi.setForeground(new Color(0xDC, 0x26, 0x26));
                }
            }
        };

        worker.execute();
    }

    static String chuanHoaNoiDungCK(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "THANHTOAN";
        }
        String nfd = Normalizer.normalize(raw, Normalizer.Form.NFD);
        String noAccent = nfd.replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D');
        String clean = noAccent.replaceAll("[^A-Za-z0-9 ]", "")
                .replaceAll("\\s+", " ")
                .trim();
        if (clean.isEmpty()) {
            return "THANHTOAN";
        }
        return clean.length() > 50 ? clean.substring(0, 50).trim() : clean;
    }

    static BufferedImage scaleQRImage(BufferedImage src, int maxW, int maxH) {
        if (src == null || maxW <= 0 || maxH <= 0) {
            return src;
        }
        double ratio = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
        int targetW = Math.max(1, (int) Math.round(src.getWidth() * ratio));
        int targetH = Math.max(1, (int) Math.round(src.getHeight() * ratio));
        BufferedImage dst = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = dst.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, targetW, targetH);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(src, 0, 0, targetW, targetH, null);
        g2.dispose();
        return dst;
    }

    static VietQRResult taiMaVietQR(String bankId, String accountNo, String accountName,
                                    long amount, String addInfo, String template) {
        if (bankId == null || bankId.trim().isEmpty() || accountNo == null || accountNo.trim().isEmpty()) {
            return new VietQRResult(null, null, "Thiếu thông tin ngân hàng hoặc số tài khoản.");
        }
        if (amount <= 0) {
            return new VietQRResult(null, null, "Số tiền thanh toán phải lớn hơn 0.");
        }
        String tpl = (template == null || template.trim().isEmpty()) ? "qr_only" : template.trim();
        String cleanInfo = chuanHoaNoiDungCK(addInfo);
        String cleanName = (accountName == null) ? "" : accountName.trim();

        String jsonInput = String.format(
                "{\"accountNo\":\"%s\",\"accountName\":\"%s\",\"acqId\":\"%s\",\"amount\":%d,\"addInfo\":\"%s\",\"format\":\"text\",\"template\":\"%s\"}",
                escapeJson(accountNo.trim()),
                escapeJson(cleanName),
                escapeJson(bankId.trim()),
                amount,
                escapeJson(cleanInfo),
                escapeJson(tpl)
        );

        String lastErr = "Không thể kết nối máy chủ VietQR.";
        for (int attempt = 0; attempt < 2; attempt++) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL("https://api.vietqr.io/v2/generate");
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty("User-Agent", "PetShopPOS/1.0");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(8000);
                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(jsonInput.getBytes(StandardCharsets.UTF_8));
                }

                int status = conn.getResponseCode();
                InputStream stream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
                String resp = "";
                if (stream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                        StringBuilder sb = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) sb.append(line);
                        resp = sb.toString();
                    }
                }

                if (status != HttpURLConnection.HTTP_OK) {
                    lastErr = "Máy chủ VietQR trả mã HTTP " + status;
                    continue;
                }

                String code = extractJsonField(resp, "code");
                if (!"00".equals(code)) {
                    String desc = extractJsonField(resp, "desc");
                    return new VietQRResult(null, null,
                            "VietQR từ chối yêu cầu" + (desc != null ? ": " + desc : "."));
                }

                String qrPayload = extractJsonField(resp, "qrCode");
                int b64Idx = resp.indexOf("base64,");
                if (b64Idx == -1) {
                    return new VietQRResult(null, qrPayload, "Phản hồi VietQR không chứa dữ liệu ảnh.");
                }
                int start = b64Idx + 7;
                int end = resp.indexOf("\"", start);
                if (end <= start) {
                    return new VietQRResult(null, qrPayload, "Dữ liệu ảnh VietQR không hợp lệ.");
                }
                String b64 = resp.substring(start, end).replace("\\/", "/");
                byte[] bytes = Base64.getDecoder().decode(b64);
                BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
                if (img == null) {
                    return new VietQRResult(null, qrPayload, "Không giải mã được ảnh PNG VietQR.");
                }
                return new VietQRResult(img, qrPayload, null);
            } catch (IOException ex) {
                lastErr = "Lỗi mạng khi kết nối VietQR: " + ex.getMessage();
                System.err.println("[VietQRDialog] Lần thử " + (attempt + 1) + " (/v2/generate) lỗi: " + ex.getMessage());
            } catch (Exception ex) {
                lastErr = "Lỗi xử lý VietQR: " + ex.getMessage();
                System.err.println("[VietQRDialog] /v2/generate lỗi: " + ex.getMessage());
                break;
            } finally {
                if (conn != null) conn.disconnect();
            }
        }
        return new VietQRResult(null, null, lastErr);
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private static String extractJsonField(String json, String key) {
        if (json == null || key == null) return null;
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(json);
        if (m.find()) {
            return m.group(1).replace("\\/", "/").replace("\\\"", "\"");
        }
        return null;
    }

    static final class SePayCheckResult {
        final boolean matched;
        final long amountIn;
        final String transactionId;
        final boolean unauthorized;
        final String errorMessage;

        SePayCheckResult(boolean matched, long amountIn, String transactionId, boolean unauthorized, String errorMessage) {
            this.matched = matched;
            this.amountIn = amountIn;
            this.transactionId = transactionId;
            this.unauthorized = unauthorized;
            this.errorMessage = errorMessage;
        }
    }

    private void batDauTuDongKiemTraSePay() {
        if (sepayApiToken == null || sepayApiToken.isEmpty() || tongThanhToan <= 0) {
            return;
        }
        dungTuDongKiemTraSePay();
        sepayScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "VietQR-SePay-Poller");
            t.setDaemon(true);
            return t;
        });
        int interval = Math.max(2, sepayPollIntervalSeconds);
        sepayScheduler.scheduleAtFixedRate(() -> {
            if (daTuDongXacNhan.get() || !dangKiemTraSePay.compareAndSet(false, true)) {
                return;
            }
            try {
                LocalDateTime minTime = thoiDiemMoDialog.minusMinutes(10);
                SePayCheckResult res = kiemTraGiaoDichSePay(
                        sepayApiUrl, sepayApiToken, accountNo, tongThanhToan, noiDungCK, minTime);
                if (res.unauthorized) {
                    dungTuDongKiemTraSePay();
                    SwingUtilities.invokeLater(() -> {
                        if (lblTrangThaiKetNoi != null && !daTuDongXacNhan.get()) {
                            lblTrangThaiKetNoi.setText("Cảnh báo: SePay Token không hợp lệ - vui lòng đối chiếu thủ công");
                            lblTrangThaiKetNoi.setForeground(new Color(0xD9, 0x77, 0x06));
                        }
                    });
                } else if (res.matched && daTuDongXacNhan.compareAndSet(false, true)) {
                    dungTuDongKiemTraSePay();
                    SwingUtilities.invokeLater(() -> {
                        if (lblTrangThaiKetNoi != null) {
                            lblTrangThaiKetNoi.setText("ĐÃ NHẬN TIỀN TỰ ĐỘNG (" + df.format(res.amountIn) + ") - Đang xuất hóa đơn...");
                            lblTrangThaiKetNoi.setForeground(new Color(0x15, 0x80, 0x3D));
                        }
                        try {
                            Toolkit.getDefaultToolkit().beep();
                        } catch (Exception ignored) { }
                        xacNhanThanhCong = true;
                        Timer closeTimer = new Timer(600, evt -> dispose());
                        closeTimer.setRepeats(false);
                        closeTimer.start();
                    });
                }
            } finally {
                dangKiemTraSePay.set(false);
            }
        }, interval, interval, TimeUnit.SECONDS);
    }

    private void dungTuDongKiemTraSePay() {
        if (sepayScheduler != null) {
            sepayScheduler.shutdownNow();
            sepayScheduler = null;
        }
    }

    static SePayCheckResult kiemTraGiaoDichSePay(String apiUrl, String apiToken, String accountNo,
                                                 long expectedAmount, String expectedContent, LocalDateTime minTime) {
        if (apiUrl == null || apiUrl.trim().isEmpty() || apiToken == null || apiToken.trim().isEmpty()) {
            return new SePayCheckResult(false, 0L, null, false, "Thiếu cấu hình SePay.");
        }
        HttpURLConnection conn = null;
        try {
            String sep = apiUrl.contains("?") ? "&" : "?";
            StringBuilder urlBuilder = new StringBuilder(apiUrl.trim()).append(sep).append("limit=10");
            if (accountNo != null && !accountNo.trim().isEmpty()) {
                urlBuilder.append("&account_number=").append(URLEncoder.encode(accountNo.trim(), StandardCharsets.UTF_8));
            }
            URL url = new URL(urlBuilder.toString());
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + apiToken.trim());
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "PetShopPOS/1.0");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(6000);

            int status = conn.getResponseCode();
            if (status == HttpURLConnection.HTTP_UNAUTHORIZED || status == HttpURLConnection.HTTP_FORBIDDEN) {
                return new SePayCheckResult(false, 0L, null, true, "SePay HTTP " + status);
            }
            InputStream stream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
            String resp = "";
            if (stream != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    resp = sb.toString();
                }
            }
            if (status != HttpURLConnection.HTTP_OK) {
                return new SePayCheckResult(false, 0L, null, false, "SePay HTTP " + status);
            }
            return timGiaoDichKhopSePay(resp, expectedAmount, expectedContent, minTime);
        } catch (Exception ex) {
            return new SePayCheckResult(false, 0L, null, false, ex.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    static SePayCheckResult timGiaoDichKhopSePay(String json, long expectedAmount,
                                                 String expectedContent, LocalDateTime minTime) {
        if (json == null || json.isEmpty() || expectedAmount <= 0) {
            return new SePayCheckResult(false, 0L, null, false, null);
        }
        String targetCode = chuanHoaSoSanh(expectedContent);
        if (targetCode.isEmpty()) {
            return new SePayCheckResult(false, 0L, null, false, null);
        }
        int arrStart = json.indexOf("\"transactions\"");
        if (arrStart == -1) {
            return new SePayCheckResult(false, 0L, null, false, null);
        }
        int bracketOpen = json.indexOf('[', arrStart);
        if (bracketOpen == -1) {
            return new SePayCheckResult(false, 0L, null, false, null);
        }

        int depth = 0;
        int objStart = -1;
        boolean inStr = false;
        boolean escaped = false;
        for (int i = bracketOpen + 1; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (ch == '\\' && inStr) {
                escaped = true;
                continue;
            }
            if (ch == '"') {
                inStr = !inStr;
                continue;
            }
            if (inStr) continue;

            if (ch == '{') {
                if (depth == 0) objStart = i;
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0 && objStart != -1) {
                    String txJson = json.substring(objStart, i + 1);
                    long amountIn = parseSoTien(extractJsonValue(txJson, "amount_in"));
                    String content = extractJsonField(txJson, "transaction_content");
                    String txDateStr = extractJsonField(txJson, "transaction_date");
                    String txId = extractJsonValue(txJson, "id");

                    if (amountIn >= expectedAmount && amountIn > 0
                            && chuanHoaSoSanh(content).contains(targetCode)) {
                        LocalDateTime txTime = parseThoiGianSePay(txDateStr);
                        if (minTime == null || txTime == null || !txTime.isBefore(minTime)) {
                            return new SePayCheckResult(true, amountIn, txId, false, null);
                        }
                    }
                    objStart = -1;
                }
            } else if (ch == ']' && depth == 0) {
                break;
            }
        }
        return new SePayCheckResult(false, 0L, null, false, null);
    }

    private static String extractJsonValue(String json, String key) {
        String strVal = extractJsonField(json, key);
        if (strVal != null) return strVal;
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private static long parseSoTien(String val) {
        if (val == null || val.trim().isEmpty()) return 0L;
        try {
            return new BigDecimal(val.trim()).longValue();
        } catch (Exception ex) {
            return 0L;
        }
    }

    private static LocalDateTime parseThoiGianSePay(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return LocalDateTime.parse(s.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception ex) {
            return null;
        }
    }

    private static String chuanHoaSoSanh(String raw) {
        if (raw == null) return "";
        String nfd = Normalizer.normalize(raw, Normalizer.Form.NFD);
        String noAccent = nfd.replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'D');
        return noAccent.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }
}
