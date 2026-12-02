# Phân công bốn nhóm PetShop MIO

| Nhóm | Đầu mối theo phân công hiện có | Phân hệ | Task / SP | Checkpoint |
|---|---|---|---:|---|
| G01 | Minh Tồ | Bán hàng, đổi trả và thanh toán | [4 / 18](G01/TASKS.md) | [G01](G01/CHECKPOINT.md) |
| G02 | TĐạt | Sản phẩm, kho và nhập hàng | [4 / 19](G02/TASKS.md) | [G02](G02/CHECKPOINT.md) |
| G03 | Hồng Ngọc | Khách hàng, thú cưng và dịch vụ | [4 / 18](G03/TASKS.md) | [G03](G03/CHECKPOINT.md) |
| G04 | Lê Anh Minh | Nhân sự, báo cáo và hệ thống | [6 / 21](G04/TASKS.md) | [G04](G04/CHECKPOINT.md) |

Bốn nhóm bắt đầu cùng SHA phát hành trên `develop`. Mỗi nhóm dùng clone hoặc worktree local riêng. Sửa song song, push tuần tự vào `develop` sau khi đã review, đồng bộ và chạy lại test. G01 giữ file POS/transaction, G02 chủ trì nghiệp vụ giữ tồn và gửi CR sang G01. G03 giữ CRM/dịch vụ, G04 giữ ca và báo cáo. Điều phối quản lý SQL, entity, tiện ích chung và tiêu chuẩn tích hợp. [Mốc nền](BASELINE_CHECKPOINT.md) · [Danh sách mã](MASTER_BACKLOG.md) · [Quyền file](FILE_OWNERSHIP.md) · [Luật](DEVELOPMENT_RULES.md) · [Tích hợp](INTEGRATION_PROTOCOL.md) · [Hồi quy](REGRESSION_MATRIX.md)

## Prompt kích hoạt

Đưa prompt cùng SHA phát hành được xác minh cho từng thành viên. Khi đổi phiên, dùng cùng Group ID và checkpoint.

### G01

> Tôi được giao nhóm G01, Bán hàng, đổi trả và thanh toán của PetShop MIO. Đọc AGENTS.md, docs/parallel-work/README.md, BASELINE_CHECKPOINT.md, FILE_OWNERSHIP.md, DEVELOPMENT_RULES.md, INTEGRATION_PROTOCOL.md, REGRESSION_MATRIX.md và docs/parallel-work/G01/TASKS.md, CHECKPOINT.md, CHANGE_REQUESTS.md. Xác nhận Group ID và SHA phát hành trên origin/develop, dùng checkout local riêng. Chỉ sửa các task và file trong WRITE_ALLOWLIST G01. Dùng đủ 5 skill, ghi RED/GREEN và gửi CR cho việc ngoài quyền. Cập nhật checkpoint, kiểm thử, tự kiểm diff và nhận lượt push. Fetch, tích hợp an toàn commit local chưa công bố, chạy lại regression rồi push bình thường lên develop và xác minh SHA. Tuyệt đối tránh main và force push.

### G02

> Tôi được giao nhóm G02, Sản phẩm, kho và nhập hàng của PetShop MIO. Đọc AGENTS.md, docs/parallel-work/README.md, BASELINE_CHECKPOINT.md, FILE_OWNERSHIP.md, DEVELOPMENT_RULES.md, INTEGRATION_PROTOCOL.md, REGRESSION_MATRIX.md và docs/parallel-work/G02/TASKS.md, CHECKPOINT.md, CHANGE_REQUESTS.md. Xác nhận Group ID và SHA phát hành trên origin/develop, dùng checkout local riêng. Chỉ sửa các task và file trong WRITE_ALLOWLIST G02. Dùng đủ 5 skill, ghi RED/GREEN và gửi CR cho việc ngoài quyền. Cập nhật checkpoint, kiểm thử, tự kiểm diff và nhận lượt push. Fetch, tích hợp an toàn commit local chưa công bố, chạy lại regression rồi push bình thường lên develop và xác minh SHA. Tuyệt đối tránh main và force push.

### G03

> Tôi được giao nhóm G03, Khách hàng, thú cưng và dịch vụ của PetShop MIO. Đọc AGENTS.md, docs/parallel-work/README.md, BASELINE_CHECKPOINT.md, FILE_OWNERSHIP.md, DEVELOPMENT_RULES.md, INTEGRATION_PROTOCOL.md, REGRESSION_MATRIX.md và docs/parallel-work/G03/TASKS.md, CHECKPOINT.md, CHANGE_REQUESTS.md. Xác nhận Group ID và SHA phát hành trên origin/develop, dùng checkout local riêng. Chỉ sửa các task và file trong WRITE_ALLOWLIST G03. Dùng đủ 5 skill, ghi RED/GREEN và gửi CR cho việc ngoài quyền. Cập nhật checkpoint, kiểm thử, tự kiểm diff và nhận lượt push. Fetch, tích hợp an toàn commit local chưa công bố, chạy lại regression rồi push bình thường lên develop và xác minh SHA. Tuyệt đối tránh main và force push.

### G04

> Tôi được giao nhóm G04, Nhân sự, báo cáo và hệ thống của PetShop MIO. Đọc AGENTS.md, docs/parallel-work/README.md, BASELINE_CHECKPOINT.md, FILE_OWNERSHIP.md, DEVELOPMENT_RULES.md, INTEGRATION_PROTOCOL.md, REGRESSION_MATRIX.md và docs/parallel-work/G04/TASKS.md, CHECKPOINT.md, CHANGE_REQUESTS.md. Xác nhận Group ID và SHA phát hành trên origin/develop, dùng checkout local riêng. Chỉ sửa các task và file trong WRITE_ALLOWLIST G04. Dùng đủ 5 skill, ghi RED/GREEN và gửi CR cho việc ngoài quyền. Cập nhật checkpoint, kiểm thử, tự kiểm diff và nhận lượt push. Fetch, tích hợp an toàn commit local chưa công bố, chạy lại regression rồi push bình thường lên develop và xác minh SHA. Tuyệt đối tránh main và force push.
