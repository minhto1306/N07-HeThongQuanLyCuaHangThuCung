# Checkpoint G02

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | TĐạt |
| Group ID | G02 |
| Nhánh/checkout | Remote `develop`. Chưa khởi tạo checkout local của nhóm. |
| Baseline | Source `e10c52e5e420f81d75ed0a47373c6f78308b425c`; SHA phát hành gồm tài liệu lấy từ [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| HEAD của nhóm | Chưa có, điền sau checkout. |
| Đã giao | G02-01, G02-02, G02-03, G02-04 |
| Đang làm / đã xong | Chưa có / chưa có. |
| BLOCKED | Chưa đánh dấu task. Ghi điều kiện SRS, môi trường hoặc CR khi điều tra. |
| Chưa xác minh | SPC-01, PEND-05; SPC-02; PEND-11; SQL-LINKS. Xem tiêu chí và tình trạng audit ở TASKS. |
| File được sửa | Hàng Owner G02 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Chưa có. |
| Test đã chạy / kết quả | Nhóm chưa chạy. Bằng chứng chung ở [checkpoint nền](../BASELINE_CHECKPOINT.md). |
| CR gửi / nhận | Chưa có. |
| Phụ thuộc | G02-01: G01 sửa POS/HoaDonDAO, G03 chứng từ dịch vụ, Coordinator giữ SQL; G02-02: Điều phối phạm vi và SQL, G04 báo cáo; G02-03: G01 giữ thao tác quét ở POS; G02-04: G01 phân bổ xuất/trả và Coordinator làm DDL nếu được duyệt. |
| Việc tiếp theo | Lấy SHA phát hành, dựng TEST riêng, mở G02-01 và ghi kế hoạch RED hoặc xác minh phù hợp. |
| Push / nghiệm thu | Chưa push. Chưa nghiệm thu phần việc G02. |
| Cập nhật | 2026-12-02 19:50 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G02-01 | TODO | NOT_RUN | — |
| G02-02 | TODO | NOT_RUN | — |
| G02-03 | TODO | NOT_RUN | — |
| G02-04 | TODO | NOT_RUN | — |

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
