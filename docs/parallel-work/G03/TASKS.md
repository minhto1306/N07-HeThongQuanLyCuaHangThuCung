# G03 · Khách hàng, thú cưng và dịch vụ

Đầu mối `Hồng Ngọc`. CRM, hồ sơ thú cưng, Spa/lịch hẹn, Hotel, Spa Pass, luồng dịch vụ và hoa hồng nghiệp vụ. Checkout local riêng từ SHA đã phát hành trên develop. Sau review và test, dùng lượt push trực tiếp theo [quy trình tích hợp](../INTEGRATION_PROTOCOL.md).

## WRITE_ALLOWLIST

[Quyền từng file](../FILE_OWNERSHIP.md) là nguồn cấp quyền. Ngoài ba tài liệu của G03 trong thư mục này, G03 được ghi:

- `src/bus/KhachHangBus.java`
- `src/bus/PetHotelBus.java`
- `src/bus/SpaPassBus.java`
- `src/bus/ThuCungBus.java`
- `src/dao/KhachHangDAO.java`
- `src/dao/DichVuDAO.java`
- `src/dao/GoiSpaPassDAO.java`
- `src/dao/LichHenDAO.java`
- `src/dao/PhongLuuTruDAO.java`
- `src/dao/TheSpaPassDAO.java`
- `src/dao/ThuCungDAO.java`
- `src/gui/ChonDichVuDialog.java`
- `src/gui/DatLichHenDialog.java`
- `src/gui/PetHotelPanel.java`
- `src/gui/QuanLyLichHenPanel.java`
- `src/gui/ThuCungDichVuPanel.java`

Các đường dẫn khác chỉ đọc; công việc ngoài quyền ghi CR. Các file nêu trong thẻ task có thể là caller hoặc phụ thuộc, đối chiếu với allowlist trước sửa.

## Thứ tự và tiêu chí

Chạy xác minh độc lập trước. Giữ các task có điều kiện môi trường/đặc tả ở bước xác minh. Tổng 4 task và 18 SP. Mỗi task mới mở từ checkpoint TODO, trạng thái dưới đây là kết quả audit.

### G03-01

- Bước 1 · PET-01 · P2 · PARTIALLY_FIXED · 5 SP.
- Nguồn yêu cầu UC011. Phối hợp Điều phối nghiệp vụ ngày nhắc, G01/G04 khi cần email dùng chung.
- File/phương thức liên quan `ThuCungDichVuPanel.guiEmailNhacTiemPhongThuCung/deriveNgayTaiChung`, `ThuCungDAO`.
- Căn cứ Đã dùng hồ sơ chọn. Còn fallback tạo ngày khi thiếu lịch xác nhận.
- Nghiệm thu và test bắt buộc. Chốt nguồn ngày nhắc. Dùng hai thú cưng của cùng chủ và một hồ sơ thiếu lịch; xác nhận đúng thú cưng, đúng người nhận và không tự đoán ngày nếu đặc tả chưa quy định. Kiểm bằng SMTP loopback.

### G03-02

- Bước 2 · PET-02, PEND-06 ngày sinh · P2 · NOT_VERIFIABLE · 3 SP.
- Nguồn yêu cầu UC011. Phối hợp —.
- File/phương thức liên quan `ThuCungDichVuPanel.moDialogDangKyThuCung`, `ThuCungBus`, `ThuCungDAO`.
- Căn cứ Rà tĩnh parse nghiêm. Chưa biết hành vi ngày mặc định/locale trong UI.
- Nghiệm thu và test bắt buộc. Chạy Swing với trống, ngày nhuận, ngày sai, ngày tương lai và giá trị cũ; đọc SQL để chứng minh form không tự gán ngày trái đặc tả.

### G03-03

- Bước 3 · PEND-06 CRM/hồ sơ/FK · P2 · SUSPECTED · 5 SP.
- Nguồn yêu cầu UC011, UC019. Phối hợp G01 khách trên POS, Coordinator khi đổi constraint.
- File/phương thức liên quan `KhachHangBus`, `KhachHangDAO`, `ThuCungBus`, `ThuCungDAO`, `ThuCungDichVuPanel`.
- Căn cứ KH-01 qua. Chưa kiểm liên hệ trùng, cân nặng, sửa/xóa khách có giao dịch và bảo toàn FK.
- Nghiệm thu và test bắt buộc. Chốt từng quy tắc trùng/biên từ SRS. Kiểm CRUD có và không có liên kết, rollback lỗi ghi và đồng bộ đọc POS R01. Lưu dòng trước/sau đã ẩn dữ liệu.

### G03-04

- Bước 4 · PEND-07 và biên Hotel/Spa Pass · P2 · SUSPECTED · 5 SP.
- Nguồn yêu cầu UC004, UC008–UC010, UC014, UC016, UC020. Phối hợp G01 cho POS, G04 cho phân ca/hoa hồng.
- File/phương thức liên quan `ThuCungBus.capNhatTrangThaiLichHen`, `LichHenDAO`, `QuanLyLichHenPanel`, `PetHotelBus`, `SpaPassBus`.
- Căn cứ Chưa đủ kiểm đổi lịch/KTV ngoài ca, thay đổi phụ phí và ảnh hưởng mua/hủy thẻ.
- Nghiệm thu và test bắt buộc. Kiểm xin đổi lịch tranh slot, KTV ngoài ca, giá/hoa hồng tại lúc chốt và biên hết hạn/lượt. Chạy lại D05–D08, SPA-03/HOT-02 và chuỗi R07–R09; thẻ/lịch/room liên kết đúng một hóa đơn.

Bảo vệ [ma trận hồi quy](../REGRESSION_MATRIX.md). Khi test thất bại, ghi fixture, mã lỗi, kết quả SQL và khoanh phạm vi trước khi sửa. Các giá trị chưa rõ lấy từ người phụ trách đặc tả.
