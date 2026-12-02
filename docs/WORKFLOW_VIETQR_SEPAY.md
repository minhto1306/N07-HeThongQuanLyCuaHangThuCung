# Cơ Chế & Workflow Thanh Toán VietQR + Tự Động Xác Nhận SePay

> Tài liệu tham khảo nhanh cho nhóm N07 khi bảo vệ đồ án trước giảng viên (cập nhật theo bản code hiện tại trên nhánh `develop`).

---

## 1. Kiến trúc & Điểm chạm Code

| Thành phần | Đường dẫn | Vai trò chính |
| :--- | :--- | :--- |
| **Cấu hình tài khoản & SePay** | [vietqr.properties](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/config/vietqr.properties) | Lưu `vietqr.bankId` (`970422`), `vietqr.accountNo`, `vietqr.accountName`, `vietqr.template=qr_only`, và `sepay.apiToken`, `sepay.apiUrl`, `sepay.pollIntervalSeconds=3`. |
| **Màn hình POS gọi thanh toán** | [BanHangPOSPanel.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/BanHangPOSPanel.java#L3023-L3038) | Khi thu ngân chọn phương thức `Chuyển khoản` và bấm thanh toán (`canTra > 0`), gọi `VietQRDialog.xacNhanThanhToanVietQR(this, maHD, canTra, tenKhach)`. Nếu trả `true` → tự lưu DB, trừ kho FEFO, tích điểm VIP và mở [HoaDonPreviewDialog.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/HoaDonPreviewDialog.java#L3385). |
| **Hộp thoại VietQR & Poller** | [VietQRDialog.java](file:///c:/Users/lekha/git/N07-HeThongQuanLyCuaHangThuCung/src/gui/VietQRDialog.java) | Tải ảnh QR động chuẩn NAPAS 24/7, chuẩn hóa nội dung chuyển khoản, chạy `ScheduledExecutorService` polling SePay mỗi 3s và tự đóng dialog khi tiền về. |

### Các phương thức cốt lõi trong `VietQRDialog.java`
1. `napCauHinhVietQR()`: Đọc `config/vietqr.properties` bằng `InputStreamReader(..., StandardCharsets.UTF_8)` để không lỗi font tiếng Việt; nếu `sepay.apiToken` trống thì fallback đọc biến môi trường `SEPAY_API_TOKEN`.
2. `chuanHoaNoiDungCK(String raw)`: Bỏ dấu tiếng Việt (`Normalizer.Form.NFD`), xóa ký tự ngoài `[A-Za-z0-9 ]`, cắt tối đa 50 ký tự (ví dụ `HD261202-01-001` → `HD26120201001`) để **đồng nhất 100%** giữa nhãn hiển thị, nút `Copy` và payload EMVCo bên trong mã QR.
3. `taiMaVietQR(...)`: Gọi thẳng `POST https://api.vietqr.io/v2/generate` (`template=qr_only`), giải mã Base64 PNG, retry 1 lần khi lỗi mạng.
4. `scaleQRImage(...)`: Vẽ scale đồng bộ bằng `Graphics2D` (`TYPE_INT_RGB`, nền trắng, `VALUE_INTERPOLATION_BICUBIC`) vừa khung `300x300` giúp mã QR sắc nét.
5. `batDauTuDongKiemTraSePay()` / `kiemTraGiaoDichSePay(...)` / `timGiaoDichKhopSePay(...)`: Polling nền định kỳ, đối soát giao dịch tiền vào từ SePay và tự động xác nhận trên Swing EDT.

---

## 2. Sơ đồ luồng hoạt động (Sequence Diagram)

```mermaid
sequenceDiagram
    actor ThuNgan as Thu ngân (POS)
    participant POS as BanHangPOSPanel
    participant QR as VietQRDialog
    participant VQR as API VietQR (/v2/generate)
    participant SePay as API SePay (transactions/list)
    actor Khach as Khách hàng (App Bank)
    participant Print as HoaDonPreviewDialog

    ThuNgan->>POS: Chọn "Chuyển khoản" & bấm Thanh toán
    POS->>QR: xacNhanThanhToanVietQR(maHD, canTra, tenKhach)
    QR->>QR: napCauHinhVietQR() + chuanHoaNoiDungCK(maHD)

    par Tải ảnh QR động
        QR->>VQR: POST /v2/generate (bankId, accountNo, amount, noiDungCK, qr_only)
        alt Có mạng & API trả về 200 OK
            VQR-->>QR: JSON { code: "00", qrCode, qrDataURL (PNG Base64) }
            QR->>QR: scaleQRImage() -> Hiển thị QR 300x300
        else Mất mạng / API lỗi
            QR->>QR: taoAnhVietQROffline() -> Ghép EMVCo + CRC-16 + Vẽ QR cục bộ
            Note over QR: Vẫn quét được 100%, thu ngân đối chiếu thủ công
        end
    and Bật Polling nếu có sepay.apiToken
        loop Mỗi 3 giây (ScheduledExecutorService)
            QR->>SePay: GET /userapi/transactions/list?limit=10&account_number=...
            SePay-->>QR: Danh sách 10 giao dịch gần nhất
        end
    end

    Khach->>QR: Quét mã QR trên màn hình POS
    Note over Khach: App ngân hàng tự khóa cứng số tiền & điền noiDungCK
    Khach-->>SePay: Chuyển khoản thành công vào MB Bank

    QR->>SePay: Poll thấy giao dịch khớp (amount_in, noiDungCK, minTime)
    QR->>QR: Beep + xacNhanThanhCong = true -> dispose() (sau 600ms)
    QR-->>POS: Trả về true
    POS->>POS: Lưu HoaDon + ChiTietHoaDon + Trừ lô FEFO + Cộng điểm VIP
    POS->>Print: Tự động mở HoaDonPreviewDialog để in hóa đơn

    Note over ThuNgan,QR: Fallback thủ công: Nếu chưa cấu hình Token, Token lỗi 401/403 hoặc mất mạng,<br/>thu ngân vẫn đối chiếu App ngân hàng và bấm "ĐÃ ĐỐI CHIẾU NGÂN HÀNG".
```

---

## 3. Cơ chế an toàn chống khớp nhầm & rò rỉ tài nguyên

1. **Khớp đủ 3 điều kiện (AND) trong `timGiaoDichKhopSePay`:**
   - **Tiền vào đủ:** `amount_in >= tongThanhToan` và `amount_in > 0` (chặn giao dịch chuyển thiếu hoặc giao dịch tiền ra `amount_out`).
   - **Đúng nội dung:** `chuanHoaSoSanh(transaction_content).contains(chuanHoaSoSanh(noiDungCK))` (bỏ dấu, viết hoa, chỉ giữ `[A-Z0-9]`).
   - **Đúng cửa sổ thời gian:** `transaction_date >= thoiDiemMoDialog - 10 phút` (tránh khớp nhầm hóa đơn cũ từ ngày trước, đồng thời cho phép sai lệch đồng hồ nhẹ).
2. **Chống race condition & memory leak:**
   - `AtomicBoolean dangKiemTraSePay`: không gửi chồng HTTP request khi lần poll trước chưa xong.
   - `AtomicBoolean daTuDongXacNhan`: đảm bảo chỉ xác nhận và đóng dialog đúng 1 lần.
   - Override `dispose()`: luôn gọi `sepayScheduler.shutdownNow()` để dừng thread nền khi đóng/hủy dialog.
3. **Bảo mật Token:** `sepay.apiToken` để trống mặc định trong file config trên Git; khi chạy thật mới dán vào file local hoặc truyền qua biến môi trường `SEPAY_API_TOKEN`.

---

## 3.5. Cơ chế Offline Fallback (Tự sinh VietQR EMVCo + CRC-16 + QR ISO/IEC 18004 thuần Java)

Khi máy thu ngân mất Internet hoặc `api.vietqr.io` không phản hồi, `VietQRDialog` tự động chuyển sang `taoAnhVietQROffline(...)` ngay trong bộ nhớ mà **không cần thêm thư viện `.jar` ngoài**:

1. **Ghép chuỗi chuẩn EMVCo NAPAS 247 (`taoChuoiEMVCoVietQR`):**
   - `00` = `01` (Payload Format Indicator)
   - `01` = `12` (Dynamic QR — khóa cứng số tiền)
   - `38` = Thông tin định tuyến NAPAS 247 (`00`: `A000000727`, `01`: `00` + `bankId` + `01` + `accountNo`, `02`: `QRIBFTTA`)
   - `53` = `704` (Đơn vị tiền tệ VND)
   - `54` = Số tiền hóa đơn (`tongThanhToan`)
   - `58` = `VN`
   - `62` = Nội dung chuyển khoản (`08` + `noiDungCK`)
   - `63` = `04` + **4 ký tự hex CRC-16/CCITT-FALSE** (đa thức `0x1021`, giá trị khởi tạo `0xFFFF`).
2. **Mã hóa ma trận QR (`QrEncoder.encodeByteEccM`):**
   - Chuẩn **ISO/IEC 18004**, Byte mode (`0100`), sửa lỗi **ECC Level M**, hỗ trợ **Version 1–10**.
   - Tính mã sửa lỗi **Reed-Solomon** trên trường hữu hạn `GF(256)` (`0x11D`), đan xen block (interleaving), vẽ Finder/Timing/Alignment/Format/Version patterns và chọn mặt nạ (mask 0–7) có điểm phạt (penalty) thấp nhất.
   - Vẽ nguyên từng module với vùng lề trắng (quiet zone) 4 ô, giúp khách dùng 4G trên điện thoại quét vẫn tự điền đúng STK, số tiền và nội dung chuyển khoản 100%.

---

## 4. Câu hỏi phản biện giảng viên hay hỏi (Q&A)

- **Q1: Tại sao VietQR thuần không tự xác nhận được mà phải thêm SePay?**
  > *Trả lời:* Chuẩn VietQR (EMVCo/NAPAS 247) và API `api.vietqr.io/v2/generate` chỉ đóng vai trò **sinh mã QR tĩnh/động** để khách quét, không có quyền truy cập biến động số dư tài khoản ngân hàng. Muốn app tự biết tiền đã vào MB Bank thì bắt buộc phải có cổng trung gian đọc biến động số dư (như SePay, Casso hoặc Open Banking API của ngân hàng).

- **Q2: Tại sao dùng Polling 3 giây thay vì Webhook?**
  > *Trả lời:* Ứng dụng của nhóm là **Desktop App (Java Swing)** chạy tại máy thu ngân nội bộ (không có public IP/domain HTTPS cố định). Webhook yêu cầu một backend server công khai nhận POST từ SePay rồi đẩy xuống client qua WebSocket/SSE. Polling 3 giây từ Desktop App qua HTTPS (`Bearer Token`) đơn giản, không phải dựng thêm server trung gian, đáp ứng tốt độ trễ 3 giây tại quầy và tự tắt ngay khi đóng dialog.

- **Q3: Tại sao đổi từ `img.vietqr.io/*.png` (`compact2`) sang `/v2/generate` (`qr_only`)?**
  > *Trả lời:* Endpoint QuickLink `.png` hiện bị redirect `301` sang định dạng `.svg` mà `ImageIO.read()` của Java chuẩn không giải mã được. Ngoài ra `compact2` chứa nhiều viền/chữ lặp lại với bảng thông tin bên dưới nên khi thu nhỏ vào khung dialog sẽ làm vùng ma trận QR bị bé và mờ. Gọi thẳng `/v2/generate` với `qr_only` trả về ảnh PNG Base64 thuần vuông `490x490`, scale bằng `BICUBIC` xuống `300x300` cho độ nét tối đa.

- **Q4: Nếu khách chuyển thiếu tiền, chuyển nhầm nội dung hoặc lấy hóa đơn cũ thì sao?**
  > *Trả lời:* Thứ nhất, mã QR động khóa cứng `amount` và `addInfo` nên app ngân hàng tự điền sẵn. Thứ hai, nếu khách tự sửa tay trên app ngân hàng, hàm `timGiaoDichKhopSePay` kiểm tra đồng thời `amount_in >= tongThanhToan`, chứa mã `noiDungCK` và thời gian `>= thoiDiemMoDialog - 10 phút` nên giao dịch thiếu tiền, sai mã hoặc giao dịch cũ sẽ **bị bỏ qua**, không thể tự động chốt đơn gian lận.

- **Q5: Nếu SePay lỗi mạng, hết hạn token hoặc chưa đăng ký SePay thì quầy có bị treo không?**
  > *Trả lời:* Không. `VietQRDialog` luôn có cơ chế fallback thủ công: nếu chưa có token thì không chạy poller; nếu nhận `HTTP 401/403` thì tự dừng poller và báo cảnh báo vàng trên UI để thu ngân đối chiếu app ngân hàng rồi bấm nút **ĐÃ ĐỐI CHIẾU NGÂN HÀNG** như quy trình chuẩn.

- **Q6: Nếu máy tính thu ngân mất mạng hoàn toàn thì khách có quét QR tự điền số tiền được không?**
  > *Trả lời:* **Có.** Vì app tích hợp sẵn bộ sinh chuỗi chuẩn EMVCo + CRC-16 và bộ vẽ QR ISO/IEC 18004 thuần Java. Khi mất mạng, app vẫn tự vẽ mã QR động khóa cứng số tiền và nội dung chuyển khoản trong vài mili-giây; khách dùng 4G trên điện thoại quét bình thường, chỉ riêng bước **tự động đối soát biến động số dư (SePay)** chuyển sang thu ngân bấm xác nhận thủ công.
