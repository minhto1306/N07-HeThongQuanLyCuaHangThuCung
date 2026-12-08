package gui;

import utils.IconHelper;
import utils.ThemeColors;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.print.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Biểu mẫu Hóa đơn bán hàng chuẩn siêu thị / Pet Shop hiện đại (Thermal Receipt / A5 Invoice).
 * Hiển thị ngay sau khi thanh toán tại quầy POS hoặc khi Xem lại / In lại hóa đơn trong Lịch sử.
 */
public class HoaDonPreviewDialog extends JDialog {

    private final DecimalFormat df = new DecimalFormat("#,### đ");
    private final BanHangPOSPanel.HoaDonDaThanhToan hoaDon;
    private final long tienKhachDua;
    private final long tienThoiLai;
    private final int diemCongThem;
    private final int tongDiemSauTT;

    public HoaDonPreviewDialog(Frame parent, BanHangPOSPanel.HoaDonDaThanhToan hd,
                               long tienKhachDua, long tienThoiLai, int diemCongThem, int tongDiemSauTT) {
        super(parent, "BIỂU MẪU HÓA ĐƠN BÁN HÀNG - " + (hd != null ? hd.maHoaDon : ""), true);
        this.hoaDon = hd;
        this.tienKhachDua = tienKhachDua > 0 ? tienKhachDua : (hd != null ? hd.tongThanhToan : 0);
        this.tienThoiLai = Math.max(0, this.tienKhachDua - (hd != null ? hd.tongThanhToan : 0));
        this.diemCongThem = diemCongThem >= 0 ? diemCongThem : (int) ((hd != null ? hd.tongThanhToan : 0) / 100000L);
        this.tongDiemSauTT = tongDiemSauTT;

        khoiTaoGiaoDien();
    }

    private boolean laKhachVangLai() {
        if (hoaDon == null) {
            return true;
        }
        boolean khongCoSdt = hoaDon.sdt == null || hoaDon.sdt.isBlank() || "—".equals(hoaDon.sdt.trim());
        boolean tenMacDinh = hoaDon.tenKhach == null
                || hoaDon.tenKhach.isBlank()
                || "Khách vãng lai".equalsIgnoreCase(hoaDon.tenKhach.trim());
        return khongCoSdt || tenMacDinh;
    }

    public static void hienThiHoaDon(Component parentComp, BanHangPOSPanel.HoaDonDaThanhToan hd,
                                     long tienDua, long tienThoi, int diemCong, int tongDiem) {
        Window win = SwingUtilities.getWindowAncestor(parentComp);
        Frame topFrame = (win instanceof Frame) ? (Frame) win : null;
        HoaDonPreviewDialog dlg = new HoaDonPreviewDialog(topFrame, hd, tienDua, tienThoi, diemCong, tongDiem);
        dlg.setVisible(true);
    }

    // tạo giao diện popup xem bill k80
    private void khoiTaoGiaoDien() {
        setSize(620, 720);
        setMinimumSize(new Dimension(600, 560));
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(0xF1, 0xF5, 0xF9));

        // Cho phép bấm ESC để đóng
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Tờ giấy hóa đơn màu trắng ở giữa có viền đổ bóng nhẹ
        JPanel pnlPaperWrapper = new JPanel(new BorderLayout());
        pnlPaperWrapper.setOpaque(false);
        pnlPaperWrapper.setBorder(new EmptyBorder(14, 18, 10, 18));

        JPanel pnlPaper = new JPanel();
        pnlPaper.setLayout(new BoxLayout(pnlPaper, BoxLayout.Y_AXIS));
        pnlPaper.setBackground(Color.WHITE);
        pnlPaper.setBorder(new CompoundBorder(
                new LineBorder(new Color(0xCB, 0xD5, 0xE1), 1, true),
                new EmptyBorder(18, 22, 18, 22)
        ));

        // 1. HEADER CỬA HÀNG
        JPanel pnlStoreHeader = new JPanel(new BorderLayout());
        pnlStoreHeader.setOpaque(false);
        pnlStoreHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pnlStoreText = new JPanel();
        pnlStoreText.setLayout(new BoxLayout(pnlStoreText, BoxLayout.Y_AXIS));
        pnlStoreText.setOpaque(false);

        JLabel lblShopName = new JLabel("PET SHOP MANAGEMENT - NHÓM 07", IconHelper.getPrimaryIcon(IconHelper.PAW, 20), SwingConstants.CENTER);
        lblShopName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblShopName.setForeground(ThemeColors.TEXT_PRIMARY);
        lblShopName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblAddress = new JLabel("Đ/c: 12 Nguyễn Văn Bảo, P.4, Q.Gò Vấp, TP.HCM");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAddress.setForeground(ThemeColors.TEXT_SECONDARY);
        lblAddress.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblHotline = new JLabel("Hotline: 1900 6868 · Website: www.petshop-n07.vn");
        lblHotline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHotline.setForeground(ThemeColors.TEXT_SECONDARY);
        lblHotline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblInvoiceTitle = new JLabel("HÓA ĐƠN BÁN HÀNG & DỊCH VỤ");
        lblInvoiceTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblInvoiceTitle.setForeground(ThemeColors.PRIMARY_ACTIVE);
        lblInvoiceTitle.setBorder(new EmptyBorder(8, 0, 2, 0));
        lblInvoiceTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlStoreText.add(lblShopName);
        pnlStoreText.add(Box.createVerticalStrut(2));
        pnlStoreText.add(lblAddress);
        pnlStoreText.add(lblHotline);
        pnlStoreText.add(lblInvoiceTitle);
        pnlStoreHeader.add(pnlStoreText, BorderLayout.CENTER);
        pnlPaper.add(pnlStoreHeader);
        pnlPaper.add(Box.createVerticalStrut(8));

        pnlPaper.add(taoDuongKeNetDut());
        pnlPaper.add(Box.createVerticalStrut(8));

        // 2. THÔNG TIN CHUNG HÓA ĐƠN & KHÁCH HÀNG (2 CỘT)
        JPanel pnlMeta = new JPanel(new GridLayout(0, 2, 8, 4));
        pnlMeta.setOpaque(false);
        pnlMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlMeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        String maHdDisplay = (hoaDon != null && hoaDon.maHoaDon != null && !hoaDon.maHoaDon.isBlank()) ? hoaDon.maHoaDon : "HD000000";
        String thoiGianDisplay = (hoaDon != null && hoaDon.thoiGian != null) ? hoaDon.thoiGian : "—";
        String tenKhachDisplay = (hoaDon != null && hoaDon.tenKhach != null && !hoaDon.tenKhach.isBlank()) ? hoaDon.tenKhach : "Khách vãng lai";
        String sdtDisplay = (hoaDon == null || hoaDon.sdt == null || hoaDon.sdt.isEmpty()) ? "—" : hoaDon.sdt;
        String thuNganDisplay = (hoaDon != null && hoaDon.thuNgan != null && !hoaDon.thuNgan.isBlank()) ? hoaDon.thuNgan : "—";
        String phuongThucDisplay = (hoaDon != null && hoaDon.phuongThuc != null && !hoaDon.phuongThuc.isBlank()) ? hoaDon.phuongThuc : "—";
        long tongTienHangVal = hoaDon != null ? hoaDon.tongTienHang : 0L;
        long giamGiaVal = hoaDon != null ? hoaDon.giamGia : 0L;
        long tongThanhToanVal = hoaDon != null ? hoaDon.tongThanhToan : 0L;
        List<Object[]> dsMonSafe = (hoaDon != null && hoaDon.dsMon != null) ? hoaDon.dsMon : Collections.emptyList();

        pnlMeta.add(taoCapMeta("Số Hóa Đơn:", maHdDisplay, true));
        pnlMeta.add(taoCapMeta("Ngày giờ:", thoiGianDisplay, false));
        pnlMeta.add(taoCapMeta("Khách hàng:", tenKhachDisplay, true));
        pnlMeta.add(taoCapMeta("Số ĐT:", sdtDisplay, false));
        pnlMeta.add(taoCapMeta("Thu ngân:", thuNganDisplay, false));
        pnlMeta.add(taoCapMeta("Hình thức TT:", phuongThucDisplay, false));

        pnlPaper.add(pnlMeta);
        pnlPaper.add(Box.createVerticalStrut(8));
        pnlPaper.add(taoDuongKeNetDut());
        pnlPaper.add(Box.createVerticalStrut(6));

        // 3. BẢNG CHI TIẾT MẶT HÀNG / DỊCH VỤ
        String[] cols = {"STT", "Tên mặt hàng / Dịch vụ", "ĐVT", "SL", "Đơn giá", "Thành tiền"};
        DefaultTableModel modelItems = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        int stt = 1;
        for (Object[] mon : dsMonSafe) {
            if (mon == null) continue;
            Object ten = mon.length > 2 && mon[2] != null ? mon[2] : "";
            Object dvt = mon.length > 3 && mon[3] != null ? mon[3] : "";
            Object sl = mon.length > 4 && mon[4] != null ? mon[4] : 1;
            Object donGia = mon.length > 5 && mon[5] != null ? mon[5] : "0 đ";
            Object thanhTien = mon.length > 6 && mon[6] != null ? mon[6] : "0 đ";
            modelItems.addRow(new Object[]{stt++, ten, dvt, sl, donGia, thanhTien});
        }

        JTable tblItems = new JTable(modelItems);
        tblItems.setRowHeight(28);
        tblItems.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tblItems.setShowHorizontalLines(true);
        tblItems.setShowVerticalLines(false);
        tblItems.setGridColor(new Color(0xE2, 0xE8, 0xF0));
        tblItems.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tblItems.getTableHeader().setBackground(new Color(0xF8, 0xFA, 0xFC));
        tblItems.getTableHeader().setPreferredSize(new Dimension(0, 26));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);

        tblItems.getColumnModel().getColumn(0).setPreferredWidth(28);
        tblItems.getColumnModel().getColumn(0).setCellRenderer(center);
        tblItems.getColumnModel().getColumn(1).setPreferredWidth(165);
        tblItems.getColumnModel().getColumn(2).setPreferredWidth(42);
        tblItems.getColumnModel().getColumn(2).setCellRenderer(center);
        tblItems.getColumnModel().getColumn(3).setPreferredWidth(28);
        tblItems.getColumnModel().getColumn(3).setCellRenderer(center);
        tblItems.getColumnModel().getColumn(4).setPreferredWidth(68);
        tblItems.getColumnModel().getColumn(4).setCellRenderer(right);
        tblItems.getColumnModel().getColumn(5).setPreferredWidth(76);
        tblItems.getColumnModel().getColumn(5).setCellRenderer(right);

        int tableHeight = Math.min(200, Math.max(95, dsMonSafe.size() * 28 + 30));
        JScrollPane scrollItems = new JScrollPane(tblItems);
        scrollItems.setPreferredSize(new Dimension(0, tableHeight));
        scrollItems.setMaximumSize(new Dimension(Integer.MAX_VALUE, tableHeight));
        scrollItems.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollItems.setBorder(new LineBorder(new Color(0xE2, 0xE8, 0xF0), 1));
        scrollItems.getViewport().setBackground(Color.WHITE);

        pnlPaper.add(scrollItems);
        pnlPaper.add(Box.createVerticalStrut(8));

        // 4. KHUNG TỔNG KẾT THANH TOÁN
        JPanel pnlTotals = new JPanel(new GridLayout(0, 2, 8, 4));
        pnlTotals.setOpaque(false);
        pnlTotals.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlTotals.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        pnlTotals.add(taoLabelTrai("Tổng tiền hàng (" + dsMonSafe.size() + " món):", Font.PLAIN, 12, ThemeColors.TEXT_SECONDARY));
        pnlTotals.add(taoLabelPhai(df.format(tongTienHangVal), Font.BOLD, 12, ThemeColors.TEXT_PRIMARY));

        pnlTotals.add(taoLabelTrai("Chiết khấu VIP / Đổi điểm:", Font.PLAIN, 12, ThemeColors.TEXT_SECONDARY));
        pnlTotals.add(taoLabelPhai((giamGiaVal > 0 ? "-" : "") + df.format(giamGiaVal), Font.BOLD, 12, ThemeColors.DANGER));

        pnlTotals.add(taoLabelTrai("TỔNG THANH TOÁN:", Font.BOLD, 14, ThemeColors.TEXT_PRIMARY));
        pnlTotals.add(taoLabelPhai(df.format(tongThanhToanVal), Font.BOLD, 15, ThemeColors.PRIMARY_ACTIVE));

        pnlTotals.add(taoLabelTrai("Tiền khách đưa:", Font.PLAIN, 12, ThemeColors.TEXT_SECONDARY));
        pnlTotals.add(taoLabelPhai(df.format(tienKhachDua), Font.BOLD, 12, ThemeColors.TEXT_PRIMARY));

        pnlTotals.add(taoLabelTrai("Tiền thối lại khách:", Font.PLAIN, 12, ThemeColors.TEXT_SECONDARY));
        pnlTotals.add(taoLabelPhai(df.format(tienThoiLai), Font.BOLD, 12, ThemeColors.SUCCESS_TEXT));

        pnlPaper.add(pnlTotals);
        pnlPaper.add(Box.createVerticalStrut(6));

        // Dòng điểm thưởng thành viên (ẩn với khách vãng lai)
        if (!laKhachVangLai() && (diemCongThem > 0 || tongDiemSauTT > 0)) {
            JPanel pnlLoyalty = new JPanel(new BorderLayout());
            pnlLoyalty.setBackground(ThemeColors.PRIMARY_TINT);
            pnlLoyalty.setBorder(new CompoundBorder(
                    new LineBorder(ThemeColors.BORDER_ACCENT, 1, true),
                    new EmptyBorder(4, 10, 4, 10)
            ));
            pnlLoyalty.setAlignmentX(Component.LEFT_ALIGNMENT);
            pnlLoyalty.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

            String loyaltyStr = "Điểm tích lũy cộng thêm: +" + diemCongThem + " điểm"
                    + (tongDiemSauTT > 0 ? "  |  Tổng điểm hiện có: " + tongDiemSauTT + " điểm" : "");
            JLabel lblLoyalty = new JLabel(loyaltyStr, SwingConstants.CENTER);
            lblLoyalty.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblLoyalty.setForeground(ThemeColors.PRIMARY_ACTIVE);
            pnlLoyalty.add(lblLoyalty, BorderLayout.CENTER);
            pnlPaper.add(pnlLoyalty);
            pnlPaper.add(Box.createVerticalStrut(8));
        }

        pnlPaper.add(taoDuongKeNetDut());
        pnlPaper.add(Box.createVerticalStrut(8));

        // 5. FOOTER MÃ VẠCH & LỜI CẢM ƠN
        JPanel pnlFooter = new JPanel();
        pnlFooter.setLayout(new BoxLayout(pnlFooter, BoxLayout.Y_AXIS));
        pnlFooter.setOpaque(false);
        pnlFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pnlBarcode = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0x1E, 0x29, 0x3B));
                int w = getWidth();
                int startX = (w - 180) / 2;
                int hash = Math.abs(maHdDisplay.hashCode());
                int x = startX;
                for (int i = 0; i < 42; i++) {
                    int barW = ((hash >> (i % 16)) & 1) == 1 ? 3 : 1;
                    g2.fillRect(x, 2, barW, 24);
                    x += barW + (((i % 3) == 0) ? 2 : 1);
                }
                g2.dispose();
            }
        };
        pnlBarcode.setOpaque(false);
        pnlBarcode.setPreferredSize(new Dimension(220, 28));
        pnlBarcode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lblCodeText = new JLabel("* " + maHdDisplay + " *");
        lblCodeText.setFont(new Font("Consolas", Font.BOLD, 11));
        lblCodeText.setForeground(ThemeColors.TEXT_MUTED);
        lblCodeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblThanks = new JLabel("Cảm ơn Quý khách & Hẹn gặp lại bé cưng!");
        lblThanks.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblThanks.setForeground(ThemeColors.TEXT_SECONDARY);
        lblThanks.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPolicy = new JLabel("(Quý khách vui lòng giữ phiếu để đổi trả hàng trong vòng 7 ngày)");
        lblPolicy.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblPolicy.setForeground(ThemeColors.TEXT_MUTED);
        lblPolicy.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlFooter.add(pnlBarcode);
        pnlFooter.add(lblCodeText);
        pnlFooter.add(Box.createVerticalStrut(4));
        pnlFooter.add(lblThanks);
        pnlFooter.add(lblPolicy);

        JPanel pnlFooterWrap = new JPanel(new BorderLayout());
        pnlFooterWrap.setOpaque(false);
        pnlFooterWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFooterWrap.add(pnlFooter, BorderLayout.CENTER);
        pnlPaper.add(pnlFooterWrap);

        JScrollPane scrollPaper = new JScrollPane(pnlPaper);
        scrollPaper.setBorder(null);
        scrollPaper.getVerticalScrollBar().setUnitIncrement(16);
        pnlPaperWrapper.add(scrollPaper, BorderLayout.CENTER);

        // 6. THANH NÚT TÁC VỤ DƯỚI CÙNG
        JPanel pnlBottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 10));
        pnlBottomActions.setBackground(Color.WHITE);
        pnlBottomActions.setBorder(new MatteBorder(1, 0, 0, 0, ThemeColors.BORDER));

        JButton btnInMayIn = ThemeColors.createPrimaryButton("In Hóa Đơn (Máy in 80mm)", IconHelper.getIcon(IconHelper.CLIPBOARD_CHECK, 15, ThemeColors.TEXT_PRIMARY));
        JButton btnXuatHtmlPdf = ThemeColors.createSecondaryButton("Xuất HTML / In PDF", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, ThemeColors.PRIMARY_ACTIVE));
        JButton btnXuatFile = ThemeColors.createSecondaryButton("Lưu phiếu (.txt)", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnDong = ThemeColors.createSecondaryButton("Đóng (ESC)", null);

        for (JButton b : new JButton[] { btnXuatHtmlPdf, btnXuatFile, btnInMayIn, btnDong }) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 12));
            if (b.getBorder() instanceof CompoundBorder cb) {
                b.setBorder(new CompoundBorder(cb.getOutsideBorder(), new EmptyBorder(7, 11, 7, 11)));
            }
        }

        btnInMayIn.addActionListener(e -> inHoaDonMayIn80mm(btnInMayIn));

        btnXuatHtmlPdf.addActionListener(e -> luuPhieuRaFileHtml());
        btnXuatFile.addActionListener(e -> luuPhieuRaFileTxt());
        btnDong.addActionListener(e -> dispose());

        pnlBottomActions.add(btnXuatHtmlPdf);
        pnlBottomActions.add(btnXuatFile);
        pnlBottomActions.add(btnInMayIn);
        pnlBottomActions.add(btnDong);

        add(pnlPaperWrapper, BorderLayout.CENTER);
        add(pnlBottomActions, BorderLayout.SOUTH);
    }

    private void inHoaDonMayIn80mm(JButton btnInMayIn) {
        if (hoaDon == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu hóa đơn để in.", "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        if ((services == null || services.length == 0) && job.getPrintService() == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy máy in nào được cài đặt trên hệ thống.\n"
                    + "Vui lòng kết nối máy in nhiệt 80mm (hoặc bật Microsoft Print to PDF),\n"
                    + "hoặc sử dụng tính năng Xuất HTML / Lưu phiếu (.txt).",
                    "Không có máy in khả dụng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maHdSafe = (hoaDon.maHoaDon != null && !hoaDon.maHoaDon.isBlank()) ? hoaDon.maHoaDon.trim() : "HD000000";
        job.setJobName("HoaDon_" + maHdSafe);
        job.setPrintable(createK80Printable(), createK80PageFormat(job));

        if (!job.printDialog()) {
            JOptionPane.showMessageDialog(this, "Đã hủy lệnh in hóa đơn.", "Hủy in", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        PrintService chosenService = job.getPrintService();
        String serviceName = chosenService != null ? chosenService.getName() : "Máy in mặc định";
        String originalText = btnInMayIn.getText();
        btnInMayIn.setEnabled(false);
        btnInMayIn.setText("Đang gửi lệnh in...");
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<String, Void> printWorker = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws PrinterException {
                job.print();
                return serviceName;
            }

            @Override
            protected void done() {
                btnInMayIn.setEnabled(true);
                btnInMayIn.setText(originalText);
                setCursor(Cursor.getDefaultCursor());
                try {
                    String printedTo = get();
                    JOptionPane.showMessageDialog(HoaDonPreviewDialog.this,
                            "ĐÃ GỬI LỆNH IN TỚI MÁY IN!\n"
                            + "• Máy in: " + printedTo + "\n"
                            + "• Mã hóa đơn: " + maHdSafe + "\n"
                            + "• Tổng thanh toán: " + df.format(hoaDon.tongThanhToan),
                            "In hóa đơn thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(HoaDonPreviewDialog.this,
                            "Không thể in hóa đơn qua [" + serviceName + "]:\n" + cause.getMessage(),
                            "Lỗi in hóa đơn", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        printWorker.execute();
    }

    PageFormat createK80PageFormat(PrinterJob job) {
        double k80WidthPt = 80.0 / 25.4 * 72.0;    // ~226.77 pt
        double k80HeightPt = 297.0 / 25.4 * 72.0;  // ~841.89 pt
        double marginX = 3.5 / 25.4 * 72.0;        // ~9.92 pt
        double marginY = 4.0 / 25.4 * 72.0;        // ~11.34 pt

        Paper paper = new Paper();
        paper.setSize(k80WidthPt, k80HeightPt);
        paper.setImageableArea(marginX, marginY, k80WidthPt - 2.0 * marginX, k80HeightPt - 2.0 * marginY);

        PageFormat pf = (job != null) ? job.defaultPage() : new PageFormat();
        pf.setOrientation(PageFormat.PORTRAIT);
        pf.setPaper(paper);
        return pf;
    }

    Printable createK80Printable() {
        return new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                if (pageIndex < 0 || pageFormat == null) {
                    return NO_SUCH_PAGE;
                }
                double imgX = pageFormat.getImageableX();
                double imgY = pageFormat.getImageableY();
                double imgW = Math.min(pageFormat.getImageableWidth(), 207.0);
                double imgH = pageFormat.getImageableHeight();
                if (imgW <= 10.0 || imgH <= 10.0) {
                    return NO_SUCH_PAGE;
                }

                Graphics2D g2 = (Graphics2D) graphics.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    List<ReceiptBlock> blocks = buildK80Blocks(g2, (int) Math.floor(imgW));
                    int totalPages = renderK80Page(g2, blocks, imgX, imgY, (int) Math.floor(imgW), imgH, pageIndex);
                    if (pageIndex >= totalPages) {
                        return NO_SUCH_PAGE;
                    }
                    return PAGE_EXISTS;
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    private interface ReceiptBlock {
        int getHeight();
        void draw(Graphics2D g2, int x, int y, int width);
    }

    private List<ReceiptBlock> buildK80Blocks(Graphics2D g2, int width) {
        List<ReceiptBlock> blocks = new ArrayList<>();
        Font fShop = new Font("Segoe UI", Font.BOLD, 10);
        Font fTitle = new Font("Segoe UI", Font.BOLD, 10);
        Font fSub = new Font("Segoe UI", Font.PLAIN, 7);
        Font fBody = new Font("Segoe UI", Font.PLAIN, 8);
        Font fBodyBold = new Font("Segoe UI", Font.BOLD, 8);
        Font fGrand = new Font("Segoe UI", Font.BOLD, 9);
        Font fCode = new Font("Consolas", Font.BOLD, 8);
        Font fItalic = new Font("Segoe UI", Font.ITALIC, 8);

        FontMetrics fmShop = g2.getFontMetrics(fShop);
        FontMetrics fmTitle = g2.getFontMetrics(fTitle);
        FontMetrics fmSub = g2.getFontMetrics(fSub);
        FontMetrics fmBody = g2.getFontMetrics(fBody);
        FontMetrics fmBodyBold = g2.getFontMetrics(fBodyBold);
        FontMetrics fmGrand = g2.getFontMetrics(fGrand);
        FontMetrics fmCode = g2.getFontMetrics(fCode);
        FontMetrics fmItalic = g2.getFontMetrics(fItalic);

        blocks.add(centeredLineBlock("PET SHOP MANAGEMENT - N07", fShop, fmShop));
        blocks.add(centeredLineBlock("12 Nguyễn Văn Bảo, P.4, Gò Vấp, TP.HCM", fSub, fmSub));
        blocks.add(centeredLineBlock("Hotline: 1900 6868", fSub, fmSub));
        blocks.add(spacerBlock(3));
        blocks.add(centeredLineBlock("HÓA ĐƠN BÁN HÀNG & DỊCH VỤ", fTitle, fmTitle));
        blocks.add(dashedLineBlock(6));

        String maHdSafe = (hoaDon != null && hoaDon.maHoaDon != null && !hoaDon.maHoaDon.isBlank()) ? hoaDon.maHoaDon : "HD000000";
        String thoiGianSafe = (hoaDon != null && hoaDon.thoiGian != null) ? hoaDon.thoiGian : "—";
        String khachSafe = (hoaDon != null && hoaDon.tenKhach != null && !hoaDon.tenKhach.isBlank()) ? hoaDon.tenKhach : "Khách vãng lai";
        String sdtSafe = (hoaDon != null && hoaDon.sdt != null && !hoaDon.sdt.isBlank()) ? hoaDon.sdt : "—";
        String thuNganSafe = (hoaDon != null && hoaDon.thuNgan != null && !hoaDon.thuNgan.isBlank()) ? hoaDon.thuNgan : "—";
        String htttSafe = (hoaDon != null && hoaDon.phuongThuc != null && !hoaDon.phuongThuc.isBlank()) ? hoaDon.phuongThuc : "—";

        blocks.add(kvBlock("Mã HĐ:", maHdSafe, fBody, fmBody, fBodyBold, fmBodyBold, width));
        blocks.add(kvBlock("Ngày giờ:", thoiGianSafe, fBody, fmBody, fBody, fmBody, width));
        blocks.add(kvBlock("Khách hàng:", khachSafe, fBody, fmBody, fBodyBold, fmBodyBold, width));
        blocks.add(kvBlock("SĐT:", sdtSafe, fBody, fmBody, fBody, fmBody, width));
        blocks.add(kvBlock("Thu ngân:", thuNganSafe, fBody, fmBody, fBody, fmBody, width));
        blocks.add(kvBlock("HTTT:", htttSafe, fBody, fmBody, fBody, fmBody, width));
        blocks.add(dashedLineBlock(6));

        blocks.add(kvBlock("Mặt hàng / Dịch vụ", "Thành tiền", fBodyBold, fmBodyBold, fBodyBold, fmBodyBold, width));
        blocks.add(spacerBlock(2));

        List<Object[]> dsMonSafe = (hoaDon != null && hoaDon.dsMon != null) ? hoaDon.dsMon : Collections.emptyList();
        int idx = 1;
        for (Object[] mon : dsMonSafe) {
            if (mon == null) continue;
            String ten = (mon.length > 2 && mon[2] != null) ? String.valueOf(mon[2]) : "";
            String dvt = (mon.length > 3 && mon[3] != null) ? String.valueOf(mon[3]) : "";
            String sl = (mon.length > 4 && mon[4] != null) ? String.valueOf(mon[4]) : "1";
            String donGia = (mon.length > 5 && mon[5] != null) ? String.valueOf(mon[5]) : "0 đ";
            String thanhTien = (mon.length > 6 && mon[6] != null) ? String.valueOf(mon[6]) : "0 đ";

            List<String> nameLines = wrapText((idx++) + ". " + ten, fmBodyBold, width);
            for (String line : nameLines) {
                blocks.add(leftLineBlock(line, fBodyBold, fmBodyBold));
            }
            String leftQty = "  " + sl + (dvt.isEmpty() ? "" : " " + dvt) + " x " + donGia;
            blocks.add(kvBlock(leftQty, thanhTien, fSub, fmSub, fBodyBold, fmBodyBold, width));
            blocks.add(spacerBlock(2));
        }

        blocks.add(dashedLineBlock(6));

        long tongHang = hoaDon != null ? hoaDon.tongTienHang : 0L;
        long giam = hoaDon != null ? hoaDon.giamGia : 0L;
        long tongTT = hoaDon != null ? hoaDon.tongThanhToan : 0L;

        blocks.add(kvBlock("Tổng tiền hàng (" + dsMonSafe.size() + " món):", df.format(tongHang), fBody, fmBody, fBodyBold, fmBodyBold, width));
        if (giam > 0) {
            blocks.add(kvBlock("Chiết khấu / Đổi điểm:", "-" + df.format(giam), fBody, fmBody, fBodyBold, fmBodyBold, width));
        }
        blocks.add(kvBlock("TỔNG THANH TOÁN:", df.format(tongTT), fGrand, fmGrand, fGrand, fmGrand, width));
        blocks.add(kvBlock("Tiền khách đưa:", df.format(tienKhachDua), fBody, fmBody, fBody, fmBody, width));
        blocks.add(kvBlock("Tiền thối lại:", df.format(tienThoiLai), fBody, fmBody, fBodyBold, fmBodyBold, width));

        if (!laKhachVangLai() && (diemCongThem > 0 || tongDiemSauTT > 0)) {
            blocks.add(spacerBlock(2));
            String loyalty = "Điểm +" + diemCongThem + (tongDiemSauTT > 0 ? " | Tổng điểm: " + tongDiemSauTT : "");
            blocks.add(centeredLineBlock(loyalty, fSub, fmSub));
        }

        blocks.add(dashedLineBlock(6));
        blocks.add(barcodeBlock(maHdSafe, 26));
        blocks.add(centeredLineBlock("* " + maHdSafe + " *", fCode, fmCode));
        blocks.add(spacerBlock(3));
        blocks.add(centeredLineBlock("Cảm ơn Quý khách & Hẹn gặp lại!", fItalic, fmItalic));
        for (String pLine : wrapText("Quý khách vui lòng giữ phiếu để đổi trả trong vòng 7 ngày.", fmSub, width)) {
            blocks.add(centeredLineBlock(pLine, fSub, fmSub));
        }
        return blocks;
    }

    private int renderK80Page(Graphics2D g2, List<ReceiptBlock> blocks, double imgX, double imgY,
                              int width, double maxH, int targetPage) {
        int currentPage = 0;
        double currentY = 0.0;
        for (ReceiptBlock block : blocks) {
            int bh = block.getHeight();
            if (currentY > 0.0 && currentY + bh > maxH) {
                currentPage++;
                currentY = 0.0;
            }
            if (currentPage == targetPage) {
                block.draw(g2, (int) Math.round(imgX), (int) Math.round(imgY + currentY), width);
            }
            currentY += bh;
        }
        return currentPage + 1;
    }

    private static List<String> wrapText(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String safe = (text == null) ? "" : text.trim();
        if (safe.isEmpty()) {
            lines.add("");
            return lines;
        }
        String[] words = safe.split("\\s+");
        StringBuilder current = new StringBuilder();
        for (String w : words) {
            if (current.length() == 0) {
                if (fm.stringWidth(w) <= maxWidth) {
                    current.append(w);
                } else {
                    appendBrokenWord(lines, current, w, fm, maxWidth);
                }
            } else {
                String candidate = current + " " + w;
                if (fm.stringWidth(candidate) <= maxWidth) {
                    current.append(' ').append(w);
                } else {
                    lines.add(current.toString());
                    current.setLength(0);
                    if (fm.stringWidth(w) <= maxWidth) {
                        current.append(w);
                    } else {
                        appendBrokenWord(lines, current, w, fm, maxWidth);
                    }
                }
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

    private static void appendBrokenWord(List<String> lines, StringBuilder current, String word, FontMetrics fm, int maxWidth) {
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (current.length() > 0 && fm.stringWidth(current.toString() + ch) > maxWidth) {
                lines.add(current.toString());
                current.setLength(0);
            }
            current.append(ch);
        }
    }

    private static ReceiptBlock spacerBlock(int h) {
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override public void draw(Graphics2D g2, int x, int y, int width) { }
        };
    }

    private static ReceiptBlock dashedLineBlock(int h) {
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override
            public void draw(Graphics2D g2, int x, int y, int width) {
                Stroke old = g2.getStroke();
                g2.setColor(Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(0.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{3f, 3f}, 0));
                int cy = y + h / 2;
                g2.drawLine(x, cy, x + width, cy);
                g2.setStroke(old);
            }
        };
    }

    private static ReceiptBlock centeredLineBlock(String text, Font font, FontMetrics fm) {
        int h = fm.getHeight() + 1;
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override
            public void draw(Graphics2D g2, int x, int y, int width) {
                g2.setColor(Color.BLACK);
                g2.setFont(font);
                int tw = fm.stringWidth(text);
                int drawX = x + Math.max(0, (width - tw) / 2);
                g2.drawString(text, drawX, y + fm.getAscent());
            }
        };
    }

    private static ReceiptBlock leftLineBlock(String text, Font font, FontMetrics fm) {
        int h = fm.getHeight() + 1;
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override
            public void draw(Graphics2D g2, int x, int y, int width) {
                g2.setColor(Color.BLACK);
                g2.setFont(font);
                g2.drawString(text, x, y + fm.getAscent());
            }
        };
    }

    private static ReceiptBlock kvBlock(String left, String right, Font fLeft, FontMetrics fmLeft,
                                        Font fRight, FontMetrics fmRight, int width) {
        int h = Math.max(fmLeft.getHeight(), fmRight.getHeight()) + 1;
        int ascent = Math.max(fmLeft.getAscent(), fmRight.getAscent());
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override
            public void draw(Graphics2D g2, int x, int y, int width) {
                g2.setColor(Color.BLACK);
                int rightW = fmRight.stringWidth(right);
                int maxLeftW = Math.max(10, width - rightW - 4);
                String leftDraw = left;
                if (fmLeft.stringWidth(leftDraw) > maxLeftW) {
                    while (leftDraw.length() > 1 && fmLeft.stringWidth(leftDraw + "…") > maxLeftW) {
                        leftDraw = leftDraw.substring(0, leftDraw.length() - 1);
                    }
                    leftDraw = leftDraw + "…";
                }
                g2.setFont(fLeft);
                g2.drawString(leftDraw, x, y + ascent);
                g2.setFont(fRight);
                g2.drawString(right, x + Math.max(0, width - rightW), y + ascent);
            }
        };
    }

    private static ReceiptBlock barcodeBlock(String code, int h) {
        return new ReceiptBlock() {
            @Override public int getHeight() { return h; }
            @Override
            public void draw(Graphics2D g2, int x, int y, int width) {
                g2.setColor(Color.BLACK);
                int barArea = Math.min(160, Math.max(80, width - 20));
                int startX = x + (width - barArea) / 2;
                int hash = Math.abs(code.hashCode());
                int curX = startX;
                for (int i = 0; i < 42 && curX < startX + barArea; i++) {
                    int barW = ((hash >> (i % 16)) & 1) == 1 ? 2 : 1;
                    g2.fillRect(curX, y + 2, barW, h - 4);
                    curX += barW + (((i % 3) == 0) ? 2 : 1);
                }
            }
        };
    }

    // tạo đường kẻ nét đứt ngang bill
    private JPanel taoDuongKeNetDut() {
        JPanel line = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0xCB, 0xD5, 0xE1));
                Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4, 4}, 0);
                g2.setStroke(dashed);
                g2.drawLine(0, getHeight() / 2, getWidth(), getHeight() / 2);
                g2.dispose();
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(0, 6));
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    private JPanel taoCapMeta(String label, String value, boolean boldVal) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(ThemeColors.TEXT_MUTED);

        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(new Font("Segoe UI", boldVal ? Font.BOLD : Font.PLAIN, 11));
        v.setForeground(ThemeColors.TEXT_PRIMARY);

        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private JLabel taoLabelTrai(String text, int style, int size, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.LEFT);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(color);
        return lbl;
    }

    private JLabel taoLabelPhai(String text, int style, int size, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.RIGHT);
        lbl.setFont(new Font("Segoe UI", style, size));
        lbl.setForeground(color);
        return lbl;
    }

    // xuất bill ra file text lưu trong thư mục export
    private void luuPhieuRaFileTxt() {
        if (hoaDon == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu hóa đơn để lưu.", "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            File dir = new File("export");
            if (!dir.exists()) dir.mkdirs();
            String maHdSafe = (hoaDon.maHoaDon != null && !hoaDon.maHoaDon.isBlank()) ? hoaDon.maHoaDon : "HD000000";
            File f = new File(dir, "HoaDon_" + maHdSafe + ".txt");
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println("======================================================");
                pw.println("          PET SHOP MANAGEMENT - NHÓM 07               ");
                pw.println("     Đ/c: 12 Nguyễn Văn Bảo, P.4, Gò Vấp, TP.HCM      ");
                pw.println("======================================================");
                pw.println("              HÓA ĐƠN BÁN HÀNG & DỊCH VỤ              ");
                pw.println("Mã HĐ: " + maHdSafe + "  |  Ngày: " + hoaDon.thoiGian);
                pw.println("Khách hàng: " + hoaDon.tenKhach + "  |  SĐT: " + hoaDon.sdt);
                pw.println("Thu ngân: " + hoaDon.thuNgan + "  |  HTTT: " + hoaDon.phuongThuc);
                pw.println("------------------------------------------------------");
                if (hoaDon.dsMon != null) {
                    for (Object[] mon : hoaDon.dsMon) {
                        if (mon == null) continue;
                        Object ten = mon.length > 2 && mon[2] != null ? mon[2] : "";
                        Object sl = mon.length > 4 && mon[4] != null ? mon[4] : 1;
                        Object thanhTien = mon.length > 6 && mon[6] != null ? mon[6] : "0 đ";
                        pw.printf("- %-26s | SL: %-2s | %s%n", ten, sl, thanhTien);
                    }
                }
                pw.println("------------------------------------------------------");
                pw.println("Tổng tiền hàng:   " + df.format(hoaDon.tongTienHang));
                pw.println("Giảm giá VIP/Điểm:" + df.format(hoaDon.giamGia));
                pw.println("TỔNG THANH TOÁN:  " + df.format(hoaDon.tongThanhToan));
                pw.println("Tiền khách đưa:   " + df.format(tienKhachDua));
                pw.println("Tiền thối lại:    " + df.format(tienThoiLai));
                pw.println("======================================================");
                pw.println("     Cảm ơn Quý khách & Hẹn gặp lại bé cưng!          ");
            }
            JOptionPane.showMessageDialog(this,
                    "Đã lưu bản in hóa đơn thành công tại:\n" + f.getAbsolutePath(),
                    "Lưu phiếu thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // xuất file html để bấm in bill trên trình duyệt cho tiện
    private void luuPhieuRaFileHtml() {
        if (hoaDon == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu hóa đơn để xuất HTML.", "Thiếu dữ liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            File dir = new File("export");
            if (!dir.exists()) dir.mkdirs();
            String maHdSafe = (hoaDon.maHoaDon != null && !hoaDon.maHoaDon.isBlank()) ? hoaDon.maHoaDon : "HD000000";
            File f = new File(dir, "HoaDon_" + maHdSafe + ".html");
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
                pw.println("<!DOCTYPE html>");
                pw.println("<html><head><meta charset='UTF-8'><title>Hóa đơn " + maHdSafe + "</title>");
                pw.println("<style>");
                pw.println("body { font-family: 'Segoe UI', Arial, sans-serif; background: #f8fafc; padding: 20px; display: flex; justify-content: center; margin: 0; }");
                pw.println(".receipt { width: 330px; background: #fff; padding: 24px; box-shadow: 0 4px 14px rgba(0,0,0,0.08); border-radius: 8px; font-size: 13px; line-height: 1.5; color: #1e293b; }");
                pw.println(".header { text-align: center; border-bottom: 1px dashed #cbd5e1; padding-bottom: 12px; margin-bottom: 12px; }");
                pw.println(".title { font-size: 17px; font-weight: bold; margin: 4px 0; color: #0284c7; }");
                pw.println(".meta { font-size: 11px; color: #64748b; margin-bottom: 4px; }");
                pw.println("table { width: 100%; border-collapse: collapse; margin: 12px 0; font-size: 12px; }");
                pw.println("th { text-align: left; border-bottom: 1px solid #e2e8f0; padding: 5px 0; color: #475569; }");
                pw.println("td { padding: 6px 0; border-bottom: 1px dashed #f1f5f9; }");
                pw.println(".total-row { display: flex; justify-content: space-between; margin: 5px 0; font-size: 12px; }");
                pw.println(".grand-total { font-size: 16px; font-weight: bold; color: #0f172a; border-top: 2px solid #0f172a; padding-top: 8px; margin-top: 8px; }");
                pw.println(".qr-box { text-align: center; margin-top: 14px; padding: 10px; background: #f8fafc; border-radius: 6px; border: 1px dashed #cbd5e1; }");
                pw.println(".footer { text-align: center; margin-top: 15px; font-size: 11px; color: #64748b; border-top: 1px dashed #cbd5e1; padding-top: 10px; }");
                pw.println("@media print { body { background: #fff; padding: 0; } .receipt { box-shadow: none; width: 100%; } button { display: none; } }");
                pw.println("</style></head><body>");
                pw.println("<div class='receipt'>");
                pw.println("<div class='header'>");
                pw.println("<div class='title'>🐾 PET SHOP MANAGEMENT</div>");
                pw.println("<div class='meta'>12 Nguyễn Văn Bảo, P.4, Q. Gò Vấp, TP.HCM</div>");
                pw.println("<div class='meta'>Hotline: 1900 6868 - 0988 111 222</div>");
                pw.println("</div>");
                pw.println("<div class='meta'><strong>Mã HĐ:</strong> " + maHdSafe + "</div>");
                pw.println("<div class='meta'><strong>Thời gian:</strong> " + hoaDon.thoiGian + "</div>");
                pw.println("<div class='meta'><strong>Khách hàng:</strong> " + hoaDon.tenKhach + " (" + hoaDon.sdt + ")</div>");
                pw.println("<div class='meta'><strong>Thu ngân:</strong> " + hoaDon.thuNgan + " | <strong>HTTT:</strong> " + hoaDon.phuongThuc + "</div>");
                pw.println("<table>");
                pw.println("<tr><th>Món</th><th style='text-align:center;'>SL</th><th style='text-align:right;'>Tiền</th></tr>");
                if (hoaDon.dsMon != null) {
                    for (Object[] mon : hoaDon.dsMon) {
                        if (mon == null) continue;
                        Object ten = mon.length > 2 && mon[2] != null ? mon[2] : "";
                        Object sl = mon.length > 4 && mon[4] != null ? mon[4] : 1;
                        Object thanhTien = mon.length > 6 && mon[6] != null ? mon[6] : "0 đ";
                        pw.println("<tr><td>" + ten + "</td><td style='text-align:center;'>" + sl + "</td><td style='text-align:right;'>" + thanhTien + "</td></tr>");
                    }
                }
                pw.println("</table>");
                pw.println("<div class='total-row'><span>Tạm tính:</span><span>" + df.format(hoaDon.tongTienHang) + "</span></div>");
                if (hoaDon.giamGia > 0) {
                    pw.println("<div class='total-row' style='color:#ef4444;'><span>Giảm VIP / Voucher:</span><span>-" + df.format(hoaDon.giamGia) + "</span></div>");
                }
                pw.println("<div class='total-row grand-total'><span>TỔNG THANH TOÁN:</span><span>" + df.format(hoaDon.tongThanhToan) + "</span></div>");
                pw.println("<div class='total-row'><span>Tiền khách đưa:</span><span>" + df.format(tienKhachDua) + "</span></div>");
                pw.println("<div class='total-row' style='color:#16a34a; font-weight:bold;'><span>Tiền thối lại:</span><span>" + df.format(tienThoiLai) + "</span></div>");
                pw.println("<div class='qr-box'>");
                pw.println("<div style='font-size:11px; font-weight:bold; color:#0284c7; margin-bottom:4px;'>VIETQR NAPAS 247</div>");
                pw.println("<img src='https://api.vietqr.io/image/970422-0349445392-compact.jpg?amount=" + hoaDon.tongThanhToan + "&addInfo=" + hoaDon.maHoaDon + "' width='140' height='140' alt='VietQR' style='display:block; margin:0 auto;'/>");
                pw.println("<div style='font-size:10px; color:#64748b; margin-top:4px;'>Quét app ngân hàng để thanh toán</div>");
                pw.println("</div>");
                pw.println("<div class='footer'>");
                pw.println("<p><em>Cảm ơn Quý khách & Hẹn gặp lại bé cưng!</em></p>");
                pw.println("<p style='font-size:10px;'>Quý khách vui lòng giữ phiếu để đổi trả hàng trong vòng 7 ngày</p>");
                pw.println("<button onclick='window.print()' style='margin-top:8px; padding:6px 14px; background:#0284c7; color:#fff; border:none; border-radius:4px; cursor:pointer;'>In Phiếu Ngay</button>");
                pw.println("</div></div></body></html>");
            }
            int opt = JOptionPane.showConfirmDialog(this,
                    "Đã xuất hóa đơn HTML (In PDF chuẩn K80) thành công tại:\n" + f.getAbsolutePath() + "\n\nBạn có muốn mở ngay trên trình duyệt để in / lưu PDF không?",
                    "Xuất hóa đơn thành công", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (opt == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(f);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file HTML: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
