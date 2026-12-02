# Checkpoint G04

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Lê Anh Minh |
| Group ID | G04 |
| Nhánh/checkout | `g04-local` trong worktree riêng `N07-PetShop-Mio-G04`. Nhánh phát hành là `develop`. |
| Baseline | Source `e10c52e5e420f81d75ed0a47373c6f78308b425c`; phát hành `39a0a8b755d515fd356cc477ee3159e56241ed44`, trùng `origin/develop` khi fetch. |
| HEAD của nhóm | Kiểm `git log g04-local` để lấy SHA của checkpoint này. SHA phát hành nền là tổ tiên của bản G04. |
| Đã giao | G04-01, G04-02, G04-03, G04-04, G04-05, G04-06 |
| Đang làm / đã xong | R15 đã xác minh. Đã sửa và chạy lại ca chồng qua đêm, phân ca đồng thời, lượng bán lịch sử và tải Swing của báo cáo/giao ca. |
| BLOCKED | Xác nhận thu hồi thông tin lịch sử (CR-G04-002), hiệu lực đổi quyền trong phiên mở (CR-G04-003), phạm vi tệp Excel/PDF (CR-G04-004), sơ đồ bản nộp và ý kiến giảng viên (CR-G04-005). |
| Chưa xác minh | Tương thích bản nộp UML, provider thanh toán thật, mất mạng kéo dài và độ trễ khi thao tác ghi/chốt ca. Giới hạn từng task ở dưới. |
| File được sửa | Hàng Owner G04 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Hai tài liệu G04, `PhanCaDAO.java`, `F2AuthRbacSeqE2ETest.java`, `BaoCaoThongKeDAO.java`, `ThongKeBus.java`, `BaoCaoThongKeDialog.java`, `GiaoCaBus.java`, `BanGiaoCaPanel.java`. |
| Test đã chạy / kết quả | Java 17.0.19 biên dịch Java, test repo và harness G04. R15 PASS, ledger lịch sử khớp, PK 3/4/4, 0 FK chưa tin cậy, rollback đúng mã 50120–50122. F1/F2 20 PASS, 2 NOT_RUN, R4 tương đương PASS. Smoke 21/21. |
| CR gửi / nhận | `CR-G04-001` đến `CR-G04-005` được ghi ở trạng thái PROPOSED, chờ điều phối tiếp nhận. |
| Phụ thuộc | G04-01: Coordinator giữ SQL/README, G01 và G02 đối soát; G04-02: Coordinator và người quản lý bí mật; G04-03: G03 xác nhận ca KTV, Coordinator giữ UserSession; G04-04: G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung; G04-05: Điều phối và giảng viên; G04-06: G01 hành vi POS, Coordinator giữ DBConnection. |
| Việc tiếp theo | Điều phối review CR và xác nhận lượt push. Sau khi có lượt, fetch, kiểm diff theo allowlist và SHA mới, build/regression lại rồi mới push `develop`. |
| Push / nghiệm thu | Bản sửa đã qua các ca ghi nhận. G04 còn đầu việc cần owner và đặc tả. Đang chờ lượt push, chưa phát hành lên GitHub. |
| Cập nhật | 2026-12-02 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G04-01 | GREEN_VERIFIED | R15 PASS | `r15-summary.log`, `r15-legacy-*-ledger.log`, `r15-5012*-rollback.log` trong hồ sơ G04. Chờ xử lý [CR-G04-001](CHANGE_REQUESTS.md#cr-g04-001). |
| G04-02 | BLOCKED | F1/F2 PASS trong phạm vi chạy | F1-SEC-01 qua, 4 đường dẫn config local bị ignore. Người quản lý bí mật cần xác nhận thu hồi cấu hình lịch sử. [CR-G04-002](CHANGE_REQUESTS.md#cr-g04-002). |
| G04-03 | GREEN_VERIFIED một phần | R11/R12/R13 liên quan PASS. Cập nhật quyền trong phiên mở RED | `g04-hr-final.log`, `g04-shift-overlap-red/green.log`, `g04-shift-concurrent-red/green.log`, `g04-shift-limits.log`, `g04-stale-approval.log`, `g04-shift-dashboard-final.log`. Phần session dùng chung thuộc [CR-G04-003](CHANGE_REQUESTS.md#cr-g04-003). |
| G04-04 | GREEN_VERIFIED một phần | R10/R13 và CSV PASS | `g04-report-red/green.log`, `g04-integrated-finance.log`, `g04-csv-final.log`. Đợi quyết định định dạng Excel/PDF tại [CR-G04-004](CHANGE_REQUESTS.md#cr-g04-004). |
| G04-05 | BLOCKED | Metadata 7/7 bảng chi tiết PASS | `g04-uml-keys.log`. Cần bản nộp chính thức và xác nhận yêu cầu thuộc tính tiền từ giảng viên. [CR-G04-005](CHANGE_REQUESTS.md#cr-g04-005). |
| G04-06 | GREEN_VERIFIED cho tải dữ liệu Swing | R06/R11/R14 liên quan PASS | `g04-ui-response-red-same-test.log`, `g04-ui-response-green.log`, `g04-ui-timeout-green.log`, `g04-shift-ui-red-same-test.log`, `g04-shift-ui-green.log`, `g04-shift-timeout-red.log`, `g04-shift-timeout-green.log`, `g04-r06-pay-receive.log` và `g04-r14-*.log`. |

## Môi trường và kết quả G04

- Catalog riêng trên SQL Server 2022 local. `QuanLyCuaHangThuCung_SchemaAudit_G04` dùng cho Swing/JDBC. Các catalog hậu tố `G04Legacy` và `G04Invalid` dùng cho R15. Đích được xác minh trực tiếp qua JDBC trước thao tác ghi. Xác thực Windows hiện có, cấu hình JDBC và thư mục chạy nằm trong hồ sơ TEST G04 ngoài Git. Cấu hình Eclipse đang dùng được giữ nguyên.
- Ca chồng/đồng thời trước sửa nhận cả hai phân công. Sau sửa, truy vấn lại các ca lân cận dưới khóa nhân viên và kiểm các khoảng thời gian nửa mở. Quy tắc tối đa hai ca liền nhau giữ nguyên. Thêm `F2-T2-06/07` cho hai lỗi này. Ca qua đêm kiểm ở phân công. UI chốt két vẫn dùng bốn ca chuẩn và chưa kiểm chốt một ca kéo sang ngày kế tiếp.
- Báo cáo bán chạy trước sửa tính từ tỷ lệ hiện tại và đọc 12 đơn vị sau khi thay tỷ lệ. Sau sửa, đọc phân bổ xuất lịch sử và cho 8 đơn vị, tiền 200.002 đồng và vốn hai lô 1.000 đồng trong fixture. Báo cáo và ca cùng ghi 221.000 đồng ở fixture mua/đổi, xuất 2 hoàn kho 1 và thu hồi 1 điểm. Hoàn 99.000 đồng ở EXC05 nằm trong bằng chứng baseline, kết quả VIP 100.000 + 99.000 chạy riêng ở G04.
- Dưới khóa SQL, luồng Swing cũ không xử lý được tín hiệu trong cửa sổ kiểm thử. Bản sửa giữ giao diện phản hồi, khóa nút đóng két trong lúc đang tải, hiện lỗi truy vấn báo cáo khi timeout và tải lại dữ liệu sau khi bỏ khóa. Harness giao ca ngoài repo chờ nút mở trước khi thao tác, giữ nguyên kỳ vọng 17.000 tiền thu và 5.000 tiền hoàn. Kết quả tải bất đồng bộ áp dụng cho đọc báo cáo và nạp số liệu ca. Các thao tác ghi như chốt, sửa và duyệt ca vẫn được thực hiện theo luồng cũ.
- Kiểm thêm timeout ở bảng `BangGiaoCa`. RED bật lại nút chốt vì BUS trả dữ liệu mặc định khi SQL lỗi. GREEN chuyển lỗi đọc biên bản tới Swing, giữ nút chốt bị khóa và cho tải lại sau khi giải phóng khóa TEST.
- `F1-T2-03` cần seed DEMO 24 biên bản và `F1-T2-04` cần catalog chuẩn của suite, nên hai ca gốc ghi NOT_RUN. G04 chạy ca R4 thay thế với kiểm sai đích JDBC và cấu hình repo. Không sửa ngưỡng hoặc kỳ vọng của test cũ. R06/R14 dùng tham chiếu giả, rollback hóa đơn và hai JVM. Đợt này chưa kiểm mất kết nối vật lý hoặc tải lớn.
- Bằng chứng RED/GREEN và log nằm trong hồ sơ local `PETSHOP_MIO_G04_TEST_2026-12-02`. Cơ sở dữ liệu, config JDBC, log và fixture TEST không đưa vào Git.

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
