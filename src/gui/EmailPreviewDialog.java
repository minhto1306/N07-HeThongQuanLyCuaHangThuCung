package gui;

import utils.EmailThongBaoHelper;
import utils.IconHelper;
import utils.ThemeColors;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.regex.Pattern;

// Dialog popup xem trước thư email thông báo trước khi gửi
public class EmailPreviewDialog extends JDialog {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s<>]+@[^@\\s<>]+\\.[^@\\s<>]+$");

    private final JTextField txtNguoiNhan;
    private final JTextField txtTieuDe;
    private final JEditorPane epNoiDungHtml;
    private final String currentHtmlContent;
    private boolean daGuiThanhCong = false;

    public EmailPreviewDialog(Window owner, String toEmail, String tieuDe, String htmlContent) {
        super(owner, "Xem Trước & Gửi Thư Thông Báo Khách Hàng (Email Preview)", ModalityType.APPLICATION_MODAL);
        this.currentHtmlContent = htmlContent != null ? htmlContent : "";
        setSize(680, 620);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        // Panel thông tin người nhận và tiêu đề
        JPanel pnlHeader = new JPanel(new GridBagLayout());
        pnlHeader.setBackground(ThemeColors.SURFACE);
        pnlHeader.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);

        // Dòng người nhận
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        JLabel lblTo = new JLabel("Người nhận (To):");
        lblTo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlHeader.add(lblTo, gbc);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        txtNguoiNhan = new JTextField(toEmail != null ? toEmail.trim() : "");
        txtNguoiNhan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pnlHeader.add(txtNguoiNhan, gbc);

        // Dòng tiêu đề email
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        JLabel lblSubject = new JLabel("Tiêu đề thư:");
        lblSubject.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlHeader.add(lblSubject, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        txtTieuDe = new JTextField(tieuDe != null ? tieuDe.trim() : "");
        txtTieuDe.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtTieuDe.setForeground(ThemeColors.PRIMARY_ACTIVE);
        pnlHeader.add(txtTieuDe, gbc);

        add(pnlHeader, BorderLayout.NORTH);

        // Panel nội dung hiển thị HTML như trong ứng dụng hòm thư Gmail
        epNoiDungHtml = new JEditorPane();
        epNoiDungHtml.setContentType("text/html; charset=UTF-8");
        epNoiDungHtml.setText(this.currentHtmlContent);
        epNoiDungHtml.setEditable(false);
        epNoiDungHtml.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(epNoiDungHtml);
        scrollPane.setBorder(new EmptyBorder(10, 16, 10, 16));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Thanh nút bấm tác vụ ở dưới
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setBackground(ThemeColors.BACKGROUND);
        pnlBottom.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JLabel lblNote = new JLabel("<html><i>* Lưu ý: Thư điện tử tự động định dạng HTML gửi qua máy chủ SMTP Mio Pet Care.</i></html>");
        lblNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNote.setForeground(ThemeColors.TEXT_MUTED);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButtons.setOpaque(false);

        JButton btnDong = ThemeColors.createSecondaryButton("Đóng", null);
        btnDong.addActionListener(e -> dispose());

        JButton btnGuiMail = ThemeColors.createPrimaryButton("Gửi Email Ngay", IconHelper.getIcon(IconHelper.CHECK, 14, ThemeColors.TEXT_PRIMARY));
        btnGuiMail.addActionListener(e -> thucHienGuiEmail(btnGuiMail, btnDong));

        pnlButtons.add(btnDong);
        pnlButtons.add(btnGuiMail);

        pnlBottom.add(lblNote, BorderLayout.WEST);
        pnlBottom.add(pnlButtons, BorderLayout.EAST);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    static boolean isValidRecipient(String recipient) {
        if (recipient == null) return false;
        String trimmed = recipient.trim();
        if (trimmed.isEmpty()) return false;
        if (trimmed.indexOf('\r') >= 0 || trimmed.indexOf('\n') >= 0
                || trimmed.indexOf('<') >= 0 || trimmed.indexOf('>') >= 0) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (Character.isWhitespace(trimmed.charAt(i))) {
                return false;
            }
        }
        return EMAIL_PATTERN.matcher(trimmed).matches();
    }

    static boolean isValidSubject(String subject) {
        if (subject == null) return false;
        String trimmed = subject.trim();
        return !trimmed.isEmpty() && trimmed.indexOf('\r') < 0 && trimmed.indexOf('\n') < 0;
    }

    private void thucHienGuiEmail(JButton btnGuiMail, JButton btnDong) {
        String recipient = txtNguoiNhan.getText() != null ? txtNguoiNhan.getText().trim() : "";
        if (!isValidRecipient(recipient)) {
            daGuiThanhCong = false;
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập địa chỉ email hợp lệ của khách hàng (không chứa khoảng trắng, <, >, hoặc ký tự xuống dòng)!",
                    "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            txtNguoiNhan.requestFocus();
            return;
        }

        String subject = txtTieuDe.getText() != null ? txtTieuDe.getText().trim() : "";
        if (!isValidSubject(subject)) {
            daGuiThanhCong = false;
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập tiêu đề email hợp lệ (không được để trống hoặc chứa ký tự xuống dòng)!",
                    "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            txtTieuDe.requestFocus();
            return;
        }

        if (!EmailThongBaoHelper.isSmtpConfigured()) {
            daGuiThanhCong = false;
            JOptionPane.showMessageDialog(this,
                    "Chưa cấu hình tài khoản gửi email SMTP.\n"
                    + "Vui lòng cấu hình mail.smtp.username và mail.smtp.password trong config/mail.local.properties\n"
                    + "(hoặc biến môi trường SMTP_USERNAME / SMTP_PASSWORD).",
                    "Chưa cấu hình Email SMTP", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String originalBtnText = btnGuiMail.getText();
        btnGuiMail.setEnabled(false);
        btnDong.setEnabled(false);
        btnGuiMail.setText("Đang gửi...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<Void, Void> mailWorker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                EmailThongBaoHelper.guiEmail(recipient, subject, currentHtmlContent);
                return null;
            }

            @Override
            protected void done() {
                btnGuiMail.setEnabled(true);
                btnDong.setEnabled(true);
                btnGuiMail.setText(originalBtnText);
                setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    daGuiThanhCong = true;
                    JOptionPane.showMessageDialog(EmailPreviewDialog.this,
                            "ĐÃ GỬI EMAIL THÀNH CÔNG!\n\n"
                            + "• Người nhận: " + recipient + "\n"
                            + "• Tiêu đề: " + subject,
                            "Thông Báo Gửi Email", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (Exception ex) {
                    daGuiThanhCong = false;
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(EmailPreviewDialog.this,
                            "Không thể gửi email đến [" + recipient + "]:\n" + cause.getMessage(),
                            "Lỗi gửi Email", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        mailWorker.execute();
    }

    public boolean isDaGuiThanhCong() {
        return daGuiThanhCong;
    }
}
