# Ma trận hồi quy liên nhóm

Mỗi nhóm chạy các dòng chạm file hoặc hợp đồng của mình. Trước khi tích hợp cả đợt, chạy lại tất cả dòng trên SQL Server TEST, lưu SHA, catalog, fixture, PASS/FAIL và bằng chứng. Mã ca có sẵn tham chiếu checkpoint; ca cần môi trường bên ngoài ghi NOT_VERIFIABLE tới khi đủ điều kiện.

| ID và luồng | Chủ trì | Phối hợp | Điều kiện | Test và kỳ vọng | Bằng chứng lưu |
|---|---|---|---|---|---|
| R01 Khách → POS → HĐ | G03 | G01 | Khách thử và NVTN, một khách chưa tồn tại | KH-01, khách trùng/liên hệ đúng, lưu lỗi không báo thành công. HĐ nối đúng khách khi commit | UI, maKH/maHD và số dòng trước/sau |
| R02 Quy đổi → POS | G02 | G01 | SP001 và fixture gói tỷ lệ 4 | D01, SP001, POS-01/02/03, R3. Hai quy cách đúng giá, khóa và tồn, SP001 thu 2.330.000 | Giỏ, 2 dòng SQL, phân bổ |
| R03 Kho → FEFO → thanh toán | G02 | G01 | Hai lô hợp lệ 6+2 và lô hết hạn | D02, POS09, C-STOCK-ROLLBACK. Xuất đủ 8, giữ giá 200.002, FEFO không lấy lô hết hạn, mất kho rollback | Ledger lô, thanh toán, hai kết nối |
| R04 Bán → trả → kho | G01 | G02 | Một HĐ chia lô và một HĐ hai quy cách cùng lô | RET-02, RET-03, D17/D18. Trả từng phần, toàn bộ, quá lượng và tranh trả. Hàng lỗi + nguyên tem bị chặn, hàng lỗi hợp lệ nhập 0 | Phiếu, PhanBoDoiTra, tồn, ảnh Swing |
| R05 Đổi trả → điểm | G01 | G03, G04 | Có đủ, thiếu và 0 điểm, có VIP | RET-04, EXC05. Hoàn 99.000 khi thiếu một điểm; bù 199.000, thu 21.000; ba phiếu VIP cộng đúng 300.002 | Điểm, phiếu, HĐ đổi, số tiền |
| R06 VietQR → đối soát → HĐ | G01 | G02, G04 | Ledger giả, fixture lỗi SQL và hai JVM | PAY-02, QR01–12. Tham chiếu giữ khi rollback, phục hồi đúng một HĐ, chặn lệch và trùng. Ghi riêng xác nhận thủ công/sandbox | Exit, trạng thái và ID giả |
| R07 Spa → lịch → POS → hoa hồng | G03 | G01, G04 | Lịch hoàn tất trên TEST, KTV và hai POS | D07/D08/D14/C-SPA, giữ qua JVM. Một HĐ gắn lịch, quyền/hoa hồng đúng snapshot | Trạng thái lịch, chi tiết và HĐ |
| R08 Hotel → check-out → POS → lịch sử | G03 | G01 | Phòng hai ngày, fixture hết hạn và còn hạn | HOT-02/D13/C-HOTEL. Thu 250.000, một lịch sử; hết hạn giữ vẫn có khách và 0 HĐ | Snapshot, JVM, phòng, lịch sử |
| R09 Spa Pass → thanh toán → lượt | G03 | G01 | Chủ đúng/sai, lượt cuối, thẻ hết hạn | D05/D11, PASS01–04, D16. Kích hoạt gắn HĐ, một lượt cuối, sai chủ/hết hạn rollback, lọc đúng | Thẻ, lịch sử lượt, HĐ |
| R10 POS → doanh thu → báo cáo | G04 | G01, G02, G03 | Hai HĐ nối phiếu đổi cố định | RPT-01, EXC01/02, doanh thu và ca 221.000, xuất 2 hoàn 1, lọc đúng ngày | CSV/PDF thử khi có và SQL nguồn |
| R11 POS → bàn giao ca | G04 | G01 | Hai ca giáp ranh, ca chờ duyệt | SHIFT-01, D03, C-SHIFT. Mốc nửa mở đếm một lần, cập nhật đúng người và bản đã xem | Window SQL, ca, tiền đếm và trạng thái |
| R12 Nhân viên → phân ca → quyền | G04 | G03 | 4 vai trò, ca chồng và ca qua ngày | F2 ACC/RBAC/SEQ, PEND-04. Không nâng quyền sai, ID duy nhất, quy tắc ca đã xác minh | Vai trò, lịch, thao tác bị chặn |
| R13 Đổi trả → báo cáo → két | G04 | G01, G02 | Phiếu tiền mặt/CK và hàng lỗi | SHIFT-02, EXC03/04/05. Tách phương thức, báo tiền thực, chỉ cộng đúng lượng bán được, rollback nếu thiếu hàng đổi | Phiếu, ca, báo cáo và lô |
| R14 Đơn tạm → restart → phục hồi | G01 | G02, G03 | Hai JVM, thư mục TEST riêng từng quầy | D13, Spa restart, PAY-02; checkout giữ tồn/hủy/hết hạn khi có SPC-01. Đối chiếu cùng mã, số lượng và không thanh toán lại | Tệp fixture giả, log JVM, DB ledger |
| R15 Migration SQL → lịch sử | G04 | G01, G02, G03, Coordinator | Catalog trống và bản legacy có hóa đơn | Setup F1, schema 35 bảng, PK 3/4/4, ledger giống, 0 FK disabled/untrusted. Giữ snapshot khi lỗi mơ hồ | Log setup, metadata, ledger đầu/cuối |
