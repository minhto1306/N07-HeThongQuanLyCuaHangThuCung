# 🐾 HỆ THỐNG QUẢN LÝ CỬA HÀNG THÚ CƯNG MIO (MIO PET SHOP MANAGEMENT SYSTEM)

> **Đồ án học phần:** Phát triển Ứng dụng (Application Development - AD)  
> **Đơn vị đào tạo:** Khoa Công nghệ Thông tin - Trường Đại học Công nghiệp TP.HCM (IUH)  
> **Nhóm thực hiện:** Nhóm 07 (N07)  
> **Nền tảng & Kiến trúc:** Kiến trúc Đa tầng N-Tier Desktop (`entity` → `dao` → `bus` → `gui`, `utils`, `run`) • Java 17+ • Microsoft SQL Server (**35 bảng**) • FlatLaf 3.5.4 Modern UI (**101 lớp Java**)

---

## 👥 THÀNH VIÊN NHÓM VÀ PHÂN CÔNG NHIỆM VỤ

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center; width: 50px;">STT</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Họ và Tên</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Vai trò</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Phân hệ nghiệp vụ phụ trách</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Nhóm</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>1</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lê Khãi Minh</b> <i>(Trưởng nhóm)</i></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Leader / Fullstack</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Bán hàng POS, Quét mã vạch ĐT/USB, Đơn tạm CSDL, Đổi trả hàng hóa &amp; Hoàn kho, In hóa đơn K80, Email biên nhận, VietQR/SePay &amp; VNPay Sandbox</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">G01</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>2</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Tô Thành Đạt</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý Kho hàng, Danh mục sản phẩm, Lô hàng cận date (FEFO), Điểm tái đặt hàng (ROP), Quy đổi ĐVT đa cấp, Mã vạch nội bộ EAN-8 &amp; Bảng tem HTML</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">G02</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>3</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Võ Thị Hồng Ngọc</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Hồ sơ thú cưng &amp; Microchip, Sổ sức khỏe &amp; tiêm phòng, Đặt lịch hẹn Spa &amp; Grooming, Thẻ Spa Pass, Khách sạn lưu trú (Pet Hotel)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">G03</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>4</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lê Anh Minh</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý Nhân sự, Đăng nhập &amp; Khóa tạm 5 lần sai, Khôi phục OTP, Phân quyền RBAC 4 vai trò, Ma trận phân ca tuần, Bàn giao ca &amp; Đối soát két, Dashboard &amp; 7 Báo biểu</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">G04</td>
    </tr>
  </tbody>
</table>

---

## 🔄 SƠ ĐỒ TỔNG QUAN FLOW NGHIỆP VỤ LIÊN PHÂN HỆ

Toàn bộ dữ liệu vận hành của cửa hàng liên thông khép kín từ nhập kho → chăm sóc/lưu trú → bán hàng POS → đổi trả → đối soát bàn giao ca → thống kê quản trị trên nền **35 bảng SQL Server**:

```mermaid
flowchart TD
    AUTH["1. Đăng nhập & RBAC 4 vai trò (LoginForm / UserSession)"] --> DASH["MainDashboard (Lazy-Loading theo vai trò)"]

    DASH --> KHO["2. Kho & Lô FEFO (KhoLoHangPanel)"]
    KHO -->|"Nhập lô + Quy đổi ĐVT + Tem EAN-8"| POS["5. Quầy POS Trung tâm (BanHangPOSPanel)"]

    DASH --> SPA["3. Thú cưng, Lịch hẹn Spa & Spa Pass"]
    DASH --> HOTEL["3. Pet Hotel 8 phòng (PetHotelPanel)"]
    SPA -->|"Đẩy lịch hẹn (maLichHen) / Dùng hoặc Mua Spa Pass"| POS
    HOTEL -->|"Check-out đẩy HotelCheckoutSnapshot"| POS

    DASH --> DT["4. Đổi / Trả hàng 07 ngày (DoiTraHangPanel)"]
    DT -->|"Kịch bản A: Hoàn tiền & hoàn lô nguyên tem"| SQL_DT[("PhieuDoiTra / ChiTietDoiTra / PhanBoDoiTra")]
    DT -->|"Kịch bản B: Đẩy DoiTraTransferData bù trừ"| POS

    POS -->|"F2 Quét USB / Quét ĐT cổng 8765 / Đơn tạm 2h"| PAY{"F9 Thanh toán: Tiền mặt / VietQR + SePay 3s"}
    PAY -->|"HoaDonDAO.thucThiThanhToan (1 ACID Transaction)"| ACID["6. Ghi HoaDon + Trừ lô FEFO + Cộng/trừ điểm VIP + Chốt Spa Pass / Pet Hotel / LichHen / DonTam + GiaoDichThanhToan"]

    ACID --> K80["In K80 (HoaDonPreviewDialog) & Gửi Email (EmailPreviewDialog)"]
    DASH --> PHANCA["7. Ma trận Phân ca 4 ca tuần (LichPhanCaPanel)"]
    PHANCA --> GIAOCA["7. Bàn giao ca & Đối soát két (BanGiaoCaPanel)"]
    ACID -->|"Tổng hợp thu/chi tiền mặt trong khoảng [gioBatDau, gioKetThuc)"| GIAOCA
    GIAOCA -->|"NVQL khác người kiểm đếm duyệt DA_DUYET"| BAO_CAO["8. Dashboard & 7 Báo biểu (TongQuanPanel / BaoCaoThongKeDialog)"]
    ACID --> BAO_CAO
```

---

## 📖 CHI TIẾT 7 LUỒNG NGHIỆP VỤ CỐT LÕI KHỚP VỚI CODE

### Luồng 1 — Đăng nhập, Phân quyền RBAC & Khôi phục mật khẩu OTP (`LoginForm` → `DangNhapBus` → `MainDashboard`)
1. **Xác thực đa định dạng & Bảo mật mật khẩu (`DangNhapBus.xuLyDangNhap`):**
   - Hỗ trợ đăng nhập bằng **Số điện thoại** (tự chuẩn hóa `+84` → `0`) hoặc **Mã nhân viên** (`NVxxx`); kiểm tra trạng thái hoạt động `TaiKhoan.trangThaiHoatDong`.
   - Mật khẩu băm chuẩn **PBKDF2WithHmacSHA256** (`65.536` vòng lặp, salt ngẫu nhiên 16 bytes, so sánh constant-time qua `PasswordHasher`) và tự động nâng cấp nếu gặp hash SHA-256 cũ khi đăng nhập thành công.
   - **Khóa tạm chống dò mật khẩu (`ACC-01`):** Nhập sai **5 lần liên tiếp** sẽ tự động khóa tạm tài khoản **15 phút** theo đồng hồ `SYSDATETIME()` của SQL Server (`soLanDangNhapSai`, `thoiGianKhoaTam`). Đăng nhập đúng sau khi hết hạn khóa (hoặc khi Quản lý reset/mở khóa) sẽ tự động đặt lại bộ đếm về `0`.
2. **Khôi phục mật khẩu qua Email OTP (`LoginForm` → `EmailThongBaoHelper`):**
   - Bắt buộc khớp đồng thời **SĐT** và **Email công việc** của tài khoản đang hoạt động (`taiKhoanDAO.findBySoDienThoaiVaEmail`).
   - Sinh mã OTP 6 chữ số bằng `SecureRandom` (hiệu lực **5 phút**), gửi email qua SMTP (`config/mail.properties` hoặc `mail.local.properties`), và đặt lại mật khẩu mới chuẩn PBKDF2 (`DangNhapBus.datLaiMatKhau` yêu cầu tối thiểu 8 ký tự gồm chữ hoa, chữ thường và chữ số).
3. **Điều hướng Lazy-Loading sau đăng nhập (`MainDashboard` & `UserSession`):**
   - Mở màn hình mặc định theo vai trò để tối ưu tốc độ khởi động: `NVQL` → `Tổng quan`, `NVTN` & `NVBH` → `Bán hàng POS`, `NVCS` → `Lịch hẹn & Spa`.
   - Cung cấp đồng thời thanh thực đơn 6 nhóm chuẩn (`1. Hệ thống`, `2. Danh mục`, `3. Cập nhật`, `4. Xử lý`, `5. Tìm kiếm`, `6. Báo biểu`) và thanh Quick Pill Tabs phân quyền chặt chẽ qua `UserSession.canAccess(...)`.

---

### Luồng 2 — Quản lý Kho, Xuất kho Cận Date (FEFO), Quy đổi ĐVT & Tem Mã Vạch (`KhoLoHangPanel` — 3 Tab)
1. **Tab 1 — Sản phẩm & Đơn vị tính Quy đổi:**
   - Quản lý danh mục `SanPham`, thiết lập quy đổi đa cấp (`ThietLapQuyDoiDialog` / `QuyDoiDonVi`, ví dụ `1 Thùng = 24 Lon` với giá bán niêm yết riêng theo từng quy cách).
   - Sinh và in tem mã vạch chuẩn **EAN-8 (`DKSSSSSC`, Check Digit GS1 Mod 10)** hoặc Code 39 ra file `.png`, hoặc xuất & mở ngay **Bảng tem HTML** (`docs/BANG_TEM_MA_VACH_50_SP.html`) được phân nhóm và có bộ lọc `<select>` theo danh mục (`DM01`–`DM05`). Chi tiết xem [`docs/WORKFLOW_BARCODE.md`](docs/WORKFLOW_BARCODE.md).
2. **Tab 2 — Quản lý Lô hàng & Hạn sử dụng (FEFO):**
   - Nhập hàng trực tiếp theo lô (`NhapSanPhamVaLoHangDialog` → `NhapKhoDAO.nhapSanPhamVaLoHang` lưu nguyên tử `SanPham` + `QuyDoiDonVi` + `LoHang` gắn `NhaCungCap`), tự động đồng bộ sang Catalog POS ngay sau khi lưu.
   - Cảnh báo hạn sử dụng 3 mức trực quan: 🟢 **An toàn** (`> 60 ngày`), 🟡 **Cận date** (`31–60 ngày`), 🔴 **Nguy cấp / Hết hạn** (`≤ 30 ngày`).
3. **Tab 3 — Điểm Tái Đặt Hàng (ROP) & Đề xuất Nhập kho:**
   - Rà soát tự động các sản phẩm có tồn khả dụng chạm ngưỡng ROP và xuất file đề xuất nhập hàng định dạng CSV (`export/BaoCao_ROP_*.csv`).

---

### Luồng 3 — Bán hàng POS Trung tâm, Quét Mã Vạch ĐT/USB & Thanh toán ACID (`BanHangPOSPanel` → `BanHangBus` → `HoaDonDAO`)
1. **Tính tồn khả dụng thời gian thực:**
   - Chỉ cộng tồn từ các lô còn hàng và chưa hết hạn (`soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)`), đồng thời trừ đi số lượng cơ sở đang giữ chỗ trong các đơn tạm còn hiệu lực (`DonTam` trạng thái `DANG_GIU` / `DANG_XU_LY`).
2. **Nhận diện Khách hàng thành viên & Điểm VIP:**
   - Nhập SĐT tra cứu thông tin khách: tự động giảm **5% VIP** nếu `diemTichLuy >= 100`, cho phép đổi điểm (`1 điểm = 1.000 VNĐ`), tích điểm mới (`100.000 VNĐ thực thanh toán = 1 điểm`), và tự nạp danh sách thú cưng của khách vào dòng dịch vụ.
3. **Quét mã vạch đa ĐVT (`F2`) & Nút `Quét ĐT` (HTTP cổng `8765`):**
   - Nhận mã từ máy quét USB (HID Keyboard Wedge) hoặc trực tiếp từ camera điện thoại qua `HttpServer` nội bộ trên cổng **`8765`** (`/scan?code=...`). Nút **`Quét ĐT`** trên quầy POS liệt kê URL LAN thực (tự lọc bỏ card ảo WSL/Hyper-V/VMware/VirtualBox) và hỗ trợ mở cổng Windows Firewall `8765` bằng 1 cú nhấp (UAC PowerShell).
   - Mỗi `SanPham` giữ 1 mã vạch duy nhất; nếu sản phẩm có từ **2 đơn vị quy đổi (`QuyDoiDonVi`) trở lên**, hệ thống bật `ChonDonViTinhDialog` và cộng dồn số lượng quy đổi về đơn vị cơ sở (`soLuong * tyLeQuyDoi`) trên mọi dòng cùng `maSanPham` để chặn bán vượt tồn khả dụng.
4. **Dịch vụ Spa & Gợi ý bán kèm thông minh (Smart Cross-Sell):**
   - Chọn dịch vụ → mở `ChonDichVuDialog` tính phụ thu theo cân nặng (`< 5kg`, `5–10kg +20%`, `> 10kg +40%`) và chỉ định Kỹ thuật viên (`NVCS`).
   - Thanh Smart Cross-Sell tự gợi ý sản phẩm bán kèm giảm **10%** khi giỏ có dịch vụ Spa hoặc thức ăn hạt (kiểm tra đủ tồn trước khi thêm).
5. **Đơn hàng chờ dùng chung qua CSDL (`DonTam`):**
   - Lưu tạm giỏ hàng vào `DonTam`, `ChiTietDonTam_SanPham`, `ChiTietDonTam_DichVu` (hạn giữ chỗ **2 giờ**, bảo toàn cả JSON snapshot checkout Pet Hotel trong `hotelSnapshotsJson`) để phục vụ khách khác và khôi phục lại khi cần.
6. **Thanh toán (`F9`) & Giao dịch ACID 1 Transaction (`HoaDonDAO.thucThiThanhToan`):**
   - **Tiền mặt:** Hỗ trợ nút tiền nhanh (`[Đủ tiền]`, `[50k]`, `[100k]`, `[200k]`, `[500k]`) tự tính tiền thừa.
   - **Chuyển khoản VietQR + SePay (`VietQRDialog`):** Gọi `POST https://api.vietqr.io/v2/generate` (`qr_only`) hoặc tự chuyển sang **QR Offline thuần Java** (`QrEncoder` EMVCo + CRC-16 + ISO/IEC 18004) khi mất mạng; polling SePay mỗi **3 giây**, tự xác nhận khi khớp đủ 3 điều kiện (`amount_in >= tongThanhToan`, đúng `noiDungCK`, thời gian giao dịch trong cửa sổ `-10 phút`) và lưu bảng `GiaoDichThanhToan` (có nút đối chiếu thủ công khi chưa cấu hình token). Xem [`docs/WORKFLOW_VIETQR_SEPAY.md`](docs/WORKFLOW_VIETQR_SEPAY.md).
   - **Cổng VNPay Sandbox (`VNPayDialog`):** Sẵn sàng kích hoạt khi cấu hình merchant trong `config/vnpay.local.properties` (HMAC-SHA512 + Loopback Server).
   - **Thực thi nguyên tử 9 bước trong 1 SQL Transaction (`rollback()` nếu có lỗi ở bất kỳ bước nào):**
     1. Lưu `PhieuDoiTra` (nếu là đơn đổi hàng từ Kịch bản B).
     2. Lưu `HoaDon`, `ChiTietHoaDon_SanPham`, phân bổ trừ lô cận hạn nhất trước (**FEFO** `hanSuDung ASC`) vào `ChiTietXuatLo`, và `ChiTietHoaDon_DichVu`.
     3. Liên kết `PhieuDoiTra.maHoaDonDoi` (nếu có).
     4. Cộng/trừ `KhachHang.diemTichLuy` nguyên tử.
     5. Kích hoạt thẻ mới hoặc trừ 1 buổi `TheSpaPass` + ghi `LichSuSuDungSpaPass`.
     6. Tất toán phòng `PhongLuuTru` sang trạng thái `ĐANG DỌN DẸP` + ghi `LichSuLuuTru`.
     7. Gán `LichHen.maHoaDon` & chuyển lịch hẹn sang `Đã hoàn thành` (chặn thanh toán trùng qua điều kiện `maHoaDon IS NULL`).
     8. Chốt `DonTam.trangThai = N'DA_CHOT'`.
     9. Gắn `hoaDon` cho `GiaoDichThanhToan`.
   - **Xuất chứng từ:** Tự động mở `HoaDonPreviewDialog` xem trước và in hóa đơn chuẩn K80 (`PrinterJob`), lưu file biên nhận và gửi **Email biên nhận HTML** (`EmailPreviewDialog`).

---

### Luồng 4 — Đổi / Trả Hàng Hóa & Phân Bổ Hoàn Lô (`DoiTraHangPanel` → `DoiTraBus` → `HoaDonDAO`)
1. **Chính sách & Kiểm tra hợp lệ:** Hỗ trợ đổi trả trong vòng **07 ngày** kể từ ngày mua; hóa đơn quá 07 ngày chỉ tài khoản Quản lý (`NVQL`) mới có quyền duyệt ngoại lệ.
2. **Tra cứu & Phân bổ hoàn lô (`ChiTietDoiTra` / `PhanBoDoiTra`):** Nhập Mã hóa đơn gốc hoặc SĐT khách để tải các dòng đã mua và số lượng tối đa còn được phép trả theo từng quy cách & lô xuất thực tế.
3. **Kiểm soát tình trạng hàng (`nguyenTem`):**
   - Hàng **nguyên tem (`nguyenTem = true`)**: Cộng hoàn `soLuongCoSoHoan` vào đúng `LoHang` ban đầu (chặn chọn nguyên tem nếu lý do là hàng lỗi/hỏng).
   - Hàng **lỗi / mất tem (`nguyenTem = false`)**: Đặt `soLuongCoSoHoan = 0`, **không cộng lại tồn kho bán** (`RET-03`).
4. **Khấu trừ điểm thưởng (`RET-04`):** Nếu khách đã sử dụng hết phần điểm thưởng được tích từ hóa đơn gốc, hệ thống thu hồi phần điểm còn lại và khấu trừ `1.000 VNĐ / điểm thiếu` vào tiền hoàn thực tế.
5. **2 Kịch bản xử lý:**
   - **Kịch bản A (Trả hàng - Hoàn tiền):** Lập `PhieuDoiTra` hoàn tiền trực tiếp tại quầy.
   - **Kịch bản B (Đổi sang sản phẩm khác):** Chọn sản phẩm mới (kiểm tra tồn khả dụng & mở `ChonDonViTinhDialog` nếu `>= 2` ĐVT) → chuyển `DoiTraTransferData` sang POS để đối trừ chênh lệch (`tienKhachTraThem` / `tienHoanThucTe`) và gắn `maHoaDonDoi` trong cùng 1 transaction.

---

### Luồng 5 — Hồ Sơ Thú Cưng, Lịch Hẹn Spa, Spa Pass & Khách Sạn Pet Hotel (`ThuCungDichVuPanel`, `QuanLyLichHenPanel`, `PetHotelPanel`)
1. **Hồ sơ Thú cưng, Sức khỏe & Spa Pass (`ThuCungDichVuPanel` — 5 Tab):**
   - Quản lý `ThuCung` & `HoSoThuCung` (gắn số microchip, tự tạo chủ nuôi/thú cưng theo SĐT nếu chưa có; giữ bản ghi hệ thống `TC000` cho dịch vụ khách vãng lai), `HoSoSucKhoe` (cân nặng, nhiệt độ, ve rận, tiêm phòng dại), Danh sách khách VIP, và Gói thẻ hội viên (`GoiSpaPass`: `GOI_SPA05`, `GOI_SPA10`, `GOI_SPA_VIP` / `TheSpaPass` kích hoạt qua hóa đơn POS hoặc nạp thêm buổi/gia hạn).
2. **Vòng đời Lịch hẹn Spa (`DatLichHenDialog` / `QuanLyLichHenPanel` / `TrangThaiCuocHen`):**
   - Đặt lịch trong khung giờ mở cửa **08:00 – 20:00**, chặn trùng lịch Kỹ thuật viên và trùng lịch thú cưng ngay tại tầng `BUS`/`DAO`.
   - Chuẩn hóa máy trạng thái: `Chờ tiếp nhận` → `Đang phục vụ` → `Đã hoàn thành` (hoặc `Đã hủy`), tự động cảnh báo **Quá giờ** nếu khách trễ `> 15 phút` hoặc ca phục vụ vượt thời lượng dịch vụ; đẩy sang POS thanh toán (hoặc dùng thẻ `TheSpaPass` đúng SĐT chủ thẻ) và khóa chống thanh toán trùng qua `LichHen.maHoaDon`.
3. **Vòng đời Phòng Lưu trú Pet Hotel (`PetHotelPanel` — 8 phòng `P001`–`P008`):**
   - `TRỐNG` → **Check-in nguyên tử trên SQL** (`ĐANG CÓ KHÁCH`, theo dõi checklist ăn sáng / ăn tối / đi dạo vệ sinh, ghi chú chăm sóc và phụ phí phát sinh) → bấm **Check-out** tính số ngày lưu trú thực tế × đơn giá phòng + phụ phí, đẩy `HotelCheckoutSnapshot` sang POS → khi POS thanh toán thành công, tự động ghi `LichSuLuuTru` và chuyển phòng sang **`ĐANG DỌN DẸP`** → xác nhận dọn xong đưa về **`TRỐNG`**.

---

### Luồng 6 — Ma Trận Phân Ca Tuần & Bàn Giao Ca Đối Soát Két (`LichPhanCaPanel` & `BanGiaoCaPanel`)
1. **Ma trận phân ca tuần (`PhanCaBus` — 4 ca chuẩn trong `CaLamViec`):**
   - `CA01`: Ca Sáng (`07:00 - 11:30`) · `CA02`: Ca Trưa (`11:30 - 15:30`) · `CA03`: Ca Chiều (`15:30 - 19:30`) · `CA04`: Ca Tối (`19:30 - 22:00`).
   - Chỉ `NVQL` được xếp/đổi/xóa lịch; mỗi nhân viên chỉ được xếp tối đa **2 ca/ngày** và bắt buộc phải là **2 ca liên tiếp** (`laHaiCaLienTiep`); hỗ trợ xuất lịch tuần ra Excel (`LichPhanCaExcelExporter`).
2. **Bàn giao ca & Duyệt két tiền mặt (`GiaoCaBus` / `BangGiaoCaDAO`):**
   - Gắn với lịch phân công (`maPhanCong`, `ngayLamViec`), lấy `Tiền đầu ca` từ `tienCuoiCaThucTe` của ca bàn giao gần nhất và tổng hợp số liệu thu/hoàn trả trong nửa khoảng **`[gioBatDau, gioKetThuc)`**:
     $$\text{Tiền cuối ca lý thuyết} = \text{Tiền đầu ca} + \text{Tiền thu tiền mặt} - \text{Tiền hoàn trả tiền mặt}$$
     *(Trong đó tiền thu tiền mặt gồm hóa đơn tiền mặt và tiền khách trả thêm ở phiếu đổi trả độc lập `maHoaDonDoi IS NULL`; tiền hoàn trả tính theo `PhieuDoiTra.tienHoanThucTe` với `phuongThucHoanTien = N'Tiền mặt'`.)*
   - Chỉ người trực quầy đang đăng nhập được gửi hoặc sửa biên bản kiểm đếm của mình ở trạng thái `CHO_DUYET` (nếu lệch két bắt buộc nhập `lyDoChenhLech`).
   - **Phân tách nhiệm vụ (Segregation of Duties):** Cả tầng `BUS` lẫn SQL Trigger chỉ cho phép Quản lý (`NVQL`) đang hoạt động và **khác người kiểm đếm** duyệt chốt két sang `DA_DUYET`, sau đó khóa cứng và in biên bản K80.

---

### Luồng 7 — Dashboard Điều Hành & 7 Báo Biểu Quản Trị (`TongQuanPanel` & `BaoCaoThongKeDialog`)
- **Dashboard Điều hành (`TongQuanPanel`, dành cho `NVQL`):** Hiển thị KPI doanh thu/đơn hàng trong ngày, biểu đồ cột doanh thu 7 ngày (`BarChartPanel`), biểu đồ tròn cơ cấu doanh thu (`DonutChartPanel`), bảng theo dõi lịch hẹn và cảnh báo lô cận date FEFO.
- **7 Báo biểu chi tiết (`BaoCaoThongKeDialog` — tải bất đồng bộ qua `SwingWorker`, lọc kỳ thời gian, In & Xuất CSV):**
  1. Doanh thu & Lợi nhuận gộp
  2. Top Sản phẩm & Dịch vụ bán chạy
  3. Hiệu suất Nhân viên & KTV Spa
  4. Phân tích Khách hàng VIP & Tích điểm
  5. Thống kê Lưu trú Pet Hotel & Đổi trả hàng
  6. Cảnh báo Hạn dùng Lô hàng FEFO
  7. Báo cáo Xuất - Nhập - Tồn kho tổng hợp *(tự động hiển thị các tab phù hợp theo phân quyền `UserSession`)*.

---

## 🔢 QUY LUẬT SINH MÃ NGHIỆP VỤ TỰ ĐỘNG (`MaTuSinhHelper` & `BangCapSo`)

Toàn bộ mã nghiệp vụ được cấp phát **nguyên tử trên SQL Server** qua bảng `BangCapSo` (`UPDLOCK, ROWLOCK` + đồng bộ `MAX(...)`), không phụ thuộc cache bộ nhớ JVM, đảm bảo duy nhất đa máy trạm và **không vượt quá 20 ký tự**:

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Loại đối tượng</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Định dạng (<code>MaTuSinhHelper</code>)</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Chiều dài</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Ví dụ thực tế</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Hóa đơn bán hàng</b> (<code>HD</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>HDyyMMdd-xx-xxx</code> (<code>xx</code> là 2 số cuối mã NV)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">15 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>HD261202-01-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Phiếu đổi trả</b> (<code>DT</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">12 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DT261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lịch hẹn Spa</b> (<code>LH</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LHyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">12 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LH261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Đơn tạm giữ chỗ</b> (<code>DTAM</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTAMyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">14 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTAM261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Giao dịch thanh toán</b> (<code>GDTT</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>GDTTyyMMdd-xxxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">15 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>GDTT261202-0001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lô hàng nhập</b> (<code>LO</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LO-yyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">13 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LO-261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Thẻ Spa Pass</b> (<code>PASS</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>PASS-&lt;SĐT&gt;-xx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">18 ký tự (SĐT 10 số)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>PASS-0909123456-01</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Khách hàng / Thú cưng</b> (<code>KH</code>, <code>TC</code>)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>KHxxx</code>, <code>TCxxx</code> (<code>TC000</code> là thú cưng hệ thống)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">5+ ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>KH051</code>, <code>TC051</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Danh mục &amp; Nhân sự khác</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>NVxxx</code>, <code>SPxxx</code>, <code>DVxxx</code>, <code>QDxxx</code>, <code>HSxxx</code>, <code>SKxxx</code>, <code>GCxxx</code>, <code>DVTxx</code>, <code>PCxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">4–5+ ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>NV011</code>, <code>SP051</code>, <code>GC025</code></td>
    </tr>
  </tbody>
</table>

---

## 🏗️ CẤU TRÚC THƯ MỤC DỰ ÁN (KIẾN TRÚC N-TIER JAVA SWING)

```
N07-HeThongQuanLyCuaHangThuCung/
├── config/                                  # Cấu hình kết nối CSDL & tích hợp bên thứ 3
│   ├── database.properties                  # Cấu hình SQL Server (db.host, db.port, db.name, db.instance, db.user, db.password, db.timeout)
│   ├── vietqr.properties                    # Cấu hình VietQR / SePay (không lưu secret thật trong Git)
│   ├── vnpay.properties                     # Cấu hình VNPay Sandbox (không lưu secret thật trong Git)
│   ├── mail.properties                      # Cấu hình SMTP gửi OTP & biên nhận
│   └── *.example / *.local.properties       # Mẫu cấu hình & file ghi đè nội bộ (được .gitignore)
│
├── sql/                                     # Kịch bản SQL Server hợp nhất (35 bảng)
│   └── HeThongQuanLyCuaHangThuCung.sql      # Script DDL + Upgrade + Seed chuẩn hóa (mặc định @CheDoChay = N'AUTO')
│
├── lib/                                     # Thư viện bên thứ 3
│   ├── flatlaf-3.5.4.jar                    # Giao diện phẳng FlatLaf
│   └── mssql-jdbc-12.8.1.jre11.jar          # Driver JDBC Microsoft SQL Server
│
├── docs/                                    # Tài liệu quy trình & bảng tem mã vạch
│   ├── BANG_TEM_MA_VACH_50_SP.html          # Bảng tem mã vạch EAN-8 phân nhóm theo danh mục (DM01–DM05)
│   ├── WORKFLOW_BARCODE.md                  # Cơ chế EAN-8 (DKSSSSSC) & quy trình quét mã qua iPhone/USB
│   └── WORKFLOW_VIETQR_SEPAY.md             # Quy trình thanh toán chuyển khoản VietQR / SePay
│
├── export/                                  # Thư mục lưu hóa đơn K80 & báo cáo ROP xuất ra
├── resources/                               # Tài nguyên ảnh sản phẩm / giao diện
└── src/                                     # Mã nguồn Java 17 (101 lớp theo kiến trúc N-Tier)
    ├── run/                                 # 1 lớp: Main.java (khởi chạy ứng dụng & FlatLaf Look and Feel)
    ├── entity/                              # 33 lớp: 31 Pure POJO + 2 Serializable DTO (DoiTraTransferData, HotelCheckoutSnapshot)
    ├── dao/                                 # 17 lớp DAO (JDBC PreparedStatement, try-with-resources, transaction)
    ├── bus/                                 # 13 lớp BUS (nghiệp vụ, tồn kho FEFO, phân quyền, đối soát ca, nhận barcode HTTP)
    ├── gui/                                 # 24 lớp Swing Panel & Dialog (bao gồm ChonDonViTinhDialog, BarChartPanel, DonutChartPanel)
    └── utils/                               # 13 lớp tiện ích (DBConnection, PasswordHasher, MaTuSinhHelper, BootstrapAdminAccount, UserSession, ...)
```

---

## 🚀 HƯỚNG DẪN CÀI ĐẶT & CHẠY ỨNG DỤNG

### 1. Yêu cầu môi trường tối thiểu
- **Java Development Kit (JDK):** **Java 17** trở lên (ví dụ OpenJDK 17 / 21 LTS).
- **Hệ quản trị CSDL:** **Microsoft SQL Server** (2019, 2022 hoặc SQL Server Express `localhost\SQLEXPRESS`).
- **Môi trường phát triển (tùy chọn):** Eclipse IDE, IntelliJ IDEA, VS Code hoặc PowerShell.

### 2. Khởi tạo Cơ sở dữ liệu SQL Server
1. Mở tệp hợp nhất duy nhất [`sql/HeThongQuanLyCuaHangThuCung.sql`](sql/HeThongQuanLyCuaHangThuCung.sql) trong SQL Server Management Studio (SSMS).
2. Nhấn **`Ctrl + A`** rồi **`F5` (Execute)**.
3. Cơ chế thực thi an toàn theo `@CheDoChay` (mặc định **`N'AUTO'`**):
   - **`AUTO` (mặc định):** Nếu đang đứng ở DB hệ thống (`master`), tự tạo `[QuanLyCuaHangThuCung]` nếu chưa có và chuyển sang đó (**tuyệt đối không DROP DB hiện có**). Tự tạo/nâng cấp đủ **35 bảng**, trigger và ràng buộc; nếu DB chưa có dữ liệu nghiệp vụ sẽ tự bootstrap `NV001`, nạp trọn bộ dữ liệu mẫu đồng bộ thực tế, cập nhật `BangCapSo` và kích hoạt sẵn các tài khoản mẫu (`NV001`..`NV010`, mật khẩu `Admin@123`, băm `PBKDF2WithHmacSHA256`) để đăng nhập kiểm thử ngay cả 4 vai trò. Nếu DB đã có dữ liệu nghiệp vụ, script chỉ nâng cấp cấu trúc an toàn và không ghi đè data.
   - **`SCHEMA_ONLY`:** Chỉ tạo mới hoặc nâng cấp cấu trúc 35 bảng mà không nạp dữ liệu mẫu.
   - **`DEMO_DATA`:** Chỉ cho phép chạy trên catalog trống tên `QuanLyCuaHangThuCung_Test` hoặc `QuanLyCuaHangThuCung_Dev` (giữ `NV002`..`NV010` ở `trangThaiHoatDong = 0` để Quản lý kích hoạt thủ công).

### 3. Cấu hình kết nối & Bí mật (`config/*.properties`)
- Hệ thống nạp cấu hình theo thứ tự ưu tiên tăng dần:
  1. `config/<tên>.properties` (chứa giá trị mặc định, không lưu secret thật trong Git)
  2. `config/<tên>.local.properties` (file nội bộ máy cá nhân, đã được `.gitignore` loại trừ)
  3. Biến môi trường hệ thống (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_INSTANCE`, `DB_USER`, `DB_PASSWORD`, `VNPAY_*`, `VIETQR_*`, `SEPAY_API_TOKEN`, `MAIL_SMTP_*`)
  4. Tham số JVM `-Dpetshop.db.config=<đường_dẫn_file>` (dùng để trỏ riêng sang DB test khi chạy kiểm thử cô lập).
- Các khóa trong [`config/database.properties`](config/database.properties): `db.host`, `db.port`, `db.name`, `db.instance`, `db.user`, `db.password`, `db.timeout`.

### 4. Biên dịch & Khởi chạy (PowerShell)
```powershell
# Biên dịch toàn bộ 101 file Java ra thư mục bin/ và khởi chạy ứng dụng chính (run.Main)
New-Item -ItemType Directory -Force bin | Out-Null
Get-ChildItem -Recurse src -Filter *.java | % { $_.FullName } | Out-File bin\sources.txt -Encoding ascii
javac -encoding UTF-8 -cp "lib/*" -d bin "@bin\sources.txt"
java -Dfile.encoding=UTF-8 -cp "bin;lib/*" run.Main
```
- **Tiện ích CLI khôi phục/khởi tạo tài khoản quản trị `NV001`:**
  ```powershell
  java -cp "bin;lib/*" utils.BootstrapAdminAccount bootstrap
  ```
- **Eclipse IDE:** Import project, đảm bảo `lib/flatlaf-3.5.4.jar` và `lib/mssql-jdbc-12.8.1.jre11.jar` có trong Build Path, chạy lớp [`src/run/Main.java`](src/run/Main.java).

---

## 🔑 TÀI KHOẢN MẪU & PHÂN QUYỀN (RBAC 4 VAI TRÒ)

Hệ thống kiểm soát truy cập chặt chẽ theo **4 vai trò chính thức** (`NVQL`, `NVTN`, `NVBH`, `NVCS`) trong `UserSession`:

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Mã NV &amp; SĐT</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Họ Tên</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Vai Trò (RBAC)</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Màn hình mặc định</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Phạm Vi Quyền Hạn Thực Tế</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV001</code> / <code>0901234567</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Lê Khãi Minh</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Quản Lý (<code>NVQL</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tổng quan (Dashboard)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Toàn quyền hệ thống:</b> Truy cập đầy đủ các phân hệ, nhập kho &amp; quy đổi ĐVT, phân ca tuần, duyệt bàn giao ca, quản lý nhân sự/phân quyền, xem 7 báo biểu.</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV002</code> / <code>0923456789</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Tô Thành Đạt</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Quản Lý (<code>NVQL</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tổng quan (Dashboard)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý kho hàng, lô FEFO &amp; vận hành toàn hệ thống (cùng quyền <code>NVQL</code>).</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV003</code> / <code>0912345678</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Lê Anh Minh</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Thu Ngân (<code>NVTN</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Bán hàng POS</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quầy POS &amp; đơn chờ, Đổi trả hàng, Khách hàng &amp; Thú cưng, Lịch hẹn, Pet Hotel, Bàn giao ca két tiền, Kho (tra cứu), Báo cáo Doanh thu &amp; Khách VIP.</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV005</code> / <code>0956789012</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Nguyễn Văn Hùng</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Bán Hàng (<code>NVBH</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Bán hàng POS</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Tư vấn &amp; Bán hàng POS, Đổi trả hàng hóa, Tra cứu kho, Tiếp nhận khách hàng/thú cưng &amp; lịch hẹn.</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV007</code> / <code>0945678901</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Võ Thị Hồng Ngọc</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Chăm Sóc (<code>NVCS</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Lịch hẹn &amp; Spa</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Hồ sơ thú cưng &amp; sổ sức khỏe, Thực hiện &amp; cập nhật tiến độ lịch hẹn Spa Grooming, Quản lý lưu trú Pet Hotel.</td>
    </tr>
  </tbody>
</table>

> **Lưu ý tài khoản mẫu khi khởi tạo:** Khi chạy `sql/HeThongQuanLyCuaHangThuCung.sql` ở chế độ mặc định `AUTO` trên DB trống, toàn bộ các tài khoản mẫu (`NV001`..`NV010`) đều được kích hoạt sẵn với mật khẩu **`Admin@123`** để thuận tiện kiểm thử nhanh cả 4 vai trò (riêng chế độ `DEMO_DATA` giữ `NV002`..`NV010` ở trạng thái khóa để `NVQL` cấp mật khẩu và kích hoạt thủ công trong *Quản lý Nhân sự*).

---

## 📑 TÀI LIỆU KỸ THUẬT LIÊN QUAN

- **[`docs/WORKFLOW_BARCODE.md`](docs/WORKFLOW_BARCODE.md):** Quy ước mã vạch nội bộ EAN-8 (`DKSSSSSC`) và quy trình quét mã chọn đơn vị tính đa cấp tại POS/Đổi trả.
- **[`docs/WORKFLOW_VIETQR_SEPAY.md`](docs/WORKFLOW_VIETQR_SEPAY.md):** Quy trình thanh toán chuyển khoản VietQR động/offline và đối soát tự động qua SePay.
- **[`docs/BANG_TEM_MA_VACH_50_SP.html`](docs/BANG_TEM_MA_VACH_50_SP.html):** Bảng tem mã vạch EAN-8 phân nhóm theo danh mục phục vụ in ấn và quét demo.

---
*© 2026 - Nhóm 07 - Đề tài môn học Phát Triển Ứng Dụng (AD) - Khoa Công nghệ Thông tin, Trường Đại học Công nghiệp TP.HCM (IUH).*
