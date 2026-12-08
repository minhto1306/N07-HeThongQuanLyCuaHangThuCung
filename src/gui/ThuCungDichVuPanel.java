package gui;

import bus.BanHangBus;
import bus.SpaPassBus;
import bus.ThuCungBus;
import entity.GoiSpaPass;
import entity.HoSoSucKhoe;
import entity.HoSoThuCung;
import entity.KhachHang;
import entity.TheSpaPass;
import entity.ThuCung;
import utils.IconHelper;
import utils.ThemeColors;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Panel Quản lý Thú cưng, Dịch vụ & Khách hàng Thành viên.
 * Bao gồm quản lý Hồ sơ thú cưng (Microchip), Hồ sơ sức khỏe thể trạng, Lịch hẹn chăm sóc và Khách hàng Thành viên (CRUD).
 * Thiết kế chuẩn phong cách Warm Peach / Soft Apricot, tích hợp Lucide Icons đồng bộ.
 */
/*
 * MỤC LỤC CHỨC NĂNG — ThuCungDichVuPanel
 * - Dựng các Tab Thú cưng/Hội viên: taoTabHoSoThuCung(), taoTabHoSoSucKhoe(), taoTabQuanLyKhachHang(), taoTabQuanLyTheHoiVien()
 * - Mở Dialog & Nghiệp vụ         : moDialogDangKyThuCung(), moDialogKhamSucKhoe(), moDialogPhatHanhTheMoi(), moDialogGiaHanHoacNapBuoi()
 * - Luồng BUS / DAO               : ThuCungBus / SpaPassBus / BanHangBus -> ThuCungDAO / TheSpaPassDAO / KhachHangDAO
 */
public class ThuCungDichVuPanel extends JPanel {

    private final ThuCungBus controller = new ThuCungBus();
    private javax.swing.Timer timerDebounceSearch;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy");
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SpaPassBus SpaPassBus = new SpaPassBus();
    private DefaultTableModel modelHoSo;
    private JTable tblHoSo;
    private final List<HoSoThuCung> dsHoSoHienTai = new ArrayList<>();
    private DefaultTableModel modelSucKhoe;
    private JTable tblSucKhoe;
    private final List<HoSoSucKhoe> dsSucKhoeHienTai = new ArrayList<>();
    private DefaultTableModel modelKhachHang;
    private JTable tblKhachHang;
    private JTextField txtTimKhachHang;
    private JComboBox<String> cboLocHangKhach;
    private DefaultTableModel modelTheHoiVien;
    private JTable tblTheHoiVien;
    private JTextField txtTimTheHoiVien;
    private JComboBox<String> cboLocTrangThaiThe;
    private JTabbedPane tabbedPane;

    public ThuCungDichVuPanel() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setBackground(ThemeColors.BACKGROUND);

        // [UI SUB-TAB INDEX] 5 Tab con trong Quan ly Thu cung & Dich vu:
        //   Tab 0: Ho so Thu cung & Microchip      -> taoTabHoSoThuCung()
        //   Tab 1: Ho so Suc khoe & The trang      -> taoTabHoSoSucKhoe()
        //   Tab 2: Lich hen & Phan cong KTV        -> new QuanLyLichHenPanel(controller)
        //   Tab 3: Khach hang Thanh vien & Diem VIP-> taoTabQuanLyKhachHang()
        //   Tab 4: The Hoi Vien & Goi Spa Pass     -> taoTabQuanLyTheHoiVien()
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tích hợp Icon Lucide vào từng Tab
        tabbedPane.addTab("  Hồ sơ Thú cưng & Microchip",
                IconHelper.getPrimaryIcon(IconHelper.PAW, 16), taoTabHoSoThuCung());
        tabbedPane.addTab("  Hồ sơ Sức khỏe & Thể trạng",
                IconHelper.getPrimaryIcon(IconHelper.STETHOSCOPE, 16), taoTabHoSoSucKhoe());
        tabbedPane.addTab("  Lịch hẹn & Phân công KTV",
                IconHelper.getPrimaryIcon(IconHelper.CALENDAR, 16), new QuanLyLichHenPanel(controller));
        tabbedPane.addTab("  Khách hàng Thành viên & Điểm VIP",
                IconHelper.getPrimaryIcon(IconHelper.USERS, 16), taoTabQuanLyKhachHang());
        tabbedPane.addTab("  Thẻ Hội Viên & Gói Spa Pass",
                IconHelper.getPrimaryIcon(IconHelper.CREDIT_CARD, 16), taoTabQuanLyTheHoiVien());

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void chonTabHoSoThuCung() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(0);
    }

    public void chonTabHoSoSucKhoe() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(1);
    }

    public void chonTabLichHen() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(2);
    }

    public void chonTabKhachHang() {
        if (tabbedPane != null) {
            tabbedPane.setSelectedIndex(3);
            napDuLieuKhachHang();
        }
    }

    public void chonTabTheHoiVien() {
        if (tabbedPane != null) {
            tabbedPane.setSelectedIndex(4);
            napDuLieuTheHoiVien();
        }
    }

    public void dangKyThuCungMoi() {
        chonTabHoSoThuCung();
        moDialogDangKyThuCung();
    }

    private JPanel taoTabHoSoThuCung() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        // Thanh công cụ trên
        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        JTextField txtSearch = new JTextField(18);
        txtSearch.setPreferredSize(new Dimension(220, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm theo tên bé, chủ, SĐT, microchip...");
        txtSearch.putClientProperty("JTextField.leadingIcon", IconHelper.getIcon(IconHelper.SEARCH, 15, ThemeColors.TEXT_MUTED));
        txtSearch.setBorder(ThemeColors.createInputBorder());

        JButton btnThem = ThemeColors.createPrimaryButton("Đăng ký Thú cưng mới", IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        JButton btnSuaTC = ThemeColors.createSecondaryButton("Sửa Thú cưng", IconHelper.getIcon(IconHelper.EDIT, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnXoaTC = ThemeColors.createSecondaryButton("Ngừng theo dõi / Xóa", IconHelper.getIcon(IconHelper.TRASH, 14, ThemeColors.DANGER));
        JButton btnLamMoi = ThemeColors.createSecondaryButton("Làm mới", IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        boolean duocCapNhatTC = utils.UserSession.canAccessNhom3CapNhatSucKhoeBe();
        btnThem.setEnabled(duocCapNhatTC);
        btnSuaTC.setEnabled(duocCapNhatTC);
        btnXoaTC.setEnabled(duocCapNhatTC);

        btnThem.addActionListener(e -> moDialogDangKyThuCung());
        btnSuaTC.addActionListener(e -> moDialogSuaThuCung());
        btnXoaTC.addActionListener(e -> xuLyXoaThuCung());
        btnLamMoi.addActionListener(e -> {
            txtSearch.setText("");
            napDuLieuHoSoThuCung("");
        });
        this.timerDebounceSearch = new javax.swing.Timer(300, e -> napDuLieuHoSoThuCung(txtSearch.getText()));
        this.timerDebounceSearch.setRepeats(false);
        javax.swing.Timer timerDebounce = this.timerDebounceSearch;
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { timerDebounce.restart(); }
            public void removeUpdate(DocumentEvent e) { timerDebounce.restart(); }
            public void changedUpdate(DocumentEvent e) { timerDebounce.restart(); }
        });

        pnlToolbar.add(new JLabel("Từ khóa:"));
        pnlToolbar.add(txtSearch);
        pnlToolbar.add(btnThem);
        pnlToolbar.add(btnSuaTC);
        pnlToolbar.add(btnXoaTC);
        pnlToolbar.add(btnLamMoi);

        // Bảng danh sách
        String[] cols = {"Mã TC", "Tên thú cưng", "Giống loài", "Ngày sinh", "Giới tính", "Chủ nuôi", "Số điện thoại", "Mã Microchip", "Trạng thái"};
        modelHoSo = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblHoSo = taoBangChuan(modelHoSo);
        napDuLieuHoSoThuCung("");

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblHoSo), BorderLayout.CENTER);
        return pnl;
    }

    private void napDuLieuHoSoThuCung() {
        napDuLieuHoSoThuCung("");
    }

    private void napDuLieuHoSoThuCung(String tuKhoa) {
        modelHoSo.setRowCount(0);
        dsHoSoHienTai.clear();
        String kw = tuKhoa == null ? "" : tuKhoa.trim();
        List<HoSoThuCung> list = kw.isEmpty() ? controller.layDanhSachHoSoThuCung(10) : controller.timKiemHoSoThuCung(kw);
        for (HoSoThuCung hs : list) {
            dsHoSoHienTai.add(hs);
            ThuCung tc = hs.getThuCung();
            String chu = hs.getKhachHang() != null ? hs.getKhachHang().getHoTen() : "Khách vãng lai";
            String sdt = hs.getKhachHang() != null ? hs.getKhachHang().getSoDienThoai() : "";
            String chip = hs.getSoMicrochip() != null ? hs.getSoMicrochip() : "";
            modelHoSo.addRow(new Object[]{
                    tc.getMaThuCung(),
                    tc.getTenThuCung(),
                    tc.getGiongLoai(),
                    tc.getNgaySinh() != null ? tc.getNgaySinh().format(df) : "Chưa rõ",
                    tc.getGioiTinh(),
                    chu,
                    sdt,
                    chip,
                    hs.getTrangThaiNuoi()
            });
        }
    }

    private void moDialogSuaThuCung() {
        int row = tblHoSo != null ? tblHoSo.getSelectedRow() : -1;
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thú cưng cần sửa!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String maTC = String.valueOf(modelHoSo.getValueAt(row, 0)).trim();
        ThuCung tc = controller.layThuCungById(maTC);
        if (tc == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy hồ sơ thú cưng [" + maTC + "]!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JTextField txtTen = new JTextField(tc.getTenThuCung() != null ? tc.getTenThuCung() : "");
        JTextField txtGiong = new JTextField(tc.getGiongLoai() != null ? tc.getGiongLoai() : "");
        JTextField txtNgaySinh = new JTextField(tc.getNgaySinh() != null ? tc.getNgaySinh().toString() : "");
        JComboBox<String> cboGioi = new JComboBox<>(new String[]{"Đực", "Cái"});
        if (tc.getGioiTinh() != null) cboGioi.setSelectedItem(tc.getGioiTinh());

        JPanel pnl = new JPanel(new GridLayout(0, 2, 8, 8));
        pnl.add(new JLabel("Mã thú cưng:")); pnl.add(new JLabel(maTC));
        pnl.add(new JLabel("Tên thú cưng (*):")); pnl.add(txtTen);
        pnl.add(new JLabel("Giống loài (*):")); pnl.add(txtGiong);
        pnl.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); pnl.add(txtNgaySinh);
        pnl.add(new JLabel("Giới tính:")); pnl.add(cboGioi);

        int res = JOptionPane.showConfirmDialog(this, pnl, "SỬA THÔNG TIN THÚ CƯNG - " + maTC,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String tenMoi = txtTen.getText().trim();
            String giongMoi = txtGiong.getText().trim();
            if (tenMoi.isEmpty() || giongMoi.isEmpty()) {
                throw new IllegalArgumentException("Tên và giống loài thú cưng không được để trống!");
            }
            String nsRaw = txtNgaySinh.getText().trim();
            java.time.LocalDate nsMoi = nsRaw.isEmpty() ? tc.getNgaySinh() : java.time.LocalDate.parse(nsRaw);
            tc.setTenThuCung(tenMoi);
            tc.setGiongLoai(giongMoi);
            tc.setNgaySinh(nsMoi);
            tc.setGioiTinh(String.valueOf(cboGioi.getSelectedItem()));
            if (controller.capNhatThuCung(tc)) {
                napDuLieuHoSoThuCung();
                JOptionPane.showMessageDialog(this, "Đã cập nhật hồ sơ thú cưng [" + maTC + "]!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Ngày sinh phải đúng định dạng yyyy-MM-dd!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể cập nhật", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xuLyXoaThuCung() {
        int row = tblHoSo != null ? tblHoSo.getSelectedRow() : -1;
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thú cưng cần ngừng theo dõi / xóa!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String maTC = String.valueOf(modelHoSo.getValueAt(row, 0)).trim();
        String tenTC = String.valueOf(modelHoSo.getValueAt(row, 1)).trim();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận ngừng theo dõi / xóa thú cưng [" + maTC + " - " + tenTC + "]?",
                "Xác nhận", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (controller.xoaThuCung(maTC)) {
                napDuLieuHoSoThuCung();
                JOptionPane.showMessageDialog(this, "Đã chuyển trạng thái ngừng theo dõi / xóa [" + maTC + "]!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void moDialogDangKyThuCung() {
        String maTC = utils.MaTuSinhHelper.sinhMaThuCung();
        JTextField txtMaTC = new JTextField(maTC);
        txtMaTC.setEditable(false);
        txtMaTC.setBackground(new Color(0xF1, 0xF5, 0xF9));

        JTextField txtTen = new JTextField();
        JTextField txtGiong = new JTextField("Mèo Anh Lông Ngắn");
        JTextField txtNgaySinh = new JTextField();
        txtNgaySinh.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy (để trống nếu chưa rõ)");
        JComboBox<String> cboSex = new JComboBox<>(new String[]{"Đực", "Cái"});
        JTextField txtChu = new JTextField();
        JTextField txtSdt = new JTextField();
        JTextField txtChip = new JTextField("MC-982" + maTC.replace("TC", "") + "-VN");

        Object[] msg = {
                "Mã thú cưng (Hệ thống tự sinh):", txtMaTC,
                "Tên thú cưng (*):", txtTen,
                "Giống loài:", txtGiong,
                "Ngày sinh (dd/MM/yyyy, để trống nếu chưa rõ):", txtNgaySinh,
                "Giới tính:", cboSex,
                "Chủ sở hữu:", txtChu,
                "Số điện thoại chủ:", txtSdt,
                "Số Microchip gắn kèm:", txtChip
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "ĐĂNG KÝ HỒ SƠ THÚ CƯNG MỚI", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String tenTC = txtTen.getText().trim();
            if (tenTC.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên thú cưng!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate ngaySinh = null;
            String rawDob = txtNgaySinh.getText().trim();
            if (!rawDob.isEmpty()) {
                try {
                    DateTimeFormatter strictDf = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
                    ngaySinh = LocalDate.parse(rawDob, strictDf);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this,
                            "Ngày sinh không hợp lệ! Vui lòng nhập đúng định dạng dd/MM/yyyy (ví dụ: 15/08/2023) hoặc để trống.",
                            "Lỗi định dạng ngày sinh", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (ngaySinh.isAfter(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Ngày sinh thú cưng không được lớn hơn ngày hiện tại!",
                            "Ngày sinh không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (ngaySinh.isBefore(LocalDate.now().minusYears(50))) {
                    JOptionPane.showMessageDialog(this, "Ngày sinh thú cưng không hợp lệ (quá 50 năm)!",
                            "Ngày sinh không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            ThuCung tc = new ThuCung(maTC, tenTC,
                    txtGiong.getText().trim(), ngaySinh, (String) cboSex.getSelectedItem());
            boolean ok = controller.themThuCungTheoSdtChu(tc, txtChu.getText().trim(), txtSdt.getText().trim(), txtChip.getText().trim());
            if (ok) {
                napDuLieuHoSoThuCung();
                napDuLieuKhachHang();
                JOptionPane.showMessageDialog(this, "Đã tạo hồ sơ thú cưng [" + maTC + "] và cấp mã Microchip thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể lưu hồ sơ thú cưng vào CSDL! Vui lòng kiểm tra lại thông tin.", "Lỗi lưu trữ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel taoTabHoSoSucKhoe() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        JButton btnKiemTraMoi = ThemeColors.createPrimaryButton("Khám / Kiểm tra thể trạng trước dịch vụ",
                IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        JButton btnLamMoiSK = ThemeColors.createSecondaryButton("Làm mới",
                IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        btnKiemTraMoi.setEnabled(utils.UserSession.canAccessNhom3CapNhatSucKhoeBe());

        btnKiemTraMoi.addActionListener(e -> moDialogKhamSucKhoe());
        btnLamMoiSK.addActionListener(e -> napDuLieuSucKhoe());

        pnlToolbar.add(btnKiemTraMoi);
        JButton btnGuiMailNhacTiem = ThemeColors.createSecondaryButton("Gửi Email Nhắc Tiêm Phòng & Voucher 10%", IconHelper.getIcon(IconHelper.STETHOSCOPE, 14, ThemeColors.PRIMARY_ACTIVE));
        btnGuiMailNhacTiem.addActionListener(e -> guiEmailNhacTiemPhongThuCung());
        pnlToolbar.add(btnGuiMailNhacTiem);
        pnlToolbar.add(btnLamMoiSK);

        String[] cols = {"Mã SK", "Thú cưng", "Ngày kiểm tra", "Cân nặng (kg)", "Nhiệt độ (°C)", "Tình trạng ve rận", "Tiêm phòng dại", "Người kiểm tra", "Ghi chú thể trạng"};
        modelSucKhoe = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblSucKhoe = taoBangChuan(modelSucKhoe);
        napDuLieuSucKhoe();

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblSucKhoe), BorderLayout.CENTER);
        return pnl;
    }

    private void napDuLieuSucKhoe() {
        modelSucKhoe.setRowCount(0);
        dsSucKhoeHienTai.clear();
        List<HoSoSucKhoe> list = controller.layDanhSachHoSoSucKhoe();
        for (HoSoSucKhoe sk : list) {
            dsSucKhoeHienTai.add(sk);
            modelSucKhoe.addRow(new Object[]{
                    sk.getMaSucKhoe(),
                    sk.getThuCung() != null ? sk.getThuCung().getTenThuCung() : "Thú cưng",
                    sk.getNgayKiemTra() != null ? sk.getNgayKiemTra().format(dtf) : "",
                    sk.getCanNang() + " kg",
                    sk.getNhietDo() + " °C",
                    sk.getTinhTrangVeRan(),
                    sk.isTiemPhongDai() ? "Đã tiêm" : "Chưa rõ",
                    sk.getNhanVienKiemTra() != null ? sk.getNhanVienKiemTra().getHoTen() : "KTV",
                    sk.getGhiChuTheTrang()
            });
        }
    }

    private void moDialogKhamSucKhoe() {
        String maSK = utils.MaTuSinhHelper.sinhMaSucKhoe();
        JTextField txtMaSK = new JTextField(maSK);
        txtMaSK.setEditable(false);
        txtMaSK.setBackground(new Color(0xF1, 0xF5, 0xF9));

        // 1. Tạo ComboBox lấy danh sách thú cưng thực tế từ Controller thay vì gõ tay
        JComboBox<ThuCung> cboThuCung = new JComboBox<>();
        List<HoSoThuCung> dsHoSo = controller.layDanhSachHoSoThuCung();
        for (HoSoThuCung hs : dsHoSo) {
            if (hs.getThuCung() != null) {
                cboThuCung.addItem(hs.getThuCung());
            }
        }
        // Custom hiển thị tên trên ComboBox
        cboThuCung.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ThuCung) {
                    ThuCung t = (ThuCung) value;
                    setText(t.getMaThuCung() + " - " + t.getTenThuCung() + " (" + t.getGiongLoai() + ")");
                }
                return this;
            }
        });

        JTextField txtCanNang = new JTextField("4.5");
        JTextField txtNhietDo = new JTextField("38.6");
        JTextField txtVeRan = new JTextField("Không có");
        JCheckBox chkTiemPhong = new JCheckBox("Đã tiêm phòng dại đủ mũi", true);
        JTextField txtGhiChu = new JTextField("Thể trạng bình thường, sẵn sàng làm dịch vụ");

        Object[] msg = {
                "Mã phiếu khám (Hệ thống tự sinh):", txtMaSK,
                "Chọn thú cưng khám:", cboThuCung, // Thay JTextField bằng JComboBox
                "Cân nặng (kg):", txtCanNang,
                "Nhiệt độ (°C):", txtNhietDo,
                "Tình trạng ve rận / da lông:", txtVeRan,
                "Tiêm phòng:", chkTiemPhong,
                "Ghi chú sức khỏe:", txtGhiChu
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "KIỂM TRA THỂ TRẠNG TRƯỚC DỊCH VỤ", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            // 2. Lấy đúng đối tượng thú cưng được chọn từ ComboBox
            ThuCung selectedTC = (ThuCung) cboThuCung.getSelectedItem();
            if (selectedTC == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn thú cưng!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            entity.NhanVien cur = utils.UserSession.getCurrentUser();
            if (cur == null || cur.getMaNhanVien() == null) {
                JOptionPane.showMessageDialog(this, "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại!",
                        "Không thể lưu hồ sơ", JOptionPane.ERROR_MESSAGE);
                return;
            }
            entity.NhanVien nvKiemTra = cur;

            BigDecimal canNang;
            BigDecimal nhietDo;
            try {
                canNang = parseSoThapPhanDuong(txtCanNang.getText(), "Cân nặng (kg)");
                nhietDo = parseSoThapPhanDuong(txtNhietDo.getText(), "Nhiệt độ (°C)");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            HoSoSucKhoe sk = new HoSoSucKhoe(
                    maSK,
                    selectedTC, // Truyền đúng thú cưng đã chọn (mang mã và tên thật)
                    nvKiemTra,
                    canNang,
                    nhietDo,
                    txtVeRan.getText().trim(),
                    chkTiemPhong.isSelected(),
                    txtGhiChu.getText().trim(),
                    LocalDateTime.now()
            );
            
            boolean okSK = controller.themHoSoSucKhoe(sk);
            if (okSK) {
                napDuLieuSucKhoe();
                JOptionPane.showMessageDialog(this, "Đã lưu hồ sơ sức khỏe [" + maSK + "] và thể trạng thú cưng!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể lưu hồ sơ sức khỏe vào CSDL!", "Lỗi lưu trữ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private BigDecimal parseSoThapPhanDuong(String raw, String tenTruong) {
        String normalized = raw == null ? "" : raw.trim().replace(',', '.');
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(tenTruong + " không được để trống! Vui lòng nhập số hợp lệ (vd: 4.5 hoặc 4,5).");
        }
        try {
            BigDecimal val = new BigDecimal(normalized);
            if (val.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(tenTruong + " phải lớn hơn 0!");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(tenTruong + " không hợp lệ: [" + raw.trim() + "].\nVui lòng chỉ nhập số (vd: 4.5 hoặc 4,5).");
        }
    }

    private JTable taoBangChuan(DefaultTableModel model) {
        JTable tbl = new JTable(model);
        tbl.setRowHeight(34);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setGridColor(ThemeColors.BORDER_LIGHT);
        tbl.setSelectionBackground(ThemeColors.PRIMARY_SOFT);
        tbl.setSelectionForeground(ThemeColors.TEXT_PRIMARY);

        tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tbl.getTableHeader().setBackground(ThemeColors.PRIMARY_TINT);
        tbl.getTableHeader().setForeground(ThemeColors.TEXT_PRIMARY);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(65);
        tbl.getColumnModel().getColumn(0).setCellRenderer(center);

        return tbl;
    }

    // TAB 4: QUẢN LÝ KHÁCH HÀNG THÀNH VIÊN & ĐIỂM VIP (TÌM KIẾM + THÊM / SỬA / XÓA)
    private JPanel taoTabQuanLyKhachHang() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pnlToolbar.setOpaque(false);

        txtTimKhachHang = new JTextField(18);
        txtTimKhachHang.setPreferredSize(new Dimension(230, 36));
        txtTimKhachHang.putClientProperty("JTextField.placeholderText", "Tìm theo SĐT, họ tên, mã KH...");
        txtTimKhachHang.putClientProperty("JTextField.leadingIcon", IconHelper.getIcon(IconHelper.SEARCH, 15, ThemeColors.TEXT_MUTED));
        txtTimKhachHang.setBorder(ThemeColors.createInputBorder());

        cboLocHangKhach = new JComboBox<>(new String[]{
                "Tất cả khách hàng",
                "Khách cũ - VIP Kim Cương (>= 100 điểm)",
                "Khách cũ - Hạng Vàng (50 - 99 điểm)",
                "Khách cũ - Hạng Bạc (20 - 49 điểm)",
                "Khách hàng Mới (< 20 điểm)"
        });
        cboLocHangKhach.setPreferredSize(new Dimension(245, 36));
        cboLocHangKhach.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton btnThemKH = ThemeColors.createPrimaryButton("+ Thêm Khách mới",
                IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        JButton btnSuaKH = ThemeColors.createSecondaryButton("Sửa thông tin KH",
                IconHelper.getIcon(IconHelper.EDIT, 14, ThemeColors.PRIMARY_ACTIVE));
        JButton btnXoaKH = ThemeColors.createSecondaryButton("Xóa KH",
                IconHelper.getIcon(IconHelper.TRASH, 14, ThemeColors.DANGER));
        btnXoaKH.setForeground(ThemeColors.DANGER);
        JButton btnLamMoiKH = ThemeColors.createSecondaryButton("Làm mới",
                IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        boolean duocCapNhatKhach = utils.UserSession.isQuanLy()
                || utils.UserSession.isBanHang() || utils.UserSession.isThuNgan();
        btnThemKH.setEnabled(duocCapNhatKhach);
        btnSuaKH.setEnabled(duocCapNhatKhach);
        btnXoaKH.setEnabled(utils.UserSession.isQuanLy());

        txtTimKhachHang.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { napDuLieuKhachHang(); }
            public void removeUpdate(DocumentEvent e) { napDuLieuKhachHang(); }
            public void changedUpdate(DocumentEvent e) { napDuLieuKhachHang(); }
        });
        cboLocHangKhach.addActionListener(e -> napDuLieuKhachHang());

        btnThemKH.addActionListener(e -> moDialogThemKhachHang());
        btnSuaKH.addActionListener(e -> moDialogSuaKhachHang());
        btnXoaKH.addActionListener(e -> xoaKhachHangDangChon());
        btnLamMoiKH.addActionListener(e -> {
            txtTimKhachHang.setText("");
            cboLocHangKhach.setSelectedIndex(0);
            napDuLieuKhachHang();
        });

        pnlToolbar.add(new JLabel("Tìm KH:"));
        pnlToolbar.add(txtTimKhachHang);
        pnlToolbar.add(new JLabel("Phân loại:"));
        pnlToolbar.add(cboLocHangKhach);
        pnlToolbar.add(btnThemKH);
        pnlToolbar.add(btnSuaKH);
        pnlToolbar.add(btnXoaKH);
        pnlToolbar.add(btnLamMoiKH);

        String[] cols = {"Mã KH", "Họ và tên khách hàng", "Số điện thoại", "Email nhận tin", "Địa chỉ liên hệ", "Điểm tích lũy", "Phân loại", "Hạng thẻ", "Ưu đãi quy đổi"};
        modelKhachHang = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblKhachHang = taoBangChuan(modelKhachHang);
        napDuLieuKhachHang();

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblKhachHang), BorderLayout.CENTER);
        return pnl;
    }

    public void napDuLieuKhachHang() {
        if (modelKhachHang == null) return;
        modelKhachHang.setRowCount(0);
        String kw = txtTimKhachHang != null ? txtTimKhachHang.getText().trim() : "";
        int filterIdx = cboLocHangKhach != null ? cboLocHangKhach.getSelectedIndex() : 0;

        List<KhachHang> ds = BanHangBus.timKiemGoiYKhachHang(kw);
        for (KhachHang kh : ds) {
            int diem = kh.getDiemTichLuy();
            if (filterIdx == 1 && diem < 100) continue;
            if (filterIdx == 2 && (diem < 50 || diem >= 100)) continue;
            if (filterIdx == 3 && (diem < 20 || diem >= 50)) continue;
            if (filterIdx == 4 && diem >= 20) continue;

            String phanLoai = diem >= 20 ? "Khách quen (Khách cũ)" : "Khách hàng Mới";
            String hangThe = BanHangBus.xepHangThanhVien(diem);
            String uuDai = String.format("Quy đổi tối đa %,d đ (%d điểm)", diem * 1000L, diem);

            modelKhachHang.addRow(new Object[]{
                    kh.getMaKhachHang(),
                    kh.getHoTen(),
                    kh.getSoDienThoai(),
                    (kh.getEmail() != null && !kh.getEmail().isEmpty()) ? kh.getEmail() : "(chưa có)",
                    (kh.getDiaChi() != null && !kh.getDiaChi().isEmpty()) ? kh.getDiaChi() : "(chưa có)",
                    diem + " điểm",
                    phanLoai,
                    hangThe,
                    uuDai
            });
        }
    }

    private void moDialogThemKhachHang() {
        boolean isManager = utils.UserSession.isQuanLy();
        JTextField txtMa = new JTextField(BanHangBus.sinhMaKhachHangMoi());
        txtMa.setEditable(false);
        txtMa.setFocusable(false);
        txtMa.setBackground(new Color(0xF1, 0xF5, 0xF9));
        JTextField txtHoTen = new JTextField();
        JTextField txtSdt = new JTextField();
        JTextField txtDiem = new JTextField("0");
        txtDiem.setEditable(isManager);
        if (!isManager) {
            txtDiem.setFocusable(false);
            txtDiem.setBackground(new Color(0xF1, 0xF5, 0xF9));
            txtDiem.setToolTipText("Chỉ Quản lý mới có quyền điều chỉnh điểm thủ công");
        }
        JTextField txtEmail = new JTextField(); // thêm ô nhập email để gửi thông báo lịch hẹn
        JTextField txtDiaChi = new JTextField();

        Object[] msg = {
                "Mã khách hàng (Tự động):", txtMa,
                "Họ và tên khách hàng (*):", txtHoTen,
                "Số điện thoại (10 số) (*):", txtSdt,
                "Email nhận thông báo lịch & tiêm phòng:", txtEmail,
                "Địa chỉ liên hệ nhà khách:", txtDiaChi,
                "Điểm tích lũy khởi tạo" + (isManager ? ":" : " (Chỉ xem - Quyền Quản lý mới được sửa):"), txtDiem
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "THÊM KHÁCH HÀNG THÀNH VIÊN MỚI", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String ten = txtHoTen.getText().trim();
            String sdt = txtSdt.getText().trim();
            if (ten.isEmpty() || !sdt.matches("^0\\d{9}$")) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Họ tên và Số điện thoại hợp lệ (10 chữ số bắt đầu bằng 0)!",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (ten.contains("<") || ten.contains(">")) {
                JOptionPane.showMessageDialog(this, "Họ tên không được chứa ký tự đặc biệt (<, >)!",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String email = txtEmail.getText().trim();
            if (!email.isEmpty() && (email.length() > 100 || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
                JOptionPane.showMessageDialog(this, "Địa chỉ Email không hợp lệ hoặc vượt quá 100 ký tự!",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String diaChi = txtDiaChi.getText().trim();
            if (diaChi.length() > 255) {
                JOptionPane.showMessageDialog(this, "Địa chỉ không được vượt quá 255 ký tự!",
                        "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int diem = 0;
            if (isManager) {
                try {
                    diem = Integer.parseInt(txtDiem.getText().trim());
                    if (diem < 0 || diem > 5000) {
                        JOptionPane.showMessageDialog(this, "Điểm khởi tạo cho khách hàng mới phải từ 0 đến 5.000 điểm!",
                                "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Điểm tích lũy phải là số nguyên hợp lệ!",
                            "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            KhachHang khSaved = BanHangBus.luuHoacCapNhatKhachHang(sdt, ten, diem, email, diaChi);
            if (khSaved != null) {
                napDuLieuKhachHang();
                JOptionPane.showMessageDialog(this, "Đã lưu hồ sơ khách hàng [" + ten + " - " + sdt + "] thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể lưu hồ sơ khách hàng vào CSDL! Vui lòng kiểm tra lại SĐT hoặc kết nối.",
                        "Lỗi lưu trữ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void moDialogSuaKhachHang() {
        int row = tblKhachHang.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 khách hàng trên bảng để chỉnh sửa thông tin!",
                    "Chưa chọn khách hàng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean isManager = utils.UserSession.isQuanLy();
        String maKH = modelKhachHang.getValueAt(row, 0).toString();
        String tenCu = modelKhachHang.getValueAt(row, 1).toString();
        String sdtCu = modelKhachHang.getValueAt(row, 2).toString();
        String emailCu = modelKhachHang.getValueAt(row, 3).toString().replace("(chưa có)", "");
        String diaChiCu = modelKhachHang.getValueAt(row, 4).toString().replace("(chưa có)", "");
        String diemCuStr = modelKhachHang.getValueAt(row, 5).toString().replaceAll("\\D+", "");
        int diemCu = diemCuStr.isEmpty() ? 0 : Integer.parseInt(diemCuStr);

        JTextField txtHoTen = new JTextField(tenCu);
        JTextField txtSdt = new JTextField(sdtCu);
        JTextField txtEmail = new JTextField(emailCu);
        JTextField txtDiaChi = new JTextField(diaChiCu);
        JTextField txtDiem = new JTextField(String.valueOf(diemCu));
        txtDiem.setEditable(isManager);
        if (!isManager) {
            txtDiem.setFocusable(false);
            txtDiem.setBackground(new Color(0xF1, 0xF5, 0xF9));
            txtDiem.setToolTipText("Chỉ Quản lý mới có quyền điều chỉnh điểm thủ công");
        }

        Object[] msg = {
                "Mã khách hàng: " + maKH,
                "Họ và tên khách hàng (*):", txtHoTen,
                "Số điện thoại (10 số) (*):", txtSdt,
                "Email nhận thông báo:", txtEmail,
                "Địa chỉ nhà khách:", txtDiaChi,
                "Điểm tích lũy hiện có" + (isManager ? ":" : " (Chỉ xem - Quyền Quản lý mới được sửa):"), txtDiem
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "CẬP NHẬT THÔNG TIN KHÁCH HÀNG " + maKH, JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String tenMoi = txtHoTen.getText().trim();
            String sdtMoi = txtSdt.getText().trim();
            if (tenMoi.isEmpty() || !sdtMoi.matches("^0\\d{9}$")) {
                JOptionPane.showMessageDialog(this, "Họ tên không được để trống và SĐT phải gồm 10 chữ số bắt đầu bằng 0!",
                        "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tenMoi.contains("<") || tenMoi.contains(">")) {
                JOptionPane.showMessageDialog(this, "Họ tên không được chứa ký tự đặc biệt (<, >)!",
                        "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String emailMoi = txtEmail.getText().trim();
            if (!emailMoi.isEmpty() && (emailMoi.length() > 100 || !emailMoi.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
                JOptionPane.showMessageDialog(this, "Địa chỉ Email không hợp lệ hoặc vượt quá 100 ký tự!",
                        "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String diaChiMoi = txtDiaChi.getText().trim();
            if (diaChiMoi.length() > 255) {
                JOptionPane.showMessageDialog(this, "Địa chỉ không được vượt quá 255 ký tự!",
                        "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int diemMoi = diemCu;
            if (isManager) {
                try {
                    diemMoi = Integer.parseInt(txtDiem.getText().trim());
                    if (diemMoi < 0) {
                        JOptionPane.showMessageDialog(this, "Điểm tích lũy phải là số nguyên không âm!",
                                "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Điểm tích lũy phải là số nguyên hợp lệ!",
                            "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            if (BanHangBus.capNhatThongTinKhachHang(maKH, tenMoi, sdtMoi, diemMoi, emailMoi, diaChiMoi)) {
                napDuLieuKhachHang();
                JOptionPane.showMessageDialog(this, "Đã cập nhật thông tin khách hàng " + maKH + " thành công!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể cập nhật khách hàng " + maKH + " (SĐT có thể đã tồn tại hoặc lỗi CSDL)!",
                        "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void xoaKhachHangDangChon() {
        int row = tblKhachHang.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 khách hàng trên bảng để xóa!",
                    "Chưa chọn khách hàng", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maKH = modelKhachHang.getValueAt(row, 0).toString();
        String tenKH = modelKhachHang.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa khách hàng [" + maKH + " - " + tenKH + "] khỏi danh sách thành viên?",
                "Xác nhận xóa khách hàng", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (BanHangBus.xoaKhachHang(maKH)) {
                napDuLieuKhachHang();
                JOptionPane.showMessageDialog(this, "Đã xóa khách hàng [" + maKH + "] khỏi hệ thống.",
                        "Đã xóa", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa khách hàng [" + maKH + "] (đang có hóa đơn/lịch hẹn liên kết hoặc lỗi CSDL)!",
                        "Không thể xóa", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // TAB 5: QUẢN LÝ THẺ HỘI VIÊN & GÓI DỊCH VỤ SPA PASS (PUNCH CARD TRẢ TRƯỚC)
    private JPanel taoTabQuanLyTheHoiVien() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        txtTimTheHoiVien = new JTextField(18);
        txtTimTheHoiVien.setPreferredSize(new Dimension(240, 36));
        txtTimTheHoiVien.putClientProperty("JTextField.placeholderText", "Tìm theo SĐT, tên khách, mã thẻ...");
        txtTimTheHoiVien.putClientProperty("JTextField.leadingIcon", IconHelper.getIcon(IconHelper.SEARCH, 15, ThemeColors.TEXT_MUTED));
        txtTimTheHoiVien.setBorder(ThemeColors.createInputBorder());

        cboLocTrangThaiThe = new JComboBox<>(new String[]{"Tất cả trạng thái", "Đang hoạt động", "Đã hết lượt", "Hết hạn sử dụng"});
        cboLocTrangThaiThe.setPreferredSize(new Dimension(170, 36));
        cboLocTrangThaiThe.setBackground(ThemeColors.SURFACE);

        JButton btnPhatHanhThe = ThemeColors.createPrimaryButton("Phát hành Thẻ mới", IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        JButton btnNapBuoi = ThemeColors.createSecondaryButton("Nạp thêm / Gia hạn buổi", IconHelper.getIcon(IconHelper.EDIT, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnLamMoiThe = ThemeColors.createSecondaryButton("Làm mới", IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        btnPhatHanhThe.setToolTipText("Kích hoạt thẻ Spa Pass gắn với hóa đơn đã thanh toán tại POS");
        btnNapBuoi.setToolTipText("Nạp thêm buổi hoặc gia hạn hạn dùng cho thẻ (Chỉ Quản lý)");
        btnPhatHanhThe.setEnabled(utils.UserSession.isQuanLy() || utils.UserSession.isBanHang() || utils.UserSession.isThuNgan());
        btnNapBuoi.setEnabled(utils.UserSession.isQuanLy());

        txtTimTheHoiVien.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { napDuLieuTheHoiVien(); }
            public void removeUpdate(DocumentEvent e) { napDuLieuTheHoiVien(); }
            public void changedUpdate(DocumentEvent e) { napDuLieuTheHoiVien(); }
        });
        cboLocTrangThaiThe.addActionListener(e -> napDuLieuTheHoiVien());

        btnPhatHanhThe.addActionListener(e -> moDialogPhatHanhTheMoi());
        btnNapBuoi.addActionListener(e -> moDialogGiaHanHoacNapBuoi());
        btnLamMoiThe.addActionListener(e -> {
            txtTimTheHoiVien.setText("");
            cboLocTrangThaiThe.setSelectedIndex(0);
            napDuLieuTheHoiVien();
        });

        pnlToolbar.add(new JLabel("Tìm kiếm:"));
        pnlToolbar.add(txtTimTheHoiVien);
        pnlToolbar.add(new JLabel("Trạng thái:"));
        pnlToolbar.add(cboLocTrangThaiThe);
        pnlToolbar.add(btnPhatHanhThe);
        pnlToolbar.add(btnNapBuoi);
        pnlToolbar.add(btnLamMoiThe);

        String[] cols = {"Mã Thẻ", "Tên khách hàng", "Số điện thoại", "Tên gói dịch vụ", "Tổng buổi", "Đã dùng", "Còn lại", "Đơn giá gói", "Ngày kích hoạt", "Hạn sử dụng", "Trạng thái"};
        modelTheHoiVien = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tblTheHoiVien = taoBangChuan(modelTheHoiVien);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tblTheHoiVien.getColumnModel().getColumn(4).setCellRenderer(center);
        tblTheHoiVien.getColumnModel().getColumn(5).setCellRenderer(center);
        tblTheHoiVien.getColumnModel().getColumn(6).setCellRenderer(center);
        tblTheHoiVien.getColumnModel().getColumn(8).setCellRenderer(center);
        tblTheHoiVien.getColumnModel().getColumn(9).setCellRenderer(center);

        tblTheHoiVien.getColumnModel().getColumn(10).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(JLabel.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String st = value != null ? value.toString() : "";
                if ("ĐANG HOẠT ĐỘNG".equalsIgnoreCase(st)) {
                    lbl.setForeground(new Color(5, 150, 105)); // Emerald
                } else if ("ĐÃ HẾT LƯỢT".equalsIgnoreCase(st) || "ĐÃ HẾT BUỔI".equalsIgnoreCase(st)) {
                    lbl.setForeground(new Color(220, 38, 38)); // Red
                } else {
                    lbl.setForeground(new Color(217, 119, 6)); // Amber
                }
                return lbl;
            }
        });

        napDuLieuTheHoiVien();

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblTheHoiVien), BorderLayout.CENTER);
        return pnl;
    }

    public void napDuLieuTheHoiVien() {
        if (modelTheHoiVien == null) return;
        modelTheHoiVien.setRowCount(0);
        String kw = txtTimTheHoiVien != null ? txtTimTheHoiVien.getText().trim().toLowerCase() : "";
        int filterIdx = cboLocTrangThaiThe != null ? cboLocTrangThaiThe.getSelectedIndex() : 0;

        List<TheSpaPass> dsThe = SpaPassBus.layTatCaThe();
        for (TheSpaPass the : dsThe) {
            SpaPassBus.capNhatTrangThai(the); // goi qua bus cap nhat trang thai the
            String st = the.getTrangThai();

            if (filterIdx == 1 && !"ĐANG HOẠT ĐỘNG".equalsIgnoreCase(st)) continue;
            if (filterIdx == 2 && !"ĐÃ HẾT LƯỢT".equalsIgnoreCase(st) && !"ĐÃ HẾT BUỔI".equalsIgnoreCase(st)) continue;
            if (filterIdx == 3 && !"HẾT HẠN SỬ DỤNG".equalsIgnoreCase(st)) continue;

            if (!kw.isEmpty()) {
                boolean match = (the.getMaThe() != null && the.getMaThe().toLowerCase().contains(kw))
                        || (the.getTenKhachHang() != null && the.getTenKhachHang().toLowerCase().contains(kw))
                        || (the.getSdtKhachHang() != null && the.getSdtKhachHang().contains(kw))
                        || (the.getTenGoi() != null && the.getTenGoi().toLowerCase().contains(kw));
                if (!match) continue;
            }

            modelTheHoiVien.addRow(new Object[]{
                    the.getMaThe(),
                    the.getTenKhachHang(),
                    the.getSdtKhachHang(),
                    the.getTenGoi(),
                    the.getTongSoBuoi() + " buổi",
                    the.getSoBuoiDaDung() + " buổi",
                    SpaPassBus.tinhSoBuoiConLai(the) + " buổi",
                    String.format("%,d đ", the.getDonGiaGoi()),
                    the.getNgayKichHoat() != null ? the.getNgayKichHoat().format(df) : "",
                    the.getNgayHetHan() != null ? the.getNgayHetHan().format(df) : "",
                    st
            });
        }
    }

    private void moDialogPhatHanhTheMoi() {
        List<GoiSpaPass> dsGoi;
        try {
            dsGoi = new dao.GoiSpaPassDAO().getAllGoiSpaPass();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể tải danh sách gói Spa Pass từ CSDL: " + ex.getMessage(),
                    "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (dsGoi == null || dsGoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hiện chưa có gói Spa Pass nào đang hoạt động trong CSDL!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField txtMaHoaDon = new JTextField();
        txtMaHoaDon.putClientProperty("JTextField.placeholderText", "Nhập mã hóa đơn đã thanh toán tại POS (vd: HD...)");
        JTextField txtSdt = new JTextField();
        JTextField txtHoTen = new JTextField();
        JComboBox<GoiSpaPass> cboGoi = new JComboBox<>(dsGoi.toArray(new GoiSpaPass[0]));
        cboGoi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof GoiSpaPass) {
                    GoiSpaPass g = (GoiSpaPass) value;
                    long gia = g.getDonGiaGoi() != null ? g.getDonGiaGoi().longValue() : 0L;
                    setText(String.format("%s (%d buổi - %,d đ - %d ngày)", g.getTenGoi(), g.getSoBuoi(), gia, g.getThoiHanNgay()));
                }
                return this;
            }
        });

        txtSdt.getDocument().addDocumentListener(new DocumentListener() {
            private void lookup() {
                String s = txtSdt.getText().trim();
                if (s.matches("^0\\d{9}$")) {
                    List<KhachHang> ds = BanHangBus.timKiemGoiYKhachHang(s);
                    for (KhachHang kh : ds) {
                        if (s.equals(kh.getSoDienThoai())) {
                            txtHoTen.setText(kh.getHoTen());
                            break;
                        }
                    }
                }
            }
            public void insertUpdate(DocumentEvent e) { lookup(); }
            public void removeUpdate(DocumentEvent e) { lookup(); }
            public void changedUpdate(DocumentEvent e) { lookup(); }
        });

        Object[] msg = {
                "Lưu ý: Chỉ kích hoạt khi khách đã thanh toán gói tại POS (hóa đơn 'Đã thanh toán').\nĐể bán gói mới, vui lòng thực hiện tại quầy Bán hàng POS.",
                "Mã hóa đơn đã thanh toán (*):", txtMaHoaDon,
                "Số điện thoại khách hàng (10 số) (*):", txtSdt,
                "Họ và tên khách hàng (*):", txtHoTen,
                "Loại gói Spa Pass phát hành (*):", cboGoi
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "PHÁT HÀNH THẺ HỘI VIÊN / SPA PASS MỚI", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String maHoaDon = txtMaHoaDon.getText().trim();
            String sdt = txtSdt.getText().trim();
            String ten = txtHoTen.getText().trim();
            GoiSpaPass goiChon = (GoiSpaPass) cboGoi.getSelectedItem();
            if (maHoaDon.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Bắt buộc nhập Mã hóa đơn đã thanh toán tại POS! Không cho phép phát hành thẻ miễn phí.",
                        "Thiếu hóa đơn thanh toán", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (ten.isEmpty() || !sdt.matches("^0\\d{9}$") || goiChon == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập Họ tên, Số điện thoại 10 chữ số hợp lệ và chọn Gói Spa Pass!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long donGia = goiChon.getDonGiaGoi() != null ? goiChon.getDonGiaGoi().longValue() : 0L;
            TheSpaPass theMoi = SpaPassBus.kichHoatTheMoi(sdt, ten, goiChon.getTenGoi(), goiChon.getSoBuoi(), donGia, maHoaDon);
            napDuLieuTheHoiVien();
            if (theMoi != null) {
                JOptionPane.showMessageDialog(this,
                        "Phát hành Thẻ Spa Pass thành công!\n"
                                + "- Mã thẻ: " + theMoi.getMaThe() + "\n"
                                + "- Hóa đơn kích hoạt: " + theMoi.getMaHoaDonKichHoat() + "\n"
                                + "- Khách hàng: " + theMoi.getTenKhachHang() + " (" + theMoi.getSdtKhachHang() + ")\n"
                                + "- Gói dịch vụ: " + theMoi.getTenGoi() + " (" + theMoi.getTongSoBuoi() + " buổi)\n"
                                + "- Hạn sử dụng: Đến ngày " + theMoi.getNgayHetHanStr(),
                        "Phát hành thành công", JOptionPane.INFORMATION_MESSAGE);
            } else {
                String err = SpaPassBus.getLastError();
                JOptionPane.showMessageDialog(this,
                        (err != null && !err.isBlank()) ? err : "Không thể phát hành thẻ. Vui lòng kiểm tra lại hóa đơn và kết nối CSDL!",
                        "Lỗi phát hành thẻ", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void moDialogGiaHanHoacNapBuoi() {
        int row = tblTheHoiVien.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 thẻ trên bảng để nạp thêm hoặc gia hạn!", "Chưa chọn thẻ", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String maThe = modelTheHoiVien.getValueAt(row, 0).toString();
        String tenKhach = modelTheHoiVien.getValueAt(row, 1).toString();
        TheSpaPass the = SpaPassBus.timTheTheoMa(maThe);
        if (the == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin thẻ: " + maThe, "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextField txtMaHoaDon = new JTextField();
        txtMaHoaDon.putClientProperty("JTextField.placeholderText", "Nhập mã hóa đơn đã thanh toán tại POS (vd: HD...)");
        JTextField txtSoBuoiNap = new JTextField("5");
        JTextField txtSoNgayGiaHan = new JTextField("60");

        Object[] msg = {
                "Mã thẻ: " + the.getMaThe() + " - Khách hàng: " + tenKhach,
                "Số buổi hiện tại: " + SpaPassBus.tinhSoBuoiConLai(the) + "/" + the.getTongSoBuoi() + " buổi (Hạn: " + the.getNgayHetHanStr() + ")",
                "Lưu ý: Chỉ nạp buổi / gia hạn khi khách đã thanh toán tại POS (không cho phép cộng miễn phí).",
                "Mã hóa đơn đã thanh toán (*):", txtMaHoaDon,
                "Số buổi nạp thêm:", txtSoBuoiNap,
                "Số ngày gia hạn thêm (ngày):", txtSoNgayGiaHan
        };

        int opt = JOptionPane.showConfirmDialog(this, msg, "NẠP THÊM BUỔI & GIA HẠN THẺ SPA PASS", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String maHoaDon = txtMaHoaDon.getText().trim();
            if (maHoaDon.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Bắt buộc nhập Mã hóa đơn đã thanh toán tại POS! Không cho phép nạp thêm buổi miễn phí.",
                        "Thiếu hóa đơn thanh toán", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                int buoi = Integer.parseInt(txtSoBuoiNap.getText().trim());
                int ngay = Integer.parseInt(txtSoNgayGiaHan.getText().trim());
                if (buoi <= 0 && ngay <= 0) {
                    JOptionPane.showMessageDialog(this, "Vui lòng nhập số buổi nạp hoặc số ngày gia hạn lớn hơn 0!", "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                boolean ok = SpaPassBus.napThemBuoiChoThe(maThe, buoi, ngay, maHoaDon);
                if (ok) {
                    napDuLieuTheHoiVien();
                    TheSpaPass theCapNhat = SpaPassBus.timTheTheoMa(maThe);
                    JOptionPane.showMessageDialog(this,
                            "Đã nạp thêm " + buoi + " buổi và gia hạn " + ngay + " ngày cho thẻ [" + maThe + "] thành công!\n"
                                    + "- Hóa đơn đối soát: " + maHoaDon + "\n"
                                    + "- Số buổi khả dụng mới: " + (theCapNhat != null ? SpaPassBus.tinhSoBuoiConLai(theCapNhat) + "/" + theCapNhat.getTongSoBuoi() : SpaPassBus.tinhSoBuoiConLai(the)) + " buổi\n"
                                    + "- Hạn sử dụng mới: " + (theCapNhat != null ? theCapNhat.getNgayHetHanStr() : the.getNgayHetHanStr()),
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    String err = SpaPassBus.getLastError();
                    JOptionPane.showMessageDialog(this,
                            (err != null && !err.isBlank()) ? err : "Nạp thêm buổi không thành công. Vui lòng kiểm tra mã hóa đơn!",
                            "Lỗi nạp buổi", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số buổi và số ngày phải là số nguyên dương hợp lệ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // hàm gửi email nhắc lịch tiêm phòng dại hoặc tái chủng 7 bệnh cho chủ thú cưng
    private void guiEmailNhacTiemPhongThuCung() {
        int row = tblSucKhoe != null ? tblSucKhoe.getSelectedRow() : -1;
        if (row < 0 || row >= dsSucKhoeHienTai.size()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn 1 hồ sơ sức khỏe trên bảng để gửi email nhắc tiêm phòng!",
                    "Chưa chọn hồ sơ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        HoSoSucKhoe sk = dsSucKhoeHienTai.get(row);
        if (sk.getNgayKiemTra() == null) {
            JOptionPane.showMessageDialog(this,
                    "Hồ sơ sức khỏe [" + sk.getMaSucKhoe() + "] chưa có ngày kiểm tra để tính lịch tái chủng!",
                    "Thiếu dữ liệu ngày khám", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String maThuCung = sk.getThuCung() != null ? sk.getThuCung().getMaThuCung() : null;
        HoSoThuCung hsChon = controller.layHoSoTheoMaThuCung(maThuCung);
        if (hsChon == null) {
            JOptionPane.showMessageDialog(this,
                    "Không tìm thấy hồ sơ chủ nuôi cho thú cưng [" + maThuCung + "]!",
                    "Không tìm thấy hồ sơ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tenBe = hsChon.getThuCung() != null ? hsChon.getThuCung().getTenThuCung() : "Bé cưng";
        String tenChu = hsChon.getKhachHang() != null ? hsChon.getKhachHang().getHoTen() : "Quý khách";
        String emailChu = (hsChon.getKhachHang() != null && hsChon.getKhachHang().getEmail() != null)
                ? hsChon.getKhachHang().getEmail().trim() : "";

        if (emailChu.isEmpty() || !emailChu.contains("@")) {
            JOptionPane.showMessageDialog(this,
                    "Khách hàng [" + tenChu + "] chưa có địa chỉ Email hợp lệ! Vui lòng cập nhật Email ở tab 'Khách hàng Thành viên' trước khi gửi.",
                    "Thiếu Email khách hàng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate hanTaiChungDate = deriveNgayTaiChung(sk);
        String hanTaiChung = hanTaiChungDate.format(df);
        String tenMuiTiem = sk.isTiemPhongDai()
                ? "Vaccine Phòng Dại & Mũi 7 Bệnh Tổng Hợp (Tái chủng định kỳ)"
                : "Vaccine Phòng Dại (Chưa tiêm / Cần tiêm bổ sung)";
        String tieuDe = "[Mio Pet Clinic] Nhắc Lịch Tái Chủng Vaccine Định Kỳ Cho Bé " + tenBe;
        String html = utils.EmailThongBaoHelper.taoEmailNhacTiemPhong(
                tenChu, tenBe, tenMuiTiem, hanTaiChung, "MIOHEALTH10");

        utils.EmailThongBaoHelper.moHopThoaiGuiEmail(SwingUtilities.getWindowAncestor(this), emailChu, tieuDe, html);
    }

    private LocalDate deriveNgayTaiChung(HoSoSucKhoe sk) {
        if (sk.isTiemPhongDai()) {
            return sk.getNgayKiemTra().toLocalDate().plusYears(1);
        }
        String ghiChu = sk.getGhiChuTheTrang();
        if (ghiChu != null && !ghiChu.isBlank()) {
            Matcher m = Pattern.compile("\\b(\\d{2}/\\d{2}/\\d{4})\\b").matcher(ghiChu);
            DateTimeFormatter strictDf = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
            while (m.find()) {
                try {
                    return LocalDate.parse(m.group(1), strictDf);
                } catch (DateTimeParseException ignored) {}
            }
        }
        return sk.getNgayKiemTra().toLocalDate().plusDays(14);
    }


    @Override
    public void removeNotify() {
        super.removeNotify();
        if (timerDebounceSearch != null && timerDebounceSearch.isRunning()) {
            timerDebounceSearch.stop();
        }
    }

}