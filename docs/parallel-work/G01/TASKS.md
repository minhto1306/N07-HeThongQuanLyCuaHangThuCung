# G01 · Bán hàng, đổi trả và thanh toán

Đầu mối `Minh Tồ`. POS, hóa đơn, đơn tạm, đổi trả, điểm trong giao dịch, thu tiền, đối soát, in và email hóa đơn. Checkout local riêng từ SHA đã phát hành trên develop. Sau review và test, dùng lượt push trực tiếp theo [quy trình tích hợp](../INTEGRATION_PROTOCOL.md).

## WRITE_ALLOWLIST

[Quyền từng file](../FILE_OWNERSHIP.md) là nguồn cấp quyền. Ngoài ba tài liệu của G01 trong thư mục này, G01 được ghi:

- `src/bus/BanHangBus.java`
- `src/bus/DoiTraBus.java`
- `src/bus/TaiChinhHoaDonBus.java`
- `src/dao/HoaDonDAO.java`
- `src/dao/GiaoDichThanhToanDAO.java`
- `src/gui/BanHangPOSPanel.java`
- `src/gui/DoiTraHangPanel.java`
- `src/gui/HoaDonPreviewDialog.java`
- `src/gui/EmailPreviewDialog.java`
- `src/gui/VietQRDialog.java`
- `src/gui/VNPayDialog.java`
- `test/e2e/IndependentQrDecoder.java`
- `test/e2e/gui/VietQrTestBridge.java`
- `docs/WORKFLOW_VIETQR_SEPAY.md`

Các đường dẫn khác chỉ đọc; công việc ngoài quyền ghi CR. Các file nêu trong thẻ task có thể là caller hoặc phụ thuộc, đối chiếu với allowlist trước sửa.

## Thứ tự và tiêu chí

Chạy xác minh độc lập trước. Giữ các task có điều kiện môi trường/đặc tả ở bước xác minh. Tổng 4 task và 18 SP. Mỗi task mới mở từ checkpoint TODO, trạng thái dưới đây là kết quả audit.

### G01-01

- Bước 1 · PAY-02, PEND-02, PAY-LOCAL · P1 · READY_FOR_MANUAL_RETEST · 5 SP.
- Nguồn yêu cầu UC016. Phối hợp G02 cho tồn, G04 cho đối soát và môi trường.
- File/phương thức liên quan `BanHangPOSPanel.xacNhanHoacKhoiPhucChuyenKhoan`, `GiaoDichThanhToanDAO.xacNhan/ganHoaDon`, `VietQRDialog.doiChieuChuyenKhoan`.
- Căn cứ Bản sửa lưu tham chiếu trước SQL, chốt hóa đơn nguyên tử. Khôi phục giỏ phụ thuộc tệp quầy và sandbox chưa có bằng chứng.
- Nghiệm thu và test bắt buộc. Chạy hai JVM trên cùng checkout TEST. Giả lập đã nhận, ép SQL lỗi, kiểm vẫn có tham chiếu. Phục hồi cùng mã, chặn sai số tiền, trùng tham chiếu và thu lại; đối soát mất tệp theo quy trình quản lý. Ghi riêng kết quả xác nhận thủ công và sandbox được cấp. Lưu log trước/sau và R06/R14; không chuyển tiền thật.

### G01-02

- Bước 2 · PAY-01 · P2 · SPEC_CLARIFICATION_REQUIRED · 2 SP.
- Nguồn yêu cầu UC016. Phối hợp Điều phối/SRS.
- File/phương thức liên quan `BanHangPOSPanel.thucHienThanhToanInternal`, `VNPayDialog`.
- Căn cứ Không thấy nút hoặc lời gọi thanh toán VNPay từ POS. SRS UC016 ghi VietQR.
- Nghiệm thu và test bắt buộc. Ghi quyết định phạm vi bằng văn bản. Nếu VNPay bắt buộc, mở CR cho môi trường sandbox, xác nhận/timeout/idempotency/hoàn và đặc tả trước khi lập task triển khai.

### G01-03

- Bước 3 · PEND-03 · P3 · NOT_VERIFIABLE · 3 SP.
- Nguồn yêu cầu UC016; in K80/email hóa đơn. Phối hợp Quản lý môi trường.
- File/phương thức liên quan `HoaDonPreviewDialog`, `EmailPreviewDialog`; `EmailThongBaoHelper` qua CR.
- Căn cứ PostScript và SMTP loopback có kết quả; thiếu thiết bị K80 và SMTP TEST.
- Nghiệm thu và test bắt buộc. In mẫu dài và ngắn, thử lỗi giấy và thử ACK/timeout với hộp thư thử. Đối chiếu hóa đơn vẫn commit một lần. Ghi log đã ẩn địa chỉ và nhận diện môi trường.

### G01-04

- Bước 4 · PEND-01, PEND-12 · P2 · SUSPECTED · 8 SP.
- Nguồn yêu cầu UC012–UC020. Phối hợp G02, G03, G04 sau khi có các mốc dữ liệu kiểm.
- File/phương thức liên quan `DoiTraHangPanel.thucHienXacNhanDoiTra`, `BanHangBus.luuGiaoDichPosDayDu`; các file báo cáo qua G04.
- Căn cứ Nhiều chặng đã PASS, chưa chứng minh cả ngày bán, trả, đổi, phòng, lịch và chốt két trên một fixture.
- Nghiệm thu và test bắt buộc. Diễn tập một ngày với 4 vai trò, ghi ID chứng từ giả, có trả nhiều lần, giảm giá theo SRS hiện hành, POS–kho–điểm–doanh thu–ca khớp SQL. Bảo vệ R01–R14 và EXC05. Chỉ mở lỗi mới khi có RED.

Bảo vệ [ma trận hồi quy](../REGRESSION_MATRIX.md). Khi test thất bại, ghi fixture, mã lỗi, kết quả SQL và khoanh phạm vi trước khi sửa. Các giá trị chưa rõ lấy từ người phụ trách đặc tả.
