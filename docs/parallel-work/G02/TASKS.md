# G02 · Sản phẩm, kho và nhập hàng

Đầu mối `TĐạt`. Danh mục, mã vạch, quy đổi, nhập kho, FEFO, giữ tồn, hạn dùng, ROP, đối soát lô. Checkout local riêng từ SHA đã phát hành trên develop. Sau review và test, dùng lượt push trực tiếp theo [quy trình tích hợp](../INTEGRATION_PROTOCOL.md).

## WRITE_ALLOWLIST

[Quyền từng file](../FILE_OWNERSHIP.md) là nguồn cấp quyền. Ngoài ba tài liệu của G02 trong thư mục này, G02 được ghi:

- `src/bus/KhoLoHangBus.java`
- `src/dao/LoHangDAO.java`
- `src/dao/NhapKhoDAO.java`
- `src/dao/SanPhamDAO.java`
- `src/gui/KhoLoHangPanel.java`
- `src/gui/NhapSanPhamVaLoHangDialog.java`
- `src/gui/ThietLapQuyDoiDialog.java`
- `src/gui/ChonDonViTinhDialog.java`
- `test/e2e/R3StockReturnCheck.java`
- `docs/WORKFLOW_BARCODE.md`

Các đường dẫn khác chỉ đọc; công việc ngoài quyền ghi CR. Các file nêu trong thẻ task có thể là caller hoặc phụ thuộc, đối chiếu với allowlist trước sửa.

## Thứ tự và tiêu chí

Chạy xác minh độc lập trước. Giữ các task có điều kiện môi trường/đặc tả ở bước xác minh. Tổng 4 task và 19 SP. Mỗi task mới mở từ checkpoint TODO, trạng thái dưới đây là kết quả audit.

### G02-01

- Bước 1 · SPC-01, PEND-05 · P1 · PARTIALLY_FIXED · 8 SP.
- Nguồn yêu cầu UC012, UC014. Phối hợp G01 sửa POS/HoaDonDAO, G03 chứng từ dịch vụ, Coordinator giữ SQL.
- File/phương thức liên quan `KhoLoHangBus`; CR cho `BanHangPOSPanel.luuTamDonHang/khoiPhucDonTamVaoPos`, `HoaDonDAO.luuDonTam/huyDonTam/khoiPhucDonTam`.
- Căn cứ Có DAO/SQL giữ tồn nhưng nút POS đang dùng disk, chưa bảo vệ chéo quầy.
- Nghiệm thu và test bắt buộc. Chốt timeout, quyền hủy và cơ chế khóa với owner. Hai quầy tranh cùng số dư, một giữ thành công; hủy/hết hạn trả khả dụng đúng một lần, checkout không bán kép. Kiểm restart, lỗi SQL và không xóa tồn. R03/R14.

### G02-02

- Bước 2 · SPC-02 · P1 · STILL_PRESENT · 5 SP.
- Nguồn yêu cầu UC006. Phối hợp Điều phối phạm vi và SQL, G04 báo cáo.
- File/phương thức liên quan `NhapKhoDAO`, `KhoLoHangBus.nhapLoHang`, `KhoLoHangPanel.nhapKhoHangHoa`.
- Căn cứ Thiếu phiếu nhập và công nợ trong schema, dù ghi nhập lô và rollback đã qua INV01/02.
- Nghiệm thu và test bắt buộc. Xác nhận phạm vi nộp, chứng từ, công nợ, khóa và báo cáo. Nếu được duyệt, chia task sau thiết kế. Kế hoạch test nhập nhiều dòng, lỗi giữa phiếu, lưu trùng và đối soát số dư NCC.

### G02-03

- Bước 3 · PEND-11 · P2 · SUSPECTED · 3 SP.
- Nguồn yêu cầu UC005, UC007, UC012. Phối hợp G01 giữ thao tác quét ở POS.
- File/phương thức liên quan `SanPhamDAO`, `ThietLapQuyDoiDialog`; `BanHangPOSPanel.xuLyQuetBarcode` qua G01.
- Căn cứ SP001 và R3 qua, chưa có bộ biên scanner/Enter và lỗi chọn quy đổi.
- Nghiệm thu và test bắt buộc. Kiểm mã lạ, ô nhập mất focus, cùng SKU nhiều ĐVT, quy đổi mới và tồn tổng. Xác nhận số tiền, khóa dòng và lượng xuất D01/D02. Lưu ảnh Swing và SQL R02.

### G02-04

- Bước 4 · SQL-LINKS · P2 · SUSPECTED · 3 SP.
- Nguồn yêu cầu UC005, UC006, UC012, UC017. Phối hợp G01 phân bổ xuất/trả và Coordinator làm DDL nếu được duyệt.
- File/phương thức liên quan `LoHangDAO`, `SanPhamDAO`, `KhoLoHangBus`; FK ở tập tin SQL do Coordinator sở hữu.
- Căn cứ Khóa riêng không tự suy quan hệ cùng sản phẩm ở mọi đường, DAO đã kiểm các caller chính.
- Nghiệm thu và test bắt buộc. Kiểm báo cáo read-only trong TEST tìm lô/quy đổi chéo SKU. Rà điểm ghi và tái hiện tình huống có thể đi tới dữ liệu sai. Nếu xác nhận, ghi plan migration/rollback, R03/R04/R15 và gửi CR.

Bảo vệ [ma trận hồi quy](../REGRESSION_MATRIX.md). Khi test thất bại, ghi fixture, mã lỗi, kết quả SQL và khoanh phạm vi trước khi sửa. Các giá trị chưa rõ lấy từ người phụ trách đặc tả.
