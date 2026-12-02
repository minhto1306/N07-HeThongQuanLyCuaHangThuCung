# Checkpoint G01

| Trường | Giá trị khởi tạo |
|---|---|
| Owner | Minh Tồ |
| Group ID | G01 |
| Nhánh/checkout | `feature/pos-ban-hang-doi-tra` (tách từ `develop` tại `39a0a8b`). |
| Baseline | Source `e10c52e5e420f81d75ed0a47373c6f78308b425c`; SHA phát hành gồm tài liệu `39a0a8b` ([checkpoint nền](../BASELINE_CHECKPOINT.md)). |
| HEAD của nhóm | `39a0a8b` (chưa tạo commit mới — chưa phát hiện lỗi cần vá trong `src/`). |
| Đã giao | G01-01, G01-02, G01-03, G01-04 |
| Đang làm / đã xong | Đang làm: G01-04 (phần liên nhóm). Đã xong: G01-02 (chốt phạm vi PAY-01); đã kiểm chứng phần G01 cho G01-01 (6/6 PASS) và G01-04 (6/6 PASS). |
| BLOCKED | Đã chốt phạm vi G01-02 (`PAY-01`): chỉ dùng VietQR theo SRS UC016, không tích hợp thêm VNPay vào POS (`BanHangPOSPanel` không gọi `VNPayDialog`). Còn G01-03 (`PEND-03`): `NOT_VERIFIABLE` do chưa có máy in K80 vật lý và SMTP TEST. |
| Chưa xác minh | Thủ công màn hình Swing + đối soát mất tệp tạm `pos_don_tam.dat` (`PAY-LOCAL`); diễn tập liên nhóm 4 vai trò (`G01-04`); phần cứng K80/SMTP (`G01-03`). |
| File được sửa | Hàng Owner G01 tại [FILE_OWNERSHIP.md](../FILE_OWNERSHIP.md). |
| File đổi, commit của nhóm | Chỉ cập nhật `docs/parallel-work/G01/CHECKPOINT.md` (chưa sửa file Java nào vì test đều GREEN). |
| Test đã chạy / kết quả | `javac --release 17` 111/111 PASS; `F1,F2` 20/20 PASS; `R3StockReturnCheck` 5/5 PASS; `G01Pay02Check` (2 JVM VietQR) 6/6 PASS; `G01PosReturnCheck` (POS/Trả nhiều lần/Hàng lỗi/Quá lượng/EXC05) 6/6 PASS trên `QuanLyCuaHangThuCung_Test`. |
| CR gửi / nhận | Chưa có. |
| Phụ thuộc | G01-01: G02 cho tồn, G04 cho đối soát và môi trường; G01-02: Điều phối/SRS; G01-03: Quản lý môi trường; G01-04: G02, G03, G04 sau khi có các mốc dữ liệu kiểm. |
| Việc tiếp theo | Chờ người dùng duyệt commit/push checkpoint lên `develop`, sau đó phối hợp G02/G03/G04 diễn tập toàn ngày `G01-04` và test tay `PAY-LOCAL`. |
| Push / nghiệm thu | Chưa push. Sẵn sàng để người dùng duyệt trước khi push. |
| Cập nhật | 2026-12-02 20:50 +07:00 |

| Task | Tiến độ | Kết quả ca | Bằng chứng / SHA |
|---|---|---|---|
| G01-01 | GREEN_VERIFIED (phần JDBC/2-JVM) | 6/6 PASS (`G01Pay02Check`) | `39a0a8b` + `QuanLyCuaHangThuCung_Test` |
| G01-02 | DONE | OUT_OF_SCOPE (VietQR only) | Chốt phạm vi UC016: giữ VietQR, không thêm VNPay |
| G01-03 | NOT_VERIFIABLE | NOT_RUN | Chờ máy in K80 & SMTP TEST |
| G01-04 | IN_PROGRESS | 6/6 PASS (`G01PosReturnCheck`, phần G01) | Còn phần diễn tập liên nhóm 4 vai trò |

Mỗi lần dừng việc, ghi HEAD, file đã đổi, ca đã chạy, mã lỗi còn mở, CR, việc tiếp theo và SHA đã xuất bản. [TASKS](TASKS.md) · [CR](CHANGE_REQUESTS.md) · [Git](../INTEGRATION_PROTOCOL.md)
