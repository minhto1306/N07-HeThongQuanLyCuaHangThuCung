package gui;

import entity.PhongLuuTru;

import utils.IconHelper;
import utils.ThemeColors;
import utils.UserSession;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Phân hệ Quản lý Khách sạn Thú cưng (Pet Hotel & Boarding Management).
 * - Sơ đồ Phòng / Chuồng Lưu trú dạng Lưới (Room Grid Matrix).
 * - Phân chia 3 hạng phòng: Tiêu chuẩn, VIP Suite, Condo cho Mèo.
 * - Trực quan trạng thái Happy Hues 15: Phòng Trống (#c3f0ca), Đang có khách (#ffc6c7), Đang dọn dẹp (#fef3c7).
 * - Quy trình nghiệp vụ: Check-in, Nhật ký dinh dưỡng & chăm sóc trong ngày, Check-out tự động đẩy sang POS.
 */
/*
 * MỤC LỤC CHỨC NĂNG — PetHotelPanel
 * - Khởi tạo lưới phòng & KPI     : khoiTaoGiaoDien(), taoTheKpi(), locVaHienThiGridPhong(), taoThePhongCard()
 * - Check-in / Check-out phòng    : moDialogCheckIn(), thucHienCheckOut(), hoanTatCheckOutSauThanhToan()
 * - Luồng BUS / DAO               : PetHotelBus -> PhongLuuTruDAO (PhongLuuTru, LichSuLuuTru)
 */
public class PetHotelPanel extends JPanel {

    private final DecimalFormat dfMoney = new DecimalFormat("#,### đ");
    private final DateTimeFormatter dtfDisplay = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter dtfShort = DateTimeFormatter.ofPattern("HH:mm - dd/MM");

    // DATA MODEL CHO PHÒNG LƯU TRÚ PET HOTEL
    // note lai: PhongLuuTru da duoc chuyen thanh Entity rieng trong package entity de khoi bi loi dao import nguoc gui

    private static final List<PhongLuuTru> DANH_SACH_PHONG = new ArrayList<>();
    private static final List<PetHotelPanel> INSTANCES = new ArrayList<>();

    static {
        dongBoPhongTuDatabase();
    }

    public static void dongBoPhongTuDatabase() {
        try {
            bus.PetHotelBus hotelBus = new bus.PetHotelBus();
            List<PhongLuuTru> dbList = hotelBus.layDanhSachPhong();
            if (dbList != null) {
                DANH_SACH_PHONG.clear();
                DANH_SACH_PHONG.addAll(dbList);
            }
        } catch (Exception e) {
            System.err.println("[PetHotelPanel] Lỗi tải phòng lưu trú CSDL: " + e.getMessage());
        }
    }

    public static void dongBoVaLamMoiGiaoDien() {
        dongBoPhongTuDatabase();
        for (PetHotelPanel panel : INSTANCES) {
            panel.phongDangChon = DANH_SACH_PHONG.stream()
                    .filter(p -> panel.phongDangChon != null
                            && p.getMaPhong().equalsIgnoreCase(panel.phongDangChon.getMaPhong()))
                    .findFirst().orElse(DANH_SACH_PHONG.isEmpty() ? null : DANH_SACH_PHONG.get(0));
            panel.capNhatSoLieuKPI();
            panel.locVaHienThiGridPhong();
            if (panel.phongDangChon != null) panel.capNhatKhungChiTiet(panel.phongDangChon);
        }
    }

    public static boolean luuPhongXuongDB(PhongLuuTru p) {
        if (p == null) return false;
        try {
            return new bus.PetHotelBus().capNhatPhong(p);
        } catch (Exception e) {
            System.err.println("[PetHotelPanel] Lỗi cập nhật phòng CSDL: " + e.getMessage());
            return false;
        }
    }

    public static boolean luuThongTinLuuTruXuongDB(PhongLuuTru p) {
        if (p == null) return false;
        try {
            return new bus.PetHotelBus().capNhatThongTinLuuTru(p);
        } catch (Exception e) {
            System.err.println("[PetHotelPanel] Lỗi cập nhật thông tin lưu trú CSDL: " + e.getMessage());
            return false;
        }
    }

    private static PhongLuuTru copyPhong(PhongLuuTru src) {
        PhongLuuTru dst = new PhongLuuTru(src.getMaPhong(), src.getLoaiPhong(), src.getDonGiaNgay(), src.getTrangThai());
        dst.setTenThuCung(src.getTenThuCung());
        dst.setGiongLoai(src.getGiongLoai());
        dst.setTenChu(src.getTenChu());
        dst.setSdtChu(src.getSdtChu());
        dst.setThoiGianCheckIn(src.getThoiGianCheckIn());
        dst.setDuKienCheckOut(src.getDuKienCheckOut());
        dst.setGhiChuChamSoc(src.getGhiChuChamSoc());
        dst.setDaChoAnSang(src.isDaChoAnSang());
        dst.setDaChoAnToi(src.isDaChoAnToi());
        dst.setDaDiDaoVeSinh(src.isDaDiDaoVeSinh());
        dst.setPhiDichVuPhatSinh(src.getPhiDichVuPhatSinh());
        return dst;
    }

    // UI Components
    private JPanel pnlGridMatrix;
    private JPanel pnlDetailsContainer;
    private JLabel lblKpiTongPhong;
    private JLabel lblKpiDangLuuTru;
    private JLabel lblKpiPhongTrong;
    private JLabel lblKpiDangDonDep;

    private String boLocLoaiPhong = "TẤT CẢ";
    private String boLocTrangThai = "TẤT CẢ";
    private PhongLuuTru phongDangChon = null;

    public PetHotelPanel() {
        INSTANCES.add(this);
        setLayout(new BorderLayout(0, 10));
        setBackground(ThemeColors.BACKGROUND);
        setBorder(new EmptyBorder(12, 16, 14, 16));

        khoiTaoGiaoDien();
        if (!DANH_SACH_PHONG.isEmpty()) {
            phongDangChon = DANH_SACH_PHONG.get(0);
            capNhatKhungChiTiet(phongDangChon);
        }
        capNhatSoLieuKPI();
        locVaHienThiGridPhong();
    }

    private void khoiTaoGiaoDien() {
        // 1. Vùng Header & KPI trên đỉnh
        JPanel pnlNorth = new JPanel(new BorderLayout(0, 10));
        pnlNorth.setOpaque(false);

        // Title Header
        JPanel pnlTitle = new JPanel(new BorderLayout());
        pnlTitle.setOpaque(false);

        JLabel lblTitle = new JLabel("QUẢN LÝ LƯU TRÚ THÚ CƯNG (PET HOTEL & BOARDING)",
                IconHelper.getPrimaryIcon(IconHelper.HOME, 22), SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(ThemeColors.TEXT_PRIMARY);
        lblTitle.setIconTextGap(10);

        JLabel lblSub = new JLabel("Sơ đồ phòng/chuồng thời gian thực, nhật ký dinh dưỡng và quy trình check-in / check-out 1 chạm", SwingConstants.LEFT);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(ThemeColors.TEXT_SECONDARY);

        pnlTitle.add(lblTitle, BorderLayout.NORTH);
        pnlTitle.add(lblSub, BorderLayout.SOUTH);

        // 4 Thẻ KPI trực quan
        JPanel pnlKPIs = new JPanel(new GridLayout(1, 4, 12, 0));
        pnlKPIs.setOpaque(false);

        lblKpiTongPhong = new JLabel("12", SwingConstants.LEFT);
        lblKpiDangLuuTru = new JLabel("5", SwingConstants.LEFT);
        lblKpiPhongTrong = new JLabel("6", SwingConstants.LEFT);
        lblKpiDangDonDep = new JLabel("1", SwingConstants.LEFT);

        pnlKPIs.add(taoTheKpi("TỔNG SỐ PHÒNG", lblKpiTongPhong, "Tổng số chuồng tiêu chuẩn/VIP", ThemeColors.SURFACE, ThemeColors.TEXT_PRIMARY, IconHelper.BOXES));
        pnlKPIs.add(taoTheKpi("ĐANG CÓ KHÁCH", lblKpiDangLuuTru, "Phòng đang có thú cưng lưu trú", new Color(0xFF, 0xEB, 0xEE), new Color(0x9E, 0x22, 0x38), IconHelper.PAW));
        pnlKPIs.add(taoTheKpi("PHÒNG TRỐNG", lblKpiPhongTrong, "Sẵn sàng tiếp nhận ngay", new Color(0xED, 0xFA, 0xEE), new Color(0x23, 0x4E, 0x27), IconHelper.CHECK));
        pnlKPIs.add(taoTheKpi("ĐANG DỌN DẸP", lblKpiDangDonDep, "Khử trùng tia cực tím & đệm", new Color(0xFE, 0xF3, 0xC7), new Color(0x92, 0x40, 0x0E), IconHelper.REFRESH));

        // Thanh công cụ bộ lọc và nút tác vụ
        JPanel pnlToolbar = new JPanel(new BorderLayout(10, 0));
        pnlToolbar.setOpaque(false);

        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlFilters.setOpaque(false);

        String[] loaiPhongs = {"TẤT CẢ", "Phòng Tiêu chuẩn", "Phòng VIP Suite", "Condo cho Mèo"};
        for (String lp : loaiPhongs) {
            JButton btnFilter = ThemeColors.createSecondaryButton(lp, null);
            btnFilter.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btnFilter.addActionListener(e -> {
                boLocLoaiPhong = lp;
                locVaHienThiGridPhong();
            });
            pnlFilters.add(btnFilter);
        }

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        pnlActions.setOpaque(false);

        JButton btnCheckInMoi = ThemeColors.createPrimaryButton("+ Tiếp nhận gửi thú cưng", IconHelper.getIcon(IconHelper.PLUS, 15, ThemeColors.TEXT_PRIMARY));
        btnCheckInMoi.addActionListener(e -> moDialogCheckIn(null));

        JButton btnLamMoi = ThemeColors.createSecondaryButton("Làm mới", IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
        btnLamMoi.addActionListener(e -> {
            capNhatSoLieuKPI();
            locVaHienThiGridPhong();
            if (phongDangChon != null) capNhatKhungChiTiet(phongDangChon);
        });

        pnlActions.add(btnCheckInMoi);
        pnlActions.add(btnLamMoi);

        pnlToolbar.add(pnlFilters, BorderLayout.WEST);
        pnlToolbar.add(pnlActions, BorderLayout.EAST);

        pnlNorth.add(pnlTitle, BorderLayout.NORTH);
        pnlNorth.add(pnlKPIs, BorderLayout.CENTER);
        pnlNorth.add(pnlToolbar, BorderLayout.SOUTH);

        add(pnlNorth, BorderLayout.NORTH);

        // 2. Vùng Nội dung: Cột Trái (Sơ đồ Lưới thu gọn) + Cột Phải (Chi tiết & Form nhập thông tin mở rộng)
        JPanel pnlCenter = new JPanel(new BorderLayout(12, 0));
        pnlCenter.setOpaque(false);

        // Sơ đồ Lưới phòng (Room Grid Matrix thu gọn)
        pnlGridMatrix = new JPanel(new GridLayout(0, 3, 8, 8));
        pnlGridMatrix.setOpaque(false);

        JPanel pnlGridWrapper = new JPanel(new BorderLayout());
        pnlGridWrapper.setOpaque(false);
        pnlGridWrapper.add(pnlGridMatrix, BorderLayout.NORTH);

        JScrollPane scrollGrid = new JScrollPane(pnlGridWrapper);
        scrollGrid.setBorder(null);
        scrollGrid.setOpaque(false);
        scrollGrid.getViewport().setOpaque(false);
        scrollGrid.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);

        // Bảng Chi tiết & Nhập thông tin bên phải mở rộng không gian
        pnlDetailsContainer = new JPanel(new BorderLayout());
        pnlDetailsContainer.setPreferredSize(new Dimension(475, 0));
        pnlDetailsContainer.setBackground(ThemeColors.SURFACE);
        pnlDetailsContainer.setBorder(ThemeColors.createCardBorder(12, 16, 12, 16));

        pnlCenter.add(scrollGrid, BorderLayout.CENTER);
        pnlCenter.add(pnlDetailsContainer, BorderLayout.EAST);

        add(pnlCenter, BorderLayout.CENTER);
    }

    private JPanel taoTheKpi(String tieuDe, JLabel lblGiaTri, String moTa, Color bgColor, Color textColor, String iconName) {
        JPanel card = new JPanel(new BorderLayout(6, 4));
        card.setBackground(bgColor);
        card.setBorder(new CompoundBorder(
                new LineBorder(ThemeColors.BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JLabel lblTitle = new JLabel(tieuDe);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(ThemeColors.TEXT_MUTED);

        JLabel lblIcon = new JLabel(IconHelper.getIcon(iconName, 16, textColor));

        pnlTop.add(lblTitle, BorderLayout.WEST);
        pnlTop.add(lblIcon, BorderLayout.EAST);

        lblGiaTri.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblGiaTri.setForeground(textColor);

        JLabel lblSub = new JLabel(moTa);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(ThemeColors.TEXT_SECONDARY);

        card.add(pnlTop, BorderLayout.NORTH);
        card.add(lblGiaTri, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    public void capNhatSoLieuKPI() {
        int tong = DANH_SACH_PHONG.size();
        int dangCoKhach = 0;
        int trong = 0;
        int donDep = 0;

        for (PhongLuuTru p : DANH_SACH_PHONG) {
            if ("ĐANG CÓ KHÁCH".equalsIgnoreCase(p.getTrangThai())) dangCoKhach++;
            else if ("TRỐNG".equalsIgnoreCase(p.getTrangThai())) trong++;
            else if ("ĐANG DỌN DẸP".equalsIgnoreCase(p.getTrangThai())) donDep++;
        }

        lblKpiTongPhong.setText(String.valueOf(tong));
        lblKpiDangLuuTru.setText(String.valueOf(dangCoKhach));
        lblKpiPhongTrong.setText(String.valueOf(trong));
        lblKpiDangDonDep.setText(String.valueOf(donDep));
    }

    private void locVaHienThiGridPhong() {
        pnlGridMatrix.removeAll();

        for (PhongLuuTru p : DANH_SACH_PHONG) {
            boolean matchLoai = "TẤT CẢ".equalsIgnoreCase(boLocLoaiPhong) || p.getLoaiPhong().equalsIgnoreCase(boLocLoaiPhong);
            boolean matchTrangThai = "TẤT CẢ".equalsIgnoreCase(boLocTrangThai) || p.getTrangThai().equalsIgnoreCase(boLocTrangThai);

            if (matchLoai && matchTrangThai) {
                pnlGridMatrix.add(taoThePhongCard(p));
            }
        }

        pnlGridMatrix.revalidate();
        pnlGridMatrix.repaint();
    }

    private JPanel taoThePhongCard(PhongLuuTru p) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setPreferredSize(new Dimension(170, 112));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        boolean isOccupied = "ĐANG CÓ KHÁCH".equalsIgnoreCase(p.getTrangThai());
        boolean isCleaning = "ĐANG DỌN DẸP".equalsIgnoreCase(p.getTrangThai());
        boolean isSelected = (phongDangChon != null && phongDangChon.getMaPhong().equals(p.getMaPhong()));

        Color cardBg = isOccupied ? new Color(0xFF, 0xF5, 0xF5) : (isCleaning ? new Color(0xFF, 0xFB, 0xEB) : ThemeColors.SURFACE);
        card.setBackground(cardBg);

        Border baseBorder = isSelected
                ? new CompoundBorder(new LineBorder(ThemeColors.PRIMARY, 2, true), new EmptyBorder(6, 8, 6, 8))
                : new CompoundBorder(new LineBorder(ThemeColors.BORDER, 1, true), new EmptyBorder(7, 9, 7, 9));
        card.setBorder(baseBorder);

        // Header thẻ phòng: Mã phòng + Badge trạng thái gọn
        JPanel pnlHeader = new JPanel(new BorderLayout(4, 0));
        pnlHeader.setOpaque(false);

        JLabel lblMaPhong = new JLabel(p.getMaPhong());
        lblMaPhong.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMaPhong.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblBadge;
        if (isOccupied) {
            lblBadge = ThemeColors.createBadge("CÓ KHÁCH", new Color(0xFF, 0xC6, 0xC7), ThemeColors.TEXT_PRIMARY);
        } else if (isCleaning) {
            lblBadge = ThemeColors.createBadge("ĐANG DỌN", new Color(0xFE, 0xF3, 0xC7), new Color(0x92, 0x40, 0x0E));
        } else {
            lblBadge = ThemeColors.createBadge("TRỐNG", new Color(0xC3, 0xF0, 0xCA), new Color(0x23, 0x4E, 0x27));
        }

        pnlHeader.add(lblMaPhong, BorderLayout.WEST);
        pnlHeader.add(lblBadge, BorderLayout.EAST);

        // Nội dung giữa thu gọn
        JPanel pnlCenter = new JPanel(new GridLayout(isOccupied ? 3 : 2, 1, 0, 1));
        pnlCenter.setOpaque(false);

        JLabel lblLoaiGia = new JLabel(p.getLoaiPhong() + " · " + dfMoney.format(p.getDonGiaNgay()) + "/ng");
        lblLoaiGia.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblLoaiGia.setForeground(ThemeColors.TEXT_MUTED);
        pnlCenter.add(lblLoaiGia);

        if (isOccupied) {
            JLabel lblBe = new JLabel("Bé: " + p.getTenThuCung());
            lblBe.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblBe.setForeground(ThemeColors.TEXT_PRIMARY);

            String timeStr = "Vào: " + (p.getThoiGianCheckIn() != null ? p.getThoiGianCheckIn().format(dtfShort) : "—");
            JLabel lblTime = new JLabel(timeStr);
            lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblTime.setForeground(ThemeColors.TEXT_SECONDARY);

            pnlCenter.add(lblBe);
            pnlCenter.add(lblTime);
        } else if (isCleaning) {
            JLabel lblClean = new JLabel("Khử trùng UV & thay đệm");
            lblClean.setFont(new Font("Segoe UI", Font.ITALIC, 10));
            lblClean.setForeground(new Color(0x92, 0x40, 0x0E));
            pnlCenter.add(lblClean);
        } else {
            JLabel lblSanSang = new JLabel("Sẵn sàng nhận thú cưng");
            lblSanSang.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            lblSanSang.setForeground(new Color(0x23, 0x4E, 0x27));
            pnlCenter.add(lblSanSang);
        }

        // Footer thẻ: Gợi ý gọn
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setOpaque(false);

        JLabel lblActionHint = new JLabel(isOccupied ? "Chi tiết & Nhật ký >" : (isCleaning ? "Hoàn tất dọn >" : "+ Nhập thông tin >"));
        lblActionHint.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblActionHint.setForeground(isOccupied ? ThemeColors.PRIMARY_ACTIVE : (isCleaning ? new Color(0x92, 0x40, 0x0E) : ThemeColors.PRIMARY));
        pnlFooter.add(lblActionHint, BorderLayout.EAST);

        card.add(pnlHeader, BorderLayout.NORTH);
        card.add(pnlCenter, BorderLayout.CENTER);
        card.add(pnlFooter, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                phongDangChon = p;
                locVaHienThiGridPhong();
                capNhatKhungChiTiet(p);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!card.getBackground().equals(ThemeColors.PRIMARY_TINT)) {
                    card.setBorder(new CompoundBorder(
                            new LineBorder(ThemeColors.PRIMARY_HOVER, 1, true),
                            new EmptyBorder(7, 9, 7, 9)
                    ));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (phongDangChon != null && phongDangChon.getMaPhong().equals(p.getMaPhong())) {
                    card.setBorder(new CompoundBorder(
                            new LineBorder(ThemeColors.PRIMARY, 2, true),
                            new EmptyBorder(6, 8, 6, 8)
                    ));
                } else {
                    card.setBorder(new CompoundBorder(
                            new LineBorder(ThemeColors.BORDER, 1, true),
                            new EmptyBorder(7, 9, 7, 9)
                    ));
                }
            }
        });

        return card;
    }

    private void capNhatKhungChiTiet(PhongLuuTru p) {
        pnlDetailsContainer.removeAll();

        if (p == null) {
            pnlDetailsContainer.revalidate();
            pnlDetailsContainer.repaint();
            return;
        }

        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setOpaque(false);
        pnl.setBorder(new EmptyBorder(6, 4, 8, 4));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(2, 0, 4, 0);

        // 1. Header chi tiết phòng (có khoảng đệm trên rõ ràng, không bị cắt chữ)
        JPanel pnlHead = new JPanel(new BorderLayout(8, 0));
        pnlHead.setOpaque(false);

        JLabel lblMa = new JLabel("PHÒNG " + p.getMaPhong() + " · " + p.getLoaiPhong());
        lblMa.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblMa.setForeground(ThemeColors.TEXT_PRIMARY);

        JLabel lblBadgeStatus;
        if ("ĐANG CÓ KHÁCH".equalsIgnoreCase(p.getTrangThai())) {
            lblBadgeStatus = ThemeColors.createBadge("ĐANG LƯU TRÚ", new Color(0xFF, 0xC6, 0xC7), ThemeColors.TEXT_PRIMARY);
        } else if ("ĐANG DỌN DẸP".equalsIgnoreCase(p.getTrangThai())) {
            lblBadgeStatus = ThemeColors.createBadge("ĐANG DỌN", new Color(0xFE, 0xF3, 0xC7), new Color(0x92, 0x40, 0x0E));
        } else {
            lblBadgeStatus = ThemeColors.createBadge("SẴN SÀNG", new Color(0xC3, 0xF0, 0xCA), new Color(0x23, 0x4E, 0x27));
        }

        pnlHead.add(lblMa, BorderLayout.WEST);
        pnlHead.add(lblBadgeStatus, BorderLayout.EAST);
        pnl.add(pnlHead, gbc);

        // Giá phòng
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblGia = new JLabel("Đơn giá lưu trú: " + dfMoney.format(p.getDonGiaNgay()) + " / ngày (24 giờ)");
        lblGia.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGia.setForeground(ThemeColors.TEXT_SECONDARY);
        pnl.add(lblGia, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 8, 0);
        JSeparator sep1 = new JSeparator();
        sep1.setForeground(ThemeColors.BORDER);
        pnl.add(sep1, gbc);

        if ("ĐANG CÓ KHÁCH".equalsIgnoreCase(p.getTrangThai())) {
            // Thông tin thú cưng & chủ nuôi (dùng taoRowThongTin căn lề trái x=0 chuẩn xác)
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 4, 0);
            JLabel lblSecThuCung = new JLabel("THÔNG TIN BÉ CƯNG & KHÁCH HÀNG");
            lblSecThuCung.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblSecThuCung.setForeground(ThemeColors.PRIMARY_ACTIVE);
            pnl.add(lblSecThuCung, gbc);

            gbc.insets = new Insets(1, 0, 1, 0);
            gbc.gridy++;
            pnl.add(taoRowThongTin("Tên bé cưng:", p.getTenThuCung() + " (" + p.getGiongLoai() + ")"), gbc);
            gbc.gridy++;
            pnl.add(taoRowThongTin("Chủ sở hữu:", p.getTenChu() + " - " + p.getSdtChu()), gbc);
            gbc.gridy++;
            pnl.add(taoRowThongTin("Thời gian gửi:", p.getThoiGianCheckIn() != null ? p.getThoiGianCheckIn().format(dtfDisplay) : "—"), gbc);
            gbc.gridy++;
            pnl.add(taoRowThongTin("Dự kiến đón:", p.getDuKienCheckOut() != null ? p.getDuKienCheckOut().format(dtfDisplay) : "—"), gbc);
            gbc.gridy++;
            gbc.insets = new Insets(1, 0, 8, 0);
            pnl.add(taoRowThongTin("Dặn dò đặc biệt:", p.getGhiChuChamSoc() != null && !p.getGhiChuChamSoc().isEmpty() ? p.getGhiChuChamSoc() : "Không có"), gbc);

            // Form chỉnh sửa trực tiếp ngay trên khung bên phải
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 6, 0);
            JPanel pnlQuickEdit = new JPanel(new GridBagLayout());
            pnlQuickEdit.setBackground(ThemeColors.BACKGROUND);
            pnlQuickEdit.setBorder(new CompoundBorder(
                    new LineBorder(ThemeColors.BORDER, 1, true),
                    new EmptyBorder(8, 10, 8, 10)
            ));
            GridBagConstraints ge = new GridBagConstraints();
            ge.fill = GridBagConstraints.HORIZONTAL;
            ge.insets = new Insets(2, 2, 2, 2);

            JTextField txtEditBe = new JTextField(p.getTenThuCung());
            JTextField txtEditChu = new JTextField(p.getTenChu());
            JTextField txtEditSdt = new JTextField(p.getSdtChu());
            JTextField txtEditNote = new JTextField(p.getGhiChuChamSoc() != null ? p.getGhiChuChamSoc() : "");
            JTextField txtEditPhi = new JTextField(p.getPhiDichVuPhatSinh() > 0 ? String.valueOf(p.getPhiDichVuPhatSinh()) : "0");

            ge.gridx = 0; ge.gridy = 0; ge.weightx = 0;
            pnlQuickEdit.add(new JLabel("Bé cưng:"), ge);
            ge.gridx = 1; ge.weightx = 0.5;
            pnlQuickEdit.add(txtEditBe, ge);
            ge.gridx = 2; ge.weightx = 0;
            pnlQuickEdit.add(new JLabel("SĐT:"), ge);
            ge.gridx = 3; ge.weightx = 0.5;
            pnlQuickEdit.add(txtEditSdt, ge);

            ge.gridx = 0; ge.gridy = 1; ge.weightx = 0;
            pnlQuickEdit.add(new JLabel("Chủ nuôi:"), ge);
            ge.gridx = 1; ge.gridwidth = 3; ge.weightx = 1.0;
            pnlQuickEdit.add(txtEditChu, ge);

            ge.gridx = 0; ge.gridy = 2; ge.gridwidth = 1; ge.weightx = 0;
            pnlQuickEdit.add(new JLabel("Dặn dò:"), ge);
            ge.gridx = 1; ge.gridwidth = 3; ge.weightx = 1.0;
            pnlQuickEdit.add(txtEditNote, ge);

            ge.gridx = 0; ge.gridy = 3; ge.gridwidth = 1; ge.weightx = 0;
            pnlQuickEdit.add(new JLabel("Phí phát sinh:"), ge);
            ge.gridx = 1; ge.gridwidth = 3; ge.weightx = 1.0;
            pnlQuickEdit.add(txtEditPhi, ge);

            pnl.add(pnlQuickEdit, gbc);

            // Nhật ký chăm sóc trong ngày (Daily Care Checklist)
            gbc.gridy++;
            gbc.insets = new Insets(2, 0, 4, 0);
            JLabel lblSecCare = new JLabel("NHẬT KÝ CHĂM SÓC TRONG NGÀY");
            lblSecCare.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblSecCare.setForeground(ThemeColors.PRIMARY_ACTIVE);
            pnl.add(lblSecCare, gbc);

            JCheckBox chkAnSang = new JCheckBox("Đã cho ăn sáng & nước (07:30)", p.isDaChoAnSang());
            chkAnSang.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            chkAnSang.setOpaque(false);
            chkAnSang.setFocusPainted(false);
            chkAnSang.addActionListener(e -> {
                PhongLuuTru req = copyPhong(p);
                req.setDaChoAnSang(chkAnSang.isSelected());
                if (luuThongTinLuuTruXuongDB(req)) {
                    p.setDaChoAnSang(req.isDaChoAnSang());
                } else {
                    JOptionPane.showMessageDialog(this, "Phòng " + p.getMaPhong() + " không còn ở trạng thái đang có khách. Đang làm mới!", "Lỗi đồng bộ", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                }
            });

            JCheckBox chkDiDao = new JCheckBox("Đã dắt đi dạo sân chơi (09:00)", p.isDaDiDaoVeSinh());
            chkDiDao.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            chkDiDao.setOpaque(false);
            chkDiDao.setFocusPainted(false);
            chkDiDao.addActionListener(e -> {
                PhongLuuTru req = copyPhong(p);
                req.setDaDiDaoVeSinh(chkDiDao.isSelected());
                if (luuThongTinLuuTruXuongDB(req)) {
                    p.setDaDiDaoVeSinh(req.isDaDiDaoVeSinh());
                } else {
                    JOptionPane.showMessageDialog(this, "Phòng " + p.getMaPhong() + " không còn ở trạng thái đang có khách. Đang làm mới!", "Lỗi đồng bộ", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                }
            });

            JCheckBox chkAnToi = new JCheckBox("Đã cho ăn chiều & đệm ấm (17:30)", p.isDaChoAnToi());
            chkAnToi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            chkAnToi.setOpaque(false);
            chkAnToi.setFocusPainted(false);
            chkAnToi.addActionListener(e -> {
                PhongLuuTru req = copyPhong(p);
                req.setDaChoAnToi(chkAnToi.isSelected());
                if (luuThongTinLuuTruXuongDB(req)) {
                    p.setDaChoAnToi(req.isDaChoAnToi());
                } else {
                    JOptionPane.showMessageDialog(this, "Phòng " + p.getMaPhong() + " không còn ở trạng thái đang có khách. Đang làm mới!", "Lỗi đồng bộ", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                }
            });

            gbc.insets = new Insets(1, 0, 1, 0);
            gbc.gridy++;
            pnl.add(chkAnSang, gbc);
            gbc.gridy++;
            pnl.add(chkDiDao, gbc);
            gbc.gridy++;
            gbc.insets = new Insets(1, 0, 8, 0);
            pnl.add(chkAnToi, gbc);

            // Nút Lưu cập nhật nhanh & Check-out tính tiền
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 6, 0);
            JButton btnLuuCapNhat = ThemeColors.createSecondaryButton("Lưu cập nhật thông tin & Dặn dò", IconHelper.getIcon(IconHelper.EDIT, 14, ThemeColors.PRIMARY_ACTIVE));
            btnLuuCapNhat.setPreferredSize(new Dimension(0, 32));
            btnLuuCapNhat.addActionListener(e -> {
                String editSdt = txtEditSdt.getText().trim();
                if (!editSdt.isEmpty() && !editSdt.matches("^0\\d{9}$")) {
                    JOptionPane.showMessageDialog(this,
                            "Số điện thoại chủ nuôi chưa hợp lệ (phải gồm 10 chữ số bắt đầu bằng 0, vd: 0901234567)!",
                            "Sai định dạng SĐT", JOptionPane.WARNING_MESSAGE);
                    txtEditSdt.requestFocus();
                    txtEditSdt.selectAll();
                    return;
                }
                PhongLuuTru req = copyPhong(p);
                if (!txtEditBe.getText().trim().isEmpty()) req.setTenThuCung(txtEditBe.getText().trim());
                if (!txtEditChu.getText().trim().isEmpty()) req.setTenChu(txtEditChu.getText().trim());
                if (!editSdt.isEmpty()) req.setSdtChu(editSdt);
                req.setGhiChuChamSoc(txtEditNote.getText().trim());
                try {
                    String rawPhi = txtEditPhi.getText().trim().replaceAll("[^0-9]", "");
                    req.setPhiDichVuPhatSinh(rawPhi.isEmpty() ? 0L : Long.parseLong(rawPhi));
                } catch (Exception ignored) { System.err.println("[PetHotelPanel] " + ignored.getMessage()); }
                if (!luuThongTinLuuTruXuongDB(req)) {
                    JOptionPane.showMessageDialog(this, "Không thể cập nhật thông tin phòng " + p.getMaPhong() + " (phòng vừa được check-out hoặc thay đổi trạng thái)!", "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                    return;
                }
                p.setTenThuCung(req.getTenThuCung());
                p.setTenChu(req.getTenChu());
                p.setSdtChu(req.getSdtChu());
                p.setGhiChuChamSoc(req.getGhiChuChamSoc());
                p.setPhiDichVuPhatSinh(req.getPhiDichVuPhatSinh());
                locVaHienThiGridPhong();
                capNhatKhungChiTiet(p);
                JOptionPane.showMessageDialog(this, "Đã lưu cập nhật thông tin lưu trú phòng " + p.getMaPhong() + "!", "Đã lưu", JOptionPane.INFORMATION_MESSAGE);
            });
            pnl.add(btnLuuCapNhat, gbc);
            // nút gửi email báo cáo chăm sóc & dinh dưỡng trong ngày cho chủ nuôi
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 6, 0);
            JButton btnGuiBaoCao = ThemeColors.createSecondaryButton("Gửi Email Báo Cáo Chăm Sóc Cho Chủ", IconHelper.getIcon(IconHelper.CLIPBOARD_CHECK, 14, ThemeColors.PRIMARY_ACTIVE));
            btnGuiBaoCao.setPreferredSize(new Dimension(0, 32));
            btnGuiBaoCao.addActionListener(e -> {
                String emailChu = "";
                try {
                    entity.KhachHang kh = new bus.KhachHangBus().timKhachHangTheoSoDienThoai(p.getSdtChu());
                    if (kh != null && kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
                        emailChu = kh.getEmail().trim();
                    }
                } catch (Exception ignored) {}
                if (emailChu.isEmpty() || !emailChu.contains("@")) {
                    JOptionPane.showMessageDialog(this,
                            "Khách hàng [" + p.getTenChu() + " - " + p.getSdtChu() + "] chưa có địa chỉ Email hợp lệ!\nVui lòng cập nhật Email ở tab 'Khách hàng Thành viên' trước khi gửi.",
                            "Thiếu Email khách hàng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String tieuDe = "[Mio Pet Hotel] Nhật Ký Chăm Sóc Hàng Ngày Cho Bé " + (p.getTenThuCung().isEmpty() ? "Cưng" : p.getTenThuCung());
                String html = utils.EmailThongBaoHelper.taoEmailBaoCaoDinhDuong(
                        p.getTenChu(), p.getMaPhong(), p.getTenThuCung(), p.isDaChoAnSang(), p.isDaChoAnToi(), p.isDaDiDaoVeSinh(), p.getPhiDichVuPhatSinh(), p.getGhiChuChamSoc());
                utils.EmailThongBaoHelper.moHopThoaiGuiEmail(SwingUtilities.getWindowAncestor(this), emailChu, tieuDe, html);
            });
            pnl.add(btnGuiBaoCao, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 4, 0);
            JButton btnCheckOut = ThemeColors.createPrimaryButton("Check-out & Đẩy sang POS thanh toán", IconHelper.getIcon(IconHelper.RECEIPT, 16, ThemeColors.TEXT_PRIMARY));
            btnCheckOut.setPreferredSize(new Dimension(0, 36));
            btnCheckOut.addActionListener(e -> thucHienCheckOut(p));
            pnl.add(btnCheckOut, gbc);

        } else if ("ĐANG DỌN DẸP".equalsIgnoreCase(p.getTrangThai())) {
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 14, 0);
            JLabel lblDonDep = new JLabel("Phòng đang trong quy trình khử trùng tiêu chuẩn");
            lblDonDep.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblDonDep.setForeground(ThemeColors.TEXT_SECONDARY);
            pnl.add(lblDonDep, gbc);

            gbc.gridy++;
            JButton btnHoanTatDon = ThemeColors.createPrimaryButton("Đánh dấu Đã Dọn Xong & Sẵn Sàng", IconHelper.getIcon(IconHelper.CHECK, 15, ThemeColors.TEXT_PRIMARY));
            btnHoanTatDon.setPreferredSize(new Dimension(0, 38));
            btnHoanTatDon.addActionListener(e -> {
                PhongLuuTru req = copyPhong(p);
                req.setTrangThai("TRỐNG");
                req.setTenThuCung("");
                req.setTenChu("");
                req.setSdtChu("");
                req.setGiongLoai("");
                req.setThoiGianCheckIn(null);
                req.setDuKienCheckOut(null);
                req.setGhiChuChamSoc("");
                req.setPhiDichVuPhatSinh(0L);
                if (!luuPhongXuongDB(req)) {
                    JOptionPane.showMessageDialog(this, "Không thể hoàn tất dọn phòng " + p.getMaPhong() + " (trạng thái vừa thay đổi). Đang làm mới!", "Lỗi đồng bộ", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                    return;
                }
                dongBoVaLamMoiGiaoDien();
                JOptionPane.showMessageDialog(this, "Phòng " + p.getMaPhong() + " đã sẵn sàng tiếp nhận bé cưng mới!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            });
            pnl.add(btnHoanTatDon, gbc);

        } else {
            // Phòng TRỐNG -> Hiển thị luôn Form Nhập Thông Tin Check-in trực tiếp bên phải
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 6, 0);
            JLabel lblTrong = new JLabel("NHẬP THÔNG TIN TIẾP NHẬN BÉ CƯNG VÀO PHÒNG " + p.getMaPhong());
            lblTrong.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTrong.setForeground(new Color(0x23, 0x4E, 0x27));
            pnl.add(lblTrong, gbc);

            JPanel pnlFormIn = new JPanel(new GridBagLayout());
            pnlFormIn.setBackground(ThemeColors.BACKGROUND);
            pnlFormIn.setBorder(new CompoundBorder(
                    new LineBorder(ThemeColors.BORDER, 1, true),
                    new EmptyBorder(10, 12, 10, 12)
            ));
            GridBagConstraints gf = new GridBagConstraints();
            gf.fill = GridBagConstraints.HORIZONTAL;
            gf.insets = new Insets(3, 2, 3, 2);

            JTextField txtBeIn = new JTextField();
            JTextField txtGiongIn = new JTextField("Poodle / Mèo Anh");
            JTextField txtChuIn = new JTextField();
            JTextField txtSdtIn = new JTextField();
            JSpinner spnSoNgay = new JSpinner(new SpinnerNumberModel(2, 1, 30, 1));
            JTextField txtDanDoIn = new JTextField("Ăn hạt 2 bữa/ngày, dắt đi dạo sáng");

            gf.gridx = 0; gf.gridy = 0; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("Tên thú cưng (*):"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(txtBeIn, gf);

            gf.gridx = 0; gf.gridy = 1; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("Giống & Cân nặng:"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(txtGiongIn, gf);

            gf.gridx = 0; gf.gridy = 2; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("Họ tên chủ (*):"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(txtChuIn, gf);

            gf.gridx = 0; gf.gridy = 3; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("SĐT liên hệ (*):"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(txtSdtIn, gf);

            gf.gridx = 0; gf.gridy = 4; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("Số ngày gửi:"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(spnSoNgay, gf);

            gf.gridx = 0; gf.gridy = 5; gf.weightx = 0.3;
            pnlFormIn.add(new JLabel("Dặn dò chăm sóc:"), gf);
            gf.gridx = 1; gf.weightx = 0.7;
            pnlFormIn.add(txtDanDoIn, gf);

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 10, 0);
            pnl.add(pnlFormIn, gbc);

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 6, 0);
            JButton btnCheckInPhong = ThemeColors.createPrimaryButton("+ Xác nhận Check-in ngay vào phòng " + p.getMaPhong(), IconHelper.getIcon(IconHelper.CHECK, 15, ThemeColors.TEXT_PRIMARY));
            btnCheckInPhong.setPreferredSize(new Dimension(0, 36));
            btnCheckInPhong.addActionListener(e -> {
                String tenBe = txtBeIn.getText().trim();
                String tenChu = txtChuIn.getText().trim();
                String sdt = txtSdtIn.getText().trim();
                if (tenBe.isEmpty() || tenChu.isEmpty() || sdt.isEmpty()) {
                    moDialogCheckIn(p);
                    return;
                }
                if (!sdt.matches("^0\\d{9}$")) {
                    JOptionPane.showMessageDialog(this,
                            "Số điện thoại chủ nuôi chưa hợp lệ (phải gồm 10 chữ số bắt đầu bằng 0, vd: 0901234567)!",
                            "Sai định dạng SĐT", JOptionPane.WARNING_MESSAGE);
                    txtSdtIn.requestFocus();
                    txtSdtIn.selectAll();
                    return;
                }
                int soNgay = (Integer) spnSoNgay.getValue();
                PhongLuuTru req = copyPhong(p);
                req.setTrangThai("ĐANG CÓ KHÁCH");
                req.setTenThuCung(tenBe);
                req.setGiongLoai(txtGiongIn.getText().trim());
                req.setTenChu(tenChu);
                req.setSdtChu(sdt);
                req.setThoiGianCheckIn(LocalDateTime.now());
                req.setDuKienCheckOut(LocalDateTime.now().plusDays(soNgay));
                req.setGhiChuChamSoc(txtDanDoIn.getText().trim());
                req.setDaChoAnSang(false);
                req.setDaChoAnToi(false);
                req.setDaDiDaoVeSinh(false);
                req.setPhiDichVuPhatSinh(0L);
                if (!luuPhongXuongDB(req)) {
                    JOptionPane.showMessageDialog(this,
                            "Phòng " + p.getMaPhong() + " không còn trống (vừa có khách check-in hoặc đang dọn dẹp). Đang làm mới sơ đồ phòng!",
                            "Không thể Check-in", JOptionPane.ERROR_MESSAGE);
                    dongBoVaLamMoiGiaoDien();
                    return;
                }
                dongBoVaLamMoiGiaoDien();
                JOptionPane.showMessageDialog(this, "Đã Check-in bé [" + tenBe + "] vào phòng " + p.getMaPhong() + " thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            });
            pnl.add(btnCheckInPhong, gbc);

            gbc.gridy++;
            JButton btnChuyenDonDep = ThemeColors.createSecondaryButton("Đổi sang trạng thái Dọn dẹp", IconHelper.getIcon(IconHelper.REFRESH, 14, ThemeColors.TEXT_SECONDARY));
            btnChuyenDonDep.setPreferredSize(new Dimension(0, 32));
            btnChuyenDonDep.addActionListener(e -> {
                PhongLuuTru req = copyPhong(p);
                req.setTrangThai("ĐANG DỌN DẸP");
                req.setTenThuCung("");
                req.setTenChu("");
                req.setSdtChu("");
                req.setGiongLoai("");
                req.setThoiGianCheckIn(null);
                req.setDuKienCheckOut(null);
                req.setGhiChuChamSoc("");
                req.setPhiDichVuPhatSinh(0L);
                if (!luuPhongXuongDB(req)) {
                    JOptionPane.showMessageDialog(this, "Phòng " + p.getMaPhong() + " không còn trống để chuyển sang Dọn dẹp. Đang làm mới!", "Lỗi đồng bộ", JOptionPane.ERROR_MESSAGE);
                }
                dongBoVaLamMoiGiaoDien();
            });
            pnl.add(btnChuyenDonDep, gbc);
        }

        JPanel pnlNorthWrapper = new JPanel(new BorderLayout());
        pnlNorthWrapper.setOpaque(false);
        pnlNorthWrapper.add(pnl, BorderLayout.NORTH);

        JScrollPane scrollDetails = new JScrollPane(pnlNorthWrapper);
        scrollDetails.setBorder(null);
        scrollDetails.setOpaque(false);
        scrollDetails.getViewport().setOpaque(false);
        scrollDetails.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        pnlDetailsContainer.add(scrollDetails, BorderLayout.CENTER);
        pnlDetailsContainer.revalidate();
        pnlDetailsContainer.repaint();
    }

    private JPanel taoRowThongTin(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(2, 0, 2, 0));

        JLabel lblL = new JLabel(label);
        lblL.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblL.setForeground(ThemeColors.TEXT_SECONDARY);
        lblL.setPreferredSize(new Dimension(105, 20));
        lblL.setVerticalAlignment(SwingConstants.TOP);

        JTextArea txtV = new JTextArea(value);
        txtV.setEditable(false);
        txtV.setLineWrap(true);
        txtV.setWrapStyleWord(true);
        txtV.setOpaque(false);
        txtV.setBorder(null);
        txtV.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtV.setForeground(ThemeColors.TEXT_PRIMARY);
        txtV.setFocusable(false);

        row.add(lblL, BorderLayout.WEST);
        row.add(txtV, BorderLayout.CENTER);
        return row;
    }

    private void moDialogCheckIn(PhongLuuTru phongChiDinh) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "CHECK-IN LƯU TRÚ PET HOTEL", true);
        dlg.setSize(520, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel pnlBody = new JPanel();
        pnlBody.setLayout(new BoxLayout(pnlBody, BoxLayout.Y_AXIS));
        pnlBody.setBackground(ThemeColors.SURFACE);
        pnlBody.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Form Fields
        JTextField txtSdt = new JTextField();
        JTextField txtTenChu = new JTextField();
        JTextField txtTenBe = new JTextField();
        JTextField txtGiongLoai = new JTextField();
        JComboBox<String> cboPhong = new JComboBox<>();
        JSpinner spnSoNgay = new JSpinner(new SpinnerNumberModel(2, 1, 30, 1));
        JTextArea txtGhiChu = new JTextArea(3, 20);
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);

        // Nạp danh sách phòng trống vào combobox
        List<PhongLuuTru> dsTrong = new ArrayList<>();
        for (PhongLuuTru p : DANH_SACH_PHONG) {
            if ("TRỐNG".equalsIgnoreCase(p.getTrangThai()) || (phongChiDinh != null && phongChiDinh.getMaPhong().equals(p.getMaPhong()))) {
                dsTrong.add(p);
                cboPhong.addItem(p.getMaPhong() + " - " + p.getLoaiPhong() + " (" + dfMoney.format(p.getDonGiaNgay()) + "/ngày)");
            }
        }

        if (phongChiDinh != null) {
            for (int i = 0; i < dsTrong.size(); i++) {
                if (dsTrong.get(i).getMaPhong().equals(phongChiDinh.getMaPhong())) {
                    cboPhong.setSelectedIndex(i);
                    break;
                }
            }
        }

        txtSdt.putClientProperty("JTextField.placeholderText", "Ví dụ: 0988111222 (tự động tra khách VIP)...");
        txtSdt.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { checkTraCuu(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { checkTraCuu(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { checkTraCuu(); }
            private void checkTraCuu() {
                String s = txtSdt.getText().trim();
                entity.KhachHang kh = new bus.BanHangBus().timKhachHang(s);
                if (kh != null) {
                    txtTenChu.setText(kh.getHoTen());
                }
            }
        });

        pnlBody.add(taoFieldGroup("Số điện thoại chủ nuôi:", txtSdt));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Họ và tên chủ nuôi:", txtTenChu));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Tên bé cưng lưu trú:", txtTenBe));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Giống loài / Cân nặng (vd: Poodle 4kg):", txtGiongLoai));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Chọn phòng lưu trú trống:", cboPhong));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Số ngày dự kiến lưu trú:", spnSoNgay));
        pnlBody.add(Box.createVerticalStrut(8));
        pnlBody.add(taoFieldGroup("Ghi chú dinh dưỡng / dặn dò thuốc men:", new JScrollPane(txtGhiChu)));

        // Buttons
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        pnlFooter.setBackground(ThemeColors.BACKGROUND);
        pnlFooter.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, ThemeColors.BORDER));

        JButton btnHuy = ThemeColors.createSecondaryButton("Hủy bỏ", null);
        btnHuy.addActionListener(e -> dlg.dispose());

        JButton btnXacNhan = ThemeColors.createPrimaryButton("Xác nhận Check-in", IconHelper.getIcon(IconHelper.CHECK, 15, ThemeColors.TEXT_PRIMARY));
        btnXacNhan.addActionListener(e -> {
            String tenBe = txtTenBe.getText().trim();
            String tenChu = txtTenChu.getText().trim();
            String sdt = txtSdt.getText().trim();

            if (tenBe.isEmpty() || tenChu.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Vui lòng nhập đầy đủ tên bé cưng và tên chủ nuôi!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!sdt.matches("^0\\d{9}$")) {
                JOptionPane.showMessageDialog(dlg,
                        "Số điện thoại chủ nuôi chưa hợp lệ (phải gồm 10 chữ số bắt đầu bằng 0, vd: 0901234567)!",
                        "Sai định dạng SĐT", JOptionPane.WARNING_MESSAGE);
                txtSdt.requestFocus();
                txtSdt.selectAll();
                return;
            }

            int selIdx = cboPhong.getSelectedIndex();
            if (selIdx < 0 || selIdx >= dsTrong.size()) {
                JOptionPane.showMessageDialog(dlg, "Hiện không còn phòng trống phù hợp!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            PhongLuuTru pChon = dsTrong.get(selIdx);
            PhongLuuTru req = copyPhong(pChon);
            req.setTrangThai("ĐANG CÓ KHÁCH");
            req.setTenThuCung(tenBe);
            req.setGiongLoai(txtGiongLoai.getText().trim().isEmpty() ? "Thú cưng" : txtGiongLoai.getText().trim());
            req.setTenChu(tenChu);
            req.setSdtChu(sdt);
            req.setThoiGianCheckIn(LocalDateTime.now());
            int soNgay = (Integer) spnSoNgay.getValue();
            req.setDuKienCheckOut(LocalDateTime.now().plusDays(soNgay));
            req.setGhiChuChamSoc(txtGhiChu.getText().trim());
            req.setDaChoAnSang(false);
            req.setDaChoAnToi(false);
            req.setDaDiDaoVeSinh(false);
            req.setPhiDichVuPhatSinh(0L);
            if (!luuPhongXuongDB(req)) {
                JOptionPane.showMessageDialog(dlg,
                        "Phòng " + pChon.getMaPhong() + " không còn trống (vừa có khách check-in hoặc đang dọn dẹp). Đang làm mới sơ đồ phòng!",
                        "Không thể Check-in", JOptionPane.ERROR_MESSAGE);
                dongBoVaLamMoiGiaoDien();
                return;
            }

            dongBoVaLamMoiGiaoDien();
            dlg.dispose();

            JOptionPane.showMessageDialog(this,
                    "CHECK-IN THÀNH CÔNG CHO BÉ " + tenBe.toUpperCase() + "!\n" +
                            "• Phòng: " + req.getMaPhong() + " (" + req.getLoaiPhong() + ")\n" +
                            "• Dự kiến đón: " + req.getDuKienCheckOut().format(dtfDisplay) + " (" + soNgay + " ngày)\n" +
                            "• Đơn giá: " + dfMoney.format(req.getDonGiaNgay()) + "/ngày",
                    "Check-in thành công", JOptionPane.INFORMATION_MESSAGE);
            // hỏi nhân viên có muốn gửi email xác nhận check-in lưu trú cho chủ nuôi không
            int hoiGui = JOptionPane.showConfirmDialog(this,
                    "Bạn có muốn gửi Email Xác Nhận Tiếp Nhận Thú Cưng cho chủ nuôi không?",
                    "Gửi Email Thông Báo", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (hoiGui == JOptionPane.YES_OPTION) {
                String emailChu = "";
                try {
                    entity.KhachHang kh = new bus.KhachHangBus().timKhachHangTheoSoDienThoai(req.getSdtChu());
                    if (kh != null && kh.getEmail() != null && !kh.getEmail().trim().isEmpty()) {
                        emailChu = kh.getEmail().trim();
                    }
                } catch (Exception ignored) {}
                if (emailChu.isEmpty() || !emailChu.contains("@")) {
                    JOptionPane.showMessageDialog(this,
                            "Khách hàng [" + req.getTenChu() + " - " + req.getSdtChu() + "] chưa có địa chỉ Email hợp lệ. Vui lòng cập nhật Email ở tab 'Khách hàng Thành viên' trước khi gửi!",
                            "Thiếu Email khách hàng", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String html = utils.EmailThongBaoHelper.taoEmailCheckInHotel(
                        req.getTenChu(), req.getSdtChu(), req.getMaPhong(), req.getLoaiPhong(), req.getDonGiaNgay(),
                        req.getTenThuCung(), req.getGiongLoai(), req.getThoiGianCheckIn().format(dtfDisplay),
                        req.getDuKienCheckOut().format(dtfDisplay), req.getGhiChuChamSoc());
                utils.EmailThongBaoHelper.moHopThoaiGuiEmail(SwingUtilities.getWindowAncestor(this),
                        emailChu, "[Mio Pet Hotel] Xác Nhận Tiếp Nhận Bé " + req.getTenThuCung() + " Lưu Trú", html);
            }
        });

        pnlFooter.add(btnHuy);
        pnlFooter.add(btnXacNhan);

        dlg.add(pnlBody, BorderLayout.CENTER);
        dlg.add(pnlFooter, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JPanel taoFieldGroup(String label, JComponent comp) {
        JPanel pnl = new JPanel(new BorderLayout(0, 4));
        pnl.setOpaque(false);
        pnl.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp instanceof JScrollPane ? 85 : 55));
        pnl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(ThemeColors.TEXT_PRIMARY);

        if (comp instanceof JTextField) {
            comp.setPreferredSize(new Dimension(0, 32));
            comp.setBorder(ThemeColors.createInputBorder());
        }

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(comp, BorderLayout.CENTER);
        return pnl;
    }

    private void thucHienCheckOut(PhongLuuTru p) {
        if (p == null || !"ĐANG CÓ KHÁCH".equalsIgnoreCase(p.getTrangThai())) return;

        // Tính số ngày lưu trú thực tế (tối thiểu 1 ngày)
        long days = 1;
        if (p.getThoiGianCheckIn() != null) {
            days = ChronoUnit.DAYS.between(p.getThoiGianCheckIn().toLocalDate(), LocalDateTime.now().toLocalDate());
            if (days <= 0) days = 1;
        }

        long tienPhong = days * p.getDonGiaNgay();
        long tongTien = tienPhong + p.getPhiDichVuPhatSinh();

        String msg = String.format("XÁC NHẬN CHECK-OUT PET HOTEL:\n" +
                        "• Phòng: %s (%s)\n" +
                        "• Bé cưng: %s (Chủ: %s - %s)\n" +
                        "• Thời gian lưu trú: %d ngày (từ %s đến nay)\n" +
                        "• Tiền phòng: %s\n" +
                        "• Phụ phí dịch vụ: %s\n" +
                        "------------------------------------\n" +
                        "TỔNG THANH TOÁN: %s\n\n" +
                        "Bạn có muốn đẩy dữ liệu này sang Hóa đơn POS để thanh toán ngay?",
                p.getMaPhong(), p.getLoaiPhong(), p.getTenThuCung(), p.getTenChu(), p.getSdtChu(),
                days, (p.getThoiGianCheckIn() != null ? p.getThoiGianCheckIn().format(dtfShort) : "—"),
                dfMoney.format(tienPhong), dfMoney.format(p.getPhiDichVuPhatSinh()),
                dfMoney.format(tongTien));

        int opt = JOptionPane.showConfirmDialog(this, msg, "Xác nhận Check-out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            String tenBe = p.getTenThuCung();
            String tenChu = p.getTenChu();
            String sdt = p.getSdtChu();
            String maPhong = p.getMaPhong();
            String loaiPhong = p.getLoaiPhong();

            entity.HotelCheckoutSnapshot snapshot = new entity.HotelCheckoutSnapshot(
                    maPhong, loaiPhong, tenBe, tenChu, sdt,
                    p.getThoiGianCheckIn(), LocalDateTime.now(),
                    (int) days, p.getDonGiaNgay(), p.getPhiDichVuPhatSinh(), tongTien, p.getGhiChuChamSoc()
            );

            // Đẩy sang Hóa đơn POS qua MainDashboard
            Container top = getTopLevelAncestor();
            if (top instanceof MainDashboard) {
                MainDashboard md = (MainDashboard) top;
                md.dieuHuongSangChucNang(MainDashboard.CARD_POS);
                BanHangPOSPanel pos = md.getBanHangPOSPanel();
                if (pos != null) {
                    pos.tiepNhanDichVuPetHotel(snapshot);
                }
            }
        }
    }

    /** Chỉ giải phóng phòng sau khi hóa đơn POS đã commit thành công. */
    public static boolean hoanTatCheckOutSauThanhToan(String maPhong, String maHoaDon) {
        PhongLuuTru phong = DANH_SACH_PHONG.stream()
                .filter(p -> p.getMaPhong().equalsIgnoreCase(maPhong)).findFirst().orElse(null);
        if (phong == null || !"ĐANG CÓ KHÁCH".equalsIgnoreCase(phong.getTrangThai())) return false;
        long days = phong.getThoiGianCheckIn() == null ? 1
                : Math.max(1, ChronoUnit.DAYS.between(phong.getThoiGianCheckIn().toLocalDate(),
                        LocalDateTime.now().toLocalDate()));
        long tongTien = days * phong.getDonGiaNgay() + phong.getPhiDichVuPhatSinh();
        if (!new bus.PetHotelBus().hoanTatCheckOutDaThanhToan(phong, days, tongTien, maHoaDon)) return false;
        phong.setTrangThai("ĐANG DỌN DẸP");
        for (PetHotelPanel panel : INSTANCES) {
            panel.capNhatSoLieuKPI();
            panel.locVaHienThiGridPhong();
            panel.capNhatKhungChiTiet(phong);
        }
        return true;
    }

    public static List<PhongLuuTru> layDanhSachPhong() {
        return DANH_SACH_PHONG;
    }
}
