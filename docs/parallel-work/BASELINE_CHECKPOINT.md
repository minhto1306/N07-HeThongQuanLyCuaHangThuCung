# Checkpoint nền Round 2

- Commit source `e10c52e5e420f81d75ed0a47373c6f78308b425c`. Mốc trước bản sửa và mốc `origin/develop` trước phát hành là `b85bedbc71e41a70a20bb3b2415f7a69a04dfb4d`.
- Nghiệm thu nghiệp vụ ở mức **READY_FOR_MANUAL_RETEST** trên SQL Server TEST. Phát hành bộ phân công là bước riêng.
- Commit có tài liệu này là mốc chung cho bốn nhóm. Technical Lead xác minh SHA đó từ `git ls-remote origin refs/heads/develop` và gửi cho cả nhóm. Tại clone sạch, fetch rồi xác nhận SHA đã nhận trước khi mở công việc. Nếu `develop` đã tiến lên, kiểm SHA phát hành vẫn là tổ tiên, ghi cả SHA phát hành và SHA thật đã checkout. Điều phối chọn một mốc xuất phát chung cho nhóm bắt đầu đợt này.

## Bằng chứng

| Nguồn | Kết quả kiểm tra và phạm vi |
|---|---|
| `FINAL_ROUND2_FIX_AND_REGRESSION_REPORT.md` | 25 lượt gọi suite có exit cuối 0. Business 26/26, Cross 8/8, F1/F2 20/20, R3 5/5, Smoke 21/21, D01–D12 12/12, concurrency 5/5, QR 12/12, in/SMTP loopback 4/4. |
| `MANUAL_RETEST_GUIDE_AFTER_FIX.md` | Hướng dẫn Eclipse riêng và ca POS, RET, Spa, Hotel, giao ca, thanh toán phục hồi. |
| `completion/final-verification/latest-exits.log` và log theo suite | D13A/B, Spa qua JVM, hết hạn Hotel, D14, D15, D16, hàng lỗi Swing, thu 21.000, PAY-02 trong hai JVM. |
| `completion/completion-regression-recheck.log` | Trả 8 đơn vị qua 6+2, một phiếu thắng khi đồng thời. Đổi hàng nối 2 hóa đơn, xuất 2/hoàn 1, thu hồi một điểm, doanh thu và ca cùng 221.000. EXC05 ở Cross ghi hoàn 99.000. |
| `completion/harness-oracle-review.diff`, `completion/harness-oracle-strengthened.diff` | Ca tổng tiền dùng SUM, giữ kỳ vọng 130.000; kiểm đúng ngoại lệ, trạng thái và fixture. Bổ sung điều kiện PASS01, SPA03 và PASS03. Log thô 19 PASS / 4 FAIL / 3 ERROR là mốc cũ. |
| `completion/ledger-before.log`, `ledger-after.log`, `legacy-keys-recheck.log` | Hai hóa đơn lịch sử, một phiếu trả, 10 dòng đối chiếu khớp. PK dòng bán/xuất/trả 3/4/4 và 0 FK vô hiệu/chưa tin cậy. |
| `ROUND2_REGRESSION_REPORT.md`, `ROUND2_FUNCTIONAL_TEST_REPORT.md`, `ROUND2_CLASS_DIAGRAM_DATABASE_AUDIT.md`, `ROUND2_SOURCE_CODE_REVIEW.md`, `BAO_CAO_LOI_TONG_HOP_PETSHOP_MIO_ROUND2.md` | 41 mã, ca PEND, rà soát mã và schema cũ. Đã đối chiếu với kết quả sau sửa trong master backlog. |
| `BAO_CAO_LOI_TONG_HOP_PETSHOP_MIO_FINAL.md`, `requirements-srs.txt` | Phạm vi mã vòng 1 và trích SRS UC001–UC020. |

Báo cáo và log gốc nằm trong hồ sơ audit của nhóm ngoài Git. Xin bản đã làm sạch từ điều phối khi cần đối chiếu ca cụ thể. Catalog nghiệm thu chỉ có fixture. Terminal đợt phát hành biên dịch mới 111 đầu vào Java, gồm 101 source, 9 test repo và SmokeTest, với `javac --release 17 -encoding UTF-8`. Không sửa test repo. Kiểm SHA-256 112 file Java dưới src/test và SQL ở đầu/cuối đợt phát hành. Wrapper trong commit giữ nguyên chú thích cũ trên GitHub, còn diff local một dòng do bỏ qua hunk lặp thông tin đăng nhập demo. DDL và logic của hai bản wrapper khớp.

## Môi trường TEST và giới hạn

1. Dùng Java 17, Eclipse, JDBC hiện có và SQL Server 2022. Clone/worktree và Working directory độc lập cho từng nhóm. Ở Eclipse, đặt cấu hình `run.Main` với VM argument `-Dpetshop.db.config="đường-dẫn-tuyệt-đối\jdbc.properties"`. Điền `db.host`, `db.port`, `db.name`, `db.user`, `db.password` trong file riêng ngoài Git.
2. Trước ghi, xác nhận instance, catalog và tài khoản TEST đã được điều phối cấp. Kiểm tra `SELECT DB_NAME()` từ chính kết nối test. Một phiên SQL Server TEST riêng cho mỗi nhóm có thể dùng cùng tên `QuanLyCuaHangThuCung_Test` mà vẫn cô lập. Nếu dùng chung instance, đặt tên riêng `QuanLyCuaHangThuCung_SchemaAudit_G01` đến `_G04`. Script chính hiện cho phép tiền tố này trong `SCHEMA_ONLY`. `DEMO_DATA` và E2E gốc có allowlist hữu hạn, dùng instance độc lập đúng tên hoặc fixture kiểm riêng đã được điều phối soát đích. Đừng nới guard để dùng tên tùy ý.
3. Chạy [script chính](../../sql/HeThongQuanLyCuaHangThuCung.sql) với SSMS trỏ đúng catalog TEST và `SCHEMA_ONLY`. Wrapper nhanh tự chọn đích mặc định. Kiểm tra 35 bảng, `PhanBoDoiTra`, `GiaoDichThanhToan`, ba PK có `maQuyDoi` và thứ tự khóa 3/4/4. Tệp lưu đơn ở `config/pos_don_tam.dat` trong Working directory đã tách.
4. DEMO chỉ nạp catalog trống đúng điều kiện script. Fixture lịch sử là bản sao TEST riêng. Lấy ledger trước/sau và kiểm toàn cảnh nguồn/lô/tiền/điểm/phiếu cùng FK. Catalog Eclipse đang dùng chưa nâng.
5. PAY-02 mô phỏng xác nhận sao kê, SQL rollback và phục hồi; chưa nghiệm thu provider thật. Giỏ vẫn phụ thuộc tệp local. K80 vật lý và SMTP ngoài loopback chưa được kiểm. Phân biệt kết quả chạy Swing/JDBC với các hạn chế môi trường.

### Biên dịch và gọi suite có sẵn

Chạy ví dụ từ gốc checkout, với `$testJdbc` là đường dẫn tuyệt đối đến file TEST đã xác nhận. E2E bên dưới giữ nguyên fixture hiện tại với `--no-reset`. F2 vẫn thực hiện ghi dữ liệu kiểm thử. Dùng đúng instance và catalog `QuanLyCuaHangThuCung_Test` riêng cho nhóm khi chạy harness gốc. Script Smoke cũ không có tùy chọn JDBC rõ ràng, nên gọi trực tiếp JVM với cấu hình TEST đã kiểm.

```powershell
$out = Join-Path ([IO.Path]::GetTempPath()) ("mio-java17-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $out | Out-Null
$sources = @(Get-ChildItem src,test -Recurse -Filter '*.java') + @(Get-Item scripts/SmokeTest.java)
$argsFile = Join-Path $out 'sources.txt'
$sources | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' } | Set-Content $argsFile -Encoding ascii
javac --release 17 -encoding UTF-8 -cp 'lib/*' -d $out "@$argsFile"
if ($LASTEXITCODE) { throw 'Java 17 compile failed' }
java "-Dpetshop.db.config=$testJdbc" -cp "$out;lib/*" e2e.E2ERunner --no-reset "--suite=F1,F2"
```

Xem [quy trình đồng bộ develop](INTEGRATION_PROTOCOL.md) và [ma trận hồi quy](REGRESSION_MATRIX.md).
