package gui;

import utils.IconHelper;
import utils.ThemeColors;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hộp thoại Thêm Sản phẩm & Nhập Lô hàng Mới (FEFO Strategy).
 * Thiết kế chuẩn FlatLaf: Đánh giá hạn dùng tự động theo 3 cấp độ màu (Xanh lá, Vàng, Đỏ).
 */
public class NhapSanPhamVaLoHangDialog extends JDialog {

    private final DecimalFormat df = new DecimalFormat("#,### đ");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public interface OnNhapHangThanhCongListener {
        boolean onNhapHang(String maSP, String tenSP, String danhMuc, String dvtCoSo,
                        String soLo, String ncc, String nsx, String hsd,
                        long giaNhap, long giaBan, int soLuongNhap, String trangThaiFefo);
    }

    private final OnNhapHangThanhCongListener listener;

    private JRadioButton rdoSpMoi;
    private JRadioButton rdoSpCoSan;
    private JComboBox<String> cboSanPhamCoSan;
    private final List<entity.SanPham> dsSanPhamCoSan = new ArrayList<>();
    private String maSpMoiMacDinh;
    private JButton btnTuSinhMV;
    private JCheckBox chkXuatPhieuNhap;
    private String lastErrorMessage;

    private JTextField txtMaSP;
    private JTextField txtTenSP;
    private JComboBox<String> cboDanhMuc;
    private JComboBox<String> cboKhuVuc;
    private JTextField txtMaVach;
    private JComboBox<String> cboNhaCungCap;
    private JComboBox<String> cboDvtCoSo;
    private JTextField txtGiaNhap;
    private JTextField txtGiaBan;
    private final List<String> danhMucMaList = new ArrayList<>();

    private JTextField txtSoLo;
    private JTextField txtNgaySX;
    private JTextField txtHanSD;
    private JSpinner spnSoLuongNhap;
    private JLabel lblFefoBadge;

    public NhapSanPhamVaLoHangDialog(Frame parent, OnNhapHangThanhCongListener listener) {
        this(parent, false, null, listener);
    }

    public NhapSanPhamVaLoHangDialog(Frame parent, boolean macDinhNhapLoSpCoSan, OnNhapHangThanhCongListener listener) {
        this(parent, macDinhNhapLoSpCoSan, null, listener);
    }

    public NhapSanPhamVaLoHangDialog(Frame parent, boolean macDinhNhapLoSpCoSan, String maSpMacDinh, OnNhapHangThanhCongListener listener) {
        super(parent, "NHẬP SẢN PHẨM & LÔ HÀNG MỚI (FEFO)", true);
        this.listener = listener;

        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(830, Math.max(600, maxBounds.width - 24));
        int h = Math.min(710, Math.max(460, maxBounds.height - 24));
        setSize(w, h);
        setLocationRelativeTo(parent);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeColors.SURFACE);

        initUI();
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        napDanhMucTuCoSoDuLieu();
        boolean chonSpCoSan = macDinhNhapLoSpCoSan;
        if (maSpMacDinh != null && !maSpMacDinh.isBlank() && chonSanPhamCoSan(maSpMacDinh)) {
            chonSpCoSan = true;
        }
        if (chonSpCoSan && !dsSanPhamCoSan.isEmpty() && rdoSpCoSan != null) {
            rdoSpCoSan.setSelected(true);
        }
        apDungCheDoSanPham();
        capNhatDanhGiaFefo();
    }

    public boolean chonSanPhamCoSan(String maSP) {
        if (maSP == null || maSP.isBlank() || cboSanPhamCoSan == null) return false;
        String key = maSP.trim();
        for (int i = 0; i < dsSanPhamCoSan.size(); i++) {
            entity.SanPham sp = dsSanPhamCoSan.get(i);
            if (sp != null && key.equalsIgnoreCase(sp.getMaSanPham())) {
                cboSanPhamCoSan.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    public String getMaVach() {
        return txtMaVach != null ? txtMaVach.getText().trim() : "";
    }

    public boolean isNhapLoSanPhamCoSan() {
        return rdoSpCoSan != null && rdoSpCoSan.isSelected();
    }

    public void setLastErrorMessage(String msg) {
        this.lastErrorMessage = msg;
    }

    private void napDanhMucTuCoSoDuLieu() {
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        java.util.List<entity.DanhMucHang> danhMuc = khoBus.layDanhSachDanhMuc();
        java.util.List<entity.NhaCungCap> nhaCungCap = khoBus.layDanhSachNhaCungCap();
        java.util.List<entity.DonViTinh> donViTinh = khoBus.layDanhSachDonViTinh();
        java.util.List<entity.SanPham> sanPhams = khoBus.layDanhSachSanPham();
        if (!danhMuc.isEmpty()) {
            danhMucMaList.clear();
            for (entity.DanhMucHang dm : danhMuc) {
                danhMucMaList.add(dm.getMaDanhMuc());
            }
            cboDanhMuc.setModel(new DefaultComboBoxModel<>(danhMuc.stream()
                    .map(entity.DanhMucHang::getTenDanhMuc).toArray(String[]::new)));
        }
        if (!nhaCungCap.isEmpty()) {
            cboNhaCungCap.setModel(new DefaultComboBoxModel<>(nhaCungCap.stream()
                    .map(entity.NhaCungCap::getTenNhaCungCap).toArray(String[]::new)));
        }
        if (!donViTinh.isEmpty()) {
            cboDvtCoSo.setModel(new DefaultComboBoxModel<>(donViTinh.stream()
                    .map(entity.DonViTinh::getTenDonVi).toArray(String[]::new)));
        }
        dsSanPhamCoSan.clear();
        if (sanPhams != null && !sanPhams.isEmpty()) {
            dsSanPhamCoSan.addAll(sanPhams);
            cboSanPhamCoSan.setModel(new DefaultComboBoxModel<>(sanPhams.stream()
                    .map(sp -> sp.getMaSanPham() + " - " + sp.getTenSanPham()).toArray(String[]::new)));
            if (rdoSpCoSan != null) {
                rdoSpCoSan.setEnabled(true);
            }
        } else {
            cboSanPhamCoSan.setModel(new DefaultComboBoxModel<>(new String[0]));
            if (rdoSpCoSan != null) {
                rdoSpCoSan.setEnabled(false);
            }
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

        JLabel lblTitle = new JLabel("THÊM SẢN PHẨM & NHẬP LÔ HÀNG MỚI",
                IconHelper.getPrimaryIcon(IconHelper.BOXES, 20), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Quản lý thông tin nguồn gốc, hạn dùng và phân loại xuất kho theo chuẩn FEFO");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Body - 2 Khối Card song song (Trái: Sản phẩm, Phải: Lô hàng & FEFO)
        JPanel pnlBody = new JPanel(new GridLayout(1, 2, 14, 0));
        pnlBody.setBackground(ThemeColors.BACKGROUND);
        pnlBody.setBorder(new EmptyBorder(14, 16, 14, 16));

        pnlBody.add(taoCardSanPham());
        pnlBody.add(taoCardLoHang());

        JScrollPane scrBody = new JScrollPane(pnlBody);
        scrBody.setBorder(BorderFactory.createEmptyBorder());
        scrBody.getVerticalScrollBar().setUnitIncrement(16);
        add(scrBody, BorderLayout.CENTER);

        // 3. Footer Buttons
        JPanel pnlFooter = new JPanel(new BorderLayout(10, 0));
        pnlFooter.setBackground(ThemeColors.SURFACE);
        pnlFooter.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER_LIGHT),
                new EmptyBorder(10, 16, 10, 16)
        ));

        chkXuatPhieuNhap = new JCheckBox("Xuất Phiếu nhập lô (.txt) sau khi lưu");
        chkXuatPhieuNhap.setOpaque(false);
        chkXuatPhieuNhap.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkXuatPhieuNhap.setForeground(ThemeColors.TEXT_SECONDARY);

        JPanel pnlFooterBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlFooterBtns.setOpaque(false);
        JButton btnHuy = ThemeColors.createSecondaryButton("Hủy bỏ", null);
        JButton btnLuu = ThemeColors.createPrimaryButton("Lưu & Nhập kho", IconHelper.getIcon(IconHelper.CHECK, 14, Color.WHITE));

        btnHuy.addActionListener(e -> dispose());
        btnLuu.addActionListener(e -> xuLyLuuKho());

        pnlFooterBtns.add(btnHuy);
        pnlFooterBtns.add(btnLuu);
        pnlFooter.add(chkXuatPhieuNhap, BorderLayout.WEST);
        pnlFooter.add(pnlFooterBtns, BorderLayout.EAST);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel taoCardSanPham() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeColors.SURFACE);
        card.setBorder(ThemeColors.createCardBorder(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Tiêu đề card
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblSecTitle = new JLabel("1. THÔNG TIN SẢN PHẨM & ĐƠN VỊ CƠ SỞ",
                IconHelper.getIcon(IconHelper.TAG, 16, ThemeColors.PRIMARY), SwingConstants.LEFT);
        lblSecTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSecTitle.setForeground(ThemeColors.PRIMARY_ACTIVE);
        card.add(lblSecTitle, gbc);

        // Chế độ nhập: Sản phẩm mới vs Nhập thêm lô cho SP đã có
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JPanel pnlMode = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pnlMode.setOpaque(false);
        rdoSpMoi = new JRadioButton("Sản phẩm mới", true);
        rdoSpCoSan = new JRadioButton("Nhập thêm lô SP đã có", false);
        rdoSpMoi.setOpaque(false);
        rdoSpCoSan.setOpaque(false);
        rdoSpMoi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rdoSpCoSan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ButtonGroup bgMode = new ButtonGroup();
        bgMode.add(rdoSpMoi);
        bgMode.add(rdoSpCoSan);
        rdoSpMoi.addActionListener(e -> apDungCheDoSanPham());
        rdoSpCoSan.addActionListener(e -> apDungCheDoSanPham());
        pnlMode.add(rdoSpMoi);
        pnlMode.add(rdoSpCoSan);
        card.add(pnlMode, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        card.add(new JLabel("Chọn SP đã có:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        cboSanPhamCoSan = new JComboBox<>();
        cboSanPhamCoSan.setPreferredSize(new Dimension(0, 30));
        cboSanPhamCoSan.setEnabled(false);
        cboSanPhamCoSan.addActionListener(e -> {
            if (isNhapLoSanPhamCoSan()) {
                napThongTinSanPhamCoSanDangChon();
            }
        });
        card.add(cboSanPhamCoSan, gbc);

        // Mã SP & Tên SP
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.35;
        card.add(new JLabel("Mã sản phẩm:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        maSpMoiMacDinh = utils.MaTuSinhHelper.sinhMaSanPham();
        txtMaSP = new JTextField(maSpMoiMacDinh);
        txtMaSP.setPreferredSize(new Dimension(0, 30));
        txtMaSP.setBorder(ThemeColors.createInputBorder());

        //  KHÓA CỨNG không cho người dùng tự gõ tay sửa mã (tránh trùng khóa chính)
        txtMaSP.setEditable(false);
        txtMaSP.setFocusable(false);
        txtMaSP.setBackground(new Color(241, 245, 249));
        card.add(txtMaSP, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        card.add(new JLabel("Tên sản phẩm:"), gbc);
        gbc.gridx = 1;
        txtTenSP = new JTextField();
        txtTenSP.setPreferredSize(new Dimension(0, 30));
        txtTenSP.setBorder(ThemeColors.createInputBorder());
        card.add(txtTenSP, gbc);

        // Danh mục
        gbc.gridx = 0; gbc.gridy = 5;
        card.add(new JLabel("Danh mục hàng:"), gbc);
        gbc.gridx = 1;
        cboDanhMuc = new JComboBox<>(new String[]{
                "Thức ăn thú cưng (Hạt, Pate)",
                "Cát vệ sinh & Khử mùi",
                "Thuốc thú y & Dinh dưỡng",
                "Phụ kiện & Đồ chơi thú cưng"
        });
        cboDanhMuc.setPreferredSize(new Dimension(0, 30));
        cboDanhMuc.addActionListener(e -> {
            if (!isNhapLoSanPhamCoSan()) {
                tuSinhMaVachTheoForm();
            }
        });
        card.add(cboDanhMuc, gbc);

        // Khu vực kệ (K) & Mã vạch nội bộ EAN-8 (DKSSSSSC)
        gbc.gridx = 0; gbc.gridy = 6;
        card.add(new JLabel("Khu vực kệ (K):"), gbc);
        gbc.gridx = 1;
        cboKhuVuc = new JComboBox<>(new String[]{
                "1 - Kệ A (Chó)",
                "2 - Kệ B (Mèo)",
                "3 - Kệ C (Dùng chung)",
                "4 - Tủ Y tế",
                "5 - Kho dự trữ"
        });
        cboKhuVuc.setPreferredSize(new Dimension(0, 30));
        cboKhuVuc.addActionListener(e -> {
            if (!isNhapLoSanPhamCoSan()) {
                tuSinhMaVachTheoForm();
            }
        });
        card.add(cboKhuVuc, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        card.add(new JLabel("Mã vạch (EAN-8):"), gbc);
        gbc.gridx = 1;
        JPanel pnlBarcode = new JPanel(new BorderLayout(4, 0));
        pnlBarcode.setOpaque(false);
        txtMaVach = new JTextField();
        txtMaVach.setPreferredSize(new Dimension(0, 30));
        txtMaVach.setBorder(ThemeColors.createInputBorder());
        txtMaVach.putClientProperty("JTextField.placeholderText", "Quét hoặc bấm Tự sinh...");
        btnTuSinhMV = ThemeColors.createSecondaryButton("Tự sinh", null);
        btnTuSinhMV.setMargin(new Insets(2, 8, 2, 8));
        btnTuSinhMV.addActionListener(e -> tuSinhMaVachTheoForm());
        JButton btnXemTem = ThemeColors.createSecondaryButton("Xem tem", null);
        btnXemTem.setMargin(new Insets(2, 8, 2, 8));
        btnXemTem.addActionListener(e -> moXemTemTuForm());
        JPanel pnlMvBtns = new JPanel(new GridLayout(1, 2, 4, 0));
        pnlMvBtns.setOpaque(false);
        pnlMvBtns.add(btnTuSinhMV);
        pnlMvBtns.add(btnXemTem);
        pnlBarcode.add(txtMaVach, BorderLayout.CENTER);
        pnlBarcode.add(pnlMvBtns, BorderLayout.EAST);
        card.add(pnlBarcode, gbc);

        // Nhà cung cấp
        gbc.gridx = 0; gbc.gridy = 8;
        card.add(new JLabel("Nhà cung cấp:"), gbc);
        gbc.gridx = 1;
        cboNhaCungCap = new JComboBox<>(new String[]{
                "Công ty TNHH Pet Food VN",
                "Nhà phân phối Royal Canin VN",
                "Công ty TNHH SmartHeart VN",
                "Xưởng Phụ kiện Thú cưng Sài Gòn"
        });
        cboNhaCungCap.setPreferredSize(new Dimension(0, 30));
        card.add(cboNhaCungCap, gbc);

        // Đơn vị tính cơ sở
        gbc.gridx = 0; gbc.gridy = 9;
        card.add(new JLabel("ĐVT cơ sở:"), gbc);
        gbc.gridx = 1;
        cboDvtCoSo = new JComboBox<>(new String[]{"Lon", "Gói", "Cái", "Chai", "Hộp", "Bao", "Kg"});
        cboDvtCoSo.setPreferredSize(new Dimension(0, 30));
        card.add(cboDvtCoSo, gbc);

        // Giá nhập & Giá bán niêm yết
        gbc.gridx = 0; gbc.gridy = 10;
        card.add(new JLabel("Giá nhập cơ sở:"), gbc);
        gbc.gridx = 1;
        txtGiaNhap = new JTextField("25000");
        txtGiaNhap.setPreferredSize(new Dimension(0, 30));
        txtGiaNhap.setBorder(ThemeColors.createInputBorder());
        card.add(txtGiaNhap, gbc);

        gbc.gridx = 0; gbc.gridy = 11;
        card.add(new JLabel("Giá bán lẻ cơ sở:"), gbc);
        gbc.gridx = 1;
        txtGiaBan = new JTextField("38000");
        txtGiaBan.setPreferredSize(new Dimension(0, 30));
        txtGiaBan.setBorder(ThemeColors.createInputBorder());
        card.add(txtGiaBan, gbc);

        return card;
    }

    private void apDungCheDoSanPham() {
        boolean coSan = isNhapLoSanPhamCoSan();
        cboSanPhamCoSan.setEnabled(coSan);
        txtTenSP.setEditable(!coSan);
        cboDanhMuc.setEnabled(!coSan);
        cboKhuVuc.setEnabled(!coSan);
        txtMaVach.setEditable(!coSan);
        if (btnTuSinhMV != null) btnTuSinhMV.setEnabled(!coSan);
        cboDvtCoSo.setEnabled(!coSan);
        txtGiaBan.setEditable(!coSan);

        if (coSan) {
            napThongTinSanPhamCoSanDangChon();
        } else {
            txtMaSP.setText(maSpMoiMacDinh);
            txtTenSP.setText("");
            txtTenSP.setBackground(Color.WHITE);
            txtGiaBan.setBackground(Color.WHITE);
            txtMaVach.setBackground(Color.WHITE);
            tuSinhMaVachTheoForm();
        }
    }

    private void napThongTinSanPhamCoSanDangChon() {
        int idx = cboSanPhamCoSan.getSelectedIndex();
        if (idx < 0 || idx >= dsSanPhamCoSan.size()) return;
        entity.SanPham sp = dsSanPhamCoSan.get(idx);
        txtMaSP.setText(sp.getMaSanPham());
        txtTenSP.setText(sp.getTenSanPham());
        txtTenSP.setBackground(new Color(241, 245, 249));
        txtMaVach.setText(sp.getMaVach());
        txtMaVach.setBackground(new Color(241, 245, 249));
        if (sp.getDanhMucHang() != null && sp.getDanhMucHang().getTenDanhMuc() != null) {
            cboDanhMuc.setSelectedItem(sp.getDanhMucHang().getTenDanhMuc());
        }
        if (sp.getDonViCoSo() != null && !sp.getDonViCoSo().isBlank()) {
            cboDvtCoSo.setSelectedItem(sp.getDonViCoSo());
        }
        long giaBan = sp.getGiaBanCoSo() != null ? sp.getGiaBanCoSo().longValue() : 0L;
        txtGiaBan.setText(String.valueOf(giaBan));
        txtGiaBan.setBackground(new Color(241, 245, 249));
    }

    private JPanel taoCardLoHang() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(ThemeColors.SURFACE);
        card.setBorder(ThemeColors.createCardBorder(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 4, 5, 4);

        // Tiêu đề card
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblSecTitle = new JLabel("2. THÔNG TIN LÔ HÀNG & HẠN DÙNG (FEFO)",
                IconHelper.getIcon(IconHelper.CLOCK, 16, ThemeColors.PRIMARY), SwingConstants.LEFT);
        lblSecTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSecTitle.setForeground(ThemeColors.PRIMARY_ACTIVE);
        card.add(lblSecTitle, gbc);

        gbc.gridwidth = 1;

        // Số lô (Tự động sinh & khóa chỉnh sửa theo quy chuẩn mã tự tăng)
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        card.add(new JLabel("Số lô hàng:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtSoLo = new JTextField(utils.MaTuSinhHelper.sinhSoLo());
        txtSoLo.setPreferredSize(new Dimension(0, 32));
        txtSoLo.setBorder(ThemeColors.createInputBorder());
        txtSoLo.setEditable(false);
        txtSoLo.setFocusable(false);
        txtSoLo.setBackground(new Color(241, 245, 249));
        txtSoLo.setToolTipText("Số lô tự động sinh và tăng dần theo ngày nhập kho (LO-yyMMdd-xxx).");
        card.add(txtSoLo, gbc);

        // Ngày sản xuất (Kèm nút chọn lịch)
        gbc.gridx = 0; gbc.gridy = 2;
        card.add(new JLabel("Ngày sản xuất (NSX):"), gbc);
        gbc.gridx = 1;
        txtNgaySX = new JTextField(LocalDate.now().minusMonths(1).format(dtf));
        txtNgaySX.setEditable(false);
        txtNgaySX.setBackground(Color.WHITE);
        txtNgaySX.setBorder(ThemeColors.createInputBorder());
        txtNgaySX.setPreferredSize(new Dimension(0, 32));

        JButton btnChonNSX = new JButton(IconHelper.getIcon(IconHelper.CALENDAR, 14, ThemeColors.PRIMARY_ACTIVE));
        btnChonNSX.setPreferredSize(new Dimension(34, 32));
        btnChonNSX.setFocusPainted(false);
        btnChonNSX.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChonNSX.addActionListener(e -> hienThiCalendarPopup(btnChonNSX, txtNgaySX, this::capNhatDanhGiaFefo));
        JPanel pnlNgaySX = new JPanel(new BorderLayout(4, 0));
        pnlNgaySX.setOpaque(false);
        pnlNgaySX.add(txtNgaySX, BorderLayout.CENTER);
        pnlNgaySX.add(btnChonNSX, BorderLayout.EAST);
        card.add(pnlNgaySX, gbc);

        // Hạn sử dụng (Kèm nút chọn lịch)
        gbc.gridx = 0; gbc.gridy = 3;
        card.add(new JLabel("Hạn sử dụng (HSD):"), gbc);
        gbc.gridx = 1;
        txtHanSD = new JTextField(LocalDate.now().plusMonths(8).format(dtf));
        txtHanSD.setEditable(false);
        txtHanSD.setBackground(Color.WHITE);
        txtHanSD.setBorder(ThemeColors.createInputBorder());
        txtHanSD.setPreferredSize(new Dimension(0, 32));

        JButton btnChonHSD = new JButton(IconHelper.getIcon(IconHelper.CALENDAR, 14, ThemeColors.PRIMARY_ACTIVE));
        btnChonHSD.setPreferredSize(new Dimension(34, 32));
        btnChonHSD.setFocusPainted(false);
        btnChonHSD.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChonHSD.addActionListener(e -> hienThiCalendarPopup(btnChonHSD, txtHanSD, this::capNhatDanhGiaFefo));

        JPanel pnlHanSD = new JPanel(new BorderLayout(4, 0));
        pnlHanSD.setOpaque(false);
        pnlHanSD.add(txtHanSD, BorderLayout.CENTER);
        pnlHanSD.add(btnChonHSD, BorderLayout.EAST);
        card.add(pnlHanSD, gbc);
        // Đánh giá FEFO Live
        gbc.gridx = 0; gbc.gridy = 4;
        card.add(new JLabel("Đánh giá FEFO:"), gbc);
        gbc.gridx = 1;
        lblFefoBadge = ThemeColors.createBadge("Đang tính toán...", ThemeColors.SUCCESS_LIGHT, ThemeColors.SUCCESS_TEXT);
        lblFefoBadge.setPreferredSize(new Dimension(0, 30));
        card.add(lblFefoBadge, gbc);

        // Số lượng nhập
        gbc.gridx = 0; gbc.gridy = 5;
        card.add(new JLabel("Số lượng nhập:"), gbc);
        gbc.gridx = 1;
        spnSoLuongNhap = new JSpinner(new SpinnerNumberModel(50, 1, 10000, 5));
        spnSoLuongNhap.setPreferredSize(new Dimension(0, 32));
        card.add(spnSoLuongNhap, gbc);

        // Hướng dẫn FEFO
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        String guide = "<html><div style='color:#64748B; font-size:11px; padding:6px; background:#F8FAFC; border-radius:6px;'>"
                + "<b>Quy tắc xuất kho FEFO (First Expired, First Out):</b><br/>"
                + "• <font color='#10B981'><b>Xanh lá</b></font>: HSD an toàn (> 6 tháng)<br/>"
                + "• <font color='#F59E0B'><b>Vàng cam</b></font>: Cận date (1 - 3 tháng) - Xuất ưu tiên<br/>"
                + "• <font color='#F43F5E'><b>Đỏ báo động</b></font>: Cận date nguy cấp (&lt; 30 ngày) hoặc hết hạn"
                + "</div></html>";
        JLabel lblGuide = new JLabel(guide);
        card.add(lblGuide, gbc);

        return card;
    }

    private void capNhatDanhGiaFefo() {
        try {
            LocalDate nsx = LocalDate.parse(txtNgaySX.getText().trim(), dtf);
            LocalDate hsd = LocalDate.parse(txtHanSD.getText().trim(), dtf);
            LocalDate now = LocalDate.now();

            // Nếu HSD trước hoặc trùng NSX -> Báo lỗi logic ngay trên Badge
            if (!hsd.isAfter(nsx)) {
                lblFefoBadge.setText("LỖI: HSD PHẢI SAU NGÀY SX");
                lblFefoBadge.setBackground(ThemeColors.DANGER_BG);
                lblFefoBadge.setForeground(ThemeColors.DANGER_TEXT);
                return;
            }

            long days = ChronoUnit.DAYS.between(now, hsd);

            if (days < 0) {
                lblFefoBadge.setText("ĐÃ HẾT HẠN SỬ DỤNG");
                lblFefoBadge.setBackground(ThemeColors.DANGER_BG);
                lblFefoBadge.setForeground(ThemeColors.DANGER_TEXT);
            } else if (days == 0) {
                lblFefoBadge.setText("CẬN DATE NGUY CẤP (Hết hạn hôm nay) - CẦN THANH LÝ");
                lblFefoBadge.setBackground(ThemeColors.DANGER_BG);
                lblFefoBadge.setForeground(ThemeColors.DANGER_TEXT);
            } else if (days <= 30) {
                lblFefoBadge.setText("CẬN DATE NGUY CẤP (" + days + " ngày) - CẦN THANH LÝ");
                lblFefoBadge.setBackground(ThemeColors.DANGER_BG);
                lblFefoBadge.setForeground(ThemeColors.DANGER_TEXT);
            } else if (days <= 90) {
                lblFefoBadge.setText("CẬN DATE (" + (days / 30) + " tháng) - ƯU TIÊN XUẤT SỚM");
                lblFefoBadge.setBackground(ThemeColors.WARNING_BG);
                lblFefoBadge.setForeground(ThemeColors.WARNING_TEXT);
            } else {
                lblFefoBadge.setText("HẠN DÙNG AN TOÀN (" + (days / 30) + " tháng)");
                lblFefoBadge.setBackground(ThemeColors.SUCCESS_BG);
                lblFefoBadge.setForeground(ThemeColors.SUCCESS_TEXT);
            }
        } catch (Exception e) {
            lblFefoBadge.setText("Định dạng ngày: dd/MM/yyyy");
            lblFefoBadge.setBackground(ThemeColors.PRIMARY_TINT);
            lblFefoBadge.setForeground(ThemeColors.TEXT_MUTED);
        }
    }

    private void xuLyLuuKho() {
        String ten = txtTenSP.getText().trim();
        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên sản phẩm!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            txtTenSP.requestFocus();
            return;
        }

        try {
            long giaNhap = Long.parseLong(txtGiaNhap.getText().replace(",", "").replace(".", "").trim());
            long giaBan = Long.parseLong(txtGiaBan.getText().replace(",", "").replace(".", "").trim());
            int sl = (int) spnSoLuongNhap.getValue();

            if (giaNhap < 0 || giaBan < 0 || sl <= 0) {
                throw new IllegalArgumentException("Giá nhập, giá bán không được âm và số lượng phải lớn hơn 0");
            }

            String maSP = txtMaSP.getText().trim();
            String danhMuc = (String) cboDanhMuc.getSelectedItem();
            String ncc = (String) cboNhaCungCap.getSelectedItem();
            String dvt = (String) cboDvtCoSo.getSelectedItem();
            String soLo = txtSoLo.getText().trim();
            String nsx = txtNgaySX.getText().trim();
            String hsd = txtHanSD.getText().trim();

            if (danhMuc == null || ncc == null || dvt == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ Danh mục, Nhà cung cấp và Đơn vị tính cơ sở!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Kiểm tra logic HSD phải sau NSX
            LocalDate dNgaySX = LocalDate.parse(nsx, dtf);
            LocalDate dHanSD = LocalDate.parse(hsd, dtf);
            if (!dHanSD.isAfter(dNgaySX)) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi logic thời gian:\nHạn sử dụng (" + hsd + ") phải diễn ra SAU Ngày sản xuất (" + nsx + ")!",
                        "Lỗi ngày tháng", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Chặn nhập kho lô đã hết hạn sử dụng
            LocalDate today = LocalDate.now();
            if (dHanSD.isBefore(today)) {
                JOptionPane.showMessageDialog(this,
                        "Không thể nhập kho lô hàng đã hết hạn sử dụng (" + hsd + ")!",
                        "Lô hàng hết hạn", JOptionPane.ERROR_MESSAGE);
                return;
            }

            long daysToExpire = ChronoUnit.DAYS.between(today, dHanSD);
            if (daysToExpire <= 30) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Cảnh báo cận date: Lô hàng chỉ còn " + daysToExpire + " ngày sử dụng (HSD: " + hsd + ").\n"
                                + "Bạn có chắc chắn muốn nhập kho lô cận date này không?",
                        "Xác nhận nhập lô cận date", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }

            // Kiểm tra giá bán không được thấp hơn giá nhập (áp dụng cho sản phẩm mới hoặc cảnh báo)
            if (giaBan < giaNhap) {
                JOptionPane.showMessageDialog(this,
                        "Giá bán lẻ cơ sở không được nhỏ hơn giá nhập cơ sở!",
                        "Lỗi nghiệp vụ giá", JOptionPane.WARNING_MESSAGE);
                if (!isNhapLoSanPhamCoSan()) {
                    txtGiaBan.requestFocus();
                } else {
                    txtGiaNhap.requestFocus();
                }
                return;
            }

            // Kiểm tra trùng mã vạch trước khi lưu (chỉ khi tạo sản phẩm mới)
            String maVach = getMaVach();
            if (!isNhapLoSanPhamCoSan() && !maVach.isEmpty()) {
                String existingSpId = new bus.KhoLoHangBus().findMaSanPhamByMaVach(maVach);
                if (existingSpId != null && !existingSpId.equalsIgnoreCase(maSP)) {
                    JOptionPane.showMessageDialog(this,
                            "Mã vạch [" + maVach + "] đã được gán cho sản phẩm [" + existingSpId + "]!\n"
                                    + "Vui lòng bấm 'Tự sinh' hoặc nhập mã vạch khác.",
                            "Trùng mã vạch", JOptionPane.ERROR_MESSAGE);
                    txtMaVach.requestFocus();
                    return;
                }
            }

            String fefo = lblFefoBadge.getText();
            lastErrorMessage = null;

            boolean daLuu = listener != null
                    && listener.onNhapHang(maSP, ten, danhMuc, dvt, soLo, ncc, nsx, hsd,
                            giaNhap, giaBan, sl, fefo);
            if (!daLuu) {
                String errMsg = (lastErrorMessage != null && !lastErrorMessage.isBlank())
                        ? lastErrorMessage
                        : "Không thể lưu sản phẩm/lô hàng vào CSDL. Vui lòng kiểm tra kết nối và dữ liệu rồi thử lại.";
                JOptionPane.showMessageDialog(this, errMsg, "Nhập kho thất bại", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String extraReceiptInfo = "";
            if (chkXuatPhieuNhap != null && chkXuatPhieuNhap.isSelected()) {
                try {
                    File receipt = xuatPhieuNhapLoTxt(maSP, ten, dvt, soLo, ncc, nsx, hsd, giaNhap, sl, fefo);
                    extraReceiptInfo = "\n• Phiếu nhập lô: " + receipt.getAbsolutePath();
                } catch (Exception exReceipt) {
                    extraReceiptInfo = "\n• Cảnh báo xuất phiếu: " + exReceipt.getMessage();
                }
            }

            JOptionPane.showMessageDialog(this,
                    (isNhapLoSanPhamCoSan() ? "Nhập thêm lô hàng vào sản phẩm đã có thành công!\n" : "Nhập kho sản phẩm & lô hàng mới thành công!\n") +
                            "• Sản phẩm: " + ten + " [" + maSP + "]\n" +
                            "• Lô: " + soLo + " (" + sl + " " + dvt + ")\n" +
                            "• Trạng thái FEFO: " + fefo + extraReceiptInfo,
                    "Nhập hàng thành công", JOptionPane.INFORMATION_MESSAGE);

            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Đơn giá nhập và giá bán phải là số hợp lệ!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng ngày tháng (dd/MM/yyyy)!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File xuatPhieuNhapLoTxt(String maSP, String tenSP, String dvt, String soLo, String ncc,
                                      String nsx, String hsd, long giaNhap, int sl, String fefo) throws Exception {
        File dir = new File("export");
        if (!dir.exists()) dir.mkdirs();
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        File outFile = new File(dir, "PhieuNhapLo_" + soLo.replaceAll("[^A-Za-z0-9_-]", "_") + "_" + ts + ".txt");
        String nguoiLap = utils.UserSession.getFullName() != null ? utils.UserSession.getFullName() : "N/A";
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
            pw.println("======================================================================");
            pw.println("                     PHIẾU NHẬP LÔ HÀNG VÀO KHO                       ");
            pw.println("                   CỬA HÀNG THÚ CƯNG MIO PET SHOP                     ");
            pw.println("======================================================================");
            pw.println("Số lô hàng     : " + soLo);
            pw.println("Ngày giờ nhập  : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            pw.println("Nhân viên lập  : " + nguoiLap);
            pw.println("Nhà cung cấp   : " + ncc);
            pw.println("----------------------------------------------------------------------");
            pw.println("Mã sản phẩm    : " + maSP);
            pw.println("Tên sản phẩm   : " + tenSP);
            pw.println("Ngày sản xuất  : " + nsx + "    |    Hạn sử dụng: " + hsd);
            pw.println("Trạng thái FEFO: " + fefo);
            pw.println("Số lượng nhập  : " + sl + " " + dvt);
            pw.println("Đơn giá nhập   : " + df.format(giaNhap));
            pw.println("Thành tiền nhập: " + df.format(giaNhap * sl));
            pw.println("======================================================================");
        }
        return outFile;
    }

    // Bật Popup bảng lịch chọn ngày tháng trực quan chống gõ sai

    private void hienThiCalendarPopup(JComponent invoker, JTextField targetField, Runnable onDatePicked) {
        LocalDate initialDate;
        try {
            initialDate = LocalDate.parse(targetField.getText().trim(), dtf);
        } catch (Exception ex) {
            initialDate = LocalDate.now();
        }

        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(new CompoundBorder(
                new LineBorder(ThemeColors.BORDER_ACCENT, 1, true),
                new EmptyBorder(6, 6, 6, 6)
        ));
        popup.setBackground(Color.WHITE);

        final YearMonth[] currentYM = {YearMonth.from(initialDate)};
        final LocalDate currentDate = initialDate;

        JPanel pnlCalendar = new JPanel(new BorderLayout(0, 6));
        pnlCalendar.setBackground(Color.WHITE);
        pnlCalendar.setPreferredSize(new Dimension(270, 240));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");
        JLabel lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMonthYear.setForeground(ThemeColors.PRIMARY_ACTIVE);

        btnPrev.setPreferredSize(new Dimension(36, 26));
        btnNext.setPreferredSize(new Dimension(36, 26));
        btnPrev.setFocusPainted(false);
        btnNext.setFocusPainted(false);

        pnlHeader.add(btnPrev, BorderLayout.WEST);
        pnlHeader.add(lblMonthYear, BorderLayout.CENTER);
        pnlHeader.add(btnNext, BorderLayout.EAST);
        pnlCalendar.add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlDaysGrid = new JPanel(new GridLayout(7, 7, 2, 2));
        pnlDaysGrid.setOpaque(false);
        pnlCalendar.add(pnlDaysGrid, BorderLayout.CENTER);

        Runnable renderGrid = () -> {
            pnlDaysGrid.removeAll();
            lblMonthYear.setText("Tháng " + currentYM[0].getMonthValue() + " / " + currentYM[0].getYear());

            String[] dowNames = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
            for (String dow : dowNames) {
                JLabel l = new JLabel(dow, SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setForeground(ThemeColors.TEXT_MUTED);
                pnlDaysGrid.add(l);
            }

            LocalDate firstDay = currentYM[0].atDay(1);
            int startCol = firstDay.getDayOfWeek().getValue() - 1;
            int daysInMonth = currentYM[0].lengthOfMonth();

            for (int i = 0; i < startCol; i++) {
                pnlDaysGrid.add(new JLabel(""));
            }

            for (int d = 1; d <= daysInMonth; d++) {
                int dayNum = d;
                LocalDate thisDate = currentYM[0].atDay(dayNum);
                JButton btnDay = new JButton(String.valueOf(dayNum));
                btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                btnDay.setMargin(new Insets(1, 1, 1, 1));
                btnDay.setFocusPainted(false);
                btnDay.setCursor(new Cursor(Cursor.HAND_CURSOR));

                if (thisDate.equals(currentDate)) {
                    btnDay.setBackground(ThemeColors.PRIMARY);
                    btnDay.setForeground(Color.WHITE);
                    btnDay.setFont(new Font("Segoe UI", Font.BOLD, 11));
                } else if (thisDate.equals(LocalDate.now())) {
                    btnDay.setBackground(ThemeColors.PRIMARY_TINT);
                    btnDay.setForeground(ThemeColors.PRIMARY_ACTIVE);
                } else {
                    btnDay.setBackground(Color.WHITE);
                    btnDay.setForeground(ThemeColors.TEXT_PRIMARY);
                }

                btnDay.addActionListener(ev -> {
                    targetField.setText(thisDate.format(dtf));
                    popup.setVisible(false);
                    if (onDatePicked != null) {
                        onDatePicked.run();
                    }
                });
                pnlDaysGrid.add(btnDay);
            }

            int filled = startCol + daysInMonth;
            while (filled < 42) {
                pnlDaysGrid.add(new JLabel(""));
                filled++;
            }

            pnlDaysGrid.revalidate();
            pnlDaysGrid.repaint();
        };

        btnPrev.addActionListener(ev -> {
            currentYM[0] = currentYM[0].minusMonths(1);
            renderGrid.run();
        });

        btnNext.addActionListener(ev -> {
            currentYM[0] = currentYM[0].plusMonths(1);
            renderGrid.run();
        });

        renderGrid.run();
        popup.add(pnlCalendar);
        popup.show(invoker, 0, invoker.getHeight() + 2);
    }

    // ==================== MÃ VẠCH NỘI BỘ EAN-8 (D K SSSSS C) & XUẤT TEM PNG ====================

    private void tuSinhMaVachTheoForm() {
        if (txtMaVach == null || txtMaSP == null) return;
        int d = laySoDanhMucHienTai();
        int k = (cboKhuVuc != null && cboKhuVuc.getSelectedIndex() >= 0) ? (cboKhuVuc.getSelectedIndex() + 1) : 1;
        String maSpNum = txtMaSP.getText().replaceAll("[^0-9]", "");
        int stt = 1;
        if (!maSpNum.isEmpty()) {
            try {
                stt = Math.max(1, Integer.parseInt(maSpNum));
            } catch (NumberFormatException ignored) {
                stt = 1;
            }
        }
        String candidate = sinhMaVachEan8(d, k, stt);
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        int step = 0;
        while (step < 50 && khoBus.kiemTraMaVachTonTai(candidate)) {
            step++;
            candidate = sinhMaVachEan8(d, k, stt + step + 100000);
        }
        txtMaVach.setText(candidate);
    }

    private int laySoDanhMucHienTai() {
        int idx = (cboDanhMuc != null) ? cboDanhMuc.getSelectedIndex() : 0;
        if (idx >= 0 && idx < danhMucMaList.size()) {
            String digits = danhMucMaList.get(idx).replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                try {
                    int val = Integer.parseInt(digits);
                    if (val >= 1 && val <= 9) return val;
                } catch (NumberFormatException ignored) { }
            }
        }
        return Math.max(1, Math.min(9, idx + 1));
    }

    private void moXemTemTuForm() {
        String mv = getMaVach();
        if (mv.isEmpty()) {
            tuSinhMaVachTheoForm();
            mv = getMaVach();
        }
        String ten = (txtTenSP != null && !txtTenSP.getText().trim().isEmpty())
                ? txtTenSP.getText().trim()
                : (txtMaSP != null ? txtMaSP.getText().trim() : "Sản phẩm mới");
        long gia = 0L;
        try {
            if (txtGiaBan != null) {
                gia = Long.parseLong(txtGiaBan.getText().replace(",", "").replace(".", "").trim());
            }
        } catch (NumberFormatException ignored) { }
        hienThiDialogTemBarcode(this, mv, ten, gia);
    }

    static int tinhCheckDigitEan8(String sevenDigits) {
        if (sevenDigits == null || !sevenDigits.matches("\\d{7}")) {
            throw new IllegalArgumentException("EAN-8 yêu cầu đúng 7 chữ số đầu.");
        }
        int sum = 0;
        for (int i = 0; i < 7; i++) {
            int digit = sevenDigits.charAt(i) - '0';
            sum += (i % 2 == 0) ? (digit * 3) : digit;
        }
        return (10 - (sum % 10)) % 10;
    }

    static boolean laMaEan8HopLe(String code) {
        if (code == null || !code.matches("\\d{8}")) {
            return false;
        }
        int expected = tinhCheckDigitEan8(code.substring(0, 7));
        return (code.charAt(7) - '0') == expected;
    }

    static String sinhMaVachEan8(int danhMucDigit, int khuVucDigit, int soThuTu) {
        int d = Math.max(1, Math.min(9, danhMucDigit));
        int k = Math.max(1, Math.min(9, khuVucDigit));
        int s = Math.max(1, soThuTu);
        if (s <= 99999) {
            String seven = String.format("%d%d%05d", d, k, s);
            return seven + tinhCheckDigitEan8(seven);
        }
        // Vượt ngưỡng 99.999 của EAN-8: nâng cấp sang EAN-13 nội bộ (29 + D + K + 8 chữ số + check digit)
        String twelve = String.format("29%d%d%08d", d, k, s % 100_000_000);
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = twelve.charAt(i) - '0';
            sum += (i % 2 == 0) ? digit : (digit * 3);
        }
        int check = (10 - (sum % 10)) % 10;
        return twelve + check;
    }

    private static final String[] EAN8_L_CODES = {
            "0001101", "0011001", "0010011", "0111101", "0100011",
            "0110001", "0101111", "0111011", "0110111", "0001011"
    };
    private static final String[] EAN8_R_CODES = {
            "1110010", "1100110", "1101100", "1000010", "1011100",
            "1001110", "1010000", "1000100", "1001000", "1110100"
    };

    private static String encodeEan8Bits(String ean8) {
        StringBuilder sb = new StringBuilder(67);
        sb.append("101");
        for (int i = 0; i < 4; i++) {
            sb.append(EAN8_L_CODES[ean8.charAt(i) - '0']);
        }
        sb.append("01010");
        for (int i = 4; i < 8; i++) {
            sb.append(EAN8_R_CODES[ean8.charAt(i) - '0']);
        }
        sb.append("101");
        return sb.toString();
    }

    private static final Map<Character, String> CODE39_MAP = new HashMap<>();
    static {
        CODE39_MAP.put('0', "nnnwwnwnn"); CODE39_MAP.put('1', "wnnwnnnnw");
        CODE39_MAP.put('2', "nnwwnnnnw"); CODE39_MAP.put('3', "wnwwnnnnn");
        CODE39_MAP.put('4', "nnnwwnnnw"); CODE39_MAP.put('5', "wnnwwnnnn");
        CODE39_MAP.put('6', "nnwwwnnnn"); CODE39_MAP.put('7', "nnnwnnwnw");
        CODE39_MAP.put('8', "wnnwnnwnn"); CODE39_MAP.put('9', "nnwwnnwnn");
        CODE39_MAP.put('A', "wnnnnwnnw"); CODE39_MAP.put('B', "nnwnnwnnw");
        CODE39_MAP.put('C', "wnwnnwnnn"); CODE39_MAP.put('D', "nnnnwwnnw");
        CODE39_MAP.put('E', "wnnnwwnnn"); CODE39_MAP.put('F', "nnwnwwnnn");
        CODE39_MAP.put('G', "nnnnnwwnw"); CODE39_MAP.put('H', "wnnnnwwnn");
        CODE39_MAP.put('I', "nnwnnwwnn"); CODE39_MAP.put('J', "nnnnwwwnn");
        CODE39_MAP.put('K', "wnnnnnnww"); CODE39_MAP.put('L', "nnwnnnnww");
        CODE39_MAP.put('M', "wnwnnnnwn"); CODE39_MAP.put('N', "nnnnwnnww");
        CODE39_MAP.put('O', "wnnnwnnwn"); CODE39_MAP.put('P', "nnwnwnnwn");
        CODE39_MAP.put('Q', "nnnnnnwww"); CODE39_MAP.put('R', "wnnnnnwwn");
        CODE39_MAP.put('S', "nnwnnnwwn"); CODE39_MAP.put('T', "nnnnwnwwn");
        CODE39_MAP.put('U', "wwnnnnnnw"); CODE39_MAP.put('V', "nwwnnnnnw");
        CODE39_MAP.put('W', "wwwnnnnnn"); CODE39_MAP.put('X', "nwnnwnnnw");
        CODE39_MAP.put('Y', "wwnnwnnnn"); CODE39_MAP.put('Z', "nwwnwnnnn");
        CODE39_MAP.put('-', "nwnnnnwnw"); CODE39_MAP.put('.', "wwnnnnwnn");
        CODE39_MAP.put(' ', "nwwnnnwnn"); CODE39_MAP.put('*', "nwnnwnwnn");
    }

    private static String encodeCode39Bits(String raw) {
        String upper = "*" + raw.toUpperCase().replaceAll("[^0-9A-Z\\-. ]", "") + "*";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < upper.length(); i++) {
            String pat = CODE39_MAP.get(upper.charAt(i));
            if (pat == null) continue;
            for (int j = 0; j < pat.length(); j++) {
                boolean isBar = (j % 2 == 0);
                int units = (pat.charAt(j) == 'w') ? 3 : 1;
                for (int u = 0; u < units; u++) {
                    sb.append(isBar ? '1' : '0');
                }
            }
            if (i < upper.length() - 1) sb.append('0');
        }
        return sb.toString();
    }

    static BufferedImage veTemBarcode(String maVach, String tenSanPham, long giaBan) {
        if (maVach == null || maVach.trim().isEmpty()) {
            return null;
        }
        String code = maVach.trim();
        boolean isEan8 = laMaEan8HopLe(code);
        String bits = isEan8 ? encodeEan8Bits(code) : encodeCode39Bits(code);
        int moduleW = isEan8 ? 4 : 2;
        int quietModules = isEan8 ? 10 : 12;
        int barsW = bits.length() * moduleW;
        int imgW = Math.max(360, barsW + quietModules * 2 * moduleW);
        int imgH = 200;

        BufferedImage img = new BufferedImage(imgW, imgH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, imgW, imgH);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Tiêu đề tên sản phẩm + giá bán
        String title = (tenSanPham != null && !tenSanPham.trim().isEmpty()) ? tenSanPham.trim() : "Sản phẩm Pet Shop";
        if (title.length() > 38) title = title.substring(0, 35) + "...";
        g2.setColor(new Color(0x0F, 0x17, 0x2A));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fmTitle = g2.getFontMetrics();
        g2.drawString(title, Math.max(12, (imgW - fmTitle.stringWidth(title)) / 2), 26);

        if (giaBan > 0) {
            String priceStr = new DecimalFormat("#,### đ").format(giaBan);
            g2.setColor(new Color(0xDC, 0x26, 0x26));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fmPrice = g2.getFontMetrics();
            g2.drawString(priceStr, (imgW - fmPrice.stringWidth(priceStr)) / 2, 46);
        }

        // Vẽ các thanh mã vạch đen tuyệt đối trên nền trắng
        int startX = (imgW - barsW) / 2;
        int barTop = 58;
        int barHeight = 96;
        g2.setColor(Color.BLACK);
        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '1') {
                int h = barHeight;
                if (isEan8 && (i < 3 || (i >= 31 && i < 36) || i >= 64)) {
                    h = barHeight + 10; // Guard bars chuẩn EAN-8
                }
                g2.fillRect(startX + i * moduleW, barTop, moduleW, h);
            }
        }

        // Chuỗi số dễ đọc bên dưới
        String humanText = isEan8 ? (code.substring(0, 4) + "  " + code.substring(4)) : code;
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Consolas", Font.BOLD, 16));
        FontMetrics fmCode = g2.getFontMetrics();
        g2.drawString(humanText, (imgW - fmCode.stringWidth(humanText)) / 2, barTop + barHeight + 26);

        g2.setColor(new Color(0x64, 0x74, 0x8B));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        String stdLabel = isEan8 ? "Chuẩn nội bộ EAN-8 (DKSSSSSC)" : "Chuẩn Code 39";
        FontMetrics fmStd = g2.getFontMetrics();
        g2.drawString(stdLabel, (imgW - fmStd.stringWidth(stdLabel)) / 2, imgH - 8);

        g2.dispose();
        return img;
    }

    static void hienThiDialogTemBarcode(Component parent, String maVach, String tenSP, long giaBan) {
        BufferedImage img = veTemBarcode(maVach, tenSP, giaBan);
        if (img == null) {
            JOptionPane.showMessageDialog(parent, "Sản phẩm chưa có mã vạch hợp lệ!", "Chưa có mã vạch", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Window win = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(win, "TEM MÃ VẠCH - " + maVach, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.getContentPane().setBackground(Color.WHITE);

        JLabel lblImg = new JLabel(new ImageIcon(img));
        lblImg.setBorder(new EmptyBorder(12, 16, 4, 16));
        dlg.add(lblImg, BorderLayout.CENTER);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        pnlBtns.setBackground(new Color(0xF8, 0xFA, 0xFC));
        JButton btnLuuPng = ThemeColors.createPrimaryButton("Lưu ảnh PNG...", null);
        btnLuuPng.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("tem_" + maVach.replaceAll("[^A-Za-z0-9_-]", "") + ".png"));
            fc.setFileFilter(new FileNameExtensionFilter("PNG Image (*.png)", "png"));
            if (fc.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                if (!f.getName().toLowerCase().endsWith(".png")) {
                    f = new File(f.getAbsolutePath() + ".png");
                }
                try {
                    ImageIO.write(img, "png", f);
                    JOptionPane.showMessageDialog(dlg, "Đã lưu tem mã vạch:\n" + f.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, "Không lưu được ảnh: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JButton btnDong = ThemeColors.createSecondaryButton("Đóng", null);
        btnDong.addActionListener(e -> dlg.dispose());
        pnlBtns.add(btnLuuPng);
        pnlBtns.add(btnDong);
        dlg.add(pnlBtns, BorderLayout.SOUTH);

        dlg.pack();
        dlg.setLocationRelativeTo(win);
        dlg.setVisible(true);
    }
}
