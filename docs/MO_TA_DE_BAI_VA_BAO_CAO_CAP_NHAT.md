# NỘI DUNG CẬP NHẬT BÁO CÁO ĐỒ ÁN (ĐỐI CHIẾU TỪ MÃ NGUỒN HIỆN TẠI)

*Đề tài: Hệ thống Quản lý Cửa hàng Thú cưng MIO — Nhóm 07 (DHKTPM20B, IUH). Tài liệu được biên soạn theo đúng cấu trúc và văn phong của báo cáo gốc để chép trực tiếp vào các chương tương ứng.*

## CHƯƠNG 1: GIỚI THIỆU (BỔ SUNG & CẬP NHẬT)

### 1.1. Tổng quan (Đoạn cập nhật bổ sung từ thực tế mã nguồn)

Trong bối cảnh ngành dịch vụ chăm sóc thú cưng và kinh doanh sản phẩm thú y đang phát triển mạnh mẽ, nhu cầu tối ưu hóa hoạt động quản lý vận hành tại quầy và nâng cao trải nghiệm khách hàng đã trở thành mục tiêu trọng tâm của các cửa hàng thú cưng hiện đại. Xuất phát từ thực tiễn đó, nhóm đã xây dựng "Hệ thống Quản lý Cửa hàng Thú cưng MIO" trên nền tảng Java 17, giao diện Java Swing kết hợp thư viện FlatLaf 3.5.4 và hệ quản trị cơ sở dữ liệu Microsoft SQL Server theo kiến trúc N-Tier (entity -> dao -> bus -> gui, utils, run).

Hệ thống tích hợp trọn vẹn hai mảng nghiệp vụ cốt lõi: (1) Kinh doanh bán lẻ & Quản lý kho vận theo lô FEFO: hỗ trợ quét mã vạch nội bộ chuẩn quốc tế EAN-8 (8 chữ số cấu trúc DKSSSSSC) thông qua máy quét USB chuyên dụng hoặc điện thoại iPhone (Apple Shortcuts) kết nối trực tiếp qua mạng LAN nội bộ (giao thức HTTP cổng 8765, hoạt động hoàn toàn offline), tự động bật hộp thoại chọn đơn vị tính khi sản phẩm có nhiều quy cách đóng gói, kiểm soát chặt chẽ tổng tồn kho khả dụng quy đổi về đơn vị cơ sở còn hạn sử dụng, cảnh báo dị ứng thú cưng, hỗ trợ thanh toán Tiền mặt (tính tiền thối thời gian thực) hoặc VietQR động (tự động đối soát giao dịch SePay mỗi 3 giây kèm cơ chế tự sinh mã QR EMVCo + CRC-16 offline khi mất Internet), xử lý đổi trả hàng trong 7 ngày và tự động xuất/cập nhật bảng tem mã vạch SVG HTML; (2) Dịch vụ chăm sóc thú cưng & Vận hành nội bộ: quản lý khách hàng thành viên VIP, hồ sơ thú cưng (Microchip, tình trạng sức khỏe, xóa mềm bảo toàn lịch sử), gói Spa Pass, đặt lịch và theo dõi tiến độ Spa 4 bước, quản lý ma trận phòng Pet Hotel, phân công ca làm việc tuần, bàn giao ca thu ngân bất đồng bộ (chờ quản lý duyệt và in biên bản K80) và thống kê doanh thu xuất Excel 7 phân hệ.

### 1.4. Mô tả yêu cầu chức năng (Cập nhật đầy đủ FR01 – FR19)

Hệ thống tuân thủ cấu trúc phân rã 6 nhóm chức năng với 19 yêu cầu chức năng (FR01 – FR19) phản ánh đầy đủ mã nguồn hiện tại:

- **Nhóm 1 – Hệ thống: **FR01: Đăng nhập hệ thống có xác thực mật khẩu và phân quyền 4 vai trò (NVQL, NVTN, NVBH, NVCS).
- FR02: Đổi mật khẩu tài khoản cá nhân có kiểm tra độ dài tối thiểu và xác nhận mật khẩu mới.
- FR03: Đăng xuất phiên làm việc an toàn và khóa màn hình.
- **Nhóm 2 – Danh mục: **FR04: Quản lý danh mục hàng hóa và sản phẩm (Thêm mới, Sửa thông tin, Xóa sản phẩm có kiểm tra quyền Quản lý NVQL, kiểm tra trùng mã vạch và chặn xóa nếu đã phát sinh khóa ngoại lô hàng/hóa đơn SQL 547).
- FR05: Quản lý danh mục dịch vụ Spa, cắt tỉa lông và bảng giá phòng Pet Hotel.
- FR06: Quản lý hồ sơ nhà cung cấp và thông tin liên hệ.
- **Nhóm 3 – Cập nhật: **FR07: Nhập kho sản phẩm và lô hàng mới gắn kèm Hạn sử dụng (FEFO); hỗ trợ sinh mã vạch nội bộ chuẩn EAN-8 (DKSSSSSC) và tự động xuất/cập nhật file bảng tem mã vạch SVG HTML (BANG_TEM_MA_VACH_50_SP.html) mỗi khi Thêm, Sửa hoặc Xóa sản phẩm.
- FR08: Cập nhật thông tin khách hàng, thẻ thành viên VIP và tích lũy/quy đổi điểm thưởng.
- FR09: Quản lý hồ sơ thú cưng (Thêm mới, Sửa thông tin, Ngừng theo dõi/Xóa mềm), gắn mã vi mạch Microchip, ghi chú dị ứng và sổ sức khỏe.
- FR10: Thiết lập bảng quy đổi đơn vị tính đa cấp (QuyDoiDonVi) kèm đơn giá bán lẻ tương ứng; hỗ trợ xóa quy cách phụ và chặn xóa đơn vị tính cơ sở.
- FR11: Quản lý nhân sự (Thêm mới, Sửa thông tin nhân viên với quyền NVQL) và phân công ca làm việc tuần (Timetable Matrix).
- **Nhóm 4 – Xử lý: **FR12: Bán hàng POS tại quầy hỗ trợ phím tắt F2 focus nhanh ô quét, nhận mã vạch từ máy quét USB hoặc iPhone Shortcuts qua HttpServer LAN cổng 8765 (/scan?code=...); tự động bật hộp thoại chọn ĐVT nếu sản phẩm có từ 2 quy cách trở lên; kiểm tra tổng tồn kho khả dụng quy đổi về ĐVT cơ sở còn hạn dùng; cảnh báo dị ứng thú cưng; thanh toán Tiền mặt hoặc VietQR (tự động đối soát SePay mỗi 3 giây / Offline EMVCo Fallback) và in hóa đơn nhiệt K80.
- FR13: Lưu tạm và khôi phục đơn hàng chờ tại quầy.
- FR14: Xử lý Đổi trả hàng hóa trong 7 ngày (hoàn tiền tại chỗ hoặc chuyển sang POS thanh toán chênh lệch và hoàn tồn kho).
- FR15: Tiếp nhận lịch hẹn Spa, phân công KTV và cập nhật tiến độ 4 bước.
- FR16: Quản lý lưu trú Pet Hotel, ma trận phòng, check-in, check-out đẩy sang POS.
- FR17: Bàn giao ca thu ngân lưu trạng thái chờ Quản lý duyệt và ký nhận két tiền (K80).
- **Nhóm 5 – Tìm kiếm: **FR18: Tra cứu lịch sử hóa đơn bán lẻ, tìm kiếm khách hàng theo SĐT, tra cứu hạn dùng lô hàng và cảnh báo điểm đặt hàng lại (ROP).
- **Nhóm 6 – Báo biểu: **FR19: Thống kê doanh thu theo thời gian, biểu đồ cột và tròn bằng Graphics2D, xuất dữ liệu 7 phân hệ báo cáo ra Excel (.xlsx).
### 1.5. Mô tả yêu cầu phi chức năng (Cập nhật NFR01 – NFR04)

- NFR01 – Hiệu năng (Performance): Giao diện hiện đại trên nền FlatLaf 3.5.4; hỗ trợ phím tắt F2 chuyển nhanh về tab POS và focus ô quét để thao tác bán hàng liên tục; tự động đồng bộ lại danh mục POS ngay sau khi nhập/sửa/xóa sản phẩm ở phân hệ Kho.
- NFR02 – Bảo mật (Security): Phân quyền kiểm soát truy cập chặt chẽ theo vai trò (RBAC) tại tầng BUS (chỉ NVQL được Thêm/Sửa/Xóa sản phẩm, sửa thông tin nhân viên, duyệt giao ca). Toàn bộ truy vấn SQL sử dụng PreparedStatement tham số hóa (?) và try-with-resources nhằm chống SQL Injection và rò rỉ kết nối; token SePay được tách riêng khỏi mã nguồn.
- NFR03 – Độ tin cậy & Hoạt động Offline (Availability & Offline Fallback): Hệ thống trang bị hai cơ chế dự phòng độc lập Internet: (1) Tự sinh mã VietQR chuẩn EMVCo + CRC-16 và vẽ ảnh QR ISO/IEC 18004 thuần Java khi mất mạng hoặc API VietQR gián đoạn; (2) Nhúng sẵn JDK HttpServer lắng nghe ở cổng 8765 (0.0.0.0:8765) để nhận mã vạch trực tiếp từ điện thoại iPhone qua mạng LAN/4G nội bộ mà không phụ thuộc dịch vụ đám mây bên thứ ba.
- NFR04 – Toàn vẹn dữ liệu đa đơn vị tính: Mỗi sản phẩm gắn tối đa một mã vạch EAN-8 duy nhất thông qua chỉ mục lọc UQ_SanPham_MaVach (WHERE maVach IS NOT NULL). Mọi dòng hàng cùng mã sản phẩm trong giỏ POS (dù khác đơn vị tính như Gói và Thùng) đều được quy đổi về đơn vị cơ sở và cộng dồn để đối chiếu với tổng tồn lô hàng còn hạn sử dụng.
## CHƯƠNG 2: PHÂN TÍCH & ĐẶC TẢ USE CASE (CẬP NHẬT CÁC UC THAY ĐỔI)

### 2.4.3. Use Case UC03 (Cập nhật): Bán hàng POS, Quét mã EAN-8 & Thanh toán

*Bảng 2.4 (Cập nhật): Đặc tả Use Case UC03*

**UC003_Bán hàng POS, Quét mã vạch EAN-8 & Thanh toán (Tiền mặt / VietQR SePay)**
- **Mục đích:** Lập hóa đơn bán lẻ tại quầy, hỗ trợ quét mã vạch EAN-8 (USB hoặc iPhone Shortcuts qua mạng LAN), chọn nhiều đơn vị tính, kiểm tra tồn kho quy đổi về ĐVT cơ sở, thanh toán Tiền mặt hoặc VietQR đối soát tự động SePay, in hóa đơn K80 và trừ kho FEFO.
- **Mô tả:** Thu ngân chọn sản phẩm hoặc quét mã vạch EAN-8 vào giỏ hàng, kiểm tra tồn kho khả dụng theo ĐVT cơ sở và cảnh báo dị ứng thú cưng, áp dụng điểm VIP/Spa Pass, chọn hình thức thanh toán (Tiền mặt hoặc VietQR), hoàn tất giao dịch và in phiếu K80.
- **Tác nhân:** Quản lý hệ thống (NVQL), Nhân viên Thu ngân (NVTN), Nhân viên Bán hàng (NVBH).
- **Điều kiện trước:** Đang đăng nhập và mở màn hình BanHangPOSPanel (hoặc nhấn phím tắt F2 từ phân hệ khác). Các lô hàng còn hạn sử dụng và còn tồn khả dụng.
- **Điều kiện sau:** Hóa đơn lưu vào bảng HoaDon với trạng thái "Đã thanh toán". Tồn kho các lô hàng giảm theo nguyên tắc FEFO. Điểm VIP khách hàng được cộng dồn. Hộp thoại HoaDonPreviewDialog (khổ K80) hiển thị để in.

**Luồng sự kiện chính (Basic flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1. Nhấn phím F2 hoặc dùng iPhone Shortcuts quét mã vạch EAN-8 (gửi HTTP GET /scan?code=... tới cổng 8765). | 2. Nếu nhấn F2, hệ thống tự chuyển về tab POS và focus ô txtQuetBarcode; nếu nhận từ iPhone, BanHangBus.dangKyNhanBarcodeTuXa đẩy mã lên Swing EDT gọi xuLyQuetBarcode(code). |
|  | 3. Lọc ký tự điều khiển (\r\n\t). Nếu mã chưa có trong cache, tự động nạp lại catalog còn hạn dùng từ SanPhamDAO.layDanhSachSanPhamCatalogPOS(). |
| 4. Nếu sản phẩm có từ 2 quy cách QuyDoiDonVi trở lên, chọn ĐVT (VD: Gói / Thùng) trên hộp thoại ChonDonViTinhDialog rồi nhấn Enter. | 5. Kiểm tra cảnh báo dị ứng (nếu đã chọn thú cưng), quy đổi số lượng toàn bộ các dòng cùng maSanPham trong giỏ về ĐVT cơ sở và đối chiếu tổng tồn LoHang còn hạn sử dụng. |
|  | 6. Nếu hợp lệ, thêm/cộng dồn vào giỏ hàng, phát âm thanh beep (Toolkit.beep) và xóa trắng ô quét để sẵn sàng cho món tiếp theo. |
| 7. Nhập SĐT khách hàng (tùy chọn) để tích điểm/giảm giá VIP, chọn phương thức "Tiền mặt" và nhập số tiền khách đưa. | 8. Tự động tính tiền thối thời gian thực (tienThoi = tienKhachDua - canTra). |
| 9. Nhấn nút "THANH TOÁN (F9)". | 10. Kiểm tra tienKhachDua >= canTra; mở Transaction JDBC trừ tồn kho FEFO, lưu HoaDon/ChiTietHoaDon, cộng điểm VIP và mở HoaDonPreviewDialog in K80. |

**Luồng sự kiện phụ / Ngoại lệ (Alternative flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 5.a.1. Quét mã nhưng sản phẩm vượt tồn kho khả dụng hoặc nhân viên hủy cảnh báo dị ứng. | 5.a.2. Hàm themSanPhamVaoGio trả về false, hiển thị cảnh báo chi tiết tồn khả dụng và giữ nguyên mã trên ô quét (không phát beep, không xóa). |
| 7.a.1. Thu ngân chọn phương thức "Chuyển khoản" và nhấn "THANH TOÁN (F9)". | 7.a.2. Hệ thống mở VietQRDialog tạo mã QR động chuẩn NAPAS 24/7 (nếu mất Internet tự động chuyển sang taoAnhVietQROffline ghép EMVCo + CRC-16). |
| 7.a.3. Khách hàng quét mã chuyển khoản. | 7.a.4. Thread nền SePay polling mỗi 3 giây kiểm tra giao dịch khớp đủ 3 điều kiện (số tiền vào >= canTra, khớp noiDungCK, trong cửa sổ thời gian hợp lệ) -> tự động beep, đóng dialog và thực hiện bước 10 luồng chính. |

### 2.4.12. Use Case UC12 (Cập nhật): Quản lý Hồ sơ Thú cưng (Thêm / Sửa / Xóa mềm)

*Bảng 2.13 (Cập nhật): Đặc tả Use Case UC12*

**UC012_Quản lý Hồ sơ Thú cưng (Thêm / Sửa / Ngừng theo dõi - Xóa mềm)**
- **Mục đích:** Quản lý đầy đủ vòng đời hồ sơ thú cưng của khách hàng bao gồm thêm mới, chỉnh sửa thông tin và ngừng theo dõi (xóa mềm) nhằm bảo toàn lịch sử khám, Spa và Pet Hotel.
- **Mô tả:** Nhân viên tiếp nhận, cập nhật thông tin giống loài, ngày sinh, giới tính, mã Microchip, ghi chú dị ứng hoặc chuyển trạng thái ngừng theo dõi thú cưng trên giao diện ThuCungDichVuPanel.
- **Tác nhân:** Quản lý hệ thống (NVQL), Nhân viên Chăm sóc (NVCS), Nhân viên Bán hàng (NVBH).
- **Điều kiện trước:** Đang mở phân hệ Khách & Thú cưng (ThuCungDichVuPanel).
- **Điều kiện sau:** Thông tin thú cưng được thêm mới, cập nhật hoặc chuyển trạng thái ngừng theo dõi trong bảng ThuCung / HoSoThuCung.

**Luồng sự kiện chính (Basic flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1. Chọn một thú cưng trong danh sách và nhấn nút "Sửa Thú cưng". | 2. Gọi ThuCungBus.layThuCungById(maThuCung) để nạp dữ liệu hiện tại lên hộp thoại chỉnh sửa. |
| 3. Chỉnh sửa Tên thú cưng, Giống loài, Giới tính, Ngày sinh hoặc thông tin hồ sơ và nhấn Lưu. | 4. Kiểm tra dữ liệu hợp lệ (tên không rỗng), gọi ThuCungBus.capNhatThuCung(...) cập nhật SQL Server và làm mới bảng hiển thị. |

**Luồng sự kiện phụ / Ngoại lệ (Alternative flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1.a.1. Nhấn nút "Ngừng theo dõi / Xóa" trên thú cưng đang chọn. | 1.a.2. Hiển thị hộp thoại xác nhận thao tác xóa mềm. |
| 1.a.3. Xác nhận đồng ý. | 1.a.4. Gọi ThuCungBus.xoaThuCung(maThuCung) cập nhật trạng thái ngừng theo dõi trong HoSoThuCung (không xóa vật lý để giữ toàn vẹn lịch sử hóa đơn/dịch vụ) và làm mới danh sách. |

### 2.4.15. Use Case UC15 (Cập nhật): Quản lý Sản phẩm, Nhập kho FEFO & Đồng bộ Bảng tem EAN-8

*Bảng 2.16 (Cập nhật): Đặc tả Use Case UC15*

**UC015_Quản lý Sản phẩm (Thêm/Sửa/Xóa), Nhập kho Lô FEFO & Đồng bộ Bảng tem EAN-8**
- **Mục đích:** Quản lý danh mục sản phẩm (Thêm, Sửa, Xóa), tiếp nhận lô hàng mới theo hạn dùng FEFO, sinh mã vạch nội bộ EAN-8 (DKSSSSSC) và tự động đồng bộ ra bảng tem SVG HTML phục vụ in ấn/quét mã.
- **Mô tả:** Quản lý hệ thống (NVQL) thực hiện Thêm sản phẩm & lô mới, Sửa thông tin/giá/mã vạch sản phẩm, Xóa sản phẩm chưa phát sinh giao dịch hoặc mở nhanh bảng tem mã vạch HTML.
- **Tác nhân:** Quản lý hệ thống (NVQL).
- **Điều kiện trước:** Đang mở phân hệ Kho & Lô FEFO (KhoLoHangPanel) với tài khoản có vai trò NVQL.
- **Điều kiện sau:** Dữ liệu lưu vào SanPham, QuyDoiDonVi, LoHang; file docs/BANG_TEM_MA_VACH_50_SP.html được tự động tạo lại và đồng bộ catalog sang BanHangPOSPanel.

**Luồng sự kiện chính (Basic flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1. Nhấn "Thêm Sản phẩm & Lô mới", nhập thông tin sản phẩm và lô hàng FEFO; nhấn nút sinh mã EAN-8 (DKSSSSSC). | 2. Tính toán Check Digit GS1 Modulo 10, hiển thị xem trước tem EAN-8 (67 modules) và kiểm tra tính hợp lệ (số lượng > 0, HSD > NSX, không trùng mã vạch). |
| 3. Nhấn "Lưu & Nhập kho". | 4. KhoLoHangBus mở Transaction lưu SanPham + QuyDoiDonVi cơ sở + LoHang, đồng thời tự động gọi xuatBangTemHtml(...) cập nhật file BANG_TEM_MA_VACH_50_SP.html và đồng bộ BanHangPOSPanel. |
| 5. Chọn 1 sản phẩm trên bảng và nhấn "Sửa SP", chỉnh sửa tên, giá hoặc mã vạch rồi Lưu. | 6. KhoLoHangBus.capNhatSanPham kiểm tra quyền NVQL và chống trùng maVach, cập nhật SQL Server và tự động chạy lại xuatBangTemHtml(...). |
| 7. Nhấn nút "Bảng tem HTML" trên thanh công cụ. | 8. Xuất mới nhất danh sách tem EAN-8 SVG ra file docs/BANG_TEM_MA_VACH_50_SP.html và mở/thông báo đường dẫn để in hoặc quét thử. |

**Luồng sự kiện phụ / Ngoại lệ (Alternative flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 5.a.1. Chọn 1 sản phẩm và nhấn "Xóa SP", xác nhận xóa. | 5.a.2. KhoLoHangBus.xoaSanPham kiểm tra quyền NVQL và thực hiện xóa. |
|  | 5.a.3. Nếu sản phẩm đã phát sinh lô hàng, quy đổi hoặc chi tiết hóa đơn (lỗi khóa ngoại SQL 547), hệ thống chặn xóa và hiển thị thông báo rõ ràng; nếu xóa thành công thì tự động cập nhật lại bảng tem HTML. |

### 2.4.16. Use Case UC16 (Cập nhật): Thiết lập Quy đổi ĐVT (Thêm / Xóa quy cách) & Điểm ROP

*Bảng 2.17 (Cập nhật): Đặc tả Use Case UC16*

**UC016_Thiết lập Quy đổi ĐVT (Thêm / Xóa quy cách phụ) & Điểm đặt hàng ROP**
- **Mục đích:** Cấu hình tỷ lệ đóng gói quy đổi đơn vị tính đa cấp, hỗ trợ xóa quy cách đóng gói phụ khi thiết lập nhầm (nhưng bảo vệ đơn vị cơ sở) và tự động tính điểm tái đặt hàng ROP.
- **Mô tả:** Quản lý thiết lập thêm hoặc xóa quy cách quy đổi (VD: Lon -> Khay 12 lon, Gói -> Thùng 10 gói) kèm đơn giá bán lẻ trên ThietLapQuyDoiDialog.
- **Tác nhân:** Quản lý hệ thống (NVQL).
- **Điều kiện trước:** Đang mở KhoLoHangPanel và chọn sản phẩm cần cấu hình quy đổi.
- **Điều kiện sau:** Quy cách mới được lưu hoặc quy cách phụ được xóa khỏi bảng QuyDoiDonVi; tồn kho POS tự động cập nhật theo danh sách quy đổi mới.

**Luồng sự kiện chính (Basic flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1. Chọn sản phẩm và nhấn "Thiết lập Quy đổi ĐVT". | 2. Mở ThietLapQuyDoiDialog, nạp danh sách QuyDoiDonVi (nếu rỗng tự fallback về ĐVT cơ sở với tỷ lệ <= 1). |
| 3. Nhập đơn vị quy đổi mới, tỷ lệ > 0, giá bán lẻ và nhấn "Lưu quy đổi". | 4. Kiểm tra hợp lệ và ghi nhận vào QuyDoiDonVi. |
| 5. Chọn một quy cách đóng gói phụ trong danh sách và nhấn "Xóa quy cách đang chọn". | 6. Xác nhận và gọi KhoLoHangBus.xoaQuyDoi(maQuyDoi) để xóa khỏi CSDL, sau đó làm mới danh sách. |

**Luồng sự kiện phụ / Ngoại lệ (Alternative flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 5.a.1. Chọn dòng là Đơn vị tính cơ sở (laDonViCoSo = true) và nhấn "Xóa quy cách đang chọn". | 5.a.2. Hệ thống chặn thao tác và thông báo không được xóa đơn vị tính cơ sở của sản phẩm. |

### 2.4.19. Use Case UC19 (Bổ sung mới): Quản lý & Cập nhật Hồ sơ Nhân viên

*Bảng 2.20 (Bổ sung mới): Đặc tả Use Case UC19*

**UC019_Quản lý & Cập nhật Hồ sơ Nhân viên**
- **Mục đích:** Cho phép Quản lý hệ thống chỉnh sửa thông tin cá nhân, chức vụ, số điện thoại và trạng thái làm việc của nhân viên ngay trên giao diện thẻ nhân sự.
- **Mô tả:** Quản lý mở phân hệ Nhân sự, chọn thẻ nhân viên cần điều chỉnh và nhấn nút Sửa để cập nhật thông tin xuống CSDL.
- **Tác nhân:** Quản lý hệ thống (NVQL).
- **Điều kiện trước:** Đang đăng nhập bằng tài khoản có vai trò NVQL và mở phân hệ QuanLyNhanVienPanel.
- **Điều kiện sau:** Thông tin nhân viên được cập nhật trong bảng NhanVien và hiển thị lại trên lưới thẻ nhân sự.

**Luồng sự kiện chính (Basic flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 1. Trên thẻ nhân viên tương ứng, nhấn nút "Sửa". | 2. Mở hộp thoại chỉnh sửa (moDialogSuaNhanVien) nạp sẵn họ tên, SĐT, email, chức vụ/trạng thái. |
| 3. Cập nhật thông tin cần thiết và nhấn Lưu. | 4. NhanVienBus.capNhatThongTinNhanVien kiểm tra quyền NVQL và dữ liệu hợp lệ, lưu xuống NhanVienDAO và làm mới giao diện. |

**Luồng sự kiện phụ / Ngoại lệ (Alternative flows):**

| Tác nhân | Hệ thống |
| :--- | :--- |
| 3.a.1. Người dùng không phải NVQL thực hiện thao tác. | 3.a.2. Tầng BUS từ chối cập nhật và báo lỗi phân quyền. |

## CHƯƠNG 3: CẬP NHẬT KIỂM THỬ CHỨC NĂNG (MỤC 3.5.2)

Bổ sung các kịch bản kiểm thử nghiệp vụ mới và tổng hợp kết quả chạy kiểm thử tự động thực tế trên nhánh develop sau lần hoàn thiện mã nguồn cuối cùng:

*Bảng 3.x: Các tình huống kiểm thử bổ sung cho luồng mã vạch EAN-8 và CRUD*

| Mã TC | Tên kịch bản kiểm thử | Dữ liệu / Thao tác đầu vào | Kết quả mong đợi & Thực tế |
| :--- | :--- | :--- | :--- |
| TC-BC01 | Quét mã EAN-8 qua iPhone Shortcuts (LAN 8765) | Gửi HTTP GET /scan?code=11000013 (SP001 có Gói & Thùng) | POS nhận mã trên EDT, bật ChonDonViTinhDialog, chọn ĐVT thêm đúng vào giỏ hàng (PASS). |
| TC-BC02 | Chặn bán vượt tồn quy đổi nhiều ĐVT (R3) | Quét SP002 (6 Lon, 0 Thùng), chọn mua vượt tồn cơ sở | Cảnh báo vượt tồn quy đổi, themSanPhamVaoGio trả về false, giữ nguyên mã (PASS). |
| TC-BC03 | Tạo SP mới + Sinh EAN-8 + Đồng bộ Bảng tem | Thêm SP mới ở Kho & Lô, bấm sinh EAN-8 và Lưu | File docs/BANG_TEM_MA_VACH_50_SP.html tự cập nhật thêm tem SVG mới và quét được trên POS (PASS). |
| TC-CRUD01 | Sửa / Xóa Sản phẩm & Khóa ngoại SQL 547 | Thử Sửa SP, xóa SP mới chưa bán và xóa SP001 đã có hóa đơn | SP chưa bán xóa thành công; SP001 bị chặn xóa kèm thông báo khóa ngoại thân thiện (PASS). |
| TC-CRUD02 | Xóa quy cách ĐVT & Bảo vệ ĐVT cơ sở | Xóa quy cách phụ và thử xóa ĐVT cơ sở trên ThietLapQuyDoiDialog | Quy cách phụ xóa thành công; ĐVT cơ sở bị chặn xóa (PASS). |
| TC-CRUD03 | Sửa / Xóa mềm Thú cưng & Sửa Nhân viên | Sửa + Ngừng theo dõi thú cưng; bấm Sửa trên thẻ nhân viên (NVQL) | Cập nhật SQL Server thành công, bảo toàn lịch sử hóa đơn/dịch vụ (PASS). |

*Bảng 3.y: Tổng hợp kết quả kiểm thử tự động thực tế trên nhánh develop*

| Bộ kiểm thử tự động | Phạm vi & Đối tượng kiểm thử | Kết quả thực tế |
| :--- | :--- | :--- |
| scripts/check_pr.ps1 | Biên dịch UTF-8 toàn bộ 101 file Java và kiểm tra không vi phạm Shared Kernel | PASS (0 lỗi) |
| scripts/run_smoke_test.ps1 | Kiểm thử tích hợp DAO & BUS trên CSDL chính QuanLyCuaHangThuCung | 21 / 21 PASS |
| scripts/run_e2e_test.ps1 | Kiểm thử End-to-End trên CSDL QuanLyCuaHangThuCung_Test (Tier 1 + Tier 2: F1, F2) | 22 / 22 PASS |
| e2e.R3StockReturnCheck | Kiểm thử kiểm soát tồn kho đa ĐVT (R3) và Đổi trả hàng (RET-03) | 5 / 5 PASS |

## CHƯƠNG 4: KẾT LUẬN (CẬP NHẬT MỤC 4.1 & 4.2)

### 4.1. Kết quả đạt được (Đoạn viết hoàn chỉnh thay thế phần kết quả cũ)

Sau quá trình phân tích, thiết kế, hiện thực mã nguồn và kiểm thử toàn diện, nhóm đã hoàn thành đầy đủ các mục tiêu đề ra cho đồ án môn học Phát triển ứng dụng:

- **Hoàn thiện trọn vẹn quy trình nghiệp vụ bán lẻ và dịch vụ: **Xây dựng thành công ứng dụng Desktop quản lý cửa hàng thú cưng MIO theo kiến trúc N-Tier (entity -> dao -> bus -> gui) với giao diện FlatLaf 3.5.4 hiện đại, tích hợp trọn vẹn hai mảng bán lẻ sản phẩm và dịch vụ chăm sóc thú cưng (Spa 4 bước, Pet Hotel).
- **Tích hợp quét mã vạch EAN-8 Offline LAN và quản lý kho đa ĐVT: **Chuẩn hóa mã vạch nội bộ 8 chữ số theo tiêu chuẩn GS1 EAN-8 (DKSSSSSC), hỗ trợ quét trực tiếp qua máy quét USB hoặc điện thoại iPhone (Apple Shortcuts) thông qua máy chủ HTTP nội bộ cổng 8765 chạy hoàn toàn offline trong mạng LAN; tự động xuất và cập nhật bảng tem mã vạch SVG HTML (BANG_TEM_MA_VACH_50_SP.html) ngay sau mỗi thao tác Thêm/Sửa/Xóa sản phẩm; kiểm soát chặt chẽ tồn kho khả dụng quy đổi đa đơn vị tính theo lô FEFO.
- **Thanh toán đa phương thức an toàn và hoàn thiện CRUD toàn hệ thống: **Khóa cứng 2 phương thức thanh toán an toàn (Tiền mặt tính tiền thối thời gian thực và chuyển khoản VietQR động có đối soát tự động SePay mỗi 3 giây kèm cơ chế tự sinh QR EMVCo + CRC-16 offline); hoàn thiện luồng đổi trả hàng 7 ngày, bàn giao ca bất đồng bộ in K80 và đầy đủ thao tác Thêm/Sửa/Xóa trên các phân hệ Sản phẩm, Quy đổi ĐVT, Thú cưng và Nhân sự.
- **Chất lượng kỹ thuật và kiểm chứng thực tế: **Toàn bộ 101 file mã nguồn Java biên dịch UTF-8 với 0 lỗi; hệ thống vượt qua 48/48 ca kiểm thử tự động (Smoke Test 21/21, E2E Test 22/22, kiểm thử tồn kho đa ĐVT & đổi trả R3 5/5) đạt tỷ lệ 100% PASS, cùng kiểm thử thực tế quét mã vạch từ iPhone 11 vào giỏ hàng POS.
### 4.2. Hạn chế của đồ án (Điều chỉnh cho khớp thực tế)

- **Mô hình Desktop đơn chi nhánh: **Ứng dụng hoạt động theo mô hình Desktop Client kết nối trực tiếp cơ sở dữ liệu SQL Server nội bộ tại một cửa hàng, chưa hỗ trợ đồng bộ dữ liệu thời gian thực giữa chuỗi nhiều chi nhánh qua Internet.
- **Chưa có ứng dụng di động cho khách hàng: **Chưa có ứng dụng di động (Mobile App) riêng cho khách hàng chủ nuôi tự đặt lịch Spa hoặc theo dõi thú cưng từ xa; mọi thao tác đặt lịch và chăm sóc hiện thực hiện thông qua nhân viên tại quầy.