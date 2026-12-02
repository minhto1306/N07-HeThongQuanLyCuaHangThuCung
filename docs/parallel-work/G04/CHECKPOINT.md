# Checkpoint G04

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Lê Anh Minh |
| Group ID | G04 |
| Nhánh/checkout | `g04-local` trong worktree riêng `N07-PetShop-Mio-G04`. Nhánh phát hành là `develop`. |
| Baseline | SHA phát hành nền `39a0a8b755d515fd356cc477ee3159e56241ed44`. Hai commit G04 đã rebase local trên mốc `origin/develop` `c585ad683afe4d53dcb1c760cd6943510da0320c`. |
| HEAD của nhóm | Kiểm `git log g04-local` để lấy SHA của checkpoint này. SHA phát hành nền là tổ tiên của bản G04. |
| Đã giao | G04-01, G04-02, G04-03, G04-04, G04-05, G04-06 |
| Đã xác minh | R15, ca chồng qua đêm, phân ca đồng thời, lượng bán lịch sử, chốt két qua ranh giới năm và xử lý lỗi SQL ở Swing. |
| BLOCKED | Phát hành bị chặn vì một phân công ca qua nửa đêm có thể có hai biên bản. Các CR về thu hồi thông tin xác thực, hiệu lực đổi quyền, Excel/PDF và bản nộp UML còn mở. |
| Chưa xác minh | Tương thích bản nộp UML, provider thanh toán thật, mất kết nối vật lý, máy in K80 thật và tải dài hạn. |
| File được sửa | Hàng Owner G04 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Hai tài liệu G04, `PhanCaDAO.java`, `F2AuthRbacSeqE2ETest.java`, `BaoCaoThongKeDAO.java`, `ThongKeBus.java`, `BaoCaoThongKeDialog.java`, `GiaoCaBus.java`, `BangGiaoCaDAO.java`, `BanGiaoCaPanel.java`. |
| Test đã chạy / kết quả | Java 17 biên dịch 111 đầu vào. F1/F2 có 20 PASS trên G04 và 2 PASS trên TEST Round 2. Smoke 21/21. R15 PASS từ checkpoint trước, gồm ledger lịch sử, PK 3/4/4, FK tin cậy và rollback 50120–50122. |
| CR gửi / nhận | `CR-G04-001` đến `CR-G04-005` được ghi ở trạng thái PROPOSED, chờ điều phối tiếp nhận. |
| Phụ thuộc | G04-01: Coordinator giữ SQL/README, G01 và G02 đối soát; G04-02: Coordinator và người quản lý bí mật; G04-03: G03 xác nhận ca KTV, Coordinator giữ UserSession; G04-04: G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung; G04-05: Điều phối và giảng viên; G04-06: G01 hành vi POS, Coordinator giữ DBConnection. |
| Việc tiếp theo | Cần xử lý quy tắc một biên bản cho mỗi phân công qua nửa đêm và chạy lại ca FAIL trước khi xin lượt phát hành. |
| Push / nghiệm thu | **NOT_READY**. Đồng bộ local đã xong. Phát hành bị chặn bởi ca hồi quy giao ca mới. Nghiệm thu toàn bộ G04 vẫn còn các CR mở. |
| Cập nhật | 2026-12-02 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G04-01 | GREEN_VERIFIED | R15 PASS | `r15-summary.log`, `r15-legacy-*-ledger.log`, `r15-5012*-rollback.log` trong hồ sơ G04. Chờ xử lý [CR-G04-001](CHANGE_REQUESTS.md#cr-g04-001). |
| G04-02 | BLOCKED | F1/F2 PASS trong phạm vi chạy | F1-SEC-01 qua, 4 đường dẫn config local bị ignore. Người quản lý bí mật cần xác nhận thu hồi cấu hình lịch sử. [CR-G04-002](CHANGE_REQUESTS.md#cr-g04-002). |
| G04-03 | GREEN_VERIFIED một phần | R11/R12/R13 liên quan PASS. Đổi quyền trong phiên mở FAIL | `final-verification/f1f2-final.log`, `shift-limits-final.log`, `overnight-final.log`, `role-final.log`. Phần session dùng chung thuộc [CR-G04-003](CHANGE_REQUESTS.md#cr-g04-003). |
| G04-04 | GREEN_VERIFIED một phần | R10/R13 và CSV PASS | `g04-report-red/green.log`, `g04-integrated-finance.log`, `g04-csv-final.log`. Đợi quyết định định dạng Excel/PDF tại [CR-G04-004](CHANGE_REQUESTS.md#cr-g04-004). |
| G04-05 | BLOCKED | Metadata 7/7 bảng chi tiết PASS | `final-verification/metadata-final.log`. Cần bản nộp chính thức và xác nhận yêu cầu thuộc tính tiền từ giảng viên. [CR-G04-005](CHANGE_REQUESTS.md#cr-g04-005). |
| G04-06 | GREEN_VERIFIED trên TEST | Giữ phản hồi EDT khi tải/chốt/sửa/duyệt. Trạng thái giữ nguyên sau timeout rồi retry được. | `final-verification/run-status.log` và log từng ca ở dưới. |

## Môi trường và kết quả G04

- Catalog riêng trên SQL Server 2022 local. `QuanLyCuaHangThuCung_SchemaAudit_G04` dùng cho Swing/JDBC. Các catalog hậu tố `G04Legacy` và `G04Invalid` dùng cho R15. Đích được xác minh trực tiếp qua JDBC trước thao tác ghi. Xác thực Windows hiện có, cấu hình JDBC và thư mục chạy nằm trong hồ sơ TEST G04 ngoài Git. Cấu hình Eclipse đang dùng được giữ nguyên.
- Ca chồng/đồng thời trước sửa nhận cả hai phân công. Sau sửa, kiểm lại các ca lân cận dưới khóa nhân viên `UPDLOCK,HOLDLOCK` trong cùng transaction với INSERT/UPDATE. Khoảng nửa mở cho phép ca liền kề, còn quy tắc tối đa hai ca liền nhau tiếp tục qua hồi quy `F2-T2-06/07` và `shift-limits-final.log`.
- Báo cáo bán chạy trước sửa tính từ tỷ lệ hiện tại và đọc 12 đơn vị sau khi thay tỷ lệ. Sau sửa, đọc phân bổ xuất lịch sử và cho 8 đơn vị, tiền 200.002 đồng và vốn hai lô 1.000 đồng trong fixture. Báo cáo và ca cùng ghi 221.000 đồng ở fixture mua/đổi, xuất 2 hoàn kho 1 và thu hồi 1 điểm. Hoàn 99.000 đồng ở EXC05 nằm trong bằng chứng baseline, kết quả VIP 100.000 + 99.000 chạy riêng ở G04.
- Dưới khóa SQL, luồng Swing cũ không xử lý được tín hiệu khi tải hoặc ghi biên bản. Bản sửa chạy các truy vấn và thao tác ghi trên SwingWorker, khóa nút tương ứng đến khi hoàn tất và hiển thị lỗi để thử lại. Xác nhận và hiển thị kết quả tiếp tục ở EDT.
- Kiểm thêm timeout ở bảng `BangGiaoCa`. RED bật lại nút chốt vì BUS trả dữ liệu mặc định khi SQL lỗi. GREEN chuyển lỗi đọc biên bản tới Swing, giữ nút chốt bị khóa và cho tải lại sau khi giải phóng khóa TEST.
- `F1-T2-03` và `F1-T2-04` từng NOT_RUN trên catalog riêng G04. Test gốc đã chạy chỉ đọc trên `QuanLyCuaHangThuCung_Test` Round 2 có 24 biên bản demo. Kỳ vọng và assertion gốc giữ nguyên. Catalog đó dùng cho hai ca F1 này. Các ca ghi và hồi quy schema hiện hành dùng catalog G04.
- Bằng chứng RED/GREEN và log nằm trong hồ sơ local `PETSHOP_MIO_G04_TEST_2026-12-02`. Cơ sở dữ liệu, config JDBC, log và fixture TEST không đưa vào Git.

## Xác minh trước khi xin lượt push

| Ca | Kết quả và bằng chứng trong `final-verification/` |
|---|---|
| Chốt ca qua nửa đêm | RED lấy ngày lịch hiện tại, mất mốc sau giờ kết thúc và tính lại cửa sổ sai khi mở biên bản đã lưu. GREEN dùng phân công 31/12, chốt theo ngày thực tế 01/01 lúc 00:30 và 02:05 cho ca chạy đến 02:00, giữ snapshot khi mở lại. Thu tiền mặt 23.000, chuyển khoản 23.000, hoàn tiền mặt 5.000, chênh lệch đối chiếu theo tiền đầu ca. `overnight-baseline.log`, `overnight-snapshot-red.log`, `overnight-after-end-red.log`, `overnight-final.log`, `overnight-after-end-final.log`. |
| Sửa và duyệt biên bản | RED chặn EDT khi SQL khóa. GREEN danh sách, cập nhật và duyệt trả lỗi, giữ bản ghi và trạng thái khi timeout, thử lại thành công. 8 lần bấm duyệt chỉ có một màn hình xem K80. `edit-baseline.log`, `approve-baseline.log`, `edit-final.log`, `approve-final.log`. |
| Ghi trùng và kết quả cũ | Hai panel chốt cùng nhân viên/ngày/ca chỉ ghi một biên bản. Mã dùng bộ cấp số SQL sẵn có, khóa duy nhất hiện có từ chối lần còn lại. 25 lần chuyển ca và 25 lần đổi kỳ báo cáo dưới khóa SQL giữ lựa chọn cuối, chặn gửi/xuất khi đang tải. `duplicate-final.log`, `shift-burst-final.log`, `report-burst-final.log`. |
| Bán, trả, đổi quy đổi và giá | Bán rồi đổi mã đơn vị, tỷ lệ và giá hiện tại, sau đó trả một phần qua BUS. Hóa đơn và báo cáo giữ 8 đơn vị, doanh thu 200.002, vốn 80.000. Nhập lại 4 đơn vị và hoàn 100.001. `report-price-ratio-final.log`. |
| Tải có giới hạn | 3.000 hóa đơn và 3.000 chi tiết tổng hợp, đủ 3.000 dòng và tổng 300.000. DAO 370 ms, tín hiệu EDT sau 1.311 ms và Swing đầy đủ sau 1.861 ms tính từ lúc bắt đầu mở dialog. Hồi quy khóa SQL vẫn hiện lỗi rồi nạp được dữ liệu, CSV giữ đúng kỳ. `report-volume-final.log`, `report-read-timeout-final.log`, `report-csv-final.log`. |
| Hồi quy các phân hệ | `f1f2-final.log`, `original-f1-final.log`, `smoke-final.log`, `finance-regression-final.log`, `r06-payment-final.log` và `r14-*-final.log`. Phục hồi thanh toán dùng xác nhận mô phỏng. Spa/Hotel chạy qua hai JVM với thư mục POS TEST riêng. |

- Review toàn bộ chín file trong `27f9a2e` và diff bổ sung. Tách quyền phiên đang mở thành [CR-G04-003](CHANGE_REQUESTS.md#cr-g04-003) với bằng chứng ghi dữ liệu. Công thức Top bán chạy ưu tiên số lượng từ lô xuất. Các dòng lịch sử thiếu phân bổ lô vẫn dùng tỷ lệ hiện hành làm fallback, nên không xác định được tỷ lệ lịch sử từ những dòng ấy.
- Ngày duy nhất của biên bản vẫn là ngày chốt thực tế theo schema hiện hành. Lịch ca qua đêm dùng phân công hôm trước cho đến khi bắt đầu ca cùng mã trong ngày mới. Hồi quy không đổi khóa schema hay quy tắc ca liền kề.
- Harness giao ca ngoài Git ban đầu đọc DB trước khi worker ghi xong. Bản chạy lại đợi bản ghi và hộp thoại thành công trong tối đa 10 giây, giữ nguyên assertion tiền thu 17.000, hoàn 5.000 và khoảng thời gian lưu. `giao-ca-regression-retry.log` ghi `FAILURES=0`.
- Đã đối chiếu cả sáu file của đợt xác minh và tổng 10 file từ SHA phát hành với WRITE_ALLOWLIST G04. SQL, cấu hình, test tracked hiện có và file của nhóm khác giữ nguyên trong đợt xác minh. Đã kiểm khoảng trắng và mẫu dữ liệu nhạy cảm trong diff.

## Kiểm tra lại sau đồng bộ develop

- `60450b2` (G01 checkpoint) và `c585ad6` (G03 kiểm ngày sinh thú cưng) đều là tổ tiên của HEAD. `git range-diff` xác nhận hai bản vá G04 giữ nguyên khi chuyển thành `ac6813f` và `3f86450`. Nhánh local `g04-before-sync-21b0607` lưu SHA trước đồng bộ.
- **FAIL, chặn phát hành.** Trên SQL Server TEST, một thu ngân có một phân công 19:30–02:00 và đã có biên bản chốt lúc 23:30. Khi mở lại ca lúc 00:30, baseline vẫn có một biên bản. Bản đồng bộ chấp nhận thêm biên bản và SQL có hai bản ghi cho cùng phân công. Tra cứu và khóa duy nhất hiện áp dụng theo ngày chốt thực tế nên hai ngày qua nửa đêm có thể cùng ghi. Log đối chiếu là `release-verification/{baseline,synced}/one-handover-release.log`.
- CR-G04-003 tái hiện cùng kết quả trên SHA nền và SHA đồng bộ. Phiên đã hạ quyền vẫn ghi được phân ca và duyệt két, phiên mới bị chặn. Năm CR tiếp tục ở trạng thái PROPOSED.
- Trên SHA đồng bộ, Java 17 biên dịch 111 đầu vào. Smoke 21/21, đối soát Round 2 5/5, hồi quy Swing giao ca và báo cáo, thanh toán mô phỏng, Spa và Hotel đều PASS. Hai đường thêm thú cưng của G03 đều từ chối ngày sinh tương lai. F1/F2 đạt 22/22 qua hai catalog TEST sau khi gỡ đúng một phân công tổng hợp mà harness ca liền kề để lại. Assertions giữ nguyên. Xem `release-verification/synced/run-status.log`, `f1f2-release-retry.log`, `original-f1-final.log` và `g03-future-birthdate.log`. Ca FAIL chốt hai biên bản thuộc phép kiểm bổ sung ở trên.

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
