# Quyền sở hữu theo từng đường dẫn

Tất cả nhóm được đọc repository. **WRITE_ALLOWLIST** là chính xác các hàng mang Group ID tương ứng ở cột Owner. Mỗi đường dẫn chỉ xuất hiện một lần. `COORDINATOR_ONLY` chỉ điều phối sửa sau review và CR khi cần. `READ_ONLY` và đường dẫn chưa đăng ký chỉ đọc. Thư mục `config` cục bộ và file sinh ra có thể dùng bên ngoài Git theo cấu hình TEST. Quyền này đi cùng Group ID, kể cả khi cả nhóm dùng chung remote develop.

| Nhóm | Tổng file có quyền ghi | File Java src | Test repo | Tài liệu |
|---|---:|---:|---:|---:|
| G01 | 17 | 11 | 2 | 4 |
| G02 | 13 | 8 | 1 | 4 |
| G03 | 19 | 16 | 0 | 3 |
| G04 | 22 | 18 | 1 | 3 |

## Danh sách chính thức

| Đường dẫn chính xác | Owner | Nhóm được đọc | Ghi chú |
|---|---|---|---|
| `.classpath` | COORDINATOR_ONLY | G01–G04 | — |
| `.github/copilot-instructions.md` | COORDINATOR_ONLY | G01–G04 | — |
| `.gitignore` | COORDINATOR_ONLY | G01–G04 | — |
| `.project` | COORDINATOR_ONLY | G01–G04 | — |
| `.settings/org.eclipse.core.resources.prefs` | COORDINATOR_ONLY | G01–G04 | — |
| `.settings/org.eclipse.jdt.core.prefs` | COORDINATOR_ONLY | G01–G04 | — |
| `AGENTS.md` | COORDINATOR_ONLY | G01–G04 | — |
| `config/database.properties` | COORDINATOR_ONLY | G01–G04 | — |
| `config/database.properties.example` | COORDINATOR_ONLY | G01–G04 | — |
| `config/database.test.properties.example` | COORDINATOR_ONLY | G01–G04 | — |
| `config/mail.properties` | COORDINATOR_ONLY | G01–G04 | — |
| `config/mail.properties.example` | COORDINATOR_ONLY | G01–G04 | — |
| `config/vietqr.properties` | COORDINATOR_ONLY | G01–G04 | — |
| `config/vietqr.properties.example` | COORDINATOR_ONLY | G01–G04 | — |
| `config/vnpay.properties` | COORDINATOR_ONLY | G01–G04 | — |
| `config/vnpay.properties.example` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/ARCHITECTURE_CLASS_MAPPING.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/AUDIT_HANDOFF_STATUS.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/CHECKPOINT.json` | COORDINATOR_ONLY | G01–G04 | Checkpoint code sinh tự động; bằng chứng kiểm từng ca nằm ở checkpoint nhóm. |
| `docs/CODEBASE_MAP.md` | COORDINATOR_ONLY | G01–G04 | Bản đồ sinh tự động; không dùng cột owner lịch sử cấp quyền. |
| `docs/parallel-work/BASELINE_CHECKPOINT.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/DEVELOPMENT_RULES.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/FILE_OWNERSHIP.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/G01/CHANGE_REQUESTS.md` | G01 | G01–G04 | — |
| `docs/parallel-work/G01/CHECKPOINT.md` | G01 | G01–G04 | — |
| `docs/parallel-work/G01/TASKS.md` | G01 | G01–G04 | — |
| `docs/parallel-work/G02/CHANGE_REQUESTS.md` | G02 | G01–G04 | — |
| `docs/parallel-work/G02/CHECKPOINT.md` | G02 | G01–G04 | — |
| `docs/parallel-work/G02/TASKS.md` | G02 | G01–G04 | — |
| `docs/parallel-work/G03/CHANGE_REQUESTS.md` | G03 | G01–G04 | — |
| `docs/parallel-work/G03/CHECKPOINT.md` | G03 | G01–G04 | — |
| `docs/parallel-work/G03/TASKS.md` | G03 | G01–G04 | — |
| `docs/parallel-work/G04/CHANGE_REQUESTS.md` | G04 | G01–G04 | — |
| `docs/parallel-work/G04/CHECKPOINT.md` | G04 | G01–G04 | — |
| `docs/parallel-work/G04/TASKS.md` | G04 | G01–G04 | — |
| `docs/parallel-work/INTEGRATION_PROTOCOL.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/MASTER_BACKLOG.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/README.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/parallel-work/REGRESSION_MATRIX.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/TEST_SCENARIO_AND_REPORT.md` | COORDINATOR_ONLY | G01–G04 | — |
| `docs/WORKFLOW_BARCODE.md` | G02 | G01–G04 | — |
| `docs/WORKFLOW_VIETQR_SEPAY.md` | G01 | G01–G04 | — |
| `export/BaoCao_ROP_20261029_013605.csv` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/BaoCao_ROP_20261102_170006.csv` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/BaoCao_ROP_20261102_170019.csv` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD261102-01-001.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD261102-01-002.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD261102-01-005.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD261102-01-007.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD358720.html` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD358720.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD632706.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/HoaDon_HD647387.txt` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `export/Test_BaoCao_DoanhThu.csv` | READ_ONLY | G01–G04 | Tệp cũ trong repo, giữ nguyên. |
| `lib/flatlaf-3.5.4.jar` | READ_ONLY | G01–G04 | — |
| `lib/mssql-jdbc-12.8.1.jre11.jar` | READ_ONLY | G01–G04 | — |
| `README.md` | COORDINATOR_ONLY | G01–G04 | — |
| `resources/icon/alert-triangle.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/bar-chart-3.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/boxes.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/calendar.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/cat.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/check.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/clipboard-check.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/clock.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/credit-card.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/dog.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/dollar-sign.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/home.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/layout-dashboard.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/lock.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/log-in.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/log-out.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/minus.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/moon.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/package.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/paw-print.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/plus.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/receipt.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/refresh-cw.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/search.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/settings.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/shopping-cart.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/stethoscope.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/sun.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/tag.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/trash-2.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/trending-up.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/user-check.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/user.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/users.png` | READ_ONLY | G01–G04 | — |
| `resources/icon/x.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/alert-triangle.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/bar-chart-3.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/boxes.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/calendar.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/cat.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/check.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/clipboard-check.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/clock.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/credit-card.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/dog.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/dollar-sign.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/home.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/layout-dashboard.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/lock.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/log-in.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/log-out.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/minus.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/moon.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/package.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/paw-print.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/plus.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/receipt.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/refresh-cw.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/search.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/settings.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/shopping-cart.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/stethoscope.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/sun.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/tag.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/trash-2.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/trending-up.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/user-check.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/user.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/users.png` | READ_ONLY | G01–G04 | — |
| `resources/icons/x.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp001.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp002.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp003.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp004.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp005.png` | READ_ONLY | G01–G04 | — |
| `resources/images/products/sp006.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv001.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv002.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv003.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv004.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv005.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv006.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv007.png` | READ_ONLY | G01–G04 | — |
| `resources/images/services/dv008.png` | READ_ONLY | G01–G04 | — |
| `scripts/check_pr.ps1` | COORDINATOR_ONLY | G01–G04 | — |
| `scripts/codebase_map.py` | COORDINATOR_ONLY | G01–G04 | — |
| `scripts/run_smoke_test.ps1` | COORDINATOR_ONLY | G01–G04 | — |
| `scripts/SmokeTest.java` | COORDINATOR_ONLY | G01–G04 | — |
| `sql/HeThongQuanLyCuaHangThuCung.sql` | COORDINATOR_ONLY | G01–G04 | SQL dùng chung; CR cho thay đổi schema. |
| `sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql` | COORDINATOR_ONLY | G01–G04 | SQL dùng chung; CR cho thay đổi schema. |
| `src/bus/BanHangBus.java` | G01 | G01–G04 | Giữ thanh toán và điểm trong giao dịch. |
| `src/bus/DangNhapBus.java` | G04 | G01–G04 | — |
| `src/bus/DoiTraBus.java` | G01 | G01–G04 | — |
| `src/bus/GiaoCaBus.java` | G04 | G01–G04 | — |
| `src/bus/KhachHangBus.java` | G03 | G01–G04 | CRUD thuộc G03. G01 giữ điểm trong transaction POS. |
| `src/bus/KhoLoHangBus.java` | G02 | G01–G04 | — |
| `src/bus/NhanVienBus.java` | G04 | G01–G04 | — |
| `src/bus/PetHotelBus.java` | G03 | G01–G04 | — |
| `src/bus/PhanCaBus.java` | G04 | G01–G04 | — |
| `src/bus/SpaPassBus.java` | G03 | G01–G04 | — |
| `src/bus/TaiChinhHoaDonBus.java` | G01 | G01–G04 | — |
| `src/bus/ThongKeBus.java` | G04 | G01–G04 | — |
| `src/bus/ThuCungBus.java` | G03 | G01–G04 | — |
| `src/dao/BangGiaoCaDAO.java` | G04 | G01–G04 | — |
| `src/dao/BaoCaoThongKeDAO.java` | G04 | G01–G04 | — |
| `src/dao/DichVuDAO.java` | G03 | G01–G04 | — |
| `src/dao/GiaoDichThanhToanDAO.java` | G01 | G01–G04 | Nhật ký thanh toán và quy tắc gắn hóa đơn. |
| `src/dao/GoiSpaPassDAO.java` | G03 | G01–G04 | — |
| `src/dao/HoaDonDAO.java` | G01 | G01–G04 | Transaction POS. G02/G03/G04 gửi CR khi cần đổi. |
| `src/dao/KhachHangDAO.java` | G03 | G01–G04 | Hợp đồng khách hàng dùng chung, G03 chịu sửa. |
| `src/dao/LichHenDAO.java` | G03 | G01–G04 | — |
| `src/dao/LoHangDAO.java` | G02 | G01–G04 | — |
| `src/dao/NhanVienDAO.java` | G04 | G01–G04 | — |
| `src/dao/NhapKhoDAO.java` | G02 | G01–G04 | — |
| `src/dao/PhanCaDAO.java` | G04 | G01–G04 | — |
| `src/dao/PhongLuuTruDAO.java` | G03 | G01–G04 | — |
| `src/dao/SanPhamDAO.java` | G02 | G01–G04 | — |
| `src/dao/TaiKhoanDAO.java` | G04 | G01–G04 | — |
| `src/dao/TheSpaPassDAO.java` | G03 | G01–G04 | — |
| `src/dao/ThuCungDAO.java` | G03 | G01–G04 | — |
| `src/entity/BangGiaoCa.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/BangPhanCong.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/CaLamViec.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietDichVu.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietDoiTra.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietDonTamDichVu.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietDonTamSanPham.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietHoaDon.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietLichHen.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ChiTietXuatLo.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/DanhMucHang.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/DichVu.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/DoiTraTransferData.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/DonTam.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/DonViTinh.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/GiaoDichThanhToan.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/GoiSpaPass.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/HoaDon.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/HoSoSucKhoe.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/HoSoThuCung.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/HotelCheckoutSnapshot.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/KhachHang.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/LichHen.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/LoHang.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/NhaCungCap.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/NhanVien.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/PhieuDoiTra.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/PhongLuuTru.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/QuyDoiDonVi.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/SanPham.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/TaiKhoan.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/TheSpaPass.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/entity/ThuCung.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/gui/BanGiaoCaPanel.java` | G04 | G01–G04 | — |
| `src/gui/BanHangPOSPanel.java` | G01 | G01–G04 | Giữ UI POS, đơn tạm và giỏ dịch vụ. |
| `src/gui/BaoCaoThongKeDialog.java` | G04 | G01–G04 | — |
| `src/gui/BarChartPanel.java` | G04 | G01–G04 | — |
| `src/gui/ChonDichVuDialog.java` | G03 | G01–G04 | — |
| `src/gui/ChonDonViTinhDialog.java` | G02 | G01–G04 | Quy đổi, review caller POS với G01. |
| `src/gui/DatLichHenDialog.java` | G03 | G01–G04 | — |
| `src/gui/DoiTraHangPanel.java` | G01 | G01–G04 | — |
| `src/gui/DonutChartPanel.java` | G04 | G01–G04 | — |
| `src/gui/EmailPreviewDialog.java` | G01 | G01–G04 | — |
| `src/gui/HoaDonPreviewDialog.java` | G01 | G01–G04 | — |
| `src/gui/KhoLoHangPanel.java` | G02 | G01–G04 | — |
| `src/gui/LichPhanCaPanel.java` | G04 | G01–G04 | — |
| `src/gui/LoginForm.java` | G04 | G01–G04 | — |
| `src/gui/MainDashboard.java` | COORDINATOR_ONLY | G01–G04 | Điều hướng chung và quyền menu. |
| `src/gui/NhapSanPhamVaLoHangDialog.java` | G02 | G01–G04 | — |
| `src/gui/PetHotelPanel.java` | G03 | G01–G04 | — |
| `src/gui/QuanLyLichHenPanel.java` | G03 | G01–G04 | — |
| `src/gui/QuanLyNhanVienPanel.java` | G04 | G01–G04 | — |
| `src/gui/ThietLapQuyDoiDialog.java` | G02 | G01–G04 | — |
| `src/gui/ThuCungDichVuPanel.java` | G03 | G01–G04 | — |
| `src/gui/TongQuanPanel.java` | G04 | G01–G04 | — |
| `src/gui/VietQRDialog.java` | G01 | G01–G04 | — |
| `src/gui/VNPayDialog.java` | G01 | G01–G04 | — |
| `src/run/Main.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/.gitkeep` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/BootstrapAdminAccount.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/CsvHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/DBConnection.java` | COORDINATOR_ONLY | G01–G04 | Cấu hình JDBC, guard TEST. Chỉ Coordinator. |
| `src/utils/EmailThongBaoHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/IconHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/LichPhanCaExcelExporter.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/MaTuSinhHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/PasswordHasher.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/ThemeColors.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/TrangThaiCuocHen.java` | COORDINATOR_ONLY | G01–G04 | Hợp đồng trạng thái, phối hợp G01/G03. |
| `src/utils/UserSession.java` | COORDINATOR_ONLY | G01–G04 | Hợp đồng phân quyền chung. Chỉ Coordinator. |
| `src/utils/VietQRConfigHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `src/utils/VNPayHelper.java` | COORDINATOR_ONLY | G01–G04 | — |
| `test/e2e/E2EAssertions.java` | COORDINATOR_ONLY | G01–G04 | — |
| `test/e2e/E2ERunner.java` | COORDINATOR_ONLY | G01–G04 | — |
| `test/e2e/F1StaticAndSchemaE2ETest.java` | COORDINATOR_ONLY | G01–G04 | — |
| `test/e2e/F2AuthRbacSeqE2ETest.java` | G04 | G01–G04 | — |
| `test/e2e/gui/VietQrTestBridge.java` | G01 | G01–G04 | — |
| `test/e2e/IndependentQrDecoder.java` | G01 | G01–G04 | — |
| `test/e2e/R3StockReturnCheck.java` | G02 | G01–G04 | — |
| `test/e2e/SwingEdtDriver.java` | COORDINATOR_ONLY | G01–G04 | — |
| `test/e2e/TestDbHarness.java` | COORDINATOR_ONLY | G01–G04 | — |
