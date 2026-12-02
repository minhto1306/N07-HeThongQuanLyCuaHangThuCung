# Checkpoint G04

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Lê Anh Minh |
| Group ID | G04 |
| Nhánh/checkout | Remote `develop`. Chưa khởi tạo checkout local của nhóm. |
| Baseline | Source `e10c52e5e420f81d75ed0a47373c6f78308b425c`; SHA phát hành gồm tài liệu lấy từ [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| HEAD của nhóm | Chưa có, điền sau checkout. |
| Đã giao | G04-01, G04-02, G04-03, G04-04, G04-05, G04-06 |
| Đang làm / đã xong | Chưa có / chưa có. |
| BLOCKED | Chưa đánh dấu task. Ghi điều kiện SRS, môi trường hoặc CR khi điều tra. |
| Chưa xác minh | SQL-02, PEND-10; SEC-01; PEND-04; PEND-08; UML-SCOPE; PEND-09. Xem tiêu chí và tình trạng audit ở TASKS. |
| File được sửa | Hàng Owner G04 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Chưa có. |
| Test đã chạy / kết quả | Nhóm chưa chạy. Bằng chứng chung ở [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| CR gửi / nhận | Chưa có. |
| Phụ thuộc | G04-01: Coordinator giữ SQL/README, G01 và G02 đối soát; G04-02: Coordinator và người quản lý bí mật; G04-03: G03 xác nhận ca KTV, Coordinator giữ UserSession; G04-04: G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung; G04-05: Điều phối và giảng viên; G04-06: G01 hành vi POS, Coordinator giữ DBConnection. |
| Việc tiếp theo | Lấy SHA phát hành, dựng TEST riêng, mở G04-01 và ghi kế hoạch RED hoặc xác minh phù hợp. |
| Push / nghiệm thu | Chưa push. Chưa nghiệm thu phần việc G04. |
| Cập nhật | 2026-12-02 19:50 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G04-01 | TODO | NOT_RUN | — |
| G04-02 | TODO | NOT_RUN | — |
| G04-03 | TODO | NOT_RUN | — |
| G04-04 | TODO | NOT_RUN | — |
| G04-05 | TODO | NOT_RUN | — |
| G04-06 | TODO | NOT_RUN | — |

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
