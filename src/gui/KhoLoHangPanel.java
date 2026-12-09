package gui;

import utils.IconHelper;
import utils.ThemeColors;
import utils.UserSession;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Panel Quản lý Kho, Sản phẩm, Đơn vị tính quy đổi và Lô hàng FEFO.
 * Thiết kế giao diện tông Warm Peach / Soft Apricot, tích hợp Lucide Icons đồng bộ.
 * Hỗ trợ kết nối trực tiếp với NhapSanPhamVaLoHangDialog và ThietLapQuyDoiDialog.
 */
/*
 * MỤC LỤC CHỨC NĂNG — KhoLoHangPanel
 * - Dựng 3 Tab Kho                : taoTabSanPhamDonVi(), taoTabLoHangFEFO(), taoTabDiemDatHangROP()
 * - Xuất / Nhập tồn theo FEFO     : truTonKhoTheoFEFO(), congTonKho(), tinhToanDanhSachROP()
 * - Mở Dialog & Đồng bộ           : moDialogNhapHang(), moDialogQuyDoi(), moDialogDeXuatNhapHang() -> KhoLoHangBus -> SanPhamDAO / LoHangDAO
 */
public class KhoLoHangPanel extends JPanel {

    public static class LoHangRecord {
        public String soLo;
        public String maSP;
        public String tenSP;
        public String nhaCungCap;
        public String ngaySX;
        public String hanSD;
        public String ngayNhap = "";
        public String giaNhap;
        public int soLuongNhap;
        public int soLuongTon;
        public String donVi;
        public String trangThaiFEFO;

        public LoHangRecord(String soLo, String maSP, String tenSP, String nhaCungCap, String ngaySX, String hanSD, String giaNhap, int soLuongNhap, int soLuongTon, String donVi, String trangThaiFEFO) {
            this(soLo, maSP, tenSP, nhaCungCap, ngaySX, hanSD, "", giaNhap, soLuongNhap, soLuongTon, donVi, trangThaiFEFO);
        }

        public LoHangRecord(String soLo, String maSP, String tenSP, String nhaCungCap, String ngaySX, String hanSD, String ngayNhap, String giaNhap, int soLuongNhap, int soLuongTon, String donVi, String trangThaiFEFO) {
            this.soLo = soLo;
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.nhaCungCap = nhaCungCap;
            this.ngaySX = ngaySX;
            this.hanSD = hanSD;
            this.ngayNhap = ngayNhap != null ? ngayNhap : "";
            this.giaNhap = giaNhap;
            this.soLuongNhap = soLuongNhap;
            this.soLuongTon = soLuongTon;
            this.donVi = donVi;
            this.trangThaiFEFO = trangThaiFEFO;
        }
    }

    private static final List<LoHangRecord> DANH_SACH_LO_HANG = new ArrayList<>();
    private static final List<KhoLoHangPanel> INSTANCES = new ArrayList<>();

    private static String xacDinhTrangThaiFEFO(java.time.LocalDate hanSuDung, int soLuongTon) {
        if (soLuongTon <= 0) return "ĐÃ HẾT TỒN LÔ";
        long days = hanSuDung != null ? java.time.temporal.ChronoUnit.DAYS.between(java.time.LocalDate.now(), hanSuDung) : 999;
        if (days < 0) return "ĐÃ HẾT HẠN SỬ DỤNG";
        if (days == 0) return "CẬN DATE NGUY CẤP (0 ngày - Hôm nay) - CẦN THANH LÝ";
        if (days <= 30) return "CẬN DATE NGUY CẤP (" + days + " ngày) - CẦN THANH LÝ";
        if (days <= 60) return "CẬN DATE (" + days + " ngày) - ƯU TIÊN XUẤT SỚM";
        return "HẠN DÙNG AN TOÀN (> 60 ngày)";
    }

    private static void khoiTaoLoHangMacDinhNeuCan() {
        if (DANH_SACH_LO_HANG.isEmpty()) {
            try {
                bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
                List<entity.LoHang> dbList = khoBus.layDanhSachLoHang();
                DateTimeFormatter dtfNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                DateTimeFormatter dtfNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                if (dbList != null && !dbList.isEmpty()) {
                    for (entity.LoHang lh : dbList) {
                        String nsxStr = lh.getNgaySanXuat() != null ? lh.getNgaySanXuat().format(dtfNgay) : "";
                        String hsdStr = lh.getHanSuDung() != null ? lh.getHanSuDung().format(dtfNgay) : "";
                        String ngayNhapStr = lh.getNgayNhap() != null ? lh.getNgayNhap().format(dtfNgayGio) : "";
                        String fefo = xacDinhTrangThaiFEFO(lh.getHanSuDung(), lh.getSoLuongTon());

                        String dvtCoSo = (lh.getSanPham() != null && lh.getSanPham().getDonViCoSo() != null && !lh.getSanPham().getDonViCoSo().isEmpty())
                                ? lh.getSanPham().getDonViCoSo() : "Đơn vị";
                        DANH_SACH_LO_HANG.add(new LoHangRecord(
                                lh.getSoLo(),
                                lh.getSanPham() != null ? lh.getSanPham().getMaSanPham() : "",
                                lh.getSanPham() != null ? lh.getSanPham().getTenSanPham() : "",
                                lh.getNhaCungCap() != null ? lh.getNhaCungCap().getTenNhaCungCap() : "",
                                nsxStr,
                                hsdStr,
                                ngayNhapStr,
                                String.format("%,d đ", lh.getDonGiaNhapCoSo() != null ? lh.getDonGiaNhapCoSo().longValue() : 0L),
                                lh.getSoLuongNhap(),
                                lh.getSoLuongTon(),
                                dvtCoSo,
                                fefo
                        ));
                    }
                }
            } catch (Exception e) {
                System.err.println("[KhoLoHangPanel] Lỗi nạp lô hàng CSDL: " + e.getMessage());
            }
        }
    }

    public static List<LoHangRecord> layDanhSachLoHangFEFO() {
        khoiTaoLoHangMacDinhNeuCan();
        return DANH_SACH_LO_HANG;
    }

    public static int demSoLoCanhBaoFEFO() {
        return new bus.KhoLoHangBus().demSoLoCanhBaoHanDung();
    }

    public static void dongBoLoHangTuDatabase() {
        DANH_SACH_LO_HANG.clear();
        khoiTaoLoHangMacDinhNeuCan();
        for (KhoLoHangPanel inst : new ArrayList<>(INSTANCES)) {
            if (inst.isDisplayable() || inst.getParent() != null) {
                inst.lamMoiBangLoHang();
                inst.lamMoiBangSanPhamTuDatabase();
                inst.lamMoiBangROP();
            } else {
                INSTANCES.remove(inst);
            }
        }
    }

    public static void truTonKhoTheoFEFO(String maSP, int soLuongMua) {
        if (maSP == null || soLuongMua <= 0) return;
        khoiTaoLoHangMacDinhNeuCan();
        int canTru = soLuongMua;
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        java.time.LocalDate today = java.time.LocalDate.now();
        DateTimeFormatter dtfNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (LoHangRecord lo : DANH_SACH_LO_HANG) {
            boolean match = (lo.maSP != null && !lo.maSP.isBlank()) ? lo.maSP.equalsIgnoreCase(maSP) : lo.tenSP.equalsIgnoreCase(maSP);
            if (!match || lo.soLuongTon <= 0 || canTru <= 0) {
                continue;
            }
            if (lo.trangThaiFEFO != null && lo.trangThaiFEFO.toUpperCase().contains("ĐÃ HẾT HẠN")) {
                continue;
            }
            if (lo.hanSD != null && !lo.hanSD.isBlank()) {
                try {
                    java.time.LocalDate hsd = java.time.LocalDate.parse(lo.hanSD.trim(), dtfNgay);
                    if (hsd.isBefore(today)) {
                        continue;
                    }
                } catch (Exception ignored) {}
            }
            int tru = Math.min(lo.soLuongTon, canTru);
            lo.soLuongTon -= tru;
            canTru -= tru;
            try { khoBus.truTonKho(lo.soLo, tru); } catch (Exception ignored) { System.err.println("[KhoLoHangPanel] " + ignored.getMessage()); }
            if (lo.soLuongTon == 0) {
                lo.trangThaiFEFO = "ĐÃ HẾT TỒN LÔ";
            } else if (lo.soLuongTon <= 10 && !lo.trangThaiFEFO.toUpperCase().contains("CẬN DATE")
                    && !lo.trangThaiFEFO.toUpperCase().contains("NGUY CẤP")
                    && !lo.trangThaiFEFO.toUpperCase().contains("HẾT HẠN")) {
                lo.trangThaiFEFO = "SẮP HẾT TỒN (" + lo.soLuongTon + " " + lo.donVi + ") - ƯU TIÊN";
            }
        }
        for (KhoLoHangPanel inst : new ArrayList<>(INSTANCES)) {
            if (inst.isDisplayable() || inst.getParent() != null) {
                inst.lamMoiBangLoHang();
                inst.lamMoiBangROP();
            } else {
                INSTANCES.remove(inst);
            }
        }
    }

    public static void congTonKho(String maSP, int soLuongHoan) {
        if (maSP == null || soLuongHoan <= 0) return;
        khoiTaoLoHangMacDinhNeuCan();
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        for (LoHangRecord lo : DANH_SACH_LO_HANG) {
            boolean match = (lo.maSP != null && !lo.maSP.isBlank()) ? lo.maSP.equalsIgnoreCase(maSP) : lo.tenSP.equalsIgnoreCase(maSP);
            if (match) {
                lo.soLuongTon += soLuongHoan;
                try { khoBus.congTonKho(lo.soLo, soLuongHoan); } catch (Exception ignored) { System.err.println("[KhoLoHangPanel] " + ignored.getMessage()); }
                if ("ĐÃ HẾT TỒN LÔ".equalsIgnoreCase(lo.trangThaiFEFO)) {
                    java.time.LocalDate hsd = null;
                    if (lo.hanSD != null && !lo.hanSD.isBlank()) {
                        try {
                            hsd = java.time.LocalDate.parse(lo.hanSD.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                        } catch (Exception ignored) {}
                    }
                    lo.trangThaiFEFO = xacDinhTrangThaiFEFO(hsd, lo.soLuongTon);
                }
                break;
            }
        }
        for (KhoLoHangPanel inst : new ArrayList<>(INSTANCES)) {
            if (inst.isDisplayable() || inst.getParent() != null) {
                inst.lamMoiBangLoHang();
                inst.lamMoiBangROP();
            } else {
                INSTANCES.remove(inst);
            }
        }
    }

    private final DecimalFormat df = new DecimalFormat("#,### đ");

    private DefaultTableModel modelSanPham;
    private JTable tblSanPham;
    private TableRowSorter<DefaultTableModel> sorterSanPham;

    private DefaultTableModel modelLoHang;
    private JTable tblLoHang;
    private TableRowSorter<DefaultTableModel> sorterLoHang;
    private JComboBox<String> cboLocHSD;

    private DefaultTableModel modelROP;
    private JTable tblROP;
    private TableRowSorter<DefaultTableModel> sorterROP;
    private JTabbedPane tabbedPane;

    public KhoLoHangPanel() {
        khoiTaoLoHangMacDinhNeuCan();
        if (!INSTANCES.contains(this)) {
            INSTANCES.add(this);
        }
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setBackground(ThemeColors.BACKGROUND);

        // [UI SUB-TAB INDEX] 3 Tab con trong Quan ly Kho & Lo hang:
        //   Tab 0: San pham & Don vi tinh Quy doi     -> taoTabSanPhamDonVi()
        //   Tab 1: Quan ly Lo hang & Han su dung (FEFO)-> taoTabLoHangFEFO()
        //   Tab 2: Diem Tai Dat Hang (ROP) & Nhap kho  -> taoTabDiemDatHangROP()
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tích hợp Icon Lucide vào từng Tab
        tabbedPane.addTab("  Sản phẩm & Đơn vị tính Quy đổi",
                IconHelper.getPrimaryIcon(IconHelper.BOXES, 16), taoTabSanPhamDonVi());
        tabbedPane.addTab("  Quản lý Lô hàng & Hạn sử dụng (FEFO)",
                IconHelper.getPrimaryIcon(IconHelper.TAG, 16), taoTabLoHangFEFO());
        tabbedPane.addTab("  Điểm Tái Đặt Hàng (ROP) & Đề Xuất Nhập Kho",
                IconHelper.getPrimaryIcon(IconHelper.ALERT_TRIANGLE, 16), taoTabDiemDatHangROP());

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void chonTabSanPham() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(0);
    }

    public void chonTabLoHangFEFO() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(1);
    }

    public void moTabCanhBaoHanDung() {
        dongBoLoHangTuDatabase();
        chonTabLoHangFEFO();
        if (cboLocHSD != null) {
            cboLocHSD.setSelectedIndex(1);
        }
    }

    public void chonTabDiemDatHangROP() {
        if (tabbedPane != null) tabbedPane.setSelectedIndex(2);
    }

    private JPanel taoTabSanPhamDonVi() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        JTextField txtSearch = new JTextField(16);
        txtSearch.setPreferredSize(new Dimension(210, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm theo tên, mã sản phẩm...");
        txtSearch.putClientProperty("JTextField.leadingIcon", IconHelper.getIcon(IconHelper.SEARCH, 15, ThemeColors.TEXT_MUTED));
        txtSearch.setBorder(ThemeColors.createInputBorder());

        JButton btnSearch = ThemeColors.createSecondaryButton("Lọc", IconHelper.getIcon(IconHelper.SEARCH, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnThemSP = ThemeColors.createPrimaryButton("Thêm SP & Lô", IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        JButton btnSuaSP = ThemeColors.createSecondaryButton("Sửa SP", IconHelper.getIcon(IconHelper.EDIT, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnXoaSP = ThemeColors.createSecondaryButton("Xóa SP", IconHelper.getIcon(IconHelper.TRASH, 14, ThemeColors.DANGER));
        JButton btnQuyDoi = ThemeColors.createSecondaryButton("Quy đổi ĐVT", IconHelper.getIcon(IconHelper.SETTINGS, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnInTem = ThemeColors.createSecondaryButton("Tem mã vạch", IconHelper.getIcon(IconHelper.SEARCH, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnBangTemHtml = ThemeColors.createSecondaryButton("Bảng tem HTML", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, ThemeColors.PRIMARY_ACTIVE));
        boolean duocCapNhatKho = UserSession.canAccessNhom3CapNhatNhapKho();
        btnThemSP.setEnabled(duocCapNhatKho);
        btnSuaSP.setEnabled(duocCapNhatKho);
        btnXoaSP.setEnabled(duocCapNhatKho);
        btnQuyDoi.setEnabled(duocCapNhatKho);

        btnThemSP.addActionListener(e -> moDialogNhapHang());
        btnSuaSP.addActionListener(e -> suaSanPhamDangChon());
        btnXoaSP.addActionListener(e -> xoaSanPhamDangChon());
        btnQuyDoi.addActionListener(e -> moDialogQuyDoi());
        btnInTem.addActionListener(e -> moTemBarcodeSanPhamDangChon());
        btnBangTemHtml.addActionListener(e -> xuatVaMoBangTemHtml());

        pnlToolbar.add(new JLabel("Tìm kiếm:"));
        pnlToolbar.add(txtSearch);
        pnlToolbar.add(btnSearch);
        pnlToolbar.add(btnThemSP);
        pnlToolbar.add(btnSuaSP);
        pnlToolbar.add(btnXoaSP);
        pnlToolbar.add(btnQuyDoi);
        pnlToolbar.add(btnInTem);
        pnlToolbar.add(btnBangTemHtml);

        String[] cols = {"Mã SP", "Tên sản phẩm", "Danh mục hàng", "Đơn vị tính", "Tỷ lệ quy đổi", "Là ĐVT cơ sở", "Giá bán niêm yết", "Mô tả", "Mã vạch"};
        modelSanPham = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        lamMoiBangSanPhamTuDatabase();

        tblSanPham = taoBangChuan(modelSanPham);
        sorterSanPham = new TableRowSorter<>(modelSanPham);
        tblSanPham.setRowSorter(sorterSanPham);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { locSanPham(txtSearch.getText().trim()); }
            @Override
            public void removeUpdate(DocumentEvent e) { locSanPham(txtSearch.getText().trim()); }
            @Override
            public void changedUpdate(DocumentEvent e) { locSanPham(txtSearch.getText().trim()); }
        });

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblSanPham), BorderLayout.CENTER);
        return pnl;
    }

    private JPanel taoTabLoHangFEFO() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        JButton btnNhapLo = ThemeColors.createPrimaryButton("Nhập Lô hàng mới (FEFO)", IconHelper.getIcon(IconHelper.PLUS, 14, Color.WHITE));
        cboLocHSD = new JComboBox<>(new String[]{
                "Tất cả lô hàng",
                "Cảnh báo hạn dùng (≤ 60 ngày / Hết hạn)",
                "Lô hạn dưới 30 ngày / Nguy cấp",
                "Lô hết hạn"
        });
        cboLocHSD.setPreferredSize(new Dimension(260, 36));

        JButton btnKiemKe = ThemeColors.createSecondaryButton("Kiểm kê tồn kho", IconHelper.getIcon(IconHelper.CLIPBOARD_CHECK, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnPhieuNhap = ThemeColors.createSecondaryButton("Xuất Phiếu nhập lô (.txt)", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, ThemeColors.TEXT_SECONDARY));
        btnNhapLo.setEnabled(UserSession.canAccessNhom3CapNhatNhapKho());
        btnKiemKe.setEnabled(UserSession.canAccessNhom3CapNhatNhapKho());

        btnNhapLo.addActionListener(e -> moDialogNhapHang(true, layMaSpDangChon()));
        btnKiemKe.addActionListener(e -> xuLyKiemKe());
        btnPhieuNhap.addActionListener(e -> xuatPhieuNhapLoDangChon());

        pnlToolbar.add(btnNhapLo);
        pnlToolbar.add(new JLabel("Lọc theo HSD:"));
        pnlToolbar.add(cboLocHSD);
        pnlToolbar.add(btnKiemKe);
        pnlToolbar.add(btnPhieuNhap);

        String[] cols = {"Số lô", "Mã SP", "Tên sản phẩm", "Nhà cung cấp", "Ngày sản xuất", "Hạn sử dụng", "Ngày nhập", "Giá nhập cơ sở", "Số lượng nhập", "Số lượng tồn", "Trạng thái FEFO"};
        modelLoHang = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        lamMoiBangLoHang();

        tblLoHang = taoBangChuan(modelLoHang);
        sorterLoHang = new TableRowSorter<>(modelLoHang);
        tblLoHang.setRowSorter(sorterLoHang);

        // Tô màu và format trạng thái FEFO 3 cấp độ
        DefaultTableCellRenderer fefoRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String str = value.toString().toUpperCase();
                    if (str.contains("NGUY CẤP") || str.contains("HẾT HẠN") || str.contains("ĐÃ HẾT")) {
                        c.setForeground(ThemeColors.DANGER);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (str.contains("CẬN DATE") || str.contains("ƯU TIÊN") || str.contains("SẮP HẾT")) {
                        c.setForeground(ThemeColors.WARNING_TEXT);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setForeground(ThemeColors.SUCCESS);
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    }
                }
                return c;
            }
        };
        tblLoHang.getColumnModel().getColumn(10).setCellRenderer(fefoRenderer);

        cboLocHSD.addActionListener(e -> {
            int idx = cboLocHSD.getSelectedIndex();
            if (idx == 0) {
                sorterLoHang.setRowFilter(null);
            } else if (idx == 1) {
                sorterLoHang.setRowFilter(RowFilter.regexFilter("(?iu)Cận date|Nguy cấp|Hết hạn", 10));
            } else if (idx == 2) {
                sorterLoHang.setRowFilter(RowFilter.regexFilter("(?iu)Nguy cấp", 10));
            } else if (idx == 3) {
                sorterLoHang.setRowFilter(RowFilter.regexFilter("(?iu)ĐÃ HẾT HẠN|Quá hạn", 10));
            }
        });

       
        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblLoHang), BorderLayout.CENTER);
        return pnl;
    }

    public void lamMoiBangSanPhamTuDatabase() {
        if (modelSanPham == null) return;
        if (tblSanPham != null) tblSanPham.setRowSorter(null);
        try {
            modelSanPham.setRowCount(0);
            try {
                bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
                List<Object[]> dsSP = khoBus.layDanhSachSanPhamVaQuyDoi(0);
                if (dsSP != null && !dsSP.isEmpty()) {
                    for (Object[] r : dsSP) {
                        long gia = (r[6] instanceof Number) ? ((Number) r[6]).longValue() : 0L;
                        boolean laCoSo = (r[5] instanceof Boolean) ? (Boolean) r[5] : true;
                        modelSanPham.addRow(new Object[]{
                                r[0], r[1], r[2], r[3],
                                String.valueOf(r[4]),
                                laCoSo ? "Có" : "Không",
                                df.format(gia),
                                r[7] != null ? r[7].toString() : "",
                                (r.length > 8 && r[8] != null) ? r[8].toString() : ""
                        });
                    }
                }
            } catch (Exception ignored) { System.err.println("[KhoLoHangPanel] " + ignored.getMessage()); }
        } finally {
            if (tblSanPham != null && sorterSanPham != null) {
                sorterSanPham.allRowsChanged();
                tblSanPham.setRowSorter(sorterSanPham);
            }
        }
    }

    public void lamMoiBangLoHang() {
        if (modelLoHang == null) return;
        if (tblLoHang != null) tblLoHang.setRowSorter(null);
        try {
            modelLoHang.setRowCount(0);
            for (LoHangRecord lo : DANH_SACH_LO_HANG) {
                modelLoHang.addRow(new Object[]{
                        lo.soLo, lo.maSP, lo.tenSP, lo.nhaCungCap, lo.ngaySX, lo.hanSD,
                        lo.ngayNhap != null ? lo.ngayNhap : "",
                        lo.giaNhap, lo.soLuongNhap, lo.soLuongTon, lo.trangThaiFEFO
                });
            }
        } finally {
            if (tblLoHang != null && sorterLoHang != null) {
                sorterLoHang.allRowsChanged();
                tblLoHang.setRowSorter(sorterLoHang);
            }
        }
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        INSTANCES.remove(this);
    }

    private void locSanPham(String kw) {
        if (kw.isEmpty()) {
            sorterSanPham.setRowFilter(null);
        } else {
            sorterSanPham.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(kw)));
        }
    }

    private void moTemBarcodeSanPhamDangChon() {
        int viewRow = (tblSanPham != null) ? tblSanPham.getSelectedRow() : -1;
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong bảng để xem/in tem mã vạch!",
                    "Chưa chọn sản phẩm", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblSanPham.convertRowIndexToModel(viewRow);
        String maSP = String.valueOf(modelSanPham.getValueAt(modelRow, 0));
        String tenSP = String.valueOf(modelSanPham.getValueAt(modelRow, 1));
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        entity.SanPham sp = khoBus.laySanPhamById(maSP);
        String maVach = (sp != null && !sp.getMaVach().trim().isEmpty()) ? sp.getMaVach().trim() : maSP;
        long giaBan = (sp != null && sp.getGiaBanCoSo() != null) ? sp.getGiaBanCoSo().longValue() : 0L;
        NhapSanPhamVaLoHangDialog.hienThiDialogTemBarcode(this, maVach, tenSP, giaBan);
    }

    private void xuatVaMoBangTemHtml() {
        java.nio.file.Path out = new bus.KhoLoHangBus().xuatBangTemHtml(null);
        if (out == null) {
            JOptionPane.showMessageDialog(this, "Không thể xuất bảng tem HTML!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(out.toUri());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Đã cập nhật bảng tem tại:\n" + out.toAbsolutePath(),
                    "Xuất bảng tem HTML", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void suaSanPhamDangChon() {
        int viewRow = (tblSanPham != null) ? tblSanPham.getSelectedRow() : -1;
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong bảng để sửa!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblSanPham.convertRowIndexToModel(viewRow);
        String maSP = String.valueOf(modelSanPham.getValueAt(modelRow, 0)).trim();
        bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
        entity.SanPham sp = khoBus.laySanPhamById(maSP);
        if (sp == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm [" + maSP + "] trong CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        java.util.List<entity.DanhMucHang> dsDM = khoBus.layDanhSachDanhMuc();
        JComboBox<String> cboDM = new JComboBox<>();
        int selIdx = 0;
        for (int i = 0; i < dsDM.size(); i++) {
            cboDM.addItem(dsDM.get(i).getMaDanhMuc() + " - " + dsDM.get(i).getTenDanhMuc());
            if (sp.getDanhMucHang() != null && dsDM.get(i).getMaDanhMuc().equals(sp.getDanhMucHang().getMaDanhMuc())) {
                selIdx = i;
            }
        }
        if (cboDM.getItemCount() > 0) cboDM.setSelectedIndex(selIdx);

        JTextField txtTen = new JTextField(sp.getTenSanPham() != null ? sp.getTenSanPham() : "");
        JTextField txtMaVach = new JTextField(sp.getMaVach() != null ? sp.getMaVach() : "");
        JTextField txtGia = new JTextField(sp.getGiaBanCoSo() != null ? String.valueOf(sp.getGiaBanCoSo().longValue()) : "0");
        JTextField txtMoTa = new JTextField(sp.getMoTa() != null ? sp.getMoTa() : "");

        JPanel pnlForm = new JPanel(new GridLayout(0, 2, 8, 8));
        pnlForm.add(new JLabel("Mã sản phẩm:")); pnlForm.add(new JLabel(maSP));
        pnlForm.add(new JLabel("Danh mục (*):")); pnlForm.add(cboDM);
        pnlForm.add(new JLabel("Tên sản phẩm (*):")); pnlForm.add(txtTen);
        pnlForm.add(new JLabel("Mã vạch (EAN-8):")); pnlForm.add(txtMaVach);
        pnlForm.add(new JLabel("Giá bán cơ sở (đ):")); pnlForm.add(txtGia);
        pnlForm.add(new JLabel("Mô tả:")); pnlForm.add(txtMoTa);

        int res = JOptionPane.showConfirmDialog(this, pnlForm, "SỬA THÔNG TIN SẢN PHẨM - " + maSP,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String tenMoi = txtTen.getText().trim();
            if (tenMoi.isEmpty()) throw new IllegalArgumentException("Tên sản phẩm không được để trống!");
            long giaMoi = Long.parseLong(txtGia.getText().replace(",", "").replace(".", "").trim());
            if (giaMoi < 0) throw new IllegalArgumentException("Giá bán không được âm!");

            entity.DanhMucHang dmMoi = dsDM.isEmpty() ? sp.getDanhMucHang() : dsDM.get(cboDM.getSelectedIndex());
            sp.setDanhMucHang(dmMoi);
            sp.setTenSanPham(tenMoi);
            sp.setMaVach(txtMaVach.getText().trim());
            sp.setGiaBanCoSo(java.math.BigDecimal.valueOf(giaMoi));
            sp.setMoTa(txtMoTa.getText().trim());

            if (khoBus.capNhatSanPham(sp)) {
                dongBoLoHangTuDatabase();
                lamMoiBangSanPhamTuDatabase();
                BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien();
                JOptionPane.showMessageDialog(this, "Đã cập nhật sản phẩm [" + maSP + "] và đồng bộ bảng tem HTML!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá bán phải là số nguyên hợp lệ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể cập nhật", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void xoaSanPhamDangChon() {
        int viewRow = (tblSanPham != null) ? tblSanPham.getSelectedRow() : -1;
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong bảng để xóa!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblSanPham.convertRowIndexToModel(viewRow);
        String maSP = String.valueOf(modelSanPham.getValueAt(modelRow, 0)).trim();
        String tenSP = String.valueOf(modelSanPham.getValueAt(modelRow, 1)).trim();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xóa / ngừng kinh doanh sản phẩm [" + maSP + " - " + tenSP + "]?\n(Xóa hẳn nếu chưa phát sinh giao dịch; tự chuyển Ngừng kinh doanh nếu đã có lô hàng/hóa đơn).",
                "Xác nhận xóa sản phẩm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            if (new bus.KhoLoHangBus().xoaSanPham(maSP)) {
                dongBoLoHangTuDatabase();
                lamMoiBangSanPhamTuDatabase();
                BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien();
                JOptionPane.showMessageDialog(this, "Đã xóa / ngừng kinh doanh sản phẩm [" + maSP + "] và cập nhật bảng tem HTML!",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể xóa sản phẩm", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String layMaSpDangChon() {
        if (tblLoHang != null && tblLoHang.isShowing() && tblLoHang.getSelectedRow() >= 0) {
            int mr = tblLoHang.convertRowIndexToModel(tblLoHang.getSelectedRow());
            Object val = modelLoHang.getValueAt(mr, 1);
            if (val != null && !val.toString().isBlank()) return val.toString().trim();
        }
        if (tblSanPham != null && tblSanPham.getSelectedRow() >= 0) {
            int mr = tblSanPham.convertRowIndexToModel(tblSanPham.getSelectedRow());
            Object val = modelSanPham.getValueAt(mr, 0);
            if (val != null && !val.toString().isBlank()) return val.toString().trim();
        }
        return null;
    }

    public void moDialogNhapHang() {
        moDialogNhapHang(false);
    }

    public void moDialogNhapHang(boolean nhapLoSpCoSan) {
        moDialogNhapHang(nhapLoSpCoSan, layMaSpDangChon());
    }

    public void moDialogNhapHang(boolean nhapLoSpCoSan, String maSpMacDinh) {
        Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        final NhapSanPhamVaLoHangDialog[] dlgRef = new NhapSanPhamVaLoHangDialog[1];
        NhapSanPhamVaLoHangDialog dialog = new NhapSanPhamVaLoHangDialog(topFrame, nhapLoSpCoSan, maSpMacDinh, (maSP, tenSP, danhMuc, dvtCoSo, soLo, ncc, nsx, hsd, giaNhap, giaBan, slNhap, fefo) -> {
            // 1. Ghi nhận trực tiếp vào CSDL qua KhoLoHangBus trước khi đồng bộ giao diện
            try {
                bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
                entity.NhaCungCap nccRef = khoBus.layDanhSachNhaCungCap().stream()
                        .filter(x -> ncc.equals(x.getTenNhaCungCap())).findFirst().orElse(null);
                if (nccRef == null) {
                    throw new IllegalArgumentException("Nhà cung cấp [" + ncc + "] không tồn tại trong CSDL!");
                }
                java.time.format.DateTimeFormatter dtfParse = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
                java.time.LocalDate dNgaySX = java.time.LocalDate.parse(nsx, dtfParse);
                java.time.LocalDate dHanSD = java.time.LocalDate.parse(hsd, dtfParse);

                entity.SanPham spExisting = khoBus.laySanPhamById(maSP);
                entity.SanPham spTruyen;
                entity.QuyDoiDonVi qdTruyen = null;
                if (spExisting != null) {
                    spTruyen = spExisting;
                } else {
                    entity.DanhMucHang dm = khoBus.layDanhSachDanhMuc().stream()
                            .filter(x -> danhMuc.equals(x.getTenDanhMuc())).findFirst().orElse(null);
                    entity.DonViTinh dvt = khoBus.layDanhSachDonViTinh().stream()
                            .filter(x -> dvtCoSo.equals(x.getTenDonVi())).findFirst().orElse(null);
                    if (dm == null || dvt == null) {
                        throw new IllegalArgumentException("Danh mục hoặc đơn vị tính cơ sở không tồn tại trong CSDL!");
                    }
                    String maVach = (dlgRef[0] != null) ? dlgRef[0].getMaVach() : "";
                    spTruyen = new entity.SanPham(maSP, dm, tenSP, maVach, dvtCoSo, java.math.BigDecimal.valueOf(giaBan), "Nhập kho mới");
                    qdTruyen = new entity.QuyDoiDonVi(utils.MaTuSinhHelper.sinhMaQuyDoi(), spTruyen, dvt, 1, true, java.math.BigDecimal.valueOf(giaBan));
                }

                entity.LoHang lhMoi = new entity.LoHang(soLo, spTruyen, nccRef, dNgaySX, dHanSD, java.math.BigDecimal.valueOf(giaNhap), slNhap, slNhap);
                lhMoi.setNgayNhap(LocalDateTime.now());
                if (!khoBus.nhapSanPhamVaLoHang(spTruyen, qdTruyen, lhMoi)) {
                    throw new IllegalStateException("Không thể ghi nhận giao dịch nhập kho vào CSDL (transaction đã rollback).");
                }
            } catch (Exception ex) {
                System.err.println("[KhoLoHangPanel] Lỗi lưu CSDL SQL Server: " + ex.getMessage());
                if (dlgRef[0] != null) {
                    dlgRef[0].setLastErrorMessage(ex.getMessage());
                }
                return false;
            }

            // 2. Đồng bộ toàn diện Kho, POS Catalog và Dashboard từ CSDL
            dongBoLoHangTuDatabase();
            BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien();
            TongQuanPanel.lamMoiDuLieuDashboardAll();
            return true;
        });
        dlgRef[0] = dialog;
        dialog.setVisible(true);
    }

    private void xuatPhieuNhapLoDangChon() {
        int viewRow = (tblLoHang != null) ? tblLoHang.getSelectedRow() : -1;
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một lô hàng trong bảng để xuất Phiếu nhập lô!",
                    "Chưa chọn lô hàng", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = tblLoHang.convertRowIndexToModel(viewRow);
        String soLo = String.valueOf(modelLoHang.getValueAt(modelRow, 0));
        LoHangRecord target = null;
        for (LoHangRecord r : DANH_SACH_LO_HANG) {
            if (soLo.equalsIgnoreCase(r.soLo)) {
                target = r;
                break;
            }
        }
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thông tin lô [" + soLo + "]!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            File dir = new File("export");
            if (!dir.exists()) dir.mkdirs();
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File outFile = new File(dir, "PhieuNhapLo_" + target.soLo.replaceAll("[^A-Za-z0-9_-]", "_") + "_" + ts + ".txt");
            long donGiaNum = 0L;
            try {
                donGiaNum = Long.parseLong(target.giaNhap.replaceAll("[^0-9]", ""));
            } catch (Exception ignored) {}
            String nguoiXuat = UserSession.getFullName() != null ? UserSession.getFullName() : "N/A";
            try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
                pw.println("======================================================================");
                pw.println("                     PHIẾU NHẬP LÔ HÀNG VÀO KHO                       ");
                pw.println("                   CỬA HÀNG THÚ CƯNG MIO PET SHOP                     ");
                pw.println("======================================================================");
                pw.println("Số lô hàng     : " + target.soLo);
                pw.println("Ngày giờ nhập  : " + (target.ngayNhap != null && !target.ngayNhap.isBlank() ? target.ngayNhap : "N/A"));
                pw.println("Người xuất     : " + nguoiXuat);
                pw.println("Nhà cung cấp   : " + target.nhaCungCap);
                pw.println("----------------------------------------------------------------------");
                pw.println("Mã sản phẩm    : " + target.maSP);
                pw.println("Tên sản phẩm   : " + target.tenSP);
                pw.println("Ngày sản xuất  : " + target.ngaySX + "    |    Hạn sử dụng: " + target.hanSD);
                pw.println("Trạng thái FEFO: " + target.trangThaiFEFO);
                pw.println("Số lượng nhập  : " + target.soLuongNhap + " " + target.donVi);
                pw.println("Số lượng tồn   : " + target.soLuongTon + " " + target.donVi);
                pw.println("Đơn giá nhập   : " + target.giaNhap);
                pw.println("Thành tiền nhập: " + df.format(donGiaNum * target.soLuongNhap));
                pw.println("======================================================================");
            }
            JOptionPane.showMessageDialog(this,
                    "Đã xuất Phiếu nhập lô hàng thành công!\n• Đường dẫn: " + outFile.getAbsolutePath(),
                    "Xuất phiếu nhập thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể xuất phiếu nhập lô: " + ex.getMessage(), "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void nhapKhoHangHoa() {
        chonTabLoHangFEFO();
        moDialogNhapHang();
    }

    public void traCuuTonKhoFEFO(String kw) {
        chonTabLoHangFEFO();
        if (sorterLoHang != null && kw != null && !kw.trim().isEmpty()) {
            sorterLoHang.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(kw.trim())));
        }
    }

    public void xuatBaoCaoTonKho() {
        chonTabLoHangFEFO();
        if (DANH_SACH_LO_HANG.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có dữ liệu lô hàng để xuất báo cáo!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            java.util.List<java.util.List<String>> rows = new ArrayList<>();
            rows.add(java.util.Arrays.asList(
                    "Số lô", "Mã sản phẩm", "Tên sản phẩm", "Nhà cung cấp",
                    "Ngày sản xuất", "Hạn sử dụng", "Ngày nhập", "Giá nhập", "Số lượng nhập", "Số lượng tồn", "Đơn vị tính", "Trạng thái FEFO"
            ));

            for (LoHangRecord lo : DANH_SACH_LO_HANG) {
                rows.add(java.util.Arrays.asList(
                        lo.soLo != null ? lo.soLo : "",
                        lo.maSP != null ? lo.maSP : "",
                        lo.tenSP != null ? lo.tenSP : "",
                        lo.nhaCungCap != null ? lo.nhaCungCap : "",
                        lo.ngaySX != null ? lo.ngaySX : "",
                        lo.hanSD != null ? lo.hanSD : "",
                        lo.ngayNhap != null ? lo.ngayNhap : "",
                        lo.giaNhap != null ? lo.giaNhap : "",
                        String.valueOf(lo.soLuongNhap),
                        String.valueOf(lo.soLuongTon),
                        lo.donVi != null ? lo.donVi : "",
                        lo.trangThaiFEFO != null ? lo.trangThaiFEFO : ""
                ));
            }

            String fileName = "BaoCaoTonKhoFEFO_" + java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + "_" + System.currentTimeMillis() + ".xlsx";
            java.nio.file.Path outputPath = java.nio.file.Paths.get("export", fileName);
            utils.LichPhanCaExcelExporter.export(outputPath, "Ton Kho FEFO", rows);

            JOptionPane.showMessageDialog(this,
                    "ĐÃ KẾT XUẤT BÁO CÁO TỒN KHO & LÔ HÀNG FEFO RA FILE EXCEL THÀNH CÔNG!\n\n" +
                            "• Tổng số lô hàng: " + DANH_SACH_LO_HANG.size() + " lô\n" +
                            "• Tệp đã lưu tại: " + outputPath.toAbsolutePath().toString(),
                    "Xuất báo biểu kho thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            System.err.println("[KhoLoHangPanel] Lỗi xuất Excel: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Không thể xuất file Excel: " + e.getMessage(), "Lỗi xuất file", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void moDialogQuyDoi() {
        Frame topFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        String maSpChon = layMaSpDangChon();
        ThietLapQuyDoiDialog dialog = new ThietLapQuyDoiDialog(topFrame, maSpChon, (maSP, tenSP, donViMoi, tyLe, giaBan) -> {
            lamMoiBangSanPhamTuDatabase();
            BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien();
        });
        dialog.setVisible(true);
    }

    private void xuLyKiemKe() {
        int viewRow = tblLoHang.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn lô hàng cần kiểm kê tồn kho!", "Nhắc nhở", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = tblLoHang.convertRowIndexToModel(viewRow);
        String soLo = (String) modelLoHang.getValueAt(modelRow, 0);
        String tenSP = (String) modelLoHang.getValueAt(modelRow, 2);
        int tonHienTai = (int) modelLoHang.getValueAt(modelRow, 9);

        String input = JOptionPane.showInputDialog(this,
                "Lô hàng: " + soLo + " - " + tenSP + "\n" +
                "Số lượng tồn trên hệ thống: " + tonHienTai + "\n\n" +
                "Nhập số lượng kiểm kê thực tế tại kho (>= 0):",
                tonHienTai);

        if (input == null) {
            return;
        }
        if (input.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số lượng kiểm kê hợp lệ (>= 0)!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int tonThucTe = Integer.parseInt(input.trim());
            if (tonThucTe < 0) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng tồn kiểm kê không được âm (< 0)!\nNếu lô hàng đã hết, vui lòng nhập chính xác 0.",
                        "Dữ liệu không hợp lệ", JOptionPane.ERROR_MESSAGE);
                return;
            }

            bus.KhoLoHangBus khoBus = new bus.KhoLoHangBus();
            boolean ok = khoBus.capNhatSoLuongTon(soLo, tonThucTe);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Không thể cập nhật số lượng tồn vào CSDL!", "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
                return;
            }

            dongBoLoHangTuDatabase();
            BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien();
            TongQuanPanel.lamMoiDuLieuDashboardAll();

            int diff = tonThucTe - tonHienTai;
            String msg = diff == 0 ? "Số lượng tồn kho khớp chính xác!" :
                    ("Đã điều chỉnh lệch kho: " + (diff > 0 ? "+" : "") + diff + " đơn vị.");
            JOptionPane.showMessageDialog(this,
                    "CẬP NHẬT BIÊN BẢN KIỂM KÊ THÀNH CÔNG!\n" + msg,
                    "Kiểm kê hoàn tất", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng kiểm kê phải là số nguyên không âm (>= 0)!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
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
        tbl.getColumnModel().getColumn(0).setPreferredWidth(75);
        tbl.getColumnModel().getColumn(0).setCellRenderer(center);

        return tbl;
    }

    // MÔ HÌNH 5: ĐIỂM TÁI ĐẶT HÀNG (ROP) & ĐỀ XUẤT NHẬP KHO DỰ PHÒNG
    // Công thức: ROP = (d * L) + SS

    public static class ROPItem {
        public String maSP;
        public String tenSP;
        public int tonThucTe;
        public int tieuThuNgay; // d
        public int leadTime;    // L
        public int tonAnToan;   // SS
        public int rop;         // (d * L) + SS
        public String trangThai;
        public int deXuatNhap;  // Q
        public String nhaCungCap;
        public long donGiaNhap;

        public ROPItem(String maSP, String tenSP, int tonThucTe, int tieuThuNgay, int leadTime, int tonAnToan,
                       String trangThai, int deXuatNhap, String nhaCungCap, long donGiaNhap) {
            this.maSP = maSP;
            this.tenSP = tenSP;
            this.tonThucTe = tonThucTe;
            this.tieuThuNgay = tieuThuNgay;
            this.leadTime = leadTime;
            this.tonAnToan = tonAnToan;
            this.rop = (tieuThuNgay * leadTime) + tonAnToan;
            this.trangThai = trangThai;
            this.deXuatNhap = deXuatNhap;
            this.nhaCungCap = nhaCungCap;
            this.donGiaNhap = donGiaNhap;
        }
    }

    public static List<ROPItem> tinhToanDanhSachROP() {
        khoiTaoLoHangMacDinhNeuCan();
        List<ROPItem> list = new ArrayList<>();

        class SpConfig {
            String ma, ten, ncc;
            int d, L, ss;
            long giaNhap;
            SpConfig(String ma, String ten, String ncc, int d, int L, int ss, long giaNhap) {
                this.ma = ma; this.ten = ten; this.ncc = ncc; this.d = d; this.L = L; this.ss = ss; this.giaNhap = giaNhap;
            }
        }

        java.util.Map<String, List<LoHangRecord>> lotsByMaSP = new java.util.HashMap<>();
        for (LoHangRecord lo : DANH_SACH_LO_HANG) {
            if (lo.maSP != null && !lo.maSP.isBlank()) {
                lotsByMaSP.computeIfAbsent(lo.maSP.trim().toUpperCase(), k -> new ArrayList<>()).add(lo);
            }
        }

        List<SpConfig> configs = new ArrayList<>();
        try {
            List<entity.SanPham> dsSP = new bus.KhoLoHangBus().layDanhSachSanPham();
            for (entity.SanPham sp : dsSP) {
                String ncc = "Nhà phân phối chính hãng";
                long giaNhap = 50000L;
                List<LoHangRecord> spLots = lotsByMaSP.get(sp.getMaSanPham().trim().toUpperCase());
                if (spLots != null && !spLots.isEmpty()) {
                    LoHangRecord first = spLots.get(0);
                    ncc = first.nhaCungCap;
                    try {
                        giaNhap = Long.parseLong(first.giaNhap.replaceAll("[^0-9]", ""));
                    } catch (Exception ignored) { System.err.println("[KhoLoHangPanel] " + ignored.getMessage()); }
                }
                configs.add(new SpConfig(sp.getMaSanPham(), sp.getTenSanPham(), ncc, 5, 2, 5, giaNhap));
            }
        } catch (Exception e) {
            System.err.println("[KhoLoHangPanel] Lỗi nạp ROP từ CSDL: " + e.getMessage());
        }

        for (SpConfig cfg : configs) {
            int tonTong = 0;
            boolean coLoCanDate = false;
            List<LoHangRecord> spLots = lotsByMaSP.get(cfg.ma.trim().toUpperCase());
            if (spLots != null) {
                for (LoHangRecord lo : spLots) {
                    tonTong += Math.max(0, lo.soLuongTon);
                    String st = lo.trangThaiFEFO != null ? lo.trangThaiFEFO.toUpperCase() : "";
                    if (st.contains("CẬN DATE") || st.contains("NGUY CẤP") || st.contains("HẾT HẠN") || st.contains("ƯU TIÊN")) {
                        if (lo.soLuongTon > 0) {
                            coLoCanDate = true;
                        }
                    }
                }
            }

            int ropVal = (cfg.d * cfg.L) + cfg.ss;
            String trangThai;
            int qDeXuat;

            if (coLoCanDate) {
                trangThai = "FEFO: CẬN DATE (Ưu tiên xả hàng)";
                qDeXuat = 0;
            } else if (tonTong <= ropVal) {
                trangThai = "CẦN NHẬP HÀNG GẤP (Tồn <= ROP)";
                qDeXuat = Math.max(10, (cfg.d * 14) + cfg.ss - tonTong);
            } else {
                trangThai = "AN TOÀN (Tồn đủ bán)";
                qDeXuat = 0;
            }

            list.add(new ROPItem(cfg.ma, cfg.ten, tonTong, cfg.d, cfg.L, cfg.ss, trangThai, qDeXuat, cfg.ncc, cfg.giaNhap));
        }

        return list;
    }

    private JPanel taoTabDiemDatHangROP() {
        JPanel pnl = new JPanel(new BorderLayout(10, 12));
        pnl.setBackground(ThemeColors.SURFACE);
        pnl.setBorder(ThemeColors.createCardBorder(14, 16, 14, 16));

        JPanel pnlToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pnlToolbar.setOpaque(false);

        JTextField txtSearch = new JTextField(15);
        txtSearch.setPreferredSize(new Dimension(190, 36));
        txtSearch.putClientProperty("JTextField.placeholderText", "Tìm mã, tên sản phẩm...");
        txtSearch.putClientProperty("JTextField.leadingIcon", IconHelper.getIcon(IconHelper.SEARCH, 15, ThemeColors.TEXT_MUTED));
        txtSearch.setBorder(ThemeColors.createInputBorder());

        JComboBox<String> cboLoc = new JComboBox<>(new String[]{"Tất cả mặt hàng", "Cần nhập hàng gấp (Tồn <= ROP)", "FEFO Cận date (Ưu tiên xả)", "An toàn"});
        cboLoc.setPreferredSize(new Dimension(215, 36));

        JButton btnTaoPO = ThemeColors.createPrimaryButton("Tạo Đơn Đề Xuất Nhập Hàng (Draft PO)", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, Color.WHITE));
        JButton btnXuatCsv = ThemeColors.createSecondaryButton("Xuất Báo Cáo ROP (.csv)", IconHelper.getIcon(IconHelper.FILE_TEXT, 14, ThemeColors.TEXT_SECONDARY));
        JButton btnLamMoi = ThemeColors.createSecondaryButton("Làm mới (F5)", IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        btnTaoPO.setEnabled(UserSession.isQuanLy());

        btnTaoPO.addActionListener(e -> moDialogDeXuatNhapHang());
        btnXuatCsv.addActionListener(e -> xuatBaoCaoROPCsv());
        btnLamMoi.addActionListener(e -> lamMoiBangROP());

        cboLoc.addActionListener(e -> {
            int idx = cboLoc.getSelectedIndex();
            if (sorterROP == null) return;
            if (idx == 1) {
                sorterROP.setRowFilter(RowFilter.regexFilter("(?iu)CẦN NHẬP", 8));
            } else if (idx == 2) {
                sorterROP.setRowFilter(RowFilter.regexFilter("(?iu)CẬN DATE", 8));
            } else if (idx == 3) {
                sorterROP.setRowFilter(RowFilter.regexFilter("(?iu)AN TOÀN", 8));
            } else {
                sorterROP.setRowFilter(null);
            }
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { locROP(txtSearch.getText().trim()); }
            @Override
            public void removeUpdate(DocumentEvent e) { locROP(txtSearch.getText().trim()); }
            @Override
            public void changedUpdate(DocumentEvent e) { locROP(txtSearch.getText().trim()); }
        });

        pnlToolbar.add(new JLabel("Tìm:"));
        pnlToolbar.add(txtSearch);
        pnlToolbar.add(new JLabel("Lọc trạng thái:"));
        pnlToolbar.add(cboLoc);
        pnlToolbar.add(btnTaoPO);
        pnlToolbar.add(btnXuatCsv);
        pnlToolbar.add(btnLamMoi);

        String[] cols = {"STT", "Mã SP", "Tên sản phẩm", "Tồn thực tế", "Tiêu thụ/ngày (d)", "Lead Time (L)", "Tồn an toàn (SS)", "Điểm ROP", "Trạng thái khuyến nghị", "Đề xuất nhập (Q)", "Nhà cung cấp"};
        modelROP = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        lamMoiBangROP();

        tblROP = taoBangChuan(modelROP);
        sorterROP = new TableRowSorter<>(modelROP);
        tblROP.setRowSorter(sorterROP);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        tblROP.getColumnModel().getColumn(0).setPreferredWidth(35);
        tblROP.getColumnModel().getColumn(0).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(1).setPreferredWidth(65);
        tblROP.getColumnModel().getColumn(1).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(2).setPreferredWidth(190);
        tblROP.getColumnModel().getColumn(3).setPreferredWidth(75);
        tblROP.getColumnModel().getColumn(3).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(4).setPreferredWidth(100);
        tblROP.getColumnModel().getColumn(4).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(5).setPreferredWidth(85);
        tblROP.getColumnModel().getColumn(5).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(6).setPreferredWidth(95);
        tblROP.getColumnModel().getColumn(6).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(7).setPreferredWidth(75);
        tblROP.getColumnModel().getColumn(7).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(8).setPreferredWidth(195);
        tblROP.getColumnModel().getColumn(9).setPreferredWidth(100);
        tblROP.getColumnModel().getColumn(9).setCellRenderer(center);
        tblROP.getColumnModel().getColumn(10).setPreferredWidth(180);

        tblROP.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
                if (value != null) {
                    String str = value.toString();
                    if (str.contains("CẦN NHẬP")) {
                        lbl.setForeground(new Color(220, 38, 38));
                    } else if (str.contains("CẬN DATE")) {
                        lbl.setForeground(new Color(217, 119, 6));
                    } else {
                        lbl.setForeground(new Color(22, 163, 74));
                    }
                }
                return lbl;
            }
        });

        pnl.add(pnlToolbar, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblROP), BorderLayout.CENTER);
        return pnl;
    }

    public void lamMoiBangROP() {
        if (modelROP == null) return;
        if (tblROP != null) tblROP.setRowSorter(null);
        try {
            modelROP.setRowCount(0);
            List<ROPItem> ds = tinhToanDanhSachROP();
            int stt = 1;
            for (ROPItem it : ds) {
                modelROP.addRow(new Object[]{
                        stt++,
                        it.maSP,
                        it.tenSP,
                        it.tonThucTe,
                        it.tieuThuNgay + " đv/ngày",
                        it.leadTime + " ngày",
                        it.tonAnToan + " đv",
                        it.rop,
                        it.trangThai,
                        (it.deXuatNhap > 0 ? ("+ " + it.deXuatNhap + " đv") : "—"),
                        it.nhaCungCap
                });
            }
        } finally {
            if (tblROP != null && sorterROP != null) {
                sorterROP.allRowsChanged();
                tblROP.setRowSorter(sorterROP);
            }
        }
    }

    private void locROP(String text) {
        if (sorterROP == null) return;
        if (text.isEmpty()) {
            sorterROP.setRowFilter(null);
        } else {
            sorterROP.setRowFilter(RowFilter.regexFilter("(?iu)" + Pattern.quote(text), 1, 2, 8, 10));
        }
    }

    private void moDialogDeXuatNhapHang() {
        List<ROPItem> dsAll = tinhToanDanhSachROP();
        List<ROPItem> dsCanNhap = new ArrayList<>();
        long tongTienUocTinh = 0;
        for (ROPItem it : dsAll) {
            if (it.deXuatNhap > 0) {
                dsCanNhap.add(it);
                tongTienUocTinh += (it.deXuatNhap * it.donGiaNhap);
            }
        }

        if (dsCanNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "TẤT CẢ MẶT HÀNG ĐANG Ở MỨC TỒN AN TOÀN!\n" +
                            "Không có sản phẩm nào chạm ngưỡng ROP (hoặc đang ưu tiên xả hàng cận date FEFO).\n" +
                            "Chưa cần tạo đơn đề xuất nhập hàng mới.",
                    "Kho hàng an toàn", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Đề Xuất Đơn Hàng Nhập Kho (Draft PO)", true);
        dialog.setSize(750, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBorder(new EmptyBorder(12, 16, 8, 16));
        pnlHeader.setBackground(new Color(254, 243, 199));

        JLabel lblTitle = new JLabel("ĐỀ XUẤT NHẬP HÀNG TỰ ĐỘNG THEO CÔNG THỨC ROP = (d × L) + SS", IconHelper.getIcon(IconHelper.ALERT_TRIANGLE, 18, new Color(217, 119, 6)), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(146, 64, 14));
        JLabel lblSubtitle = new JLabel("Hệ thống tự động tính toán nhu cầu tồn bù 14 ngày & loại trừ các mặt hàng FEFO đang cận date.");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubtitle.setForeground(new Color(180, 83, 9));

        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(lblSubtitle, BorderLayout.SOUTH);

        String[] cols = {"Mã SP", "Tên sản phẩm", "Tồn kho", "Ngưỡng ROP", "Số lượng đặt (Q)", "Đơn giá nhập", "Thành tiền ước tính", "Nhà cung cấp"};
        DefaultTableModel modelPO = new DefaultTableModel(cols, 0);
        for (ROPItem it : dsCanNhap) {
            long tt = it.deXuatNhap * it.donGiaNhap;
            modelPO.addRow(new Object[]{
                    it.maSP, it.tenSP, it.tonThucTe, it.rop, it.deXuatNhap, df.format(it.donGiaNhap), df.format(tt), it.nhaCungCap
            });
        }
        JTable tblPO = new JTable(modelPO);
        tblPO.setRowHeight(30);
        tblPO.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel pnlFooter = new JPanel(new BorderLayout(10, 0));
        pnlFooter.setBorder(new EmptyBorder(10, 16, 12, 16));

        JLabel lblTongTien = new JLabel("TỔNG TIỀN DỰ KIẾN: " + df.format(tongTienUocTinh));
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTongTien.setForeground(ThemeColors.PRIMARY_ACTIVE);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnLuuTxt = ThemeColors.createPrimaryButton("Lưu Phiếu Đề Xuất (.txt)", IconHelper.getIcon(IconHelper.FILE_TEXT, 13, Color.WHITE));
        JButton btnDong = ThemeColors.createSecondaryButton("Đóng", null);

        final long finalTongTien = tongTienUocTinh;
        btnLuuTxt.addActionListener(e -> {
            try {
                File dir = new File("export");
                if (!dir.exists()) dir.mkdirs();
                String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                File outFile = new File(dir, "DeXuatNhapHang_ROP_" + timestamp + ".txt");
                try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
                    pw.println("==========================================================================");
                    pw.println("             PHIẾU ĐỀ XUẤT NHẬP HÀNG TỰ ĐỘNG THEO ĐIỂM ROP                ");
                    pw.println("                   CỬA HÀNG THÚ CƯNG MIO PET SHOP                        ");
                    pw.println("==========================================================================");
                    pw.println("Thời gian tạo: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                    pw.println("Công thức ROP: ROP = (Tiêu thụ d * LeadTime L) + Tồn an toàn SS");
                    pw.println("Quy tắc FEFO : Đã loại bỏ các mặt hàng có lô cận date khỏi đề xuất nhập mới");
                    pw.println("--------------------------------------------------------------------------");
                    pw.printf("%-8s | %-30s | %-6s | %-6s | %-12s | %-15s%n", "Mã SP", "Tên sản phẩm", "Tồn", "Đặt Q", "Đơn giá", "Thành tiền");
                    pw.println("--------------------------------------------------------------------------");
                    for (ROPItem it : dsCanNhap) {
                        pw.printf("%-8s | %-30s | %-6d | %-6d | %-12s | %-15s%n",
                                it.maSP, it.tenSP, it.tonThucTe, it.deXuatNhap, df.format(it.donGiaNhap), df.format(it.deXuatNhap * it.donGiaNhap));
                    }
                    pw.println("--------------------------------------------------------------------------");
                    pw.println("TỔNG KINH PHÍ NHẬP HÀNG DỰ KIẾN: " + df.format(finalTongTien));
                    pw.println("==========================================================================");
                }
                JOptionPane.showMessageDialog(dialog,
                        "ĐÃ XUẤT PHIẾU ĐỀ XUẤT NHẬP HÀNG THÀNH CÔNG!\n\nĐường dẫn tệp:\n" + outFile.getAbsolutePath(),
                        "Xuất thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Lỗi khi lưu tệp: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
        btnDong.addActionListener(e -> dialog.dispose());

        pnlButtons.add(btnLuuTxt);
        pnlButtons.add(btnDong);

        pnlFooter.add(lblTongTien, BorderLayout.WEST);
        pnlFooter.add(pnlButtons, BorderLayout.EAST);

        dialog.add(pnlHeader, BorderLayout.NORTH);
        dialog.add(new JScrollPane(tblPO), BorderLayout.CENTER);
        dialog.add(pnlFooter, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void xuatBaoCaoROPCsv() {
        try {
            File dir = new File("export");
            if (!dir.exists()) dir.mkdirs();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File outFile = new File(dir, "BaoCao_ROP_" + timestamp + ".csv");

            try (OutputStreamWriter osw = new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8)) {
                osw.write('\uFEFF');
                osw.write("STT,Mã SP,Tên sản phẩm,Tồn thực tế,Tiêu thụ ngày (d),Lead Time (L),Tồn an toàn (SS),Điểm ROP,Trạng thái khuyến nghị,Đề xuất nhập (Q),Nhà cung cấp\n");
                List<ROPItem> ds = tinhToanDanhSachROP();
                int stt = 1;
                for (ROPItem it : ds) {
                    osw.write(stt++ + "," + utils.CsvHelper.cell(it.maSP) + "," + utils.CsvHelper.cell(it.tenSP) + "," + it.tonThucTe + ","
                            + it.tieuThuNgay + "," + it.leadTime + "," + it.tonAnToan + "," + it.rop + ",\""
                            + it.trangThai.replace("\"", "\"\"") + "\"," + (it.deXuatNhap > 0 ? it.deXuatNhap : 0) + ","
                            + utils.CsvHelper.cell(it.nhaCungCap) + "\n");
                }
            }

            JOptionPane.showMessageDialog(this,
                    "ĐÃ XUẤT BÁO CÁO ROP (.CSV) CHUẨN UTF-8 BOM!\n\nĐường dẫn: " + outFile.getAbsolutePath(),
                    "Xuất báo cáo thành công", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất báo cáo CSV: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
