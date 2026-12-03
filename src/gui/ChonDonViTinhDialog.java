package gui;

import utils.IconHelper;
import utils.ThemeColors;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.List;

/**
 * Hộp thoại chọn đơn vị tính khi quét mã vạch / chọn sản phẩm có từ 2 quy cách quy đổi trở lên (R3).
 * Có thể tái sử dụng cho cả POS (BanHangPOSPanel) và Đổi trả hàng (DoiTraHangPanel).
 */
public class ChonDonViTinhDialog extends JDialog {

    public static class DonViOption {
        public final String maQuyDoi;
        public final String tenDonVi;
        public final int tyLeQuyDoi;
        public final long giaBan;
        public final int tonCoSo;
        public final boolean laDonViCoSo;

        public DonViOption(String maQuyDoi, String tenDonVi, int tyLeQuyDoi,
                           long giaBan, int tonCoSo, boolean laDonViCoSo) {
            this.maQuyDoi = maQuyDoi;
            this.tenDonVi = tenDonVi != null ? tenDonVi : "Đơn vị";
            this.tyLeQuyDoi = Math.max(1, tyLeQuyDoi);
            this.giaBan = Math.max(0L, giaBan);
            this.tonCoSo = Math.max(0, tonCoSo);
            this.laDonViCoSo = laDonViCoSo;
        }
    }

    private final DecimalFormat df = new DecimalFormat("#,### đ");
    private final String maSanPham;
    private final String tenSanPham;
    private final String maVach;
    private final List<DonViOption> options;
    private final int coSoDaCoTrongGio;
    private final int tonCoSoConLai;

    private JTable tblDonVi;
    private DefaultTableModel modelDonVi;
    private JLabel lblCanhBaoTon;
    private JButton btnXacNhan;
    private DonViOption selectedOption = null;

    public ChonDonViTinhDialog(Window owner, String maSanPham, String tenSanPham,
                               String maVach, List<DonViOption> options, int coSoDaCoTrongGio) {
        super(owner, "CHỌN ĐƠN VỊ TÍNH - " + (tenSanPham != null ? tenSanPham.toUpperCase() : maSanPham),
                ModalityType.APPLICATION_MODAL);
        this.maSanPham = maSanPham != null ? maSanPham : "";
        this.tenSanPham = tenSanPham != null ? tenSanPham : "";
        this.maVach = maVach != null ? maVach.trim() : "";
        this.options = options != null ? options : java.util.Collections.emptyList();
        this.coSoDaCoTrongGio = Math.max(0, coSoDaCoTrongGio);

        int maxTon = 0;
        for (DonViOption opt : this.options) {
            if (opt != null && opt.tonCoSo > maxTon) {
                maxTon = opt.tonCoSo;
            }
        }
        this.tonCoSoConLai = Math.max(0, maxTon - this.coSoDaCoTrongGio);

        setSize(680, 420);
        setLocationRelativeTo(owner);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeColors.SURFACE);

        initUI();
    }

    public static DonViOption chonDonVi(Component parent, String maSanPham, String tenSanPham,
                                        String maVach, List<DonViOption> options, int coSoDaCoTrongGio) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        ChonDonViTinhDialog dlg = new ChonDonViTinhDialog(owner, maSanPham, tenSanPham, maVach, options, coSoDaCoTrongGio);
        dlg.setVisible(true);
        return dlg.getSelectedOption();
    }

    public DonViOption getSelectedOption() {
        return selectedOption;
    }

    private void initUI() {
        String baseUnitName = "ĐV cơ sở";
        for (DonViOption opt : options) {
            if (opt != null && (opt.laDonViCoSo || opt.tyLeQuyDoi == 1)) {
                baseUnitName = opt.tenDonVi;
                break;
            }
        }

        // 1. Header
        JPanel pnlHeader = new JPanel(new BorderLayout(0, 4));
        pnlHeader.setBackground(ThemeColors.PRIMARY_TINT);
        pnlHeader.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTitle = new JLabel(tenSanPham, IconHelper.getPrimaryIcon(IconHelper.BOXES, 20), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);

        StringBuilder sub = new StringBuilder("Mã SP: ").append(maSanPham);
        if (!maVach.isEmpty()) {
            sub.append("  ·  Mã vạch: ").append(maVach);
        }
        sub.append("  ·  Tồn khả dụng còn: ").append(tonCoSoConLai).append(" ").append(baseUnitName);
        if (coSoDaCoTrongGio > 0) {
            sub.append(" (đã có trong đơn: ").append(coSoDaCoTrongGio).append(")");
        }
        JLabel lblSub = new JLabel(sub.toString());
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.PRIMARY_ACTIVE);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Center Table
        JPanel pnlBody = new JPanel(new BorderLayout(0, 8));
        pnlBody.setBackground(ThemeColors.SURFACE);
        pnlBody.setBorder(new EmptyBorder(12, 16, 10, 16));

        String[] cols = {"Đơn vị tính", "Quy đổi", "Giá bán", "Tồn khả dụng", "Còn lại (Cơ sở)"};
        modelDonVi = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int firstAvailableRow = -1;
        for (int i = 0; i < options.size(); i++) {
            DonViOption opt = options.get(i);
            int tyLe = Math.max(1, opt.tyLeQuyDoi);
            int khaDung = tonCoSoConLai / tyLe;
            int duCoSo = tonCoSoConLai % tyLe;
            String quyDoiText = (opt.laDonViCoSo || tyLe == 1)
                    ? "Đơn vị cơ sở (x1)"
                    : ("1 " + opt.tenDonVi + " = " + tyLe + " " + baseUnitName);
            String tonKhaDungText = khaDung > 0 ? (khaDung + " " + opt.tenDonVi) : "0 (Hết)";
            String conLaiCoSoText = tonCoSoConLai + " " + baseUnitName
                    + (duCoSo > 0 && tyLe > 1 ? (" (dư " + duCoSo + " lẻ)") : "");

            modelDonVi.addRow(new Object[]{
                    opt.tenDonVi,
                    quyDoiText,
                    df.format(opt.giaBan),
                    tonKhaDungText,
                    conLaiCoSoText
            });
            if (firstAvailableRow < 0 && khaDung > 0) {
                firstAvailableRow = i;
            }
        }

        tblDonVi = new JTable(modelDonVi);
        tblDonVi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDonVi.setRowHeight(36);
        tblDonVi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDonVi.setShowHorizontalLines(true);
        tblDonVi.setShowVerticalLines(false);
        tblDonVi.setGridColor(ThemeColors.BORDER_LIGHT);
        tblDonVi.setSelectionBackground(ThemeColors.PRIMARY_SOFT);
        tblDonVi.setSelectionForeground(ThemeColors.TEXT_PRIMARY);
        tblDonVi.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDonVi.getTableHeader().setBackground(ThemeColors.PRIMARY_TINT);
        tblDonVi.getTableHeader().setForeground(ThemeColors.TEXT_PRIMARY);
        tblDonVi.getTableHeader().setPreferredSize(new Dimension(0, 34));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);

        tblDonVi.getColumnModel().getColumn(0).setPreferredWidth(95);
        tblDonVi.getColumnModel().getColumn(1).setPreferredWidth(175);
        tblDonVi.getColumnModel().getColumn(2).setPreferredWidth(100);
        tblDonVi.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        tblDonVi.getColumnModel().getColumn(3).setPreferredWidth(110);
        tblDonVi.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                int khaDung = row >= 0 && row < options.size() ? (tonCoSoConLai / Math.max(1, options.get(row).tyLeQuyDoi)) : 0;
                lbl.setForeground(khaDung > 0 ? ThemeColors.SUCCESS_TEXT : ThemeColors.DANGER_TEXT);
                return lbl;
            }
        });
        tblDonVi.getColumnModel().getColumn(4).setPreferredWidth(155);
        tblDonVi.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane scroll = new JScrollPane(tblDonVi);
        scroll.setBorder(ThemeColors.createInputBorder());
        scroll.getViewport().setBackground(ThemeColors.SURFACE);

        lblCanhBaoTon = new JLabel(" ");
        lblCanhBaoTon.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCanhBaoTon.setForeground(ThemeColors.DANGER_TEXT);

        pnlBody.add(scroll, BorderLayout.CENTER);
        pnlBody.add(lblCanhBaoTon, BorderLayout.SOUTH);
        add(pnlBody, BorderLayout.CENTER);

        // 3. Footer
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        pnlFooter.setBackground(ThemeColors.BACKGROUND);
        pnlFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER));

        JButton btnHuy = ThemeColors.createSecondaryButton("Hủy (Esc)", null);
        btnXacNhan = ThemeColors.createPrimaryButton("Chọn đơn vị (Enter)",
                IconHelper.getIcon(IconHelper.CHECK, 14, Color.WHITE));

        btnHuy.addActionListener(e -> {
            selectedOption = null;
            dispose();
        });
        btnXacNhan.addActionListener(e -> xacNhanLuaChon());

        pnlFooter.add(btnHuy);
        pnlFooter.add(btnXacNhan);
        add(pnlFooter, BorderLayout.SOUTH);

        tblDonVi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                capNhatTrangThaiNutXacNhan();
            }
        });

        tblDonVi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblDonVi.getSelectedRow() >= 0) {
                    xacNhanLuaChon();
                }
            }
        });

        // Keyboard shortcuts: Enter confirms, Esc cancels
        tblDonVi.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirmUnitSelection");
        tblDonVi.getActionMap().put("confirmUnitSelection", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                xacNhanLuaChon();
            }
        });

        getRootPane().setDefaultButton(btnXacNhan);
        getRootPane().registerKeyboardAction(e -> {
            selectedOption = null;
            dispose();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        if (!options.isEmpty()) {
            int initRow = firstAvailableRow >= 0 ? firstAvailableRow : 0;
            tblDonVi.setRowSelectionInterval(initRow, initRow);
        }
        capNhatTrangThaiNutXacNhan();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                tblDonVi.requestFocusInWindow();
            }
        });
    }

    private void capNhatTrangThaiNutXacNhan() {
        int row = tblDonVi.getSelectedRow();
        if (row < 0 || row >= options.size()) {
            btnXacNhan.setEnabled(false);
            lblCanhBaoTon.setText("Vui lòng chọn một đơn vị tính.");
            return;
        }
        DonViOption opt = options.get(row);
        int khaDung = tonCoSoConLai / Math.max(1, opt.tyLeQuyDoi);
        if (khaDung <= 0) {
            btnXacNhan.setEnabled(false);
            lblCanhBaoTon.setText("Không đủ tồn kho quy đổi cho đơn vị [" + opt.tenDonVi + "] (cần "
                    + opt.tyLeQuyDoi + ", còn " + tonCoSoConLai + ").");
        } else {
            btnXacNhan.setEnabled(true);
            lblCanhBaoTon.setText(" ");
        }
    }

    private void xacNhanLuaChon() {
        int row = tblDonVi.getSelectedRow();
        if (row < 0 || row >= options.size()) {
            return;
        }
        DonViOption opt = options.get(row);
        int khaDung = tonCoSoConLai / Math.max(1, opt.tyLeQuyDoi);
        if (khaDung <= 0) {
            capNhatTrangThaiNutXacNhan();
            return;
        }
        selectedOption = opt;
        dispose();
    }
}
