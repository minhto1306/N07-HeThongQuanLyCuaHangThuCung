# G04 · Nhân sự, báo cáo và hệ thống

Đầu mối `Lê Anh Minh`. Đăng nhập, tài khoản, phân quyền, nhân sự, phân ca, giao ca, dashboard, báo cáo, điều phối xác minh schema. Checkout local riêng từ SHA đã phát hành trên develop. Sau review và test, dùng lượt push trực tiếp theo [quy trình tích hợp](../INTEGRATION_PROTOCOL.md).

## WRITE_ALLOWLIST

[Quyền từng file](../FILE_OWNERSHIP.md) là nguồn cấp quyền. Ngoài ba tài liệu của G04 trong thư mục này, G04 được ghi:

- `src/bus/DangNhapBus.java`
- `src/bus/GiaoCaBus.java`
- `src/bus/NhanVienBus.java`
- `src/bus/PhanCaBus.java`
- `src/bus/ThongKeBus.java`
- `src/dao/BangGiaoCaDAO.java`
- `src/dao/BaoCaoThongKeDAO.java`
- `src/dao/NhanVienDAO.java`
- `src/dao/PhanCaDAO.java`
- `src/dao/TaiKhoanDAO.java`
- `src/gui/BanGiaoCaPanel.java`
- `src/gui/BaoCaoThongKeDialog.java`
- `src/gui/BarChartPanel.java`
- `src/gui/DonutChartPanel.java`
- `src/gui/LichPhanCaPanel.java`
- `src/gui/LoginForm.java`
- `src/gui/QuanLyNhanVienPanel.java`
- `src/gui/TongQuanPanel.java`
- `test/e2e/F2AuthRbacSeqE2ETest.java`

Các đường dẫn khác chỉ đọc; công việc ngoài quyền ghi CR. Các file nêu trong thẻ task có thể là caller hoặc phụ thuộc, đối chiếu với allowlist trước sửa.

## Thứ tự và tiêu chí

Chạy xác minh độc lập trước. Giữ các task có điều kiện môi trường/đặc tả ở bước xác minh. Tổng 6 task và 21 SP. Mỗi task mới mở từ checkpoint TODO, trạng thái dưới đây là kết quả audit.

### G04-01

- Bước 1 · SQL-02, PEND-10 · P1 · PARTIALLY_FIXED · 5 SP.
- Nguồn yêu cầu Cài đặt, UC012/016/017. Phối hợp Coordinator giữ SQL/README, G01 và G02 đối soát.
- File/phương thức liên quan `README.md`, `DBConnection` và các batch schema của hai script do Coordinator sở hữu; nhóm thực hiện kiểm.
- Căn cứ Bản legacy giả qua, README còn số 34 và setup mặc định. Chưa nâng catalog thực tế.
- Nghiệm thu và test bắt buộc. Dựng 35 bảng trong TEST, chạy lại idempotent, kiểm maQuyDoi, PK, liên kết, tiền/tồn/lịch sử và rollback dữ liệu mơ hồ 50120–50122. Gửi CR chỉnh hướng dẫn nếu cần. R15.

### G04-02

- Bước 2 · SEC-01 · P1 · PARTIALLY_FIXED · 3 SP.
- Nguồn yêu cầu UC001–UC003; quản lý cấu hình. Phối hợp Coordinator và người quản lý bí mật.
- File/phương thức liên quan Các file `config/*.properties` được liệt kê từng đường dẫn trong ownership; `TaiKhoanDAO`, `DangNhapBus`.
- Căn cứ Cấu hình theo dõi qua F1. Thu hồi dữ liệu cũ và quản lý mặc định demo chưa được xác nhận.
- Nghiệm thu và test bắt buộc. Rà tên file/diff và quyền cấu hình. Người quản lý xác nhận thu hồi/rotation ngoài Git. Kiểm F1/F2, lưu bằng chứng đã ẩn literal. Gửi CR cho config và demo, không đưa giá trị vào issue.

### G04-03

- Bước 3 · PEND-04 · P1 · SUSPECTED · 5 SP.
- Nguồn yêu cầu UC001–UC004, UC013, UC018. Phối hợp G03 xác nhận ca KTV, Coordinator giữ UserSession.
- File/phương thức liên quan `PhanCaBus.xepCaLamViec/doiCaPhanCong`, `PhanCaDAO`, `NhanVienBus`, `GiaoCaBus`, `BanGiaoCaPanel`.
- Căn cứ Nhóm chưa đủ bằng chứng kiểm đổi quyền giữa phiên và ca qua nửa đêm.
- Nghiệm thu và test bắt buộc. CRUD/khóa nhân viên, thay vai trò rồi thực hiện tác vụ, ca giao tháng và ca chồng; hai phiên sửa/duyệt. Xác nhận ghi DB đúng chủ ca và nửa mở, giữ SHIFT-01/02 và R11–R13.

### G04-04

- Bước 4 · PEND-08 · P2 · SUSPECTED · 3 SP.
- Nguồn yêu cầu UC018, UC020. Phối hợp G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung.
- File/phương thức liên quan `BaoCaoThongKeDAO.getDoanhThu/getXuatNhapTon`, `BaoCaoThongKeDialog`, `ThongKeBus`.
- Căn cứ RPT-01 và đối soát tài chính qua fixture. Chưa đủ lọc, xuất và lợi nhuận toàn dải.
- Nghiệm thu và test bắt buộc. Dùng một chuỗi bán/đổi/hoàn, kiểm tiền thực, chi phí hai lô, lọc ngày ranh giới, số âm hoàn và xuất tệp. Chốt định dạng theo SRS trước yêu cầu xuất ngoài phạm vi. R10/R13.

### G04-05

- Bước 5 · UML-SCOPE · P3 · SPEC_CLARIFICATION_REQUIRED · 2 SP.
- Nguồn yêu cầu Góp ý giảng viên; Class Diagram/ERD. Phối hợp Điều phối và giảng viên.
- File/phương thức liên quan `docs/ARCHITECTURE_CLASS_MAPPING.md` chỉ đọc, các sơ đồ bản nộp cần nhận diện.
- Căn cứ Bản vẽ local có khóa cũ; phạm vi “tất cả tiền” chưa được chốt.
- Nghiệm thu và test bắt buộc. Lấy đúng bản nộp và xác nhận yêu cầu về trường suy dẫn/snapshot. Đối chiếu metadata 7 bảng ChiTiet. Lưu quyết định, giữ các PK ghép và giá lịch sử trong Java/SQL.

### G04-06

- Bước 6 · PEND-09 · P2 · SUSPECTED · 3 SP.
- Nguồn yêu cầu UC016, UC018 và yêu cầu vận hành Swing. Phối hợp G01 hành vi POS, Coordinator giữ DBConnection.
- File/phương thức liên quan `BanGiaoCaPanel`, `BaoCaoThongKeDAO`; `BanHangPOSPanel` qua G01.
- Căn cứ Đọc code thấy truy vấn đồng bộ tại action EDT, chưa đo thời gian trên tải hoặc lỗi mạng.
- Nghiệm thu và test bắt buộc. Đo Swing localhost và môi trường TEST chậm có giới hạn, ghi thời gian phản hồi, lỗi SQL, trạng thái sau restart và tính nguyên tử. Lập CR nếu số liệu cho thấy treo UI/giữ kết nối. R06/R11/R14.

Bảo vệ [ma trận hồi quy](../REGRESSION_MATRIX.md). Khi test thất bại, ghi fixture, mã lỗi, kết quả SQL và khoanh phạm vi trước khi sửa. Các giá trị chưa rõ lấy từ người phụ trách đặc tả.
