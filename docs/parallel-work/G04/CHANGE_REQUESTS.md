# Change Request của G04

Trạng thái đi qua PROPOSED, ACCEPTED, IN_PROGRESS, IMPLEMENTED, VERIFIED hoặc kết thúc tại REJECTED/BLOCKED. Owner ghi trạng thái và bàn giao SHA, người yêu cầu chạy lại ca liên quan.

## Mẫu điền

- CR ID, ngày, nhóm yêu cầu và nhóm sở hữu.
- Mã audit/task, đường dẫn chính xác và phương thức.
- Nguyên nhân hoặc giả thuyết, cách tái hiện, bằng chứng đã ẩn dữ liệu nhạy cảm.
- Thay đổi đề xuất, hợp đồng input/output cũ và mới, phiên bản áp dụng.
- Phụ thuộc và ảnh hưởng đến caller, quyền, transaction/schema, dữ liệu lịch sử.
- Ca kiểm bắt buộc, người kiểm, kết quả, commit và trạng thái.
- Quyết định, blocker/chủ thể gỡ blocker và việc tiếp theo.

[Luật CR](../DEVELOPMENT_RULES.md#cr-và-bằng-chứng) · [Owner](../FILE_OWNERSHIP.md) · [Checkpoint](CHECKPOINT.md)

## CR-G04-001

- Ngày 2026-12-02. Nhóm yêu cầu G04. Owner `COORDINATOR_ONLY`. Trạng thái **PROPOSED**.
- Task G04-01, mã SQL-02. File cần cập nhật là [README.md](../../../README.md), mục cài đặt/chạy kiểm thử. Các script liên quan thuộc điều phối.
- Bằng chứng tại `39a0a8b`. README mô tả 34 bảng và đặt wrapper tự chọn tên database ở đường cài nhanh. Script chính và checkpoint nền yêu cầu 35 bảng. Script Smoke cũ gọi JVM mà thiếu tham số JDBC TEST tường minh.
- Đề xuất cập nhật số bảng và dẫn đường riêng cho TEST dùng script chính `SCHEMA_ONLY`, xác nhận `DB_NAME()` và cấu hình JDBC TEST riêng. Dẫn lệnh JVM của checkpoint nền cho Smoke/E2E. Hợp đồng Java/SQL giữ nguyên trong CR này.
- R15 trên catalog G04 đã xác nhận 35 bảng, hai bảng `PhanBoDoiTra`/`GiaoDichThanhToan`, PK 3/4/4 và rollback cho ba fixture mơ hồ. Khi README cập nhật, kiểm lại các lệnh đúng theo đường TEST đã kiểm chứng. [Checkpoint nền](../BASELINE_CHECKPOINT.md#môi-trường-test-và-giới-hạn)

### Bổ sung phạm vi CR-G04-001 — Bảo vệ đích của setup

- **PROPOSED.** Cần Coordinator phê duyệt phần header/preflight của `sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql` và nếu cần đồng bộ hợp đồng guard, phần preflight của `sql/HeThongQuanLyCuaHangThuCung.sql`. Ngoại lệ CR-G04-006 hiện chỉ gồm định danh, migration và seed giao ca.
- Wrapper tự chuyển context qua hai batch `USE`, rồi preflight lấy đích từ `DB_NAME()` để xác nhận lại catalog vừa chuyển. Tái hiện RED nằm trong log sự cố đã đối soát. Probe chỉ đọc trên SQL Server TEST cho thấy `THROW` đơn lẻ vẫn cho batch `GO` sau đi tiếp khi sqlcmd tiếp tục gửi batch. Cơ chế `RAISERROR` và `SET NOEXEC ON` đã chặn được batch SELECT giả lập. Probe này kiểm cơ chế, W05 cần kiểm trên wrapper đầy đủ.
- Đề xuất bỏ tự tạo và đổi catalog. Yêu cầu cấu hình đích tường minh, mặc định từ chối nếu thiếu, đối chiếu instance và catalog đang kết nối trước DDL/DML. Giữ kiểm tra chế độ và điều kiện DEMO fresh-only, reset trạng thái preflight trước khi kiểm, giữ cơ chế khóa batch qua `GO` tới khi kết thúc phần ghi. Chỉ mở lại thực thi ở phần kết thúc không ghi dữ liệu. Rà cả đường chạy SSMS tiếp tục gửi batch và `sqlcmd -b`.
- Phạm vi giữ nguyên nghiệp vụ migration/seed. Ca nghiệm thu W01–W06 trên SQL Server TEST cách ly, với tài khoản không thể truy cập ghi vào catalog đang sử dụng. W05 kiểm thêm sai đích trong danh sách tên được phép, thiếu xác nhận, xác nhận từ phiên cũ, database hệ thống và catalog độc lập cùng tên khi khác instance. Chụp metadata và dữ liệu catalog đối chứng trước/sau.

### PR #25 — Triển khai guard trong phạm vi admin yêu cầu

- **VERIFIED cho phần guard.** Phạm vi thay đổi là header, preflight và chốt trạng thái thực thi của hai script được nêu trong yêu cầu PR #25. README và SRS vẫn theo quyền sở hữu chung.
- Cả hai script yêu cầu người vận hành khai báo đúng instance và catalog, mặc định từ chối nếu thiếu. Đã bỏ tự tạo catalog và tự chuyển kết nối khỏi wrapper. Reset trạng thái phiên trước khi xác nhận. Lỗi preflight kích hoạt `NOEXEC` cho các batch sau. Transaction bán–trả giữ nguyên mã 50120–50122 và chặn các batch ghi còn lại nếu chưa commit giao dịch đó.
- `SCHEMA_ONLY` là mặc định. `DEMO_DATA` chỉ chạy với catalog Test/Dev đã xác nhận và rỗng dữ liệu nghiệp vụ. Cả hai script dùng BootstrapAdminAccount và không tự nhập tài khoản mặc định hoặc tự chuyển chế độ DEMO.
- Kiểm tĩnh qua, hai file SQL giống từng byte và transaction bán–trả trước `COMMIT` giữ nguyên. W01–W06 đã qua trên nguyên wrapper với login TEST giới hạn theo chấp thuận của Coordinator. Giữ CR mở cho phần README dùng chung.

## CR-G04-002

- G04-02, SEC-01. Owner `COORDINATOR_ONLY` và người quản lý bí mật. **PROPOSED**.
- F1-T1-02 của repo qua trên cấu hình tracked hiện hành. Các khóa cấu hình local dành cho JDBC, VietQR, VNPay và mail là file riêng. Chưa thể xác nhận thu hồi giá trị lịch sử từ source hiện tại.
- Người quản lý bí mật xác nhận trạng thái thu hồi bằng tên hệ thống và mốc thời gian đã ẩn giá trị. Điều phối kiểm tài khoản demo cố định trong wrapper và hướng dẫn, tách cấu hình thử khỏi triển khai. Không ghi literal vào CR. Kiểm lại F1/F2 trên TEST sau thay đổi.

## CR-G04-003

- G04-03, PEND-04. Owner `COORDINATOR_ONLY` với [UserSession.java](../../../src/utils/UserSession.java) và [MainDashboard.java](../../../src/gui/MainDashboard.java). **PROPOSED**.
- Bằng chứng `final-verification/role-final.log`. Mở phiên cho tài khoản tổng hợp `NVQL`. Kết nối SQL TEST khác đổi vai trò thành `NVTN`. Đọc lại nhân viên từ DB xác nhận `NVTN`. Phiên Swing đã mở vẫn trả quyền cập nhật nhân sự và phân ca toàn quyền.
- Cùng phiên cũ, `PhanCaBus.xepCaLamViec` ghi thành công một phân công và `GiaoCaBus.duyetGiaoCa` ghi `DA_DUYET` với mã quản lý đã bị hạ quyền. Cả hai thay đổi được đối chiếu bằng SQL. Khởi tạo phiên từ tài khoản vừa đọc chặn quyền menu và ném `SecurityException` khi thử duyệt. Fixture và bản ghi tổng hợp được dọn theo ID riêng.
- Đối chiếu lại cùng ca TEST trên baseline `39a0a8b` và bản đồng bộ `3f86450` cho kết quả giống nhau ở phân ca, quyền menu nhân sự và duyệt giao ca. Lỗi giữ quyền cũ đã tồn tại trên baseline và vẫn cần Coordinator xử lý. Log là `release-verification/{baseline,synced}/role-release.log`.
- Điều phối chốt thời điểm đổi quyền hoặc khóa tài khoản có hiệu lực. Đề xuất tải lại trạng thái và vai trò hiện hành trước thao tác nhạy cảm, từ chối khi không xác minh được, rồi làm mới menu hoặc yêu cầu đăng nhập lại nếu phiên mất hiệu lực. Với thao tác ghi tài chính, kiểm quyền trong cùng transaction khi phù hợp để tránh thay đổi quyền xen giữa lúc kiểm và lúc ghi.
- Nghiệm thu bằng hai phiên. Đổi `NVQL → NVTN` và khóa tài khoản khi phiên kia đang mở. Kiểm menu nhân sự/phân ca, phân ca lưu DB, duyệt két và các nhánh POS/Spa/Hotel dựa trên vai trò. Ca G04 đã tái hiện ghi phân ca và duyệt két. Phạm vi tác động tới các quyền còn lại cần owner kiểm. Giữ F2/R12 và quyền hợp lệ sau đăng nhập lại.

## CR-G04-004

- G04-04, PEND-08. Owner điều phối đặc tả và định dạng kết xuất. **PROPOSED**.
- UC020 mô tả Excel/PDF. Màn hình hiện có CSV mở bằng Excel và in qua hệ điều hành. Chờ xác nhận CSV và in PDF qua driver đã đủ phạm vi nộp hay cần tệp Excel/PDF trực tiếp.
- Giữ cột, bộ lọc kỳ, tiền hoàn, vốn theo lô, hoa hồng và encoding của CSV. Nếu cần định dạng mới, chốt hợp đồng và quyền file trước khi thực hiện. G01/G02/G03 kiểm nguồn tiền, tồn và dịch vụ tương ứng.

## CR-G04-005

- G04-05, UML-SCOPE. Owner điều phối tài liệu, xác nhận với giảng viên. **PROPOSED**.
- Cần tên/phiên bản tệp đã nộp và cách hiểu câu “Bỏ tất cả tiền trong clas diagram, trong csdl chitietXXX không có khóa chính, lấy khóa của bảng khác làm khóa.” Bảy SVG local có trường suy dẫn hoặc khóa cũ. Bảy bảng `ChiTiet*` trong SQL TEST đều có PK ghép, mỗi cột PK tham chiếu FK và không có IDENTITY.
- Chốt phạm vi trường diễn giải trên sơ đồ, giữ giá/snapshot lịch sử trong Java/SQL. Sau đó rà từng sơ đồ nộp so với metadata `g04-uml-keys.log`. G04 không đổi sơ đồ, Entity hoặc SQL.

## CR-G04-006

- G04-03 và G04-06. Owner `COORDINATOR_ONLY` cho schema SQL và hợp đồng dữ liệu dùng chung. **VERIFIED cho PR #25 · chờ admin merge**.
- Điều phối phê duyệt ngoại lệ sở hữu cho `sql/HeThongQuanLyCuaHangThuCung.sql` và `sql/SETUP_CHAY_NGAY_CTRL_A_F5.sql`, giới hạn ở định danh, migration và seed bàn giao ca. G04 giữ quyền với DAO, BUS và Swing của mình. Entity, test dùng chung và file nhóm khác tiếp tục theo quyền hiện hành.
- `BangPhanCong.maPhanCong` là PK, còn `BangGiaoCa` chưa lưu FK tới phân công. Unique index hiện dùng nhân viên, mã ca và ngày chốt tính từ giờ chốt thực tế. Ca D trên SQL Server TEST có hai phân công khác ngày làm việc, chốt lúc 00:30 và 23:30 ngày 01/01. SQL Server từ chối dòng thứ hai với lỗi 2601 ở `UQ_BangGiaoCa_NhanVien_Ngay_Ca`. Xem `targeted-overnight/schema-d-red.log`.
- Đề xuất thêm `maPhanCong` cho biên bản có phân công, FK tới `BangPhanCong` và unique theo mã phân công. Ngày chốt và giờ chốt thực tế tiếp tục dùng để đối soát, lịch sử và hiển thị. Điều phối chốt khóa riêng cho ca quản lý trực thay chưa có phân công và chính sách giữ bản ghi khi phân công bị hủy hoặc đổi sau khi đã chốt.
- Migration thực hiện từng bước. Thêm cột nullable, đối chiếu fixture lịch sử theo nhân viên, mã ca, lịch và thời gian. Backfill chỉ các liên kết 1–1 đã xác minh. Lập danh mục riêng cho thiếu mốc, không khớp, nhiều ứng viên hoặc nhiều biên bản cùng phân công. Đối soát ID, thời điểm, trạng thái và tiền trước/sau. Giữ các bản ghi mơ hồ để điều phối xử lý. Chỉ chuyển ràng buộc ngày chốt sang ràng buộc mới sau khi các đường ghi đã chuyển sang FK và có quy tắc cho biên bản chưa có phân công.
- Nghiệm thu SQL và Swing với chốt trước/sau nửa đêm, hai phiên trên hai ngày, hai phân công hợp lệ chốt cùng ngày, update đúng ID, dữ liệu lịch sử và retry sau timeout. Rà hợp đồng với POS và các client ghi biên bản cũ. G04 đã thêm khóa và đối chiếu trong đường chốt Swing hiện tại. Các đường ghi cũ hoặc SQL trực tiếp vẫn cần ràng buộc DB để bảo đảm tính duy nhất.
- Bản triển khai thêm FK ghép `(maPhanCong, maNhanVien, maCa, ngayLamViec)` và unique theo mã phân công và ô lịch. Các FK mặc định từ chối đổi định danh hoặc xóa phân công đã có biên bản. Ngoại lệ trực thay dành cho quản lý đang hoạt động, được ghi tường minh, kiểm ở DB và bảo vệ bằng khóa ô lịch. Migration rollback toàn bộ phần định danh khi có dòng thiếu căn cứ hoặc nhiều biên bản khớp một phân công. Dữ liệu lịch sử cần quyết định riêng của điều phối nếu không đủ căn cứ.
- G01/G02/G03 giữ nguyên công thức đối soát và trường ngày chốt thực tế. Client gửi giao ca cần dùng bản Java đồng bộ hoặc truyền định danh đúng khi ghi SQL. Không đổi logic hóa đơn, thanh toán, tồn kho, điểm, Spa hay Hotel.
- Ca D và ràng buộc I đã đạt trên TEST. Script chính qua migration mới/lặp, 24/24 biên bản lịch sử và 7/7 biên bản catalog G04 giữ đối soát, DEMO mới liên kết 24/24. Fixture thiếu mốc, thiếu phân công và hai biên bản cùng một phân công được từ chối, rollback và giữ index cũ. [Kết quả A–I](CHECKPOINT.md#cr-g04-006--bản-vá-schema-và-xác-minh-trên-test)
- Dừng phát hành. Wrapper hiện có tự chuyển sang catalog đang sử dụng dù lệnh gọi chỉ định TEST. Transaction migration bàn giao ca kết thúc trước khi migration đổi trả sau đó báo 50122. Log `cr006-schema/Legacy-wrapper.log` nằm ngoài Git. Điều phối và người quản lý database cần đối soát phạm vi tác động bằng quy trình riêng. Wrapper đầy đủ cần một SQL Server TEST cách ly để xác minh nguyên trạng. Giữ CR ở IN_PROGRESS.

- Bản Java và hai script SQL được đóng gói đồng bộ ở trạng thái WIP để review source. Giữ IN_PROGRESS cho đến khi điều phối đối soát sự cố và hoàn tất kiểm chứng wrapper trên SQL Server TEST cách ly.
- Rà UC018 của SRS. SRS nêu Thu ngân kiểm đếm và Quản lý ký duyệt. UI trên `origin/develop` đã cho điều kiện Quản lý trực tiếp thay Thu ngân và hộp thoại xác nhận khi thiếu phân công. Bản WIP giữ đường này và thêm điều kiện tài khoản quản lý đang hoạt động trong DB. Chờ Coordinator xác nhận hợp đồng trực thay và chứng cứ trực thực tế trong bối cảnh SRS chỉ mô tả hai vai trò chính. Bằng chứng TEST cũ chứng minh ràng buộc kỹ thuật, chưa xác nhận ngoại lệ nghiệp vụ.
- Kiểm toán sự cố chỉ đọc xác nhận DDL của giao ca, tài khoản và FK lịch hẹn–hóa đơn đã có hiệu lực. Transaction bán–trả dừng ở 50122. Dữ liệu trước sự cố chưa đủ để đối soát giá trị. Quyết định phục hồi thuộc người quản lý database. Báo cáo chi tiết nằm ngoài Git. Phạm vi sửa guard riêng ghi ở CR-G04-001.

### Quyết định UC018 cho PR #25

- **Đã xác nhận trong trao đổi nhiệm vụ ngày 03/12/2026.** Lê Anh Minh truyền quyết định dùng cho G04. Giữ quản lý trực tiếp thay thu ngân, người ký duyệt phải khác người kiểm đếm. UC018 của SRS mô tả thu ngân kiểm đếm và quản lý ký duyệt. Điều kiện trực thay giữ tương thích với hành vi baseline và được ghi riêng ở đây.
- Thu ngân chốt theo phân công của mình. Quản lý chưa được phân công chỉ tạo biên bản mang mã nhân viên của mình sau xác nhận trực thay tại quầy. Hủy xác nhận thì không ghi. Khóa theo ô lịch và cờ trực thay được giữ, cùng ngày làm việc và thời điểm chốt thực tế. Cơ sở dữ liệu kiểm tình trạng tài khoản quản lý khi tạo hoặc cập nhật biên bản trực thay còn mở.
- Phê duyệt yêu cầu biên bản đang chờ duyệt và người ký là một quản lý khác đang hoạt động. BUS từ chối tự duyệt với snapshot, DAO kiểm lại trên chính câu lệnh ghi, CHECK chặn trùng danh tính và trigger bảo vệ biên bản đã duyệt. Đường DAO cũ cập nhật ghi chú và duyệt trong một câu lệnh. Nếu dữ liệu lịch sử có biên bản tự duyệt, phần migration giao ca dừng để đối soát, giữ dữ liệu gốc.
- RED/GREEN Java offline đã xác minh BUS từ chối tự duyệt trước JDBC. SQL, Swing, hai JVM, timeout, lịch sử và hai vai trò thật trên TEST còn chờ chạy. CR-G04-006 giữ IN_PROGRESS đến khi W01–W06, UC018 và A–I trên bản cuối đạt.

### Nghiệm thu runtime PR #25

- W01–W06 và R15 chạy bằng login chỉ truy cập catalog TEST. Mẫu 50122 hợp lệ migrate được; mẫu thiếu căn cứ trả đúng lỗi và rollback transaction bán–trả. Fixture giao ca thiếu/mơ hồ giữ dữ liệu và index cũ. DEMO trên catalog TEST riêng gắn đúng 24/24 biên bản. [Bằng chứng runtime](CHECKPOINT.md#pr-25--kết-quả-nghiệm-thu-03122026)
- A–I và UC018 đã kiểm cả GUI, BUS, DAO và SQL. Quản lý trực thay có thể ghi đúng danh tính, hủy xác nhận không ghi. Hai quản lý khác nhau ký đúng người. Tự duyệt, tài khoản đã khóa, duyệt trùng và sửa sau duyệt bị từ chối. Phiên hết quyền duyệt giao ca bị chặn ở DB. CR-G04-003 rộng hơn giữ mở.
- Trạng thái CR-G04-006 là VERIFIED cho source PR #25. Giữ hồ sơ phục hồi database local tách riêng và giữ năm CR trước đó mở. PR vẫn cần admin chuyển base sang develop trước khi merge.
