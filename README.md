# 🐾 HỆ THỐNG QUẢN LÝ CỬA HÀNG THÚ CƯNG MIO (MIO PET SHOP MANAGEMENT SYSTEM)

> **Đồ án học phần:** Phát triển Ứng dụng (Application Development - AD)  
> **Đơn vị đào tạo:** Khoa Công nghệ Thông tin - Trường Đại học Công nghiệp TP.HCM (IUH)  
> **Nhóm thực hiện:** Nhóm 07 (N07)  
> **Nền tảng & Kiến trúc:** Kiến trúc Đa tầng N-Tier Desktop (`entity` → `dao` → `bus` → `gui`, `utils`, `run`) • Java 17+ • Microsoft SQL Server • FlatLaf 3.5.4 Modern UI

---

## 👥 THÀNH VIÊN NHÓM VÀ PHÂN CÔNG NHIỆM VỤ

Quyền sửa theo file, checkpoint và hướng dẫn bốn nhóm dùng chung `develop` được quản lý tại [Phân công và tích hợp](docs/parallel-work/README.md). Thành viên dùng checkout local riêng và điều phối lượt push.

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center; width: 50px;">STT</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Họ và Tên</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Mã Sinh Viên</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Vai trò</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Phân hệ nghiệp vụ phụ trách</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Nhóm phát triển</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>1</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lê Khãi Minh</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><i>(Trưởng nhóm)</i></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Leader / Fullstack</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Bán hàng POS, Đổi trả hàng hóa &amp; Hoàn kho, In hóa đơn K80, Email biên nhận, VietQR/SePay &amp; VNPay Sandbox</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><a href="docs/parallel-work/G01/TASKS.md">G01</a></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>2</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Tô Thành Đạt</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><i>(Thành viên)</i></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý Kho hàng, Danh mục sản phẩm, Lô hàng cận date (FEFO), Thiết lập bảng quy đổi ĐVT đa cấp, Mã vạch nội bộ EAN-8</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><a href="docs/parallel-work/G02/TASKS.md">G02</a></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>3</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Võ Thị Hồng Ngọc</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><i>(Thành viên)</i></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Hồ sơ thú cưng, Sổ sức khỏe &amp; tiêm phòng, Đặt lịch hẹn Spa &amp; Grooming, Spa Pass, Khách sạn lưu trú (Pet Hotel)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><a href="docs/parallel-work/G03/TASKS.md">G03</a></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>4</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lê Anh Minh</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><i>(Thành viên)</i></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Developer</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý Nhân sự, Đăng nhập &amp; Bảo mật khóa tạm, Phân quyền RBAC 4 vai trò, Ma trận phân ca tuần, Bàn giao ca &amp; Két tiền, Dashboard &amp; 7 Báo biểu</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><a href="docs/parallel-work/G04/TASKS.md">G04</a></td>
    </tr>
  </tbody>
</table>

---

## 📖 BÀI TOÁN NGHIỆP VỤ & CƠ CHẾ HOẠT ĐỘNG KHỚP VỚI GIAO DIỆN

Hệ thống được thiết kế chuyên biệt cho mô hình cửa hàng thú cưng kết hợp dịch vụ chăm sóc cao cấp (Bán lẻ đồ thú cưng, Thức ăn, Spa Grooming, Pet Hotel). Dưới đây là mô tả từng quy trình nghiệp vụ tương ứng trực tiếp với kiến trúc 34 bảng SQL và giao diện hiện hành:

### 1. Phân hệ Bán hàng POS & Điều phối Thu ngân (`BanHangPOSPanel`)
* **Bố cục màn hình 2 vùng chuyên nghiệp:**
  - **Nửa trái (Catalog trực quan):** Chia danh mục bằng các nút lọc (`TẤT CẢ`, `Hàng hóa`, `Dịch vụ`, `Thức ăn`, `Phụ kiện`, `Thuốc thú y`). Thẻ sản phẩm hiển thị ảnh, tên, giá bán và tồn kho khả dụng (chỉ tính lô hàng còn hạn sử dụng `hanSuDung >= CAST(GETDATE() AS DATE)`).
  - **Nửa phải (Giỏ hàng & Khách hàng & Thanh toán):** Thông tin khách hàng thành viên, giỏ hàng, bảng tổng tiền và các nút tác vụ.
* **Quy trình bán hàng từng bước:**
  1. **Nhận diện khách hàng & Tích/Đổi điểm:** Thu ngân nhập Số điện thoại khách vào ô tìm kiếm (`txtSoDienThoai`). Hệ thống tra cứu họ tên, điểm tích lũy hiện có:
     - **Ưu đãi thành viên VIP:** Tự động giảm **5%** khi khách có `diemHienCo >= 100`.
     - **Đổi điểm tích lũy:** Cho phép dùng điểm qua `spnDiemDung` với tỷ lệ **`1 điểm = 1.000 VNĐ`**.
     - **Tích điểm mới:** Cộng thưởng **`100.000 VNĐ = 1 điểm`** trên số tiền thực thanh toán.
     - Nếu khách có thú cưng, ComboBox thú cưng tự động nạp danh sách bé cưng để gắn vào dòng dịch vụ.
  2. **Thêm món & Quét mã vạch đa đơn vị tính (R3):**
     - *Hàng hóa & Quét mã vạch (`F2`):* Mỗi `SanPham` giữ **1 mã sản phẩm / 1 mã vạch (`EAN-8` hoặc mã hãng)**. Khi quét mã vạch hoặc bấm chọn sản phẩm có từ **2 đơn vị tính quy đổi (`QuyDoiDonVi`) trở lên**, hệ thống mở hộp thoại **`ChonDonViTinhDialog`** để chọn đơn vị (Lon / Túi / Khay / Thùng...), tự quy đổi về đơn vị cơ sở (`tyLeQuyDoi`) và kiểm tra tổng tồn kho khả dụng không hết hạn trên toàn bộ các dòng cùng sản phẩm trong giỏ. Chi tiết xem [`docs/WORKFLOW_BARCODE.md`](docs/WORKFLOW_BARCODE.md).
     - *Dịch vụ Spa:* Nhấn vào thẻ dịch vụ → mở `ChonDichVuDialog` chọn cân nặng thú cưng (áp phụ thu theo size: `< 5kg`, `5–10kg +20%`, `> 10kg +40%`) và phân công Kỹ thuật viên (`NVCS`).
  3. **Gợi ý bán kèm thông minh (Smart Cross-Sell):** Khi giỏ hàng có dịch vụ Spa hoặc thức ăn hạt, thanh gợi ý đề xuất sản phẩm bán kèm giảm 10% (ví dụ `SP004` Xịt trị ve rận Bio-Care hoặc `SP008`/`SP002` Pate Whiskas) và kiểm tra tồn kho khả dụng trước khi thêm.
  4. **Tính toán & Tiền khách đưa:** Hiển thị `Tổng tiền hàng` → `Giảm giá / Đổi điểm / Bù trừ đổi trả` → `TỔNG THANH TOÁN`. Các nút tiền nhanh (`[Đủ tiền]`, `[50k]`, `[100k]`, `[200k]`, `[500k]`) tự động tính tiền thối lại.
  5. **Đơn hàng chờ dùng chung qua CSDL (`DonTam`):** Thu ngân có thể lưu tạm giỏ hàng vào CSDL (`DonTam`, `ChiTietDonTam_SanPham`, `ChiTietDonTam_DichVu`, thời hạn giữ chỗ 2 giờ, bảo toàn cả snapshot checkout Pet Hotel trong `hotelSnapshotsJson`) để phục vụ khách tiếp theo và khôi phục lại khi khách quay lại.
  6. **Thanh toán & Xuất hóa đơn (`F9`):**
     - **Tiền mặt:** Xác nhận giao dịch và mở `HoaDonPreviewDialog` xem trước hóa đơn chuẩn K80 (hỗ trợ in qua `PrinterJob` / `Printable`).
     - **Chuyển khoản VietQR (`VietQRDialog`):** Sinh mã QR động chuẩn Napas 247 (EMVCo) online hoặc offline pure-Java (`QrEncoder`), hỗ trợ đối soát giao dịch qua SePay (có kiểm tra thời gian giao dịch `minTime`) và lưu vết bảng `GiaoDichThanhToan`.
     - **Cổng thanh toán điện tử (`VNPayDialog`):** Thành phần tích hợp VNPay Sandbox API v2.1.0 với mã băm HMAC-SHA512 (`VNPayHelper`) và Local Loopback Server lắng nghe kết quả trả về (lưu ý `cboPhuongThuc` hiện tại trên quầy POS dùng `Tiền mặt` và `Chuyển khoản` → `VietQRDialog`; `VNPayDialog` sẵn sàng kích hoạt khi cấu hình merchant trong `config/vnpay.local.properties`).

---

### 2. Quản lý Kho, Xuất kho Cận Date (FEFO) & Quy đổi Đơn vị (`KhoLoHangPanel`)
* **Thuật toán trừ kho FEFO (First-Expired, First-Out):**
  - Khi xuất bán, hệ thống truy vấn các lô hàng (`LoHang`) có `soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)`, sắp xếp tăng dần theo **`hanSuDung ASC`**, tự động phân bổ trừ hết lô cận hạn nhất trước và lưu chi tiết từng lô vào `ChiTietXuatLo(maHoaDon, maSanPham, maQuyDoi, soLo)`.
* **Nhập kho trực tiếp theo Lô (`NhapKhoDAO` / `NhapSanPhamVaLoHangDialog`):**
  - Lưu trực tiếp sản phẩm (`SanPham`), quy đổi đơn vị (`QuyDoiDonVi`) và lô hàng nhập (`LoHang`) gắn `NhaCungCap` (không sử dụng bảng `PhieuNhapKho` trung gian).
* **Cảnh báo hạn sử dụng:**
  - 🟢 **An toàn:** Hạn sử dụng còn trên 60 ngày.
  - 🟡 **Cận date:** Còn từ 31 đến 60 ngày (ưu tiên xuất sớm).
  - 🔴 **Nguy cấp / Hết hạn:** Còn ≤ 30 ngày hoặc đã hết hạn sử dụng.
* **Quy đổi Đơn vị tính Đa cấp (`ThietLapQuyDoiDialog`):**
  - Khai báo linh hoạt tỷ lệ quy đổi (ví dụ `1 Thùng = 24 Lon`, `1 Hộp = 12 Gói`) và giá bán riêng từng quy cách (`QuyDoiDonVi`).

---

### 3. Nghiệp vụ Đổi / Trả Hàng Hóa & Hoàn Tiền (`DoiTraHangPanel`)
* **Quy định chính sách:** Hỗ trợ đổi trả trong vòng **07 ngày** kể từ ngày thanh toán hóa đơn gốc (Quản lý `NVQL` có quyền duyệt ngoại lệ quá hạn nếu hợp lệ).
* **Thao tác nghiệp vụ chuẩn:**
  1. **Tra cứu hóa đơn gốc:** Nhập Mã hóa đơn (ví dụ: `HD261029-01-001`) hoặc Số điện thoại khách hàng để tải danh sách sản phẩm và số lượng tối đa còn được phép trả theo từng quy cách & lô xuất.
  2. **Chọn sản phẩm và khai báo tình trạng:** Chọn sản phẩm/lô, số lượng trả, lý do và tình trạng (`nguyenTem`: còn nguyên tem/hộp mới hay hàng lỗi/đã mở seal).
     - Hàng **nguyên tem (`nguyenTem = true`)**: hoàn lại `soLuongCoSoHoan` vào đúng `LoHang` ban đầu.
     - Hàng **lỗi / mất tem (`nguyenTem = false`)**: đặt `soLuongCoSoHoan = 0`, **không cộng lại tồn kho bán** (`RET-03`).
  3. **Khấu trừ điểm thưởng (`RET-04`):** Nếu khách đã sử dụng hết số điểm tích lũy được thưởng từ hóa đơn gốc (`diemTichLuy = 0`), hệ thống tự động khấu trừ `1.000 VNĐ / điểm thiếu` vào tiền hoàn thực tế.
  4. **2 Kịch bản xử lý:**
     - **Kịch bản A (Trả hàng - Hoàn tiền):** Tạo phiếu `PhieuDoiTra` + `ChiTietDoiTra(maPhieuDoiTra, maSanPham, maQuyDoi, soLo)`.
     - **Kịch bản B (Đổi sang sản phẩm khác):** Chọn sản phẩm mới (có kiểm tra tồn kho khả dụng & popup ĐVT nếu `>= 2` đơn vị), đối trừ giá trị hàng trả vs hàng đổi (`tienKhachTraThem` hoặc `tienHoanThucTe`), và lưu `maHoaDonDoi` khi lập hóa đơn đổi.

---

### 4. Hồ Sơ Thú Cưng, Dịch Vụ Spa & Khách Sạn Pet Hotel
* **Quản lý Hồ sơ & Sổ sức khỏe (`ThuCungDichVuPanel`):**
  - Định danh thú cưng (`ThuCung` — có bản ghi hệ thống `TC000` cho khách vãng lai/dịch vụ chung), hồ sơ nuôi & số microchip (`HoSoThuCung`), sổ sức khỏe ghi cân nặng, nhiệt độ, tình trạng ve rận và lịch tiêm phòng dại (`HoSoSucKhoe`).
* **Đặt lịch hẹn Spa & Grooming (`DatLichHenDialog` / `QuanLyLichHenPanel`):**
  - Đặt lịch theo khung giờ mở cửa **08:00 – 20:00**, kiểm tra trùng lịch thú cưng & KTV ngay tại tầng `BUS`/`DAO`, bảo vệ máy trạng thái chuyển tiếp và khóa chống thanh toán trùng qua `LichHen.maHoaDon`.
* **Gói Thẻ Dịch Vụ Trọn Gói (Spa Pass):**
  - Kích hoạt thẻ 5 / 10 buổi (`PASS-0988111222-01`) gắn hóa đơn thanh toán kích hoạt (`maHoaDonKichHoat`), kiểm tra đúng chủ thẻ (`sdtKhachHang`) khi dùng tại POS và ghi nhận nhật ký `LichSuSuDungSpaPass`.
* **Khách sạn Lưu Trú Thú Cưng (`PetHotelPanel`):**
  - **Ma trận 8 phòng lưu trú tiêu chuẩn/VIP (`P001`–`P008`):** Trạng thái theo thời gian thực (`TRỐNG`, `ĐANG CÓ KHÁCH`, `ĐANG DỌN DẸP`) kèm kiểm tra điều kiện check-in nguyên tử trên SQL.
  - **Check-out & Thanh toán:** Tính số ngày lưu trú thực tế × đơn giá phòng + phí dịch vụ phát sinh, chuyển sang giỏ hàng POS và ghi nhận `LichSuLuuTru` khi hóa đơn thanh toán thành công.

---

### 5. Phân Ca Trực & Bàn Giao Ca Thu Ngân (`BanGiaoCaPanel` / `LichPhanCaPanel`)
* **Ma trận phân ca tuần (4 ca chuẩn trong `CaLamViec`):**
  - `CA01`: Ca Sáng (`07:00 - 11:30`)
  - `CA02`: Ca Trưa (`11:30 - 15:30`)
  - `CA03`: Ca Chiều (`15:30 - 19:30`)
  - `CA04`: Ca Tối (`19:30 - 22:00`)
* **Quy trình bàn giao ca & đối soát két tiền:**
  1. Hệ thống tự động lấy `Tiền đầu ca` từ `tienCuoiCaThucTe` của ca bàn giao gần nhất và tính doanh thu/hoàn trả trong khoảng thời gian nửa mở **`[gioBatDau, gioKetThuc)`** (`>= gioBatDau AND < gioKetThuc`).
  2. **Công thức đối soát két tiền mặt (`GiaoCaBus` / `BangGiaoCaDAO`):**
     $$\text{Tiền cuối ca lý thuyết} = \text{Tiền đầu ca} + \text{Tiền thu tiền mặt} - \text{Tiền hoàn trả tiền mặt}$$
     *(Trong đó **Tiền thu tiền mặt** gồm hóa đơn thanh toán tiền mặt và tiền khách trả thêm ở phiếu đổi trả độc lập `maHoaDonDoi IS NULL`; **Tiền hoàn trả tiền mặt** tính theo `PhieuDoiTra.tienHoanThucTe` với `phuongThucHoanTien = N'Tiền mặt'`.)*
  3. Thu ngân nhập `Tiền thực tế đếm được`, giải trình `Lý do chênh lệch` nếu lệch két, chốt trạng thái `CHO_DUYET` để Quản lý (`NVQL`) duyệt (`DA_DUYET`) và in biên bản K80.

---

### 6. Quy Luật Sinh Mã Nghiệp Vụ Tự Động (`MaTuSinhHelper` & `BangCapSo`)
Toàn bộ mã nghiệp vụ được cấp phát **nguyên tử trên SQL Server** qua bảng `BangCapSo` (`UPDLOCK, ROWLOCK` + đồng bộ `MAX(...)`), không dùng cache bộ nhớ JVM, đảm bảo duy nhất đa máy trạm và **không vượt quá 20 ký tự**:

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Loại đối tượng</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Định dạng (`MaTuSinhHelper`)</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Chiều dài</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Ví dụ thực tế</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Hóa đơn bán hàng</b> (`HD`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>HDyyMMdd-xx-xxx</code> (<code>xx</code> là 2 số cuối mã NV)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">15 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>HD261202-01-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Phiếu đổi trả</b> (`DT`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">12 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DT261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lịch hẹn Spa</b> (`LH`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LHyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">12 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LH261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Đơn tạm giữ chỗ</b> (`DTAM`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTAMyyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">14 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>DTAM261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Giao dịch thanh toán</b> (`GDTT`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>GDTTyyMMdd-xxxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">15 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>GDTT261202-0001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Lô hàng nhập</b> (`LO`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LO-yyMMdd-xxx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">13 ký tự</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>LO-261202-001</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Thẻ Spa Pass</b> (`PASS`)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>PASS-&lt;SĐT&gt;-xx</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">18 ký tự (SĐT 10 số)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><code>PASS-0909123456-01</code></td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Khách hàng / Thú cưng</b> (`KH`, `TC`)</td>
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
├── sql/                                     # Kịch bản SQL Server (34 bảng)
│   ├── SETUP_CHAY_NGAY_CTRL_A_F5.sql        # Script chạy nhanh 1 lần trong SSMS (không DROP DB, tự kiểm tra dữ liệu trước khi seed)
│   └── HeThongQuanLyCuaHangThuCung.sql      # Script DDL + Upgrade + Seed chuẩn hóa (mặc định SCHEMA_ONLY)
│
├── lib/                                     # Thư viện bên thứ 3
│   ├── flatlaf-3.5.4.jar                    # Giao diện phẳng FlatLaf
│   └── mssql-jdbc-12.8.1.jre11.jar          # Driver JDBC Microsoft SQL Server
│
├── docs/                                    # Tài liệu kiến trúc & quy trình
│   ├── ARCHITECTURE_CLASS_MAPPING.md        # Mapping 1-1 N-Tier & Mermaid Class Diagrams (34 bảng SQL)
│   ├── WORKFLOW_BARCODE.md                  # Cơ chế EAN-8 (DKSSSSSC) & quy trình R3 chọn ĐVT khi quét mã
│   ├── CODEBASE_MAP.md                      # Chỉ mục file, hàm & số dòng cho tra cứu nhanh
│   └── CHECKPOINT.json                      # Trạng thái kiểm chứng & hash các file
│
├── scripts/                                 # Công cụ kiểm tra biên dịch, smoke test & map
│   ├── check_pr.ps1                         # Biên dịch toàn bộ src/ và kiểm tra phạm vi PR
│   ├── run_smoke_test.ps1                   # Chạy SmokeTest kết nối & kiểm thử nhanh
│   ├── SmokeTest.java                       # Kịch bản kiểm thử tự động các DAO & BUS lõi
│   └── codebase_map.py                      # Sinh lại CODEBASE_MAP.md & CHECKPOINT.json
│
├── resources/                               # Tài nguyên ảnh sản phẩm / giao diện
└── src/                                     # Mã nguồn Java 17 (Kiến trúc N-Tier)
    ├── run/
    │   └── Main.java                        # Điểm khởi chạy ứng dụng & FlatLaf Look and Feel
    ├── entity/                              # 31 Pure POJO (không có trường suy dẫn) + 2 Serializable DTO
    ├── dao/                                 # 16 lớp DAO (JDBC PreparedStatement, try-with-resources, transaction)
    ├── bus/                                 # 13 lớp BUS (nghiệp vụ, kiểm tra tồn kho, FEFO, phân quyền, đối soát ca)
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
- **Cách 1 — Chạy nhanh 1 lần trong SSMS (Khuyên dùng cho cài mới):**
  1. Mở tệp [`sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql`](sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql) trong SSMS.
  2. Nhấn **`Ctrl + A`** rồi **`F5` (Execute)**.
  3. Script tự tạo database `[QuanLyCuaHangThuCung]` nếu chưa tồn tại (**tuyệt đối không xóa/DROP DB hiện có**), dựng/nâng cấp đủ 34 bảng, khởi tạo tài khoản quản trị `NV001` (`0901234567` / `Admin@123`), và chỉ nạp dữ liệu demo khi CSDL chưa có dữ liệu nghiệp vụ.
- **Cách 2 — Triển khai nâng cấp hoặc nạp demo trên môi trường test (`HeThongQuanLyCuaHangThuCung.sql`):**
  - Tạo hoặc chọn database trước trong SSMS rồi chạy [`sql/HeThongQuanLyCuaHangThuCung.sql`](sql/HeThongQuanLyCuaHangThuCung.sql). Mặc định script chạy ở chế độ `@CheDoChay = N'SCHEMA_ONLY'` (an toàn khi nâng cấp schema); chế độ `DEMO_DATA` chỉ được phép trên DB tên `QuanLyCuaHangThuCung_Test` hoặc `QuanLyCuaHangThuCung_Dev` khi có `SESSION_CONTEXT` `XacNhanDemo = N'PETSHOP_MIO_DEMO_FRESH_ONLY'`.

### 3. Cấu hình kết nối & Bí mật (`config/*.properties`)
- Hệ thống nạp cấu hình theo thứ tự ưu tiên tăng dần:
  1. `config/<tên>.properties` (chứa giá trị mẫu/mặc định, không lưu secret thật trong Git)
  2. `config/<tên>.local.properties` (file nội bộ máy cá nhân, đã được `.gitignore` loại trừ)
  3. Biến môi trường hệ thống (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_INSTANCE`, `DB_USER`, `DB_PASSWORD`, `VNPAY_*`, `VIETQR_*`, `SEPAY_API_TOKEN`, `MAIL_SMTP_*`)
  4. Tham số JVM `-Dpetshop.db.config=<đường_dẫn_file>` (dùng để trỏ riêng sang DB test khi chạy kiểm thử cô lập).
- Các khóa trong [`config/database.properties`](config/database.properties): `db.host`, `db.port`, `db.name`, `db.instance`, `db.user`, `db.password`, `db.timeout`.

### 4. Biên dịch, Kiểm thử & Khởi chạy (PowerShell)
```powershell
# 1. Kiểm tra biên dịch toàn bộ mã nguồn Java
powershell -ExecutionPolicy Bypass -File scripts/check_pr.ps1

# 2. Chạy Smoke Test kết nối CSDL & các luồng DAO/BUS cốt lõi
powershell -ExecutionPolicy Bypass -File scripts/run_smoke_test.ps1

# 3. Biên dịch ra thư mục bin/ và khởi chạy ứng dụng chính (run.Main)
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

## 🔑 TÀI KHOẢN & PHÂN QUYỀN (RBAC 4 VAI TRÒ)

Hệ thống kiểm soát truy cập chặt chẽ theo **4 vai trò chính thức** (`NVQL`, `NVTN`, `NVBH`, `NVCS`):

<table border="1" style="border-collapse: collapse; width: 100%; border: 1px solid #cbd5e1;">
  <thead>
    <tr style="background-color: #f1f5f9;">
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Mã NV &amp; SĐT</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Họ Tên</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Vai Trò (RBAC)</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Trạng thái khởi tạo</th>
      <th style="padding: 8px; border: 1px solid #cbd5e1;">Phạm Vi Quyền Hạn Thực Tế</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV001</code> / <code>0901234567</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Lê Khãi Minh</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Quản Lý (<code>NVQL</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Hoạt động (<code>Admin@123</code> sau bootstrap)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;"><b>Toàn quyền hệ thống:</b> Truy cập đầy đủ cả 10 phân hệ, duyệt bàn giao ca, thiết lập giá/quy đổi, kích hoạt &amp; cấp mật khẩu nhân viên, xem 7 báo biểu.</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV002</code> / <code>0923456789</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Tô Thành Đạt</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Quản Lý (<code>NVQL</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tạm khóa trong seed (<code>NVQL</code> mở khi dùng)</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quản lý vận hành &amp; kho hàng (sau khi được <code>NV001</code> kích hoạt và đặt mật khẩu).</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV003</code> / <code>0912345678</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Lê Anh Minh</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Thu Ngân (<code>NVTN</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tạm khóa trong seed</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Quầy thu ngân POS, Đổi trả hàng, Khách hàng &amp; Thú cưng, Lịch hẹn, Pet Hotel, Bàn giao ca két tiền, Kho (tra cứu).</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV005</code> / <code>0956789012</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Nguyễn Văn Hùng</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Bán Hàng (<code>NVBH</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tạm khóa trong seed</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Tư vấn &amp; Bán hàng POS, Đổi trả hàng hóa, Tra cứu kho, Tiếp nhận khách hàng/thú cưng &amp; lịch hẹn.</td>
    </tr>
    <tr>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><code>NV007</code> / <code>0945678901</code></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Võ Thị Hồng Ngọc</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;"><b>Chăm Sóc (<code>NVCS</code>)</b></td>
      <td style="padding: 8px; border: 1px solid #cbd5e1; text-align: center;">Tạm khóa trong seed</td>
      <td style="padding: 8px; border: 1px solid #cbd5e1;">Hồ sơ thú cưng &amp; sổ sức khỏe, Tiếp nhận &amp; thực hiện lịch hẹn Spa Grooming, Quản lý lưu trú Pet Hotel.</td>
    </tr>
  </tbody>
</table>

> **Bảo mật xác thực & Khóa tạm (`PasswordHasher` & `ACC-01`):**
> - Mật khẩu được băm chuẩn **PBKDF2WithHmacSHA256** (`65.536` vòng lặp, salt ngẫu nhiên 16 bytes, so sánh constant-time) và tự động nâng cấp từ SHA-256 cũ khi đăng nhập thành công.
> - Để đảm bảo an toàn, các tài khoản demo `NV002..NV010` được khởi tạo ở trạng thái vô hiệu (`trangThaiHoatDong = 0`); Quản lý (`NVQL`) kích hoạt và đặt mật khẩu trong màn hình *Quản lý Nhân sự* hoặc qua `BootstrapAdminAccount`.
> - **Chống dò mật khẩu (`ACC-01`):** Nhập sai mật khẩu **5 lần liên tiếp** sẽ tự động tạm khóa tài khoản **15 phút** trên SQL Server (`soLanDangNhapSai`, `thoiGianKhoaTam` theo `SYSDATETIME()`). Đăng nhập đúng sau khi hết hạn khóa (hoặc khi Quản lý mở khóa/reset mật khẩu) sẽ tự động đặt lại bộ đếm về `0`.

---

## 📑 TÀI LIỆU KỸ THUẬT LIÊN QUAN

- **[`docs/ARCHITECTURE_CLASS_MAPPING.md`](docs/ARCHITECTURE_CLASS_MAPPING.md):** Bản đồ kiến trúc N-Tier, bảng ánh xạ 34 bảng SQL và sơ đồ Mermaid Class Diagrams chuẩn hóa.
- **[`docs/WORKFLOW_BARCODE.md`](docs/WORKFLOW_BARCODE.md):** Quy ước mã vạch nội bộ EAN-8 (`DKSSSSSC`) và quy trình quét mã chọn đơn vị tính đa cấp tại POS/Đổi trả.
- **[`docs/CODEBASE_MAP.md`](docs/CODEBASE_MAP.md):** Chỉ mục toàn bộ lớp/hàm và số dòng lệnh trong mã nguồn.

---
*© 2026 - Nhóm 07 - Đề tài môn học Phát Triển Ứng Dụng (AD) - Khoa Công nghệ Thông tin, Trường Đại học Công nghiệp TP.HCM (IUH).*
