# Quy tắc phát triển trên develop

## Khởi tạo và quyền sửa

1. Xác nhận Group ID, SHA phát hành và Git status. Mỗi nhóm dùng một clone hoặc worktree local riêng, một checkout tại cùng thời điểm. Với worktree chung repository, mỗi checkout dùng nhánh local riêng hoặc detached HEAD để Git không khóa cùng nhánh local. Tên nhánh local do nhóm chọn. Remote chung duy nhất để phát hành là `refs/heads/develop`.
2. Đọc AGENTS, bản đồ/checkpoint code, backlog, quyền từng file và checkpoint nhóm. Thiếu Group ID thì đọc và thu thập bằng chứng.
3. Quyền ghi lấy theo từng đường dẫn trong [FILE_OWNERSHIP.md](FILE_OWNERSHIP.md). File chưa đăng ký là READ_ONLY. Đổi tên, xóa và tạo đường dẫn mới đều cần CR và owner được đăng ký. Kiểm cả test, Markdown, tài nguyên và config. Các file dùng chung do điều phối giữ. Group G04 phối hợp schema nhưng quyền ghi SQL thuộc COORDINATOR_ONLY.
4. Giữ UTF-8, kiến trúc GUI → BUS → DAO, kết nối qua `DBConnection`, JDBC tham số và try-with-resources. Giữ hợp đồng công khai, định danh, trạng thái, khóa, ảnh chụp và transaction. Không formatter toàn repo hoặc làm yếu constraint.

## Chu trình sửa lỗi từ phiên sau

- **systematic-debugging.** Đọc log và mã lỗi, dựng fixture TEST tái hiện. Truy từ Swing qua BUS, DAO, transaction/SQL, so ledger trước/sau và ghi giả thuyết. Chốt nguyên nhân ở điểm thấp nhất có bằng chứng.
- **spec-driven-development.** Đối chiếu SRS và phạm vi nộp. Viết mục tiêu, hợp đồng, câu lệnh, giới hạn và tiêu chí kiểm. Khi đặc tả mơ hồ hoặc thay liên nhóm, ghi delta spec và xin xác nhận trước khi thực hiện. Mục chỉ thiếu test khởi đầu bằng điều tra.
- **test-driven-development.** Viết ca tái hiện trước mã nghiệp vụ. Chạy RED đúng lý do, GREEN bằng sửa nhỏ nhất, REFACTOR trong quyền owner khi cần, rồi chạy regression. Giữ số tiền, số dòng, PK và expected độc lập. Chỉ đổi fixture/harness khi giải thích sai khác và review riêng. Kiểm đủ bộ liên quan trước khi kết luận.
- **code-review-and-quality.** So diff với điều kiện test, caller và phân quyền. Rà lỗi biên, rollback, tranh chấp, kiến trúc, khả năng đọc, thông tin nhạy cảm và hiệu năng.
- **verification-before-completion.** Chạy mới Java 17, ca tái hiện và ma trận hồi quy trên TEST. Đọc exit code và assertion. Lưu bằng chứng. Nếu có cập nhật từ develop, chạy lại sau đồng bộ. Chỉ dùng VERIFIED_FIXED khi ca tái hiện và hồi quy có bằng chứng phù hợp.

Đọc các `SKILL.md` cài local trong `.agents/skills` hoặc vị trí đã cấu hình cho agent. Checkout develop hiện không chứa bộ skill. Nếu máy thiếu, lấy bộ skill nhóm dùng từ người điều phối trước phiên sửa. Đợt phát hành tài liệu này dùng 5 skill để đối chiếu và kiểm chứng, với phạm vi chỉ đọc source.

## Kho dữ liệu thử nghiệm

Cô lập cấu hình JDBC, Windows Working directory, fixture, account, log và đơn tạm. Xem [cách chọn catalog](BASELINE_CHECKPOINT.md#môi-trường-test-và-giới-hạn). Kiểm đích bằng JDBC ngay trước khi ghi, thử quyền và giới hạn fixture. Tên chứa TEST chỉ là dấu hiệu nhận diện. Việc reset chỉ tới catalog TEST riêng được cấp. Không sửa SQL trực tiếp để vượt guard.

Chỉ điều phối chỉnh schema sau CR và sau khi kiểm nâng cấp trên bản sao lịch sử riêng. Bảo vệ PK/FK/unique/check, snapshot tài chính, tiếp nhận nhiều lô, `PhanBoDoiTra` và `GiaoDichThanhToan`. Góp ý giảng viên được lưu nguyên văn:

> Bỏ tất cả tiền trong clas diagram, trong csdl chitietXXX không có khóa chính, lấy khóa của bảng khác làm khóa.

Metadata hiện có PK ghép từ FK. Trường tính toán trên sơ đồ và trường tiền lưu lịch sử cần được xem riêng. Phạm vi chỉnh sơ đồ cần xác nhận trước G04-05.

## CR và bằng chứng

Ghi CR trong `CHANGE_REQUESTS.md` của nhóm yêu cầu rồi báo cho owner qua kênh nhóm. Owner nhận hoặc đặt BLOCKED, thống nhất chữ ký, dữ liệu, permission và ca kiểm. Nhóm yêu cầu tiếp tục việc độc lập. Sau khi owner kiểm chứng, ghi commit và phiên bản hợp đồng để nhóm phụ thuộc chạy lại. Chuyển quyền chỉ do điều phối cập nhật.

Kiểm tên file và toàn bộ diff trước commit. Loại credential, token, config local, sao kê, DB backup, giỏ tạm, dữ liệu khách thật, cache và build. Log chia sẻ dùng ID giả và ẩn giá trị nhạy cảm. Các loại test phân biệt SQL TEST, Swing, sandbox, hardware và NOT_RUN.

## Git và checkpoint

Chỉ đưa commit đủ điều kiện lên `develop` theo [quy trình đồng bộ và push lần lượt](INTEGRATION_PROTOCOL.md). Cập nhật checkpoint trước commit, khi chuyển phiên và sau khi xác minh push. Ghi SHA thực tế trong phiên sau hoặc giao tiếp bàn giao, tránh đưa hash của chính commit chứa nó vào file. Dùng TODO → INVESTIGATING → RED_CONFIRMED → IN_PROGRESS → GREEN_VERIFIED → REVIEWED → DONE; BLOCKED ghi rõ điều kiện. Task chỉ kiểm thử có thể chuyển từ INVESTIGATING sang GREEN_VERIFIED sau khi có bằng chứng, giữ link báo cáo.
