# Checkpoint G01

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Minh Tồ |
| Group ID | G01 |
| Nhánh/checkout | Remote `develop`. Chưa khởi tạo checkout local của nhóm. |
| Baseline | Source `e10c52e5e420f81d75ed0a47373c6f78308b425c`; SHA phát hành gồm tài liệu lấy từ [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| HEAD của nhóm | Chưa có, điền sau checkout. |
| Đã giao | G01-01, G01-02, G01-03, G01-04 |
| Đang làm / đã xong | Chưa có / chưa có. |
| BLOCKED | Chưa đánh dấu task. Ghi điều kiện SRS, môi trường hoặc CR khi điều tra. |
| Chưa xác minh | PAY-02, PEND-02, PAY-LOCAL; PAY-01; PEND-03; PEND-01, PEND-12. Xem tiêu chí và tình trạng audit ở TASKS. |
| File được sửa | Hàng Owner G01 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Chưa có. |
| Test đã chạy / kết quả | Nhóm chưa chạy. Bằng chứng chung ở [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| CR gửi / nhận | Chưa có. |
| Phụ thuộc | G01-01: G02 cho tồn, G04 cho đối soát và môi trường; G01-02: Điều phối/SRS; G01-03: Quản lý môi trường; G01-04: G02, G03, G04 sau khi có các mốc dữ liệu kiểm. |
| Việc tiếp theo | Lấy SHA phát hành, dựng TEST riêng, mở G01-01 và ghi kế hoạch RED hoặc xác minh phù hợp. |
| Push / nghiệm thu | Chưa push. Chưa nghiệm thu phần việc G01. |
| Cập nhật | 2026-12-02 19:50 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G01-01 | TODO | NOT_RUN | — |
| G01-02 | TODO | NOT_RUN | — |
| G01-03 | TODO | NOT_RUN | — |
| G01-04 | TODO | NOT_RUN | — |

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
