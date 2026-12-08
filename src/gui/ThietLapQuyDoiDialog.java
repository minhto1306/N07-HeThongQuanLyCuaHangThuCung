package gui;

import utils.IconHelper;
import utils.ThemeColors;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Hộp thoại Thiết lập Đơn vị tính Quy đổi & Bảng giá đa quy cách đóng gói.
 * Hỗ trợ bán hàng đa đơn vị tính: Lon -> Khay/Thùng, Gói -> Thùng, Kg -> Bao...
 */
public class ThietLapQuyDoiDialog extends JDialog {

    private final DecimalFormat df = new DecimalFormat("#,### đ");

    public interface OnQuyDoiUpdatedListener {
        void onQuyDoiAdded(String maSP, String tenSP, String donViMoi, int tyLe, long giaBan);
    }

    private final OnQuyDoiUpdatedListener listener;

    private JComboBox<String> cboSanPham;
    private JLabel lblDvtGoc;
    private JLabel lblGiaGoc;
    private DefaultTableModel modelQuyDoi;
    private JTable tblQuyDoi;

    private JTextField txtDonViMoi;
    private JSpinner spnTyLe;
    private JTextField txtGiaBanMoi;

    public static class QuyDoiItem {
        String maQuyDoi;
        String maSP;
        String tenSP;
        String donVi;
        int tyLe;
        boolean laCoSo;
        long giaBan;

        public QuyDoiItem(String maSP, String tenSP, String donVi, int tyLe, boolean laCoSo, long giaBan) {
            this(null, maSP, tenSP, donVi, tyLe, laCoSo, giaBan);
        }

        public QuyDoiItem(String maQuyDoi, String maSP, String tenSP, String donVi, int tyLe, boolean laCoSo, long giaBan) {
            this.maQuyDoi = maQuyDoi;
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.donVi = donVi;
            this.tyLe = tyLe;
            this.laCoSo = laCoSo;
            this.giaBan = giaBan;
        }
    }

    private final List<QuyDoiItem> dsQuyDoi = new ArrayList<>();

    public ThietLapQuyDoiDialog(Frame parent, OnQuyDoiUpdatedListener listener) {
        this(parent, null, listener);
    }

    public ThietLapQuyDoiDialog(Frame parent, String maSpMacDinh, OnQuyDoiUpdatedListener listener) {
        super(parent, "THIẾT LẬP ĐƠN VỊ TÍNH QUY ĐỔI (UNIT CONVERSION)", true);
        this.listener = listener;

        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(780, Math.max(560, maxBounds.width - 24));
        int h = Math.min(560, Math.max(420, maxBounds.height - 24));
        setSize(w, h);
        setLocationRelativeTo(parent);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeColors.SURFACE);

        dongBoDuLieuQuyDoiTuDatabase();
        initUI();
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        if (maSpMacDinh != null && !maSpMacDinh.isBlank()) {
            chonSanPhamTheoMa(maSpMacDinh);
        }
        capNhatBangTheoSanPham();
        tinhToanGiaTuDong();
    }

    public boolean chonSanPhamTheoMa(String maSP) {
        if (maSP == null || maSP.isBlank() || cboSanPham == null) return false;
        String key = maSP.trim();
        for (int i = 0; i < cboSanPham.getItemCount(); i++) {
            String item = cboSanPham.getItemAt(i);
            if (item != null && item.toUpperCase().startsWith(key.toUpperCase() + " - ")) {
                cboSanPham.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    private void dongBoDuLieuQuyDoiTuDatabase() {
        dsQuyDoi.clear();
        try {
            bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
            List<entity.SanPham> dsSP = khoBus.layDanhSachSanPham();
            java.util.Map<String, List<entity.QuyDoiDonVi>> mapQuyDoi = khoBus.layTatCaQuyDoiTheoSanPham();
            if (dsSP != null && !dsSP.isEmpty()) {
                for (entity.SanPham sp : dsSP) {
                    List<entity.QuyDoiDonVi> listQd = mapQuyDoi.get(sp.getMaSanPham());
                    if (listQd == null || listQd.isEmpty()) {
                        dsQuyDoi.add(new QuyDoiItem(
                                sp.getMaSanPham(),
                                sp.getTenSanPham(),
                                sp.getDonViCoSo() != null && !sp.getDonViCoSo().isBlank() ? sp.getDonViCoSo() : "Đơn vị",
                                1,
                                true,
                                sp.getGiaBanCoSo() != null ? sp.getGiaBanCoSo().longValue() : 0L
                        ));
                        continue;
                    }
                    for (entity.QuyDoiDonVi qd : listQd) {
                        dsQuyDoi.add(new QuyDoiItem(
                                qd.getMaQuyDoi(),
                                sp.getMaSanPham(),
                                sp.getTenSanPham(),
                                qd.getDonViTinh() != null ? qd.getDonViTinh().getTenDonVi() : "Đơn vị",
                                qd.getTyLeQuyDoi(),
                                qd.isLaDonViCoSo(),
                                qd.getGiaBan() != null ? qd.getGiaBan().longValue() : 0L
                        ));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[ThietLapQuyDoiDialog] Lỗi nạp quy đổi từ CSDL: " + e.getMessage());
        }
    }

    private void initUI() {
        // 1. Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(ThemeColors.PRIMARY_TINT);
        pnlHeader.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                new EmptyBorder(14, 20, 14, 20)
        ));

        JLabel lblTitle = new JLabel("THIẾT LẬP ĐƠN VỊ QUY ĐỔI & BẢNG GIÁ ĐA QUY CÁCH",
                IconHelper.getPrimaryIcon(IconHelper.SETTINGS, 20), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Hỗ trợ bán hàng đa quy cách đóng gói (Khay, Thùng, Lốc, Bao) và tự động trừ kho theo ĐVT cơ sở");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Body - Trái: Chọn SP & Thêm quy đổi mới, Phải: Bảng danh sách quy đổi
        JPanel pnlBody = new JPanel(new BorderLayout(14, 0));
        pnlBody.setBackground(ThemeColors.BACKGROUND);
        pnlBody.setBorder(new EmptyBorder(14, 16, 14, 16));

        pnlBody.add(taoPanelTrai(), BorderLayout.WEST);
        pnlBody.add(taoPanelPhai(), BorderLayout.CENTER);

        JScrollPane scrBody = new JScrollPane(pnlBody);
        scrBody.setBorder(BorderFactory.createEmptyBorder());
        scrBody.getVerticalScrollBar().setUnitIncrement(16);
        add(scrBody, BorderLayout.CENTER);

        // 3. Footer
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        pnlFooter.setBackground(ThemeColors.SURFACE);
        pnlFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER_LIGHT));

        JButton btnDong = ThemeColors.createSecondaryButton("Đóng lại", null);
        btnDong.addActionListener(e -> dispose());
        pnlFooter.add(btnDong);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel taoPanelTrai() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setPreferredSize(new Dimension(340, 0));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        // Tiêu đề
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblSec = new JLabel("THÊM QUY CÁCH QUY ĐỔI MỚI", IconHelper.getIcon(IconHelper.PLUS, 15, ThemeColors.PRIMARY), SwingConstants.LEFT);
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSec.setForeground(ThemeColors.PRIMARY_ACTIVE);
        pnl.add(lblSec, gbc);

        gbc.gridwidth = 1;

        // Lấy danh sách sản phẩm động từ cơ sở dữ liệu
        List<String> listSpCombo = new ArrayList<>();
        for (QuyDoiItem item : dsQuyDoi) {
            String str = item.maSP + " - " + item.tenSP;
            if (!listSpCombo.contains(str)) {
                listSpCombo.add(str);
            }
        }

        // Chọn sản phẩm (CHƯA addActionListener vội để tránh lỗi NullPointerException)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.4;
        pnl.add(new JLabel("Chọn sản phẩm:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        cboSanPham = new JComboBox<>(listSpCombo.toArray(new String[0]));
        cboSanPham.setPreferredSize(new Dimension(0, 32));
        pnl.add(cboSanPham, gbc);

        // ĐVT cơ sở
        gbc.gridx = 0; gbc.gridy = 2;
        pnl.add(new JLabel("ĐVT cơ sở:"), gbc);
        gbc.gridx = 1;
        lblDvtGoc = new JLabel("Lon (1 cơ sở)", SwingConstants.LEFT);
        lblDvtGoc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDvtGoc.setForeground(ThemeColors.PRIMARY_ACTIVE);
        pnl.add(lblDvtGoc, gbc);

        // Giá cơ sở
        gbc.gridx = 0; gbc.gridy = 3;
        pnl.add(new JLabel("Giá niêm yết gốc:"), gbc);
        gbc.gridx = 1;
        lblGiaGoc = new JLabel("20,000 đ", SwingConstants.LEFT);
        lblGiaGoc.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGiaGoc.setForeground(ThemeColors.TEXT_PRIMARY);
        pnl.add(lblGiaGoc, gbc);

        // Đơn vị quy đổi mới
        gbc.gridx = 0; gbc.gridy = 4;
        pnl.add(new JLabel("Tên quy cách mới:"), gbc);
        gbc.gridx = 1;
        txtDonViMoi = new JTextField();
        txtDonViMoi.setPreferredSize(new Dimension(0, 32));
        txtDonViMoi.setBorder(ThemeColors.createInputBorder());
        txtDonViMoi.putClientProperty("JTextField.placeholderText", "Ví dụ: Khay 12 lon, Thùng...");
        pnl.add(txtDonViMoi, gbc);

        // Tỷ lệ quy đổi
        gbc.gridx = 0; gbc.gridy = 5;
        pnl.add(new JLabel("Tỷ lệ quy đổi:"), gbc);
        gbc.gridx = 1;
        spnTyLe = new JSpinner(new SpinnerNumberModel(12, 2, 500, 1));
        spnTyLe.setPreferredSize(new Dimension(0, 32));
        spnTyLe.addChangeListener(e -> tinhToanGiaTuDong()); // Tự tính giá khi thay đổi tỷ lệ
        pnl.add(spnTyLe, gbc);

        // Giá bán niêm yết (Tự động chiết khấu 5%)
        gbc.gridx = 0; gbc.gridy = 6;
        pnl.add(new JLabel("Giá bán quy cách (-5%):"), gbc);
        gbc.gridx = 1;
        txtGiaBanMoi = new JTextField();
        txtGiaBanMoi.setPreferredSize(new Dimension(0, 32));
        txtGiaBanMoi.setEditable(false); // Khóa lại vì tự động tính theo công thức
        txtGiaBanMoi.setBackground(new Color(241, 245, 249));
        txtGiaBanMoi.setBorder(ThemeColors.createInputBorder());
        pnl.add(txtGiaBanMoi, gbc);
        cboSanPham.addActionListener(e -> {
            capNhatBangTheoSanPham();
            tinhToanGiaTuDong();
        });

        // Nút thêm
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        JButton btnThemQuyDoi = ThemeColors.createPrimaryButton("Thêm Quy đổi này", IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        btnThemQuyDoi.addActionListener(e -> xuLyThemQuyDoi());
        pnl.add(btnThemQuyDoi, gbc);

        // Hướng dẫn
        gbc.gridx = 0; gbc.gridy = 8;
        String guide = "<html><div style='color:#64748B; font-size:11px; padding:8px; background:#F8FAFC; border-radius:6px;'>"
                + "<b>Công thức trừ kho tự động:</b><br/>"
                + "Khi khách mua <b>2 Khay</b> (tỷ lệ 12), hệ thống POS tự động trừ tồn kho <b>24 Lon</b> cơ sở từ lô hàng theo FEFO."
                + "</div></html>";
        JLabel lblGuide = new JLabel(guide);
        pnl.add(lblGuide, gbc);

        return pnl;
    }

    private JPanel taoPanelPhai() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(12, 14, 12, 14));

        JLabel lblSec = new JLabel("BẢNG CÁC QUY CÁCH ĐANG ÁP DỤNG",
                IconHelper.getIcon(IconHelper.BOXES, 15, ThemeColors.PRIMARY), SwingConstants.LEFT);
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSec.setForeground(ThemeColors.PRIMARY_ACTIVE);

        String[] cols = {"Đơn vị quy đổi", "Tỷ lệ ĐVT gốc", "Là ĐVT cơ sở", "Giá bán niêm yết", "Tiết kiệm ước tính"};
        modelQuyDoi = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblQuyDoi = new JTable(modelQuyDoi);
        tblQuyDoi.setRowHeight(32);
        tblQuyDoi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblQuyDoi.setSelectionBackground(ThemeColors.PRIMARY_SOFT);
        tblQuyDoi.setSelectionForeground(ThemeColors.TEXT_PRIMARY);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tblQuyDoi.getColumnModel().getColumn(1).setCellRenderer(center);
        tblQuyDoi.getColumnModel().getColumn(2).setCellRenderer(center);

        JButton btnXoaQuyDoi = ThemeColors.createSecondaryButton("Xóa quy cách đang chọn",
                IconHelper.getIcon(IconHelper.TRASH, 14, ThemeColors.DANGER));
        btnXoaQuyDoi.setForeground(ThemeColors.DANGER);
        btnXoaQuyDoi.addActionListener(e -> xuLyXoaQuyDoi());
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pnlBottom.setOpaque(false);
        pnlBottom.add(btnXoaQuyDoi);

        pnl.add(lblSec, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblQuyDoi), BorderLayout.CENTER);
        pnl.add(pnlBottom, BorderLayout.SOUTH);

        return pnl;
    }

    private void xuLyXoaQuyDoi() {
        int row = tblQuyDoi.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một quy cách trong bảng để xóa!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String sel = (String) cboSanPham.getSelectedItem();
        if (sel == null || !sel.contains(" - ")) return;
        String maSP = sel.substring(0, sel.indexOf(" - ")).trim();
        String tenDvt = String.valueOf(modelQuyDoi.getValueAt(row, 0));

        QuyDoiItem target = null;
        for (QuyDoiItem item : dsQuyDoi) {
            if (item.maSP.equals(maSP) && item.donVi != null && item.donVi.equalsIgnoreCase(tenDvt)) {
                target = item;
                break;
            }
        }
        if (target == null) return;
        if (target.laCoSo) {
            JOptionPane.showMessageDialog(this, "Không thể xóa đơn vị tính cơ sở của sản phẩm!", "Bị chặn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa quy cách [" + target.donVi + "] của sản phẩm [" + maSP + "]?",
                "Xác nhận xóa quy đổi", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (target.maQuyDoi == null || target.maQuyDoi.isBlank()) {
                JOptionPane.showMessageDialog(this, "Không xác định được mã quy đổi trong CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!new bus.KhoLoHangBus().xoaQuyDoi(target.maQuyDoi)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa (quy cách này có thể đã phát sinh trong hóa đơn)!", "Không thể xóa", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dsQuyDoi.remove(target);
            capNhatBangTheoSanPham();
            if (listener != null) {
                listener.onQuyDoiAdded(maSP, target.tenSP, target.donVi, target.tyLe, target.giaBan);
            }
            JOptionPane.showMessageDialog(this, "Đã xóa quy cách [" + target.donVi + "]!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void capNhatBangTheoSanPham() {
        modelQuyDoi.setRowCount(0);
        String sel = (String) cboSanPham.getSelectedItem();
        if (sel == null || !sel.contains(" - ")) {
            lblDvtGoc.setText("---");
            lblGiaGoc.setText("0 đ");
            return;
        }
        String maSP = sel.substring(0, sel.indexOf(" - ")).trim();

        QuyDoiItem coSo = timDonViCoSo(maSP);

        if (coSo != null) {
            lblDvtGoc.setText(coSo.donVi + " (Tỷ lệ: 1)");
            lblGiaGoc.setText(df.format(coSo.giaBan));
        } else {
            lblDvtGoc.setText("Chưa có ĐVT cơ sở");
            lblGiaGoc.setText("0 đ");
        }

        for (QuyDoiItem item : dsQuyDoi) {
            if (item.maSP.equals(maSP)) {
                String tietKiem = "---";
                if (!item.laCoSo && coSo != null) {
                    long giaGocNhanTyLe = coSo.giaBan * item.tyLe;
                    long diff = giaGocNhanTyLe - item.giaBan;
                    if (diff > 0) tietKiem = "Tiết kiệm " + df.format(diff);
                }
                modelQuyDoi.addRow(new Object[]{
                        item.donVi,
                        item.tyLe,
                        item.laCoSo ? "ĐƠN VỊ CƠ SỞ" : "Quy đổi",
                        df.format(item.giaBan),
                        tietKiem
                });
            }
        }
    }
    
    private QuyDoiItem timDonViCoSo(String maSP) {
        QuyDoiItem fallback = null;
        for (QuyDoiItem item : dsQuyDoi) {
            if (item.maSP.equals(maSP)) {
                if (item.laCoSo) {
                    return item;
                }
                if (fallback == null && item.tyLe <= 1) {
                    fallback = item;
                }
            }
        }
        return fallback;
    }

//    tính giá tự động chiếc khấu 5% khi mua số lượng lớn -- cập nhật thêm
    private void tinhToanGiaTuDong() {
        if (cboSanPham == null || txtGiaBanMoi == null || spnTyLe == null) return;
        String sel = (String) cboSanPham.getSelectedItem();
        if (sel == null || !sel.contains(" - ")) {
            txtGiaBanMoi.setText("");
            return;
        }
        String maSP = sel.substring(0, sel.indexOf(" - ")).trim();

        QuyDoiItem coSo = timDonViCoSo(maSP);

        if (coSo != null) {
            int tyLe = (int) spnTyLe.getValue();
            // Công thức: (Giá gốc * Tỷ lệ) * 0.95 (giảm 5%)
            long giaTinhToan = Math.round((double) coSo.giaBan * tyLe * 0.95);
            txtGiaBanMoi.setText(String.valueOf(giaTinhToan));
        } else {
            txtGiaBanMoi.setText("");
        }
    }
    

    private void xuLyThemQuyDoi() {
        String sel = (String) cboSanPham.getSelectedItem();
        if (sel == null || !sel.contains(" - ")) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm hợp lệ!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tenDvt = txtDonViMoi.getText().trim();
        if (tenDvt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên quy cách quy đổi (ví dụ: Khay 12 lon, Thùng 24 lon)!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtDonViMoi.requestFocus();
            return;
        }

        try {
            int tyLe = (int) spnTyLe.getValue();
            if (tyLe <= 0) {
                JOptionPane.showMessageDialog(this, "Tỷ lệ quy đổi phải lớn hơn 0!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String rawGia = txtGiaBanMoi.getText().replace(",", "").replace(".", "").trim();
            if (rawGia.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sản phẩm chưa có giá bán cơ sở để tính giá quy cách!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long giaBan = Long.parseLong(rawGia);
            if (giaBan < 0) {
                JOptionPane.showMessageDialog(this, "Giá bán quy cách không được âm!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String maSP = sel.substring(0, sel.indexOf(" - ")).trim();
            String tenSP = sel.substring(sel.indexOf(" - ") + 3).trim();

            for (QuyDoiItem existing : dsQuyDoi) {
                if (existing.maSP.equalsIgnoreCase(maSP) && existing.donVi != null
                        && existing.donVi.trim().equalsIgnoreCase(tenDvt)) {
                    JOptionPane.showMessageDialog(this,
                            "Sản phẩm [" + maSP + "] đã có đơn vị tính [" + existing.donVi + "]!",
                            "Trùng đơn vị quy đổi", JOptionPane.WARNING_MESSAGE);
                    txtDonViMoi.requestFocus();
                    return;
                }
            }

            try {
                bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
                entity.DonViTinh dvt = null;
                for (entity.DonViTinh existingDvt : khoBus.layDanhSachDonViTinh()) {
                    if (existingDvt.getTenDonVi() != null && existingDvt.getTenDonVi().trim().equalsIgnoreCase(tenDvt)) {
                        dvt = existingDvt;
                        break;
                    }
                }
                if (dvt == null) {
                    String maDvt = utils.MaTuSinhHelper.sinhMaDonViTinh();
                    dvt = new entity.DonViTinh(maDvt, tenDvt);
                    if (!khoBus.themDonViTinh(dvt)) {
                        JOptionPane.showMessageDialog(this, "Không thể tạo đơn vị tính mới trong CSDL!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                entity.SanPham sp = new entity.SanPham(maSP, null, tenSP, "");
                String maQd = utils.MaTuSinhHelper.sinhMaQuyDoi();
                entity.QuyDoiDonVi qd = new entity.QuyDoiDonVi(
                        maQd,
                        sp, dvt, tyLe, false, java.math.BigDecimal.valueOf(giaBan)
                );
                if (!khoBus.themQuyDoi(qd)) {
                    JOptionPane.showMessageDialog(this, "Không thể lưu quy cách mới vào CSDL!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                QuyDoiItem newItem = new QuyDoiItem(maQd, maSP, tenSP, tenDvt, tyLe, false, giaBan);
                dsQuyDoi.add(newItem);
            } catch (IllegalArgumentException | SecurityException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            } catch (Exception ex) {
                System.err.println("[ThietLapQuyDoiDialog] Lỗi lưu quy đổi CSDL: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Không thể lưu quy cách mới vào CSDL: " + ex.getMessage(), "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                return;
            }

            capNhatBangTheoSanPham();

            if (listener != null) {
                listener.onQuyDoiAdded(maSP, tenSP, tenDvt, tyLe, giaBan);
            }

            JOptionPane.showMessageDialog(this,
                    "Đã thêm quy cách đóng gói [" + tenDvt + "] thành công!\n" +
                            "• Tỷ lệ quy đổi: 1 " + tenDvt + " = " + tyLe + " " + lblDvtGoc.getText() + "\n" +
                            "• Giá bán niêm yết: " + df.format(giaBan),
                    "Thiết lập thành công", JOptionPane.INFORMATION_MESSAGE);

            txtDonViMoi.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá bán quy cách phải là số nguyên không âm hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        }
    }
}
