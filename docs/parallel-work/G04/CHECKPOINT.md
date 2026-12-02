# Checkpoint G04

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Lê Anh Minh |
| Group ID | G04 |
| Nhánh/checkout | `g04-local` trong worktree riêng `N07-PetShop-Mio-G04`. Nhánh phát hành là `develop`. |
| Baseline | SHA phát hành nền `39a0a8b755d515fd356cc477ee3159e56241ed44`. Hai commit sửa lỗi G04 đã rebase local trên mốc `origin/develop` `c585ad683afe4d53dcb1c760cd6943510da0320c`. |
| HEAD của nhóm | Source WIP tại `2a804b4f896d4c704b8c20c020b0e717ab17e9a8`, tiếp nối bằng commit checkpoint. SHA phát hành nền là tổ tiên của bản G04. |
| Đã giao | G04-01, G04-02, G04-03, G04-04, G04-05, G04-06 |
| Đã xác minh | R15, ca chồng qua đêm, phân ca đồng thời, chốt két đúng phân công, hai phân công cùng chốt trong một ngày, lượng bán lịch sử và xử lý lỗi SQL ở Swing trên TEST. |
| BLOCKED | Cần duyệt phạm vi guard trong CR-G04-001, instance TEST cách ly, xác nhận quy tắc trực thay và quyết định xử lý sự cố của người quản lý database. Cả sáu CR vẫn mở. |
| Chưa xác minh | Tương thích bản nộp UML, provider thanh toán thật, mất kết nối vật lý, máy in K80 thật và tải dài hạn. |
| File được sửa | WRITE_ALLOWLIST G04 trong [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md) và đúng hai script SQL được điều phối phê duyệt riêng tại CR-G04-006. |
| File đổi, commit của nhóm | WIP chứa 8 file. Diff cộng dồn WIP có 12 file so với `origin/develop`. Commit snapshot chỉ bổ sung CHECKPOINT và CHANGE_REQUESTS. |
| Test đã chạy / kết quả | Bằng chứng lịch sử ở dưới gồm Java 17, F1/F2 22/22, Smoke 21/21, Round 2 tài chính 5/5, R15, A–I và tải 3.000 hóa đơn. Lượt hiện tại chạy probe GO chỉ đọc. W01–W06 phụ thuộc guard và instance TEST cách ly. |
| CR gửi / nhận | `CR-G04-001` đến `CR-G04-005` PROPOSED. `CR-G04-006` IN_PROGRESS, ngoại lệ giới hạn hai script SQL đã được phê duyệt. |
| Phụ thuộc | G04-01: Coordinator giữ SQL/README, G01 và G02 đối soát; G04-02: Coordinator và người quản lý bí mật; G04-03: G03 xác nhận ca KTV, Coordinator giữ UserSession; G04-04: G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung; G04-05: Điều phối và giảng viên; G04-06: G01 hành vi POS, Coordinator giữ DBConnection. |
| Việc tiếp theo | Coordinator duyệt guard và xác nhận trực thay. Chuẩn bị instance TEST cách ly để nghiệm thu W01–W06. Người quản lý database xử lý hồ sơ sự cố theo quy trình riêng. |
| Push / nghiệm thu | **NOT_READY**. Ref `develop` đã xác minh ở `c585ad6` và chưa chứa WIP `2a804b4`. Bốn commit G04 và cập nhật tài liệu được giữ trong snapshot local. Nhánh lưu trữ `wip/g04` cần ngoại lệ từ Coordinator. |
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

## Bản vá ca đêm và giới hạn schema

- `PhanCaDAO.docLichGiaoCa` đọc mã phân công, ngày làm việc và khung giờ lịch. `BanGiaoCaPanel` giữ dữ liệu đó từ lúc tải đến lúc xác nhận. `GiaoCaBus` dùng lịch để chọn biên bản hiện có. Đường lưu mới trong `BangGiaoCaDAO.taoBienBanTheoLich` lấy khóa nhân viên, đọc lại lịch và biên bản, rồi INSERT và commit trên cùng kết nối. Lỗi hoặc timeout rollback. ID biên bản dùng bộ cấp số sẵn có. Giờ chốt thực tế dùng giá trị tại thời điểm thao tác.
- Với ca đêm có phân công, cửa sổ tra biên bản đi từ giờ bắt đầu theo lịch đến giờ bắt đầu cùng mã ca ngày kế tiếp, theo chính sách chốt trễ hiện hành. Ca ngày tiếp tục tra ngày làm việc. Mốc bắt đầu đối soát được lưu riêng và có thể khác mốc lịch. Biên bản chờ duyệt chỉ sửa tiền kiểm đếm và giải trình theo mã hiện có. Biên bản đã duyệt giữ trạng thái. Dữ liệu ca đêm thiếu mốc hợp lệ hoặc có nhiều biên bản phù hợp được chuyển đối chiếu.
- Chưa có FK từ biên bản tới phân công. Quy tắc dò theo lịch chỉ áp dụng cho luồng Swing hiện tại. Schema chưa bảo vệ được toàn bộ đường ghi cũ và SQL trực tiếp, và unique index ngày chốt hiện tại vẫn cản hai phân công hợp lệ cùng chốt một ngày. [CR-G04-006](CHANGE_REQUESTS.md#cr-g04-006)

| Ca | Kết quả | Bằng chứng trong `targeted-overnight/` |
|---|---|---|
| A | RED hai biên bản, GREEN một biên bản và hộp thoại cập nhật mã đã có. | `original-red.log`, `a-red.log`, `a-green.log` |
| B | PASS lần đầu chốt lúc 00:30 và lúc 02:05 sau ca kết thúc 02:00. | `synced/overnight-final.log`, `synced/overnight-after-end-final.log` |
| C | PASS hai JVM riêng. Một lần ghi và một lần bị từ chối, cùng ngày hoặc hai phía 00:00. JVM thứ ba mở lại bản đã lưu. | `concurrent.log`, log từng JVM dưới `working/` |
| D | PASS hai phân công cùng mã có ngày chốt khác nhau. BLOCKED khi cùng ngày chốt, SQL lỗi 2601. Swing báo xung đột schema và giữ nguyên biên bản đầu. | `calendar.log`, `schema-d-red.log`, `same-close-date-second-pass.log` |
| E | PASS mã phân công giữ nguyên qua ngày/tháng/năm. Hai ca ngày liền kề có mã khác nhau. | `calendar.log` |
| F | PASS giữ ID, mốc chốt, tiền thu/chuyển khoản/hoàn khi sửa. Chặn duyệt bản đã cũ, sửa hay chốt lại sau khi duyệt. | `edit-approve.log` |
| G | PASS timeout dưới khóa SQL, EDT phản hồi, tải lại và nhấn 12 lần ghi đúng một bản. Hai cửa sổ cùng chốt và kiểm tra qua JVM nằm trong ca hồi quy. | `timeout-final.log`, `concurrent.log`, `synced/duplicate-final.log` |
| H | PASS đối chiếu chỉ đọc. Fixture demo có 24 biên bản, 22 biên bản có nhiều ứng viên nếu chỉ ghép hai ngày. Fixture tổng hợp thiếu mốc hoặc có hai biên bản phù hợp bị từ chối gắn phân công. | `history-readonly.log`, `history-second-pass.log` |

- Hồi quy trên bản vá. Java 17 biên dịch 111 đầu vào, F1/F2 22/22 qua hai catalog TEST, Smoke 21/21, SHIFT-01/02 DAO và Swing, stale approval R2-SHIFT-001, phân ca qua đêm/ca liền kề, tải bất đồng bộ và đối soát tài chính Round 2 5/5, Spa/Hotel và thanh toán mô phỏng đều PASS. CR-G04-003 vẫn tái hiện như baseline.
- Ca tải báo cáo 3.000 hóa đơn ngoài nhóm A–H vượt hạn chờ của harness ở hai lượt chạy bản vá và khi chạy lại bytecode trước vá. SQL TEST ghi nhận truy vấn báo cáo chờ memory grant `RESOURCE_SEMAPHORE`. Xem `synced/report-volume-final.log`, `volume-second-pass.log`, `volume-before-patch.log` và `report-volume-sql-waits.log`. Ngưỡng và assertion giữ nguyên.
- Worktree giữ bản vá và cập nhật checkpoint chưa commit tại HEAD `64ec9f8`. Sáu file đổi trong lượt này thuộc G04. Năm CR cũ giữ nguyên và CR-G04-006 chờ điều phối.

## CR-G04-006 — Bản vá schema và xác minh trên TEST

- **Sự cố chặn phát hành.** Lệnh kiểm wrapper chỉ định catalog TEST lúc kết nối. Header có sẵn của wrapper thực thi `USE master` rồi `USE [QuanLyCuaHangThuCung]`, chuyển phiên sang database đang sử dụng. Log xác nhận bước migration đổi trả sau đó dừng với lỗi 50122. Migration định danh bàn giao ca đã đi qua transaction và `COMMIT` riêng trước lỗi đó. Cần coi phần này đã được áp dụng. Các batch trước lỗi cũng có thể đã áp dụng. Chưa xác định trạng thái schema hoặc dữ liệu cuối cùng. Phiên kiểm thử đã dừng và mọi thao tác tiếp theo chỉ dùng catalog TEST riêng đã xác minh. Bằng chứng sự cố được lưu local tại `cr006-schema/Legacy-wrapper.log`.
- Nguyên nhân ca D là index duy nhất theo nhân viên, mã ca và **ngày chốt**. Hai phân công độc lập có thể kết thúc trong cùng ngày dương lịch. Bản vá dùng `maPhanCong`, `ngayLamViec`, FK ghép tới phân công cùng nhân viên/mã ca/ngày làm việc, unique theo phân công và theo ô lịch. FK bảo vệ phân công đã gắn biên bản khỏi đổi khóa hoặc xóa. Giữ ngày chốt và timestamp chốt thực tế để hiển thị và đối soát.
- Luồng ghi giữ khóa nhân viên và kiểm lại phân công, chốt theo ID biên bản đang mở và giữ snapshot khi sửa bản chờ duyệt. Trực thay có cờ tường minh và ràng buộc DB cho quản lý đang hoạt động. Đường tra cứu cũ theo ngày chốt yêu cầu ngày đó xác định duy nhất một biên bản. Khi có hai biên bản, caller cần tra theo lịch.
- Migration chỉ gắn liên kết 1–1 từ mốc bắt đầu lưu trong biên bản, giờ chốt và ca. Dữ liệu thiếu mốc, thiếu phân công hoặc cùng khớp một phân công làm rollback và cần đối chiếu với điều phối. Chạy mới và chạy lại script chính thành công trên TEST. Bản sao fixture lịch sử giữ byte đối soát của 24/24 biên bản, catalog G04 giữ 7/7 biên bản, DEMO mới gắn đúng 24/24. R15 qua ledger tiền, tồn và liên kết, gồm rollback 50120–50122.
- Khối migration và khối DEMO bàn giao ca của hai script giống nhau sau chuẩn hóa xuống dòng. Đã chạy riêng khối migration trích từ wrapper trong catalog TEST đã chốt đích. **Wrapper đầy đủ chưa đạt kiểm chứng**. Dùng script chính `SCHEMA_ONLY` cho môi trường Eclipse TEST.

| Ca | Kết quả trên SQL Server TEST | Log dưới `cr006-schema/` |
|---|---|---|
| A | PASS. Chốt 23:30 rồi mở lại 00:30 vẫn chỉ có một biên bản theo phân công. | `original.log`, RED cũ `targeted-overnight/original-red.log` |
| B | PASS. Chốt lần đầu lúc 00:30 và 02:05, giữ giờ chốt, tiền mặt 23.000, chuyển khoản 23.000 và hoàn 5.000. | `overnight.log`, `overnight-late.log` |
| C | PASS. Hai JVM đồng thời và hai phía nửa đêm chỉ ghi một lần. JVM mới mở lại đúng biên bản. | `concurrent.log` |
| D | PASS. Hai mã phân công cùng ngày chốt, giờ chốt đúng, tiền mặt riêng 12.000 và 25.000. Caller cũ từ chối tra mơ hồ. Tra theo lịch mở lại đúng từng bản. | `final-d-lookup.log`, RED cũ `targeted-overnight/schema-d-red.log` |
| E | PASS. Qua ngày/tháng/năm, ca ngày và ca liền kề. | `calendar.log` |
| F | PASS. Sửa giữ ID, giờ và tiền đã chốt. Chặn duyệt dữ liệu cũ và chặn sửa sau duyệt. | `edit-approve.log` |
| G | PASS. SQL timeout rollback, EDT phản hồi, tải lại rồi nhấn lặp vẫn chỉ ghi một bản. Hai JVM và mở lại được kiểm ở C. | `timeout.log`, `concurrent.log`, `giao-ca-regression-final.log` |
| H | PASS cho script chính và khối migration riêng. Lịch sử hợp lệ giữ ledger, thiếu mốc/thiếu phân công/hai biên bản chung một phân công đều rollback, giữ index cũ. Wrapper đầy đủ còn thiếu kiểm chứng. | `Legacy-main.log`, `Legacy-repeat.log`, `Invalid-main.log`, `final-h-*-assignment*.log`, `wrapper-module-only.log`, `demo-verify.log`, `r15-status.log` |
| I | PASS. SQL trực tiếp chặn trùng, FK sai, sai nhân viên/mã ca, thiếu liên kết và xóa/sửa khóa phân công đã gắn. Hai phân công hợp lệ tồn tại độc lập. Đường ghi cũ chốt `DANG_MO` theo đúng ID, chặn chốt lại. DB từ chối thu ngân trực thay không phân công và chấp nhận quản lý đang hoạt động. | `final-i.log`, `final-legacy-handover.log` |

- Hồi quy sau đổi schema qua Java 17 (111 đầu vào gồm source và test), F1/F2 20 ca trên G04 và 2 ca chỉ đọc trên TEST Round 2, Smoke 21/21, SHIFT-01/02, R2-SHIFT-001, tài chính Round 2 5/5, báo cáo bất đồng bộ, báo cáo theo giá/quy đổi, Spa/Hotel qua JVM và phục hồi thanh toán mô phỏng. F2 retry sau khi gỡ đúng một phân công tổng hợp còn sót va chạm fixture. Giữ assertion gốc. Sau thay đổi cuối của caller tra ngày chốt, đã biên dịch lại 111 đầu vào gồm 101 tệp production và kiểm lại D/I, ghi biên bản đang mở, trực thay và Smoke 21/21. Xem `final-build-all.log`, `final-smoke.log`, `run-status.log`, `f1f2-retry.log`, `original-f1-final.log`.
- Cùng catalog TEST, fixture, timeout và assertion, báo cáo 3.000 hóa đơn đạt trên bytecode trước/sau vá. Swing tải đầy đủ 856/902 ms và 978 ms ở lượt hồi quy. Các timeout trước đó ghi nhận `RESOURCE_SEMAPHORE`. Thử lọc cache theo dbid của kết nối TEST và dấu hiệu truy vấn báo cáo trả về 0 dòng. Chưa có execution plan của từng lượt để kết luận tương đương. Các dòng bán cũ thiếu phân bổ lô vẫn dùng tỷ lệ quy đổi hiện hành và có thể lệch lượng tại thời điểm bán. Xem `volume-before.log`, `volume-after.log`, `report-volume-final.log`.
- Fetch GitHub xác nhận `develop` ở `c585ad683afe4d53dcb1c760cd6943510da0320c` và `main` ở `f75529420bd2bd0a3b9b81aa09ce50c02dfbf372`. Các commit G01 và G03 vẫn là tổ tiên của HEAD `64ec9f871ea007bddf0b3455f41a659ecfa9c0e6`. Kiểm diff cộng dồn và `git diff --check origin/develop` đạt. Quét diff không thấy ứng viên credential, config JDBC, backup hoặc log. Hai script SQL thuộc ngoại lệ CR, 10 file còn lại thuộc G04.

| Phạm vi | File |
|---|---|
| Thay đổi trong lượt này | `src/dao/PhanCaDAO.java`, `src/dao/BangGiaoCaDAO.java`, `src/bus/GiaoCaBus.java`, `src/gui/BanGiaoCaPanel.java`, `docs/parallel-work/G04/CHECKPOINT.md`, `docs/parallel-work/G04/CHANGE_REQUESTS.md` |
| Ngoại lệ CR-G04-006 | `sql/HeThongQuanLyCuaHangThuCung.sql`, `sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql` |
| Đã có trong commit local G04 | `src/dao/BaoCaoThongKeDAO.java`, `src/bus/ThongKeBus.java`, `src/gui/BaoCaoThongKeDialog.java`, `test/e2e/F2AuthRbacSeqE2ETest.java` |

### Eclipse TEST

1. Import worktree G04 vào Eclipse, dùng JDK 17 và tạo cấu hình chạy Java Application riêng cho `run.Main`.
2. Trong SSMS dùng kết nối và catalog TEST riêng. Kiểm `SELECT DB_NAME()` ngay trên cửa sổ chạy SQL. Dùng script chính ở `SCHEMA_ONLY` và fixture TEST cho luồng giao ca. Wrapper cài nhanh tự chuyển catalog nên không dùng trên instance hiện tại.
3. Trong cấu hình chạy TEST, đặt VM argument `-Dpetshop.db.config="D:/HK1 - 2026/Application Development/PETSHOP_MIO_G04_TEST_2026-12-02/jdbc-G04.properties"`. Nếu dùng xác thực Windows, giữ đường dẫn thư viện native JDBC trong cấu hình chạy TEST. Dùng thư mục làm việc riêng cho các bản nháp POS/Spa/Hotel. Xác minh JDBC trả `QuanLyCuaHangThuCung_SchemaAudit_G04` trước khi ghi.
4. Kiểm một ca 19:30–02:00 trước/sau nửa đêm và hai phân công cùng nhân viên/cùng mã ca chốt một ngày. Kiểm theo `maPhanCong`, ngày làm việc và giờ chốt thực tế. Mở lại, sửa tiền kiểm đếm ở bản chờ duyệt, rồi duyệt từ phiên quản lý và xác nhận khóa sửa. Với mốc giả lập, dùng harness clock cố định của G04 trên TEST.

## Bàn giao source WIP

- Bản WIP ghép Java và hai script SQL của CR-G04-006 trong cùng commit. Giữ các bản sửa G04 về phân ca đồng thời, báo cáo theo phân bổ lô lịch sử, tải Swing ngoài EDT, chốt theo phân công, chốt qua nửa đêm, bảo toàn số liệu đã chốt và chặn duyệt trùng hoặc dữ liệu cũ.
- Bằng chứng TEST ở trên đến từ đợt kiểm trước. Phiên đóng gói source chỉ kiểm Git và tài liệu. Trạng thái nghiệm thu là **NOT_READY**. Source WIP chưa được duyệt để triển khai schema.
- Wrapper vẫn tự chọn catalog. Sự cố lần thử trước đã chuyển vào database đang sử dụng, với transaction giao ca kết thúc trước lỗi đổi trả 50122. Phạm vi tác động chưa đối soát. Bản wrapper đầy đủ chưa kiểm chứng trên TEST cách ly. CR-G04-001 đến CR-G04-006 tiếp tục mở.
- Công bố lên nhánh dùng chung cần lượt và ngoại lệ WIP từ điều phối. Chỉ dùng source này cho review và đồng bộ trong phạm vi điều phối đã thống nhất.

## Xác minh Git, wrapper và sự cố

- Fetch, `ls-remote` và GitHub API cùng trả `develop` ở `c585ad683afe4d53dcb1c760cd6943510da0320c`. WIP `2a804b4f896d4c704b8c20c020b0e717ab17e9a8` còn trong chuỗi bốn commit local tính từ `origin/develop`. Nhánh remote kiểm tra được chưa chứa WIP. Lịch sử Git giữ nguyên.
- Kiểm toán chỉ đọc xác nhận DDL giao ca và phân công đã commit. Cột theo dõi đăng nhập sai và FK lịch hẹn–hóa đơn cũng có thay đổi metadata trùng cửa sổ sự cố. Metadata bán–trả phù hợp với rollback transaction báo 50122. Không có ảnh chụp sát thời điểm trước sự cố để khẳng định số liệu lịch sử giữ nguyên. Có file backup ứng viên cũ, chưa xác minh khả năng phục hồi. Giữ xử lý sự cố ở người quản lý database. Báo cáo chi tiết và tổng đối soát ở ngoài repository.
- Hoàn thiện source vẫn **NOT_READY**. Phần guard chờ duyệt bổ sung trong CR-G04-001. Đã xác minh trên catalog TEST bằng probe chỉ đọc rằng `THROW` đơn lẻ không chặn batch `GO` sau khi client tiếp tục gửi lệnh, còn `SET NOEXEC ON` chặn SELECT đánh dấu. Khối migration giao ca và transaction chứa 50122 trong hai script trùng nhau sau chuẩn hóa xuống dòng. Cả hai script trong Git giữ nguyên.
- Máy hiện có một service SQL Server đang chạy, dùng chung instance với database đang sử dụng. Chưa có instance TEST cách ly hoặc môi trường tương đương đã chứng minh không thể ghi vào catalog thật. Wrapper đầy đủ chưa chạy trong lượt này. A–I và regression giữ bằng chứng lịch sử ở trên, chờ kiểm lại trên source/schema sau khi sửa guard. UC018 quy định Thu ngân kiểm đếm và Quản lý ký duyệt. Hợp đồng trực thay của UI hiện hành cần Coordinator xác nhận trước khi đóng CR-G04-006.

| Ca | Trạng thái cho wrapper đầy đủ |
|---|---|
| W01 Tạo mới | BLOCKED. Chờ guard được duyệt và instance TEST cách ly. |
| W02 Legacy | BLOCKED. Chờ instance cách ly để chạy đầy đủ và đối soát dữ liệu lịch sử. |
| W03 Chạy lại | BLOCKED. Phụ thuộc kết quả W02 trên cùng fixture TEST. |
| W04 Lịch sử mơ hồ | BLOCKED. Có bằng chứng transaction của script chính và log sự cố. Chưa kiểm đầy đủ fixture qua wrapper cách ly. |
| W05 Sai đích | RED đã ghi nhận từ sự cố. Probe `GO` có bằng chứng cơ chế. GREEN wrapper chưa chạy. |
| W06 So sánh | Đã so khớp tĩnh hai khối migration. So sánh kết quả thực thi cả hai script còn BLOCKED. |


Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
