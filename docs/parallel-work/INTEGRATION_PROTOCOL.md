# Tích hợp tuần tự vào develop

Bốn nhóm phát triển song song trên checkout local riêng và push trực tiếp theo lượt mà Technical Lead điều phối. Một người giữ lượt từ lúc kiểm SHA remote đến lúc xác minh push. Giao lượt theo task đã kiểm xong và thứ tự CR. Khởi tạo R15/DDL khi có thay đổi schema, sau đó owner logic, nhóm báo cáo và ca tích hợp A–G.

## Trước khi yêu cầu lượt

1. Kiểm `git status --short --branch`, `git diff`, `git diff --cached`, file untracked, rename và delete. So mỗi đường dẫn với WRITE_ALLOWLIST và trạng thái CR. Kiểm thông tin nhạy cảm.
2. Build Java 17, chạy test nghiệp vụ, regression và lưu đầu ra. Review chéo bởi nhóm chạm hợp đồng. G01/G02 review xuất/giữ/tồn, G01/G03 review giao dịch dịch vụ, G04 review tiền/ca và điều phối review schema và an toàn.
3. Cập nhật checkpoint. Stage theo đường dẫn, chạy `git diff --cached --check`, review từng file staged, rồi commit local. Loại commit và file cá nhân khỏi đợt phát hành.

## Trong lượt push

1. Chạy `git fetch --no-tags origin`, `git log --left-right --oneline origin/develop...HEAD` và `git status`. Kiểm cả remote URL, SHA và commit đã xuất bản. Khi `origin/develop` đã là tổ tiên của HEAD, tiếp tục kiểm diff. Khi local có công việc chưa công bố và remote tiến lên, chỉ tích hợp chuỗi commit đã review, từ một working tree sạch. Dùng `git rebase origin/develop` cho chuỗi commit chưa công bố thuộc chính nhóm nếu đã thống nhất. Có thể dùng checkout local mới từ remote và cherry-pick đúng commit đã review khi cần bảo toàn checkout gốc. Lưu SHA cũ để đối chiếu. Chỉ dùng `git merge --ff-only origin/develop` khi checkout thuần túy ở phía sau và không có commit riêng.
2. Nếu gặp conflict, thay đổi hợp đồng chung, commit ngoài phạm vi hoặc lịch sử đã công bố phân kỳ, dừng push và lưu các SHA/file/owner. Trong lần rebase đang dở, dùng `git rebase --abort` nếu cần trở lại checkout gốc. Owner các file cùng review cách giải. Không dùng lựa chọn tự động ours/theirs. Không dùng reset --hard, clean, stash để giấu dữ liệu hoặc force push.
3. **Sau đồng bộ**, xác nhận build Java 17 và chạy lại regression trên bản kết quả. Rà `git diff --check origin/develop..HEAD`, `git diff --name-status origin/develop..HEAD` và diff nội dung. So ownership và CR tại SHA mới. Chỉ tiếp tục khi test qua và trạng thái Git sạch hoặc phần local giữ lại đã được xác minh không thuộc diff push.
4. Fetch lại và kiểm `git merge-base --is-ancestor origin/develop HEAD`. Nếu remote đổi từ mốc đã test, quay lại bước 1. Push thường bằng `git push origin HEAD:refs/heads/develop`. Nếu remote từ chối vì tiến thêm, đồng bộ và kiểm lại. Nếu bảo vệ nhánh từ chối, ghi blocker và phối hợp điều phối theo chính sách repo. Không vô hiệu hóa bảo vệ.
5. Chạy `git ls-remote origin refs/heads/develop`, fetch và kiểm remote có commit đã push. Đối chiếu `git show --name-status <SHA>` trên commit đã fetch. Nếu doc đã cập nhật thêm khi làm việc, bàn giao SHA cho nhóm tiếp theo. Cả quy trình chỉ dùng ref develop làm đích ghi.

## Tích hợp và cổng dữ liệu

Sau mỗi lượt, chạy các dòng ma trận có các nhóm hoặc hợp đồng bị chạm. Khi gom đủ các nhóm, chạy toàn bộ [ma trận R01–R15](REGRESSION_MATRIX.md) và các suite baseline đã PASS. Kiểm trên catalog tích hợp TEST do điều phối dành riêng. Đối soát bán → xuất → trả → điểm → doanh thu → ca bằng cùng ID fixture. Schema chỉ được phát hành khi setup mới và migration lịch sử qua, cả hai script tương thích và constraint còn tin cậy. Chuỗi pass ở từng clone riêng không thay thế suite tích hợp.

Đợt phát hành checkpoint Round 2 chỉ cho phép fast-forward đã kiểm từ HEAD hiện hành. Nếu lịch sử đã phân kỳ, giữ bản sửa local để điều phối, không tự rebase bản phát hành.
