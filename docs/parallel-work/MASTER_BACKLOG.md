# Tồn đọng và lịch sử 41 mã audit

Mỗi mã có một nhóm chủ trì. Nhóm chủ trì luồng có thể khác owner file. Đọc [quyền sửa file](FILE_OWNERSHIP.md) trước khi lập bản vá. Các mã VERIFIED_FIXED chỉ dùng cho hồi quy.

## Đối chiếu mã vòng 1 tại baseline Round 2

Nguồn gốc của 41 mã là báo cáo tổng hợp vòng 1. Trạng thái cập nhật theo báo cáo hồi quy vòng 2, báo cáo hoàn tất Round 2 và đường gọi hiện hành. Bằng chứng được chỉ mục theo mã ca tại [checkpoint nền](BASELINE_CHECKPOINT.md#bằng-chứng).

| Mã gốc | Chủ trì | Loại | Trạng thái | Căn cứ và hành động |
|---|---|---|---|---|
| SQL-01 | G04 | SQL | VERIFIED_FIXED | F1-T1-01 và tạo mới TEST. Không DROP/SINGLE_USER trong wrapper. |
| POS-01 | G01 | Nghiệp vụ | DUPLICATE | Cùng nguyên nhân chia lô với POS-02. D01 giữ hai dòng, D02 khớp 200.002. Bảo vệ cả hai trong R02–R03. |
| POS-02 | G01 | Nghiệp vụ | VERIFIED_FIXED | D02 Swing giữ hai gói trên một dòng thương mại và xuất 6+2 cơ sở, thu và lưu 200.002. |
| POS-03 | G01 | SQL/giao dịch | VERIFIED_FIXED | POS04, D01 và SP001. Hai quy cách cùng lô có hai khóa hợp lệ. |
| POS-04 | G01 | SQL/giao dịch | VERIFIED_FIXED | POS05 và F1. Hai bé dùng cùng dịch vụ có hai dòng. |
| SHIFT-01 | G04 | Tài chính | VERIFIED_FIXED | SHIFT01, D03 và suite giao ca. Khoảng nửa mở, tải lại số liệu lúc chốt. |
| SHIFT-02 | G04 | Tài chính | VERIFIED_FIXED | SHIFT02, giao ca SQL và Swing. Hoàn tiền vào két theo phương thức trên phiếu, gồm dữ liệu cũ. |
| RET-01 | G01 | Quyền nghiệp vụ | VERIFIED_FIXED | RET01, F2-T2-04, R3. Thu ngân bị chặn quá hạn, ngoại lệ quản lý đã kiểm. |
| SPA-01 | G03 | Nghiệp vụ | VERIFIED_FIXED | SPA01, SPA02 và D07. Chặn lịch ngoài giờ và tranh cùng khung giờ. |
| SPA-02 | G03 | Nghiệp vụ | VERIFIED_FIXED | Business SPA03 và D08. Từ chối hủy sau khi hoàn tất đúng luồng. |
| HOT-01 | G03 | SQL/giao dịch | VERIFIED_FIXED | Business HOT02 và D06. Check-in cũ không ghi đè lượt có khách. |
| HOT-02 | G03 | Runtime | VERIFIED_FIXED | D13A/B qua 2 JVM, C-HOTEL chặn snapshot cũ, ca hết hạn giữ phòng vẫn có khách. |
| PASS-01 | G03 | SQL/giao dịch | VERIFIED_FIXED | PASS01, D11. API trả null và số dòng thẻ giữ nguyên khi thiếu hóa đơn. |
| PASS-02 | G03 | Quyền nghiệp vụ | VERIFIED_FIXED | PASS03 từ chối sai chủ và không trừ lượt. D05 bảo vệ tranh lượt cuối với chủ đúng. |
| ACC-01 | G04 | Bảo mật phòng thủ | VERIFIED_FIXED | ACC02/F2. Khóa tạm sau 5 lần sai và reset đếm khi đăng nhập hợp lệ dưới ngưỡng. |
| SPC-01 | G02 | SRS/SQL đa quầy | PARTIALLY_FIXED | DAO/SQL có giữ đơn, GUI vẫn ghi đơn tạm cục bộ. Chưa có test hai quầy giữ/hủy một lượng tồn. G02-01. |
| SPA-03 | G03 | SQL/giao dịch | VERIFIED_FIXED | D14/C-SPA và giữ đơn qua JVM mới. Một lịch chỉ nối một hóa đơn, lần thua rollback. |
| RET-02 | G01 | SQL/giao dịch | VERIFIED_FIXED | D17/D18, SP001 và CompletionRegression. Giữ dòng bán, lô xuất gốc, trả một phần/toàn bộ/quá lượng, đồng thời. |
| RET-03 | G01 | Tồn kho | VERIFIED_FIXED | R3, D12, EXC03 và Swing xác nhận hàng lỗi ghi lượng trả nhưng không tăng tồn bán. |
| PAY-02 | G01 | Tích hợp/tài chính | READY_FOR_MANUAL_RETEST | Tham chiếu giả, rollback, trùng và hai JVM qua. Cần nghiệm thu kịch bản quầy và nguồn xác nhận được cấp. G01-01. |
| QR-01 | G01 | Runtime | VERIFIED_FIXED | QR02/03/10–12 giải mã offline độc lập với ZXing. |
| QR-02 | G01 | Xác thực giao dịch | VERIFIED_FIXED | QR05–09 kiểm ngày, cửa sổ, số tiền và nội dung với JSON giả. Tích hợp thật thuộc G01-01. |
| SPC-02 | G02 | Yêu cầu SRS | STILL_PRESENT | UC006 quy định phiếu nhập và công nợ. INV01/02 chứng minh nhập lô nguyên tử nhưng schema chưa có hai chứng từ này. G02-02. |
| KHO-01 | G02 | Nghiệp vụ | VERIFIED_FIXED | D15 dưới vai trò quản lý. Nhập số âm bị chặn và tồn vẫn 100. |
| KH-01 | G03 | Runtime | VERIFIED_FIXED | Swing CRM. Trường tên dài lỗi SQL, không báo thành công và không tăng số dòng. |
| PET-01 | G03 | Nghiệp vụ/SRS | PARTIALLY_FIXED | Đã lấy hồ sơ đang chọn. Fallback ngày khi thiếu lịch còn trong deriveNgayTaiChung, cần xác nhận chính sách. G03-01. |
| PET-02 | G03 | Thiếu kiểm thử UI | NOT_VERIFIABLE | Rà tĩnh thấy parse nghiêm và chặn ngày tương lai. Chưa có Swing về giá trị ban đầu, ngày biên và locale. G03-02. |
| PASS-03 | G03 | Runtime | VERIFIED_FIXED | D16 Swing lọc đúng thẻ hết lượt đã lưu SQL. |
| PRN-01 | G01 | Runtime/thiết bị | VERIFIED_FIXED | PrinterJob K80 PostScript qua. Hardware nằm ở PEND-03. |
| RPT-01 | G04 | Báo cáo | VERIFIED_FIXED | Dashboard Swing khớp SQL nguồn doanh thu và tỷ lệ Hotel. |
| SQL-02 | G04 | Tài liệu/triển khai | PARTIALLY_FIXED | Wrapper/F1 qua, run_smoke_test.ps1 hiện có. README còn ghi 34 bảng và lối setup mặc định, cần đường dẫn TEST riêng. G04-01. |
| UML-01 | G04 | Thiết kế/tài liệu | VERIFIED_FIXED | F1 và metadata khóa ghép. Bản vẽ nộp và góp ý thuộc phạm vi UML-SCOPE, G04-05. |
| SEC-01 | G04 | Bảo mật phòng thủ | PARTIALLY_FIXED | F1 cấu hình tracked qua, chưa có bằng chứng thu hồi giá trị cũ. Hunk chú thích lặp tài khoản demo được bỏ qua khi stage. G04-02. |
| SEQ-01 | G04 | SQL/giao dịch | VERIFIED_FIXED | F2-T2-05 kiểm nhiều luồng và khởi động lại. ID duy nhất và bộ đếm tăng. |
| RBAC-01 | G04 | Bảo mật phòng thủ | VERIFIED_FIXED | F2 bốn vai trò, chặn sửa điểm, duyệt ca và trả quá hạn sai vai trò. |
| DEMO-01 | G04 | Tài chính/SQL | VERIFIED_FIXED | F1-T2-03 đối chiếu 24 ca demo, gồm GC021 và GC024. |
| PAY-01 | G01 | Phạm vi SRS | SPEC_CLARIFICATION_REQUIRED | POS gọi VietQR. Chưa thấy caller nghiệp vụ cho VNPayDialog; UC016 nêu VietQR. G01-02. |
| RET-04 | G01 | Tài chính | VERIFIED_FIXED | EXC05 còn 99.000. Đổi bù 199.000 và thu 21.000. Swing cả làm tròn VIP 300.002 qua ba phiếu. |
| GUI-01 | G04 | Tài liệu/UI | VERIFIED_FIXED | F1 và Swing đã bỏ thông điệp Slide 17. |
| MAIL-01 | G01 | Runtime/ngoại vi | VERIFIED_FIXED | SMTP loopback kiểm thiếu cấu hình và ACK 250/550 sau DATA. SMTP thật thuộc PEND-03. |
| PERF-01 | G03 | Hiệu năng | VERIFIED_FIXED | Danh sách lịch đã JOIN thay N+1 và mở được Swing. Tải lớn thuộc PEND-07/09. |

Trong 41 mã có **32 VERIFIED_FIXED**, **4 PARTIALLY_FIXED**, **1 STILL_PRESENT**, **1 READY_FOR_MANUAL_RETEST**, **1 NOT_VERIFIABLE**, **1 SPEC_CLARIFICATION_REQUIRED** và **1 DUPLICATE**. POS-01 quy về POS-02. Hai mã được giữ để truy vết, với một nguyên nhân và một nhánh hồi quy.

## Mục phát hiện hoặc theo dõi ngoài 41 mã

SUSPECTED ở các mục bao phủ có nghĩa là một giả thuyết hoặc một kịch bản thiếu bằng chứng. Chỉ đổi thành NEW_BUG sau khi tái hiện đúng môi trường và hợp đồng. BLOCKED phải ghi điều kiện mở lại. NOT_A_BUG cần trích đặc tả hoặc dữ liệu đã loại trừ giả thuyết.

| Mã | Chủ trì | Loại | Trạng thái | Căn cứ và hành động |
|---|---|---|---|---|
| R2-SHIFT-001 | G04 | Nghiệp vụ | VERIFIED_FIXED | D03/C-SHIFT chỉnh cùng biên bản chờ duyệt, stale manager không duyệt được. |
| SP001 | G01 | SQL/giao dịch | VERIFIED_FIXED | Swing 2.330.000, hai quy cách, xuất/hoàn 7, 0 FK vô hiệu. Hai lot/đơn vị khác vẫn chạy R02. |
| RET-VALIDATION | G01 | Nghiệp vụ Swing | VERIFIED_FIXED | Ca nút xác nhận từ chối hàng lỗi + nguyên tem, phiếu hợp lệ ghi lượng hoàn 0. Cùng invariant RET-03. |
| PEND-01 | G01 | Bao phủ liên nhóm | SUSPECTED | Chưa diễn tập vận hành A–G xuyên ngày. Một task tích hợp G01-04. |
| PEND-02 | G01 | Ngoại vi | NOT_VERIFIABLE | PAY-02 chỉ có dữ liệu giả và guard. Gộp theo dõi nhà cung cấp vào G01-01, VNPay vào G01-02. |
| PEND-03 | G01 | Ngoại vi | NOT_VERIFIABLE | PostScript và SMTP loopback qua. Cần K80/SMTP TEST được cấp. G01-03. |
| PEND-04 | G04 | Bao phủ nghiệp vụ | SUSPECTED | CRUD, quyền sau đổi vai trò, ca chồng và qua nửa đêm chưa đủ fixture. G04-03. |
| PEND-05 | G02 | Bao phủ đa quầy | SUSPECTED | Hotel qua restart và hết hạn đã qua. Giữ/hủy tồn nhiều quầy chung SPC-01, G02-01. |
| PEND-06 | G03 | Bao phủ nghiệp vụ | SUSPECTED | KH-01 qua. Chưa đủ trùng liên hệ, cân nặng và FK; ngày nuôi thuộc PET-02. G03-02/03. |
| PEND-07 | G03 | Bao phủ nghiệp vụ | SUSPECTED | Còn đổi lịch/KTV, cước/hoa hồng và ranh giới Spa Pass. G03-04. |
| PEND-08 | G04 | Bao phủ báo cáo | SUSPECTED | RPT-01 và tổng thu/hoàn qua. Còn lọc ngày/chi phí, dữ liệu export và giới hạn định dạng. G04-04. |
| PEND-09 | G04 | Hiệu năng/runtime | SUSPECTED | JDBC đồng bộ trên EDT, chưa đo UI và trạng thái sau timeout. G04-06. |
| PEND-10 | G04 | Triển khai/schema | READY_FOR_MANUAL_RETEST | 35 bảng, fixture legacy có dữ liệu cho ledger trước/sau cùng SHA, PK 3/4/4. Catalog đang dùng chưa nâng. G04-01. |
| PEND-11 | G02 | Bao phủ thiết bị | SUSPECTED | R3 và SP001 qua, chưa chạy đủ scanner, SKU và phím tại POS. G02-03. |
| PEND-12 | G01 | Bao phủ tài chính | READY_FOR_MANUAL_RETEST | Các trục chia lô, nhiều lần, VIP, thiếu điểm và đồng thời đã chạy. Giữ R04–R05 và kiểm thêm tổ hợp khi đổi hợp đồng trong G01-04. |
| UML-SCOPE | G04 | Đặc tả tài liệu | SPEC_CLARIFICATION_REQUIRED | Bản SVG nộp chính thức chưa rõ; phạm vi trường tiền cần hỏi giảng viên. G04-05. |
| SQL-LINKS | G02 | Thiết kế SQL | SUSPECTED | Audit chỉ ra FK riêng có thể thiếu ràng buộc lô/quy đổi cùng SKU. DAO có kiểm; cần kiểm dữ liệu thật chỉ trên bản sao TEST. G02-04. |
| PAY-LOCAL | G01 | Giới hạn phục hồi | BLOCKED | Giỏ lưu trong tệp cục bộ. SQL giữ tham chiếu và trạng thái; mất tệp đòi đối soát quản lý. Chung nghiệm thu G01-01. |

## Công việc đang giao

Story Points tính theo độ khó, tầng ảnh hưởng, rủi ro dữ liệu, công việc phụ thuộc và số ca kiểm thử. Điểm của nhiệm vụ cần làm rõ phạm vi chỉ tính phần xác minh. Nếu được duyệt triển khai, ước lượng lại. Có 18 task, gồm cả test, xác minh yêu cầu và điều phối, trong đó mỗi task chỉ tính một lần.

| Task | Mã nguồn | Chủ trì | Ưu tiên | Trạng thái audit | Phụ thuộc | SP |
|---|---|---|---|---|---|---:|
| [G01-01](G01/TASKS.md#g01-01) | PAY-02, PEND-02, PAY-LOCAL | G01 | P1 | READY_FOR_MANUAL_RETEST | G02 cho tồn, G04 cho đối soát và môi trường | 5 |
| [G01-02](G01/TASKS.md#g01-02) | PAY-01 | G01 | P2 | SPEC_CLARIFICATION_REQUIRED | Điều phối/SRS | 2 |
| [G01-03](G01/TASKS.md#g01-03) | PEND-03 | G01 | P3 | NOT_VERIFIABLE | Quản lý môi trường | 3 |
| [G01-04](G01/TASKS.md#g01-04) | PEND-01, PEND-12 | G01 | P2 | SUSPECTED | G02, G03, G04 sau khi có các mốc dữ liệu kiểm | 8 |
| [G02-01](G02/TASKS.md#g02-01) | SPC-01, PEND-05 | G02 | P1 | PARTIALLY_FIXED | G01 sửa POS/HoaDonDAO, G03 chứng từ dịch vụ, Coordinator giữ SQL | 8 |
| [G02-02](G02/TASKS.md#g02-02) | SPC-02 | G02 | P1 | STILL_PRESENT | Điều phối phạm vi và SQL, G04 báo cáo | 5 |
| [G02-03](G02/TASKS.md#g02-03) | PEND-11 | G02 | P2 | SUSPECTED | G01 giữ thao tác quét ở POS | 3 |
| [G02-04](G02/TASKS.md#g02-04) | SQL-LINKS | G02 | P2 | SUSPECTED | G01 phân bổ xuất/trả và Coordinator làm DDL nếu được duyệt | 3 |
| [G03-01](G03/TASKS.md#g03-01) | PET-01 | G03 | P2 | PARTIALLY_FIXED | Điều phối nghiệp vụ ngày nhắc, G01/G04 khi cần email dùng chung | 5 |
| [G03-02](G03/TASKS.md#g03-02) | PET-02, PEND-06 ngày sinh | G03 | P2 | NOT_VERIFIABLE | — | 3 |
| [G03-03](G03/TASKS.md#g03-03) | PEND-06 CRM/hồ sơ/FK | G03 | P2 | SUSPECTED | G01 khách trên POS, Coordinator khi đổi constraint | 5 |
| [G03-04](G03/TASKS.md#g03-04) | PEND-07 và biên Hotel/Spa Pass | G03 | P2 | SUSPECTED | G01 cho POS, G04 cho phân ca/hoa hồng | 5 |
| [G04-01](G04/TASKS.md#g04-01) | SQL-02, PEND-10 | G04 | P1 | PARTIALLY_FIXED | Coordinator giữ SQL/README, G01 và G02 đối soát | 5 |
| [G04-02](G04/TASKS.md#g04-02) | SEC-01 | G04 | P1 | PARTIALLY_FIXED | Coordinator và người quản lý bí mật | 3 |
| [G04-03](G04/TASKS.md#g04-03) | PEND-04 | G04 | P1 | SUSPECTED | G03 xác nhận ca KTV, Coordinator giữ UserSession | 5 |
| [G04-04](G04/TASKS.md#g04-04) | PEND-08 | G04 | P2 | SUSPECTED | G01 hóa đơn, G02 vốn theo lô, G03 hoa hồng; Coordinator giữ utility dùng chung | 3 |
| [G04-05](G04/TASKS.md#g04-05) | UML-SCOPE | G04 | P3 | SPEC_CLARIFICATION_REQUIRED | Điều phối và giảng viên | 2 |
| [G04-06](G04/TASKS.md#g04-06) | PEND-09 | G04 | P2 | SUSPECTED | G01 hành vi POS, Coordinator giữ DBConnection | 3 |
