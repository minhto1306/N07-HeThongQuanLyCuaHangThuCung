package gui;

import bus.ThuCungBus;
import entity.*;
import utils.IconHelper;
import utils.ThemeColors;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hộp thoại tiếp nhận đặt lịch hẹn chăm sóc thú cưng mới (SaaS Balanced 2-Column Layout).
 * Thiết kế giao diện hiện đại với Time Slot Badges, Mini Calendar date picker,
 * tự động tính size thú cưng và loại trừ tuyệt đối các dịch vụ y tế/bác sĩ.
 */
public class DatLichHenDialog extends JDialog {

    private final ThuCungBus controller;
    private final Runnable onSuccessCallback;

    // Cột Trái: Thông tin khách & thú cưng
    private JTextField txtKhachHang;
    private JTextField txtSdt;
    private JTextField txtTenThuCung;
    private JComboBox<String> cboGiongLoai;
    private JSpinner spnCanNang;
    private JLabel lblSizeBadge;
    private JRadioButton radDuc;
    private JRadioButton radCai;
    private JTextArea txtGhiChuThuCung;

    // Cột Phải: Dịch vụ, KTV & Thời gian
    private JComboBox<String> cboDichVu;
    private JComboBox<String> cboKtv;
    private LocalDate selectedDate = LocalDate.now();
    private JLabel lblNgayHienTai;
    private String selectedTimeSlot = "09:30";

    // Time Slot Badges Map
    private final Map<String, JButton> slotButtons = new HashMap<>();
    private final String[] morningSlots = {"08:30", "09:30", "10:30", "11:00"};
    private final String[] afternoonSlots = {"13:30", "14:30", "15:30", "16:30", "17:30", "18:30"};

    private JCheckBox chkCaoVoi;
    private JCheckBox chkXitDuong;

    private boolean isConfirmed = false;

    public DatLichHenDialog(Frame parent, ThuCungBus controller, Runnable onSuccessCallback) {
        super(parent, "TIẾP NHẬN LỊCH HẸN DỊCH VỤ SPA & GROOMING", true);
        this.controller = controller;
        this.onSuccessCallback = onSuccessCallback;

        Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int w = Math.min(840, Math.max(600, maxBounds.width - 24));
        int h = Math.min(650, Math.max(460, maxBounds.height - 24));
        setSize(w, h);
        setLocationRelativeTo(parent);
        setResizable(true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(ThemeColors.SURFACE);

        initUI();
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        capNhatSlotAvailability();
    }

    private void initUI() {
        // 1. Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(ThemeColors.PRIMARY_TINT);
        pnlHeader.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeColors.BORDER_LIGHT),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel lblTitle = new JLabel("TIẾP NHẬN ĐẶT LỊCH HẸN CHĂM SÓC THÚ CƯNG", IconHelper.getPrimaryIcon(IconHelper.CALENDAR, 22), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblSub = new JLabel("Hệ thống đặt hẹn Spa & Grooming thuần túy • Phân công Kỹ thuật viên & Chọn khung giờ trực quan");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.TEXT_MUTED);

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSub, BorderLayout.SOUTH);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Body: Balanced 2 Columns
        JPanel pnlBody = new JPanel(new GridLayout(1, 2, 16, 0));
        pnlBody.setBackground(ThemeColors.BACKGROUND);
        pnlBody.setBorder(new EmptyBorder(14, 16, 14, 16));

        pnlBody.add(taoCotTraiKhachHangVaThuCung());
        pnlBody.add(taoCotPhaiDichVuVaKhungGio());

        JScrollPane scrBody = new JScrollPane(pnlBody);
        scrBody.setBorder(BorderFactory.createEmptyBorder());
        scrBody.getVerticalScrollBar().setUnitIncrement(16);
        add(scrBody, BorderLayout.CENTER);

        // 3. Footer
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(ThemeColors.SURFACE);
        pnlFooter.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER),
                new EmptyBorder(10, 20, 10, 20)
        ));

        JLabel lblSummary = new JLabel("<html><span style='color:#64748B;'>Trạng thái mặc định:</span> <b style='color:#F59E0B;'>Chờ tiếp nhận</b> &nbsp;|&nbsp; <span style='color:#64748B;'>Thời lượng:</span> <b>45 - 90 phút</b></html>");
        lblSummary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pnlFooter.add(lblSummary, BorderLayout.WEST);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlButtons.setOpaque(false);

        JButton btnHuy = ThemeColors.createSecondaryButton("Hủy bỏ", null);
        JButton btnXacNhan = ThemeColors.createPrimaryButton("Xác nhận Đặt lịch", IconHelper.getIcon(IconHelper.CHECK, 14, Color.WHITE));

        btnHuy.addActionListener(e -> dispose());
        btnXacNhan.addActionListener(e -> xuLyLuuLichHen());

        pnlButtons.add(btnHuy);
        pnlButtons.add(btnXacNhan);
        pnlFooter.add(pnlButtons, BorderLayout.EAST);

        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JPanel taoCotTraiKhachHangVaThuCung() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(ThemeColors.SURFACE);
        card.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        // Title
        JLabel lblSec = new JLabel("THÔNG TIN KHÁCH & BÉ CƯNG", IconHelper.getPrimaryIcon(IconHelper.USER, 16), SwingConstants.LEFT);
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSec.setForeground(ThemeColors.TEXT_PRIMARY);
        card.add(lblSec, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);

        // Họ tên khách
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        form.add(new JLabel("Họ tên khách:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtKhachHang = new JTextField();
        txtKhachHang.setBorder(ThemeColors.createInputBorder());
        txtKhachHang.setPreferredSize(new Dimension(0, 30));
        form.add(txtKhachHang, gbc);

        // SĐT & Nút Tra cứu nhanh
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Số điện thoại:"), gbc);
        gbc.gridx = 1;
        JPanel pnlSdt = new JPanel(new BorderLayout(4, 0));
        pnlSdt.setOpaque(false);
        txtSdt = new JTextField();
        txtSdt.setBorder(ThemeColors.createInputBorder());
        txtSdt.setPreferredSize(new Dimension(0, 30));
        JButton btnTraCuu = ThemeColors.createSecondaryButton("Gợi ý", IconHelper.getIcon(IconHelper.SEARCH, 12, ThemeColors.TEXT_SECONDARY));
        btnTraCuu.setPreferredSize(new Dimension(75, 30));
        btnTraCuu.addActionListener(e -> traCuuKhachHangNhanh());
        pnlSdt.add(txtSdt, BorderLayout.CENTER);
        pnlSdt.add(btnTraCuu, BorderLayout.EAST);
        form.add(pnlSdt, gbc);

        // Tên thú cưng
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Tên bé cưng:"), gbc);
        gbc.gridx = 1;
        txtTenThuCung = new JTextField("Miu Miu");
        txtTenThuCung.setBorder(ThemeColors.createInputBorder());
        txtTenThuCung.setPreferredSize(new Dimension(0, 30));
        form.add(txtTenThuCung, gbc);

        // Giống loài
        gbc.gridx = 0; gbc.gridy = 3;
        form.add(new JLabel("Giống loài:"), gbc);
        gbc.gridx = 1;
        cboGiongLoai = new JComboBox<>(new String[]{
                "Mèo Anh Lông Ngắn", "Mèo Ba Tư", "Mèo Xiêm",
                "Chó Poodle", "Chó Corgi", "Chó Pomeranian", "Chó Golden Retriever", "Khác"
        });
        cboGiongLoai.setPreferredSize(new Dimension(0, 30));
        form.add(cboGiongLoai, gbc);

        // Cân nặng & Badge Size
        gbc.gridx = 0; gbc.gridy = 4;
        form.add(new JLabel("Cân nặng (kg):"), gbc);
        gbc.gridx = 1;
        JPanel pnlWeight = new JPanel(new BorderLayout(8, 0));
        pnlWeight.setOpaque(false);
        spnCanNang = new JSpinner(new SpinnerNumberModel(4.2, 0.5, 60.0, 0.5));
        spnCanNang.setPreferredSize(new Dimension(90, 30));
        spnCanNang.addChangeListener(e -> capNhatSizeBadge());

        lblSizeBadge = new JLabel("Size Nhỏ (< 5kg)", SwingConstants.CENTER);
        lblSizeBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSizeBadge.setOpaque(true);
        lblSizeBadge.setBackground(new Color(0xE0, 0xF2, 0xFE));
        lblSizeBadge.setForeground(new Color(0x02, 0x84, 0xC7));
        lblSizeBadge.setBorder(new EmptyBorder(4, 8, 4, 8));

        pnlWeight.add(spnCanNang, BorderLayout.WEST);
        pnlWeight.add(lblSizeBadge, BorderLayout.CENTER);
        form.add(pnlWeight, gbc);

        // Giới tính
        gbc.gridx = 0; gbc.gridy = 5;
        form.add(new JLabel("Giới tính:"), gbc);
        gbc.gridx = 1;
        JPanel pnlGender = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlGender.setOpaque(false);
        radDuc = new JRadioButton("Đực", true);
        radCai = new JRadioButton("Cái");
        radDuc.setOpaque(false);
        radCai.setOpaque(false);
        ButtonGroup bgGender = new ButtonGroup();
        bgGender.add(radDuc);
        bgGender.add(radCai);
        pnlGender.add(radDuc);
        pnlGender.add(radCai);
        form.add(pnlGender, gbc);

        // Ghi chú thú cưng
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Ghi chú bé:"), gbc);
        gbc.gridx = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        txtGhiChuThuCung = new JTextArea("Bé ngoan, sấy khô kỹ vùng tai", 4, 15);
        txtGhiChuThuCung.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtGhiChuThuCung.setLineWrap(true);
        txtGhiChuThuCung.setWrapStyleWord(true);
        txtGhiChuThuCung.setBorder(ThemeColors.createInputBorder());
        JScrollPane scrGhiChu = new JScrollPane(txtGhiChuThuCung);
        scrGhiChu.setPreferredSize(new Dimension(0, 80));
        form.add(scrGhiChu, gbc);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel taoCotPhaiDichVuVaKhungGio() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(ThemeColors.SURFACE);
        card.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        // Title
        JLabel lblSec = new JLabel("DỊCH VỤ, KTV & KHUNG GIỜ HẸN", IconHelper.getPrimaryIcon(IconHelper.SPARKLES, 16), SwingConstants.LEFT);
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSec.setForeground(ThemeColors.TEXT_PRIMARY);
        card.add(lblSec, BorderLayout.NORTH);

        JPanel pnlContent = new JPanel();
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));
        pnlContent.setOpaque(false);

        // 1. Dịch vụ Spa & Grooming thuần túy
        pnlContent.add(new JLabel("Gói Dịch vụ Chăm sóc:"));
        pnlContent.add(Box.createVerticalStrut(3));
        cboDichVu = new JComboBox<>();
        try {
            List<DichVu> dsDv = new dao.DichVuDAO().getAllDichVu();
            if (dsDv != null) {
                for (DichVu dv : dsDv) {
                    long gia = dv.getGiaDichVu() != null ? dv.getGiaDichVu().longValue() : 0L;
                    int phut = dv.getThoiLuongPhut() > 0 ? dv.getThoiLuongPhut() : 45;
                    cboDichVu.addItem(dv.getMaDichVu() + " - " + dv.getTenDichVu() + " (" + String.format("%,d", gia) + " đ - " + phut + "p)");
                }
            }
        } catch (Exception ignored) {}
        if (cboDichVu.getItemCount() == 0) {
            cboDichVu.addItem("DV001 - Tắm sấy vệ sinh toàn diện (150,000 đ - 45p)");
            cboDichVu.addItem("DV002 - Cắt tỉa tạo kiểu lông nghệ thuật (250,000 đ - 60p)");
            cboDichVu.addItem("DV003 - Nhuộm lông thẩm mỹ 4 chân/tai (350,000 đ - 90p)");
            cboDichVu.addItem("DV004 - Combo Spa VIP (Tắm dưỡng + Cắt tỉa + Đắp mặt nạ) (400,000 đ - 100p)");
            cboDichVu.addItem("DV005 - Khám sức khỏe tổng quát thú cưng (120,000 đ - 30p)");
            cboDichVu.addItem("DV006 - Tiêm ngừa Vaccine 7 bệnh phòng dại (280,000 đ - 20p)");
            cboDichVu.addItem("DV008 - Spa Thư Giãn Hương Thảo Mộc (180,000 đ - 50p)");
        }
        cboDichVu.setPreferredSize(new Dimension(360, 30));
        cboDichVu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        cboDichVu.addActionListener(e -> {
            String sel = cboDichVu.getSelectedItem() != null ? cboDichVu.getSelectedItem().toString() : "";
            if (sel.contains("Khách sạn") || sel.contains("Pet Hotel")) {
                JOptionPane.showMessageDialog(this,
                        "Dịch vụ lưu trú Pet Hotel vui lòng thực hiện Check-in tại tab 'Pet Hotel'!",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                if (cboDichVu.getItemCount() > 0) cboDichVu.setSelectedIndex(0);
            }
            capNhatSlotAvailability();
        });
        pnlContent.add(cboDichVu);

        // 2. Kỹ thuật viên (NVCS)
        pnlContent.add(Box.createVerticalStrut(8));
        pnlContent.add(new JLabel("Kỹ thuật viên chăm sóc (NVCS):"));
        pnlContent.add(Box.createVerticalStrut(3));
        cboKtv = new JComboBox<>();
        try {
            List<NhanVien> dsKtv = new bus.NhanVienBus().layDanhSachKtvHoatDong();
            if (dsKtv != null) {
                for (NhanVien nv : dsKtv) {
                    cboKtv.addItem(nv.getMaNhanVien() + " - " + nv.getHoTen() + " (" + nv.getChucVu() + ")");
                }
            }
        } catch (Exception ignored) {}
        if (cboKtv.getItemCount() == 0) {
            cboKtv.addItem("NV008 - Lâm Gia Bảo (Kỹ thuật viên Spa)");
            cboKtv.addItem("NV009 - Phạm Thị Minh Thư (Kỹ thuật viên Grooming)");
        }
        cboKtv.addItem("Chờ phân công ca trực sau");
        cboKtv.setPreferredSize(new Dimension(360, 30));
        cboKtv.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        cboKtv.addActionListener(e -> capNhatSlotAvailability());
        pnlContent.add(cboKtv);

        // 3. Mini Calendar Picker
        pnlContent.add(Box.createVerticalStrut(10));
        JPanel pnlDateHeader = new JPanel(new BorderLayout());
        pnlDateHeader.setOpaque(false);
        pnlDateHeader.add(new JLabel("Ngày hẹn:"), BorderLayout.WEST);

        lblNgayHienTai = new JLabel(formatDateDisplay(selectedDate));
        lblNgayHienTai.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNgayHienTai.setForeground(ThemeColors.PRIMARY);
        pnlDateHeader.add(lblNgayHienTai, BorderLayout.EAST);
        pnlContent.add(pnlDateHeader);

        pnlContent.add(Box.createVerticalStrut(4));
        JPanel pnlQuickDates = new JPanel(new GridLayout(1, 3, 6, 0));
        pnlQuickDates.setOpaque(false);
        pnlQuickDates.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JButton btnHomNay = taoDateChipButton("Hôm nay", 0, true);
        JButton btnNgayMai = taoDateChipButton("Ngày mai", 1, false);
        JButton btnNgayKia = taoDateChipButton("Ngày kia", 2, false);

        pnlQuickDates.add(btnHomNay);
        pnlQuickDates.add(btnNgayMai);
        pnlQuickDates.add(btnNgayKia);
        pnlContent.add(pnlQuickDates);

        // 4. Interactive Time Slot Badges
        pnlContent.add(Box.createVerticalStrut(10));
        pnlContent.add(new JLabel("Khung giờ Sáng (08:30 - 11:30):"));
        pnlContent.add(Box.createVerticalStrut(3));
        JPanel pnlMorningSlots = new JPanel(new GridLayout(1, 4, 6, 0));
        pnlMorningSlots.setOpaque(false);
        pnlMorningSlots.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        for (String slot : morningSlots) {
            JButton btn = taoTimeSlotButton(slot);
            slotButtons.put(slot, btn);
            pnlMorningSlots.add(btn);
        }
        pnlContent.add(pnlMorningSlots);

        pnlContent.add(Box.createVerticalStrut(8));
        pnlContent.add(new JLabel("Khung giờ Chiều & Tối (13:30 - 19:00):"));
        pnlContent.add(Box.createVerticalStrut(3));
        JPanel pnlAfternoonSlots = new JPanel(new GridLayout(2, 3, 6, 6));
        pnlAfternoonSlots.setOpaque(false);
        pnlAfternoonSlots.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        for (String slot : afternoonSlots) {
            JButton btn = taoTimeSlotButton(slot);
            slotButtons.put(slot, btn);
            pnlAfternoonSlots.add(btn);
        }
        pnlContent.add(pnlAfternoonSlots);

        // 5. Tùy chọn cộng thêm (Add-ons)
        pnlContent.add(Box.createVerticalStrut(10));
        JPanel pnlAddons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlAddons.setOpaque(false);
        chkCaoVoi = new JCheckBox("+ Cạo vôi răng nhẹ (+50k)");
        chkCaoVoi.setOpaque(false);
        chkXitDuong = new JCheckBox("+ Xịt dưỡng hương đào (+30k)");
        chkXitDuong.setOpaque(false);
        pnlAddons.add(chkCaoVoi);
        pnlAddons.add(chkXitDuong);
        pnlContent.add(pnlAddons);

        card.add(pnlContent, BorderLayout.CENTER);
        return card;
    }

    private JButton taoDateChipButton(String text, int dayOffset, boolean defaultActive) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (defaultActive) {
            btn.setBackground(ThemeColors.PRIMARY_SOFT);
            btn.setForeground(ThemeColors.PRIMARY_ACTIVE);
            btn.setBorder(new LineBorder(ThemeColors.PRIMARY, 1, true));
        } else {
            btn.setBackground(ThemeColors.SURFACE);
            btn.setForeground(ThemeColors.TEXT_SECONDARY);
            btn.setBorder(new LineBorder(ThemeColors.BORDER, 1, true));
        }

        btn.addActionListener(e -> {
            selectedDate = LocalDate.now().plusDays(dayOffset);
            lblNgayHienTai.setText(formatDateDisplay(selectedDate));

            // Reset visual of date chips
            Container parent = btn.getParent();
            if (parent != null) {
                for (Component comp : parent.getComponents()) {
                    if (comp instanceof JButton) {
                        comp.setBackground(ThemeColors.SURFACE);
                        comp.setForeground(ThemeColors.TEXT_SECONDARY);
                        ((JButton) comp).setBorder(new LineBorder(ThemeColors.BORDER, 1, true));
                    }
                }
            }
            btn.setBackground(ThemeColors.PRIMARY_SOFT);
            btn.setForeground(ThemeColors.PRIMARY_ACTIVE);
            btn.setBorder(new LineBorder(ThemeColors.PRIMARY, 1, true));

            capNhatSlotAvailability();
        });
        return btn;
    }

    private JButton taoTimeSlotButton(String slot) {
        JButton btn = new JButton(slot);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(65, 28));

        if (slot.equals(selectedTimeSlot)) {
            btn.setBackground(ThemeColors.PRIMARY);
            btn.setForeground(Color.WHITE);
            btn.setBorder(new LineBorder(ThemeColors.PRIMARY_HOVER, 1, true));
        } else {
            btn.setBackground(ThemeColors.BACKGROUND);
            btn.setForeground(ThemeColors.TEXT_PRIMARY);
            btn.setBorder(new LineBorder(ThemeColors.BORDER, 1, true));
        }

        btn.addActionListener(e -> {
            selectedTimeSlot = slot;
            capNhatTimeSlotStyle();
        });
        return btn;
    }

    private void capNhatTimeSlotStyle() {
        for (Map.Entry<String, JButton> entry : slotButtons.entrySet()) {
            String slot = entry.getKey();
            JButton btn = entry.getValue();
            if (!btn.isEnabled()) continue;

            if (slot.equals(selectedTimeSlot)) {
                btn.setBackground(ThemeColors.PRIMARY);
                btn.setForeground(Color.WHITE);
                btn.setBorder(new LineBorder(ThemeColors.PRIMARY_HOVER, 1, true));
            } else {
                btn.setBackground(ThemeColors.SURFACE);
                btn.setForeground(ThemeColors.TEXT_PRIMARY);
                btn.setBorder(new LineBorder(ThemeColors.BORDER, 1, true));
            }
        }
    }

    private int layThoiLuongDichVuHienTai() {
        String dvStr = (String) cboDichVu.getSelectedItem();
        if (dvStr != null && dvStr.contains("- ") && dvStr.endsWith("p)")) {
            int idx = dvStr.lastIndexOf("- ");
            try {
                return Integer.parseInt(dvStr.substring(idx + 2, dvStr.length() - 2).trim());
            } catch (Exception ignored) { System.err.println("[DatLichHenDialog] " + ignored.getMessage()); }
        }
        return 45;
    }

    private void capNhatSlotAvailability() {
        String ktvSelected = (String) cboKtv.getSelectedItem();
        String maKtv = "";
        if (ktvSelected != null && ktvSelected.startsWith("NV")) {
            int dashIdx = ktvSelected.indexOf(" - ");
            maKtv = dashIdx > 0 ? ktvSelected.substring(0, dashIdx).trim() : ktvSelected.substring(0, Math.min(5, ktvSelected.length()));
        }

        List<LichHen> allHen = controller.layDanhSachLichHen();
        List<String> bookedSlots = new ArrayList<>();
        List<String> outOfHoursSlots = new ArrayList<>();
        int currentDuration = Math.max(15, layThoiLuongDichVuHienTai());

        for (String slot : slotButtons.keySet()) {
            try {
                LocalTime slotStart = LocalTime.parse(slot);
                if (!dao.LichHenDAO.namTrongKhungGioLamViec(LocalDateTime.of(selectedDate, slotStart), currentDuration)) {
                    outOfHoursSlots.add(slot);
                }
            } catch (Exception ignored) {}
        }

        if (allHen != null && !maKtv.isEmpty()) {
            for (LichHen lh : allHen) {
                utils.TrangThaiCuocHen st = dao.LichHenDAO.chuanHoaTrangThai(lh.getTrangThaiLichHen());
                if (lh.getNgayHen() != null &&
                        lh.getNgayHen().toLocalDate().equals(selectedDate) &&
                        st != utils.TrangThaiCuocHen.HUY &&
                        st != utils.TrangThaiCuocHen.HOAN_THANH) {

                    boolean matchKtv = (lh.getNhanVienTiepNhan() != null && lh.getNhanVienTiepNhan().getMaNhanVien().equals(maKtv));
                    if (!matchKtv && lh.getDsChiTiet() != null) {
                        for (ChiTietLichHen ct : lh.getDsChiTiet()) {
                            if (ct.getKtvChiDinh() != null && ct.getKtvChiDinh().getMaNhanVien().equals(maKtv)) {
                                matchKtv = true;
                                break;
                            }
                        }
                    }

                    if (matchKtv) {
                        LocalTime lhStart = lh.getNgayHen().toLocalTime();
                        int lhDuration = 45;
                        if (lh.getDsChiTiet() != null && !lh.getDsChiTiet().isEmpty() && lh.getDsChiTiet().get(0).getDichVu() != null) {
                            int d = lh.getDsChiTiet().get(0).getDichVu().getThoiLuongPhut();
                            if (d > 0) lhDuration = Math.max(15, d);
                        }
                        LocalTime lhEnd = lhStart.plusMinutes(lhDuration);

                        for (String slot : slotButtons.keySet()) {
                            try {
                                LocalTime slotStart = LocalTime.parse(slot);
                                LocalTime slotEnd = slotStart.plusMinutes(currentDuration);
                                if (slotStart.isBefore(lhEnd) && slotEnd.isAfter(lhStart)) {
                                    if (!bookedSlots.contains(slot)) {
                                        bookedSlots.add(slot);
                                    }
                                }
                            } catch (Exception ignored) { System.err.println("[DatLichHenDialog] " + ignored.getMessage()); }
                        }
                    }
                }
            }
        }

        for (Map.Entry<String, JButton> entry : slotButtons.entrySet()) {
            String slot = entry.getKey();
            JButton btn = entry.getValue();

            if (outOfHoursSlots.contains(slot)) {
                btn.setEnabled(false);
                btn.setText(slot + " (Quá 20h)");
                btn.setBackground(new Color(0xF1, 0xF5, 0xF9));
                btn.setForeground(ThemeColors.TEXT_MUTED);
                btn.setBorder(new LineBorder(ThemeColors.BORDER_LIGHT, 1, true));
                btn.setToolTipText("Dịch vụ kết thúc sau 20:00 đóng cửa");
            } else if (bookedSlots.contains(slot)) {
                btn.setEnabled(false);
                btn.setText(slot + " (Kín)");
                btn.setBackground(new Color(0xF1, 0xF5, 0xF9));
                btn.setForeground(ThemeColors.TEXT_MUTED);
                btn.setBorder(new LineBorder(ThemeColors.BORDER_LIGHT, 1, true));
                btn.setToolTipText("Kỹ thuật viên đã kín lịch khung giờ này");
            } else {
                btn.setEnabled(true);
                btn.setText(slot);
                btn.setToolTipText("Khung giờ còn trống");
            }
        }

        JButton selectedBtn = slotButtons.get(selectedTimeSlot);
        if (selectedBtn == null || !selectedBtn.isEnabled()) {
            for (String s : morningSlots) {
                JButton b = slotButtons.get(s);
                if (b != null && b.isEnabled()) {
                    selectedTimeSlot = s;
                    selectedBtn = b;
                    break;
                }
            }
            if (selectedBtn == null || !selectedBtn.isEnabled()) {
                for (String s : afternoonSlots) {
                    JButton b = slotButtons.get(s);
                    if (b != null && b.isEnabled()) {
                        selectedTimeSlot = s;
                        break;
                    }
                }
            }
        }
        capNhatTimeSlotStyle();
    }

    private void capNhatSizeBadge() {
        double w = ((Number) spnCanNang.getValue()).doubleValue();
        if (w < 5.0) {
            lblSizeBadge.setText("Size Nhỏ (< 5kg)");
            lblSizeBadge.setBackground(new Color(0xE0, 0xF2, 0xFE));
            lblSizeBadge.setForeground(new Color(0x02, 0x84, 0xC7));
        } else if (w <= 10.0) {
            lblSizeBadge.setText("Size Vừa (5 - 10kg)");
            lblSizeBadge.setBackground(ThemeColors.PRIMARY_TINT);
            lblSizeBadge.setForeground(ThemeColors.PRIMARY_ACTIVE);
        } else {
            lblSizeBadge.setText("Size Lớn (> 10kg)");
            lblSizeBadge.setBackground(new Color(0xFA, 0xE8, 0xFF));
            lblSizeBadge.setForeground(new Color(0x93, 0x33, 0xEA));
        }
    }

    private void traCuuKhachHangNhanh() {
        String sdt = txtSdt.getText().trim();
        java.util.List<HoSoThuCung> hoSo = controller.timHoSoTheoSoDienThoai(sdt);
        if (hoSo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có dữ liệu cho SĐT này. Tiếp tục nhập thông tin mới.", "Thông tin", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        HoSoThuCung selected = hoSo.get(0);
        if (hoSo.size() > 1) {
            Object choice = JOptionPane.showInputDialog(this,
                    "Khách có nhiều thú cưng, vui lòng chọn đúng bé:", "Chọn hồ sơ thú cưng",
                    JOptionPane.QUESTION_MESSAGE, null, hoSo.toArray(), hoSo.get(0));
            if (choice == null) return;
            selected = (HoSoThuCung) choice;
        }
        txtKhachHang.setText(selected.getKhachHang().getHoTen());
        txtTenThuCung.setText(selected.getThuCung().getTenThuCung());
        cboGiongLoai.setSelectedItem(selected.getThuCung().getGiongLoai());
        JOptionPane.showMessageDialog(this,
                "Đã liên kết hồ sơ " + selected.getThuCung().getMaThuCung()
                + ". Lịch hẹn mới sẽ giữ nguyên bệnh án và cảnh báo dị ứng.",
                "Đã tìm thấy hồ sơ", JOptionPane.INFORMATION_MESSAGE);
    }

    private String formatDateDisplay(LocalDate date) {
        String dow = "Thứ " + (date.getDayOfWeek().getValue() + 1);
        if (date.getDayOfWeek().getValue() == 7) dow = "Chủ Nhật";
        return dow + ", " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private void xuLyLuuLichHen() {
        String hoTen = txtKhachHang.getText().trim();
        String sdt = txtSdt.getText().trim();
        String tenTc = txtTenThuCung.getText().trim();

        if (hoTen.isEmpty() || sdt.isEmpty() || tenTc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin Khách hàng, SĐT và Tên thú cưng!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maLH = utils.MaTuSinhHelper.sinhMaLichHen();
        KhachHang kh = null;
        try {
            kh = new dao.KhachHangDAO().findBySoDienThoai(sdt);
        } catch (Exception ignored) { System.err.println("[DatLichHenDialog] " + ignored.getMessage()); }
        if (kh == null) {
            kh = new KhachHang(utils.MaTuSinhHelper.sinhMaKhachHang(), hoTen, sdt, 0);
        }

        String ktvSelected = (String) cboKtv.getSelectedItem();
        NhanVien ktv = null;
        String tenKtv = "Chưa phân công";
        if (ktvSelected != null && ktvSelected.startsWith("NV")) {
            int ktvDash = ktvSelected.indexOf(" - ");
            String maKtv = ktvDash > 0 ? ktvSelected.substring(0, ktvDash).trim() : ktvSelected.substring(0, Math.min(5, ktvSelected.length()));
            tenKtv = "Kỹ thuật viên";
            if (ktvSelected.contains("-") && ktvSelected.lastIndexOf("(") > ktvSelected.indexOf("-")) {
                tenKtv = ktvSelected.substring(ktvSelected.indexOf("-") + 1, ktvSelected.lastIndexOf("(")).trim();
            } else if (ktvSelected.contains("-")) {
                tenKtv = ktvSelected.substring(ktvSelected.indexOf("-") + 1).trim();
            }
            ktv = new NhanVien(maKtv, tenKtv, "Kỹ thuật viên", "", null);
        }

        String gioiTinh = radDuc.isSelected() ? "Đực" : "Cái";
        ThuCung tc = new ThuCung(utils.MaTuSinhHelper.sinhMaThuCung(), tenTc, (String) cboGiongLoai.getSelectedItem(), null, gioiTinh);

        String dvStr = (String) cboDichVu.getSelectedItem();
        int dashIdx = dvStr.indexOf(" - ");
        String maDv = dashIdx > 0 ? dvStr.substring(0, dashIdx).trim() : dvStr.substring(0, Math.min(5, dvStr.length()));
        int lastParen = dvStr.lastIndexOf("(");
        int nameStart = dashIdx > 0 ? dashIdx + 3 : Math.min(8, dvStr.length());
        String tenDv = (lastParen > nameStart) ? dvStr.substring(nameStart, lastParen).trim() : dvStr.substring(nameStart).trim();
        int thoiLuong = layThoiLuongDichVuHienTai();
        BigDecimal giaDv = new BigDecimal("150000");
        try {
            entity.DichVu dvDb = new dao.DichVuDAO().getDichVuById(maDv);
            if (dvDb != null && dvDb.getGiaDichVu() != null) {
                giaDv = dvDb.getGiaDichVu();
                if (dvDb.getThoiLuongPhut() > 0) thoiLuong = dvDb.getThoiLuongPhut();
            } else if (lastParen >= 0 && dvStr.lastIndexOf("đ") > lastParen) {
                String pricePart = dvStr.substring(lastParen + 1, dvStr.lastIndexOf("đ")).replaceAll("[^0-9]", "").trim();
                if (!pricePart.isEmpty()) giaDv = new BigDecimal(pricePart);
            }
        } catch (Exception e) {
            if (lastParen >= 0 && dvStr.lastIndexOf("đ") > lastParen) {
                String pricePart = dvStr.substring(lastParen + 1, dvStr.lastIndexOf("đ")).replaceAll("[^0-9]", "").trim();
                if (!pricePart.isEmpty()) giaDv = new BigDecimal(pricePart);
            }
        }
        DichVu dv = new DichVu(maDv, tenDv, giaDv, thoiLuong);

        // Giờ hẹn kết hợp
        String[] timeParts = selectedTimeSlot.split(":");
        LocalTime time = LocalTime.of(Integer.parseInt(timeParts[0]), Integer.parseInt(timeParts[1]));
        LocalDateTime henDateTime = LocalDateTime.of(selectedDate, time);

        StringBuilder sbNote = new StringBuilder();
        if (!txtGhiChuThuCung.getText().trim().isEmpty()) {
            sbNote.append(txtGhiChuThuCung.getText().trim());
        }
        if (chkCaoVoi.isSelected()) {
            if (sbNote.length() > 0) sbNote.append("; ");
            sbNote.append("+ Cạo vôi răng (+50k)");
        }
        if (chkXitDuong.isSelected()) {
            if (sbNote.length() > 0) sbNote.append("; ");
            sbNote.append("+ Xịt dưỡng đào (+30k)");
        }

        LichHen lh = new LichHen(maLH, kh, ktv, henDateTime, "Đã đặt", sbNote.toString());
        lh.getDsChiTiet().add(new ChiTietLichHen(lh, tc, dv, ktv));

        boolean ok = controller.datLichHenMoi(lh);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                    "TIẾP NHẬN ĐẶT LỊCH HẸN THÀNH CÔNG!\n\n" +
                            "• Mã lịch hẹn: " + maLH + "\n" +
                            "• Thời gian: " + henDateTime.format(DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy")) + "\n" +
                            "• Khách hàng: " + hoTen + " (" + sdt + ")\n" +
                            "• Thú cưng: " + tenTc + " (" + lblSizeBadge.getText() + ")\n" +
                            "• Dịch vụ: " + tenDv + "\n" +
                            "• KTV phụ trách: " + tenKtv + "\n" +
                            "• Trạng thái: Đã đặt (Chờ tiếp nhận)",
                    "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            isConfirmed = true;

            // gửi email xác nhận đặt lịch hẹn cho khách
            int hoiGui = JOptionPane.showConfirmDialog(this,
                    "Bạn có muốn gửi Email Xác Nhận Lịch Hẹn Spa cho khách hàng không?",
                    "Gửi Email Thông Báo", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (hoiGui == JOptionPane.YES_OPTION) {
                String emailChu = "";
                try {
                    KhachHang khDb = new bus.KhachHangBus().timKhachHangTheoSoDienThoai(sdt);
                    if (khDb != null && khDb.getEmail() != null && !khDb.getEmail().isEmpty()) {
                        emailChu = khDb.getEmail();
                    } else {
                        emailChu = "";
                    }
                } catch (Exception ignored) {
                    emailChu = "";
                }
                if (emailChu.trim().isEmpty() || !emailChu.contains("@")) {
                    JOptionPane.showMessageDialog(this,
                            "Khách hàng [" + hoTen + "] chưa có địa chỉ Email hợp lệ. Vui lòng cập nhật Email ở mục Khách hàng trước khi gửi!",
                            "Chưa có Email", JOptionPane.WARNING_MESSAGE);
                } else {
                    String html = utils.EmailThongBaoHelper.taoEmailXacNhanLichHen(
                            hoTen, sdt, maLH, tenDv, tenTc, tenKtv,
                            henDateTime.format(DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy")), sbNote.toString());
                    utils.EmailThongBaoHelper.moHopThoaiGuiEmail(SwingUtilities.getWindowAncestor(this),
                            emailChu, "[Mio Spa] Xác Nhận Lịch Hẹn Chăm Sóc Bé " + tenTc, html);
                }
            }

            if (onSuccessCallback != null) {
                onSuccessCallback.run();
            }
            dispose();
        } else {
            String err = controller.getLastError();
            String msg = (err != null && !err.isBlank()) ? err : "Có lỗi xảy ra khi lưu lịch hẹn!";
            JOptionPane.showMessageDialog(this, msg, "Không thể đặt lịch hẹn", JOptionPane.ERROR_MESSAGE);
            capNhatSlotAvailability();
        }
    }

    public boolean isConfirmed() {
        return isConfirmed;
    }
}
