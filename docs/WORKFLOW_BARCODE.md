# Cơ Chế & Quy Trình Mã Vạch Nội Bộ EAN-8 (`DKSSSSSC`) & Đa Đơn Vị Tính (R3)

> Tài liệu tham khảo nhanh cho nhóm N07 khi viết báo cáo, làm slide và trả lời phản biện giảng viên.

---

## 1. Cấu trúc Mã vạch nội bộ 8 chữ số — Chuẩn **EAN-8 (`D K SSSSS C`)**

Thay vì dùng chuỗi 13 số dài khó nhớ, hệ thống chuẩn hóa mã vạch nội bộ **8 chữ số** theo chuẩn quốc tế **ISO/IEC 15420 (EAN-8)**:

| Vị trí | Số chữ số | Ý nghĩa | Quy ước thực tế trong N07 |
| :--- | :---: | :--- | :--- |
| **`D`** | 1 số (`1–9`) | **Danh mục hàng** (`DanhMucHang`) | `1`: Thức ăn & Dinh dưỡng (`DM01`) · `2`: Phụ kiện (`DM02`) · `3`: Vệ sinh (`DM03`) · `4`: Thuốc & Y tế (`DM04`) · `5–9`: Mở rộng |
| **`K`** | 1 số (`1–9`) | **Khu vực / Phân khúc kệ** | `1`: Kệ A (Chó) · `2`: Kệ B (Mèo) · `3`: Kệ C (Dùng chung) · `4`: Tủ Y tế · `5`: Kho dự trữ |
| **`SSSSS`** | 5 số (`00001–99999`) | **Số thứ tự sản phẩm** | Mỗi cặp `D × K` chứa tối đa `99.999` SP → toàn cửa hàng chứa tới **`8.100.000` SP** (dư sức ngưỡng `100.000` SP) |
| **`C`** | 1 số (`0–9`) | **Check Digit (GS1 Modulo 10)** | Chữ số kiểm tra phát hiện gõ sai 1 chữ số hoặc lỗi đọc camera |

- **Ví dụ:** `11000013` → Thu ngân nhìn phát hiểu ngay: `1` (Thức ăn) · `1` (Kệ Chó) · `00001` (SP số 1) · `3` (Check Digit).

### Công thức tính Check Digit `C`
Cho 7 chữ số đầu $d_0 d_1 d_2 d_3 d_4 d_5 d_6$:

$$S = 3(d_0 + d_2 + d_4 + d_6) + (d_1 + d_3 + d_5)$$

$$C = (10 - (S \bmod 10)) \bmod 10$$

- Kiểm chứng ví dụ `1100001`: $d_0=1, d_1=1, d_2=0, d_3=0, d_4=0, d_5=0, d_6=1$:
  $$S = 3(1 + 0 + 0 + 1) + (1 + 0 + 0) = 6 + 1 = 7 \Rightarrow C = (10 - 7) \bmod 10 = 3 \Rightarrow \mathbf{11000013}$$
  *(Hệ số trọng số GS1 EAN-8 tính từ phải sang trái trên 7 số đầu: vị trí lẻ nhân 3, vị trí chẵn nhân 1).*

---

## 2. Sơ đồ luồng Nhập kho → In tem → Quét mã chọn ĐVT & Kiểm tra tồn đa đơn vị (R3)

```mermaid
flowchart LR
    A["1. Thủ kho mở NhapSanPhamVaLoHangDialog"] --> B["Chọn Danh mục (D) + Khu vực kệ (K)"]
    B --> C["Tự sinh 1 EAN-8 (DKSSSSSC) / quét mã hãng cho mỗi SanPham"]
    C --> D["Bấm 'Xem tem' -> Lưu tem PNG (EAN-8 / Code 39)"]
    C --> E["Lưu SanPham.maVach (UNIQUE) + QuyDoiDonVi + LoHang vào SQL Server"]
    E --> F["2. Tại quầy POS / Đổi trả [F2]"]
    D -->|"Mở ảnh tem trên ĐT / giấy in"| G["Camera ĐT (Barcode to PC) hoặc máy quét USB"]
    G -->|"Gửi mã + Enter"| H["xuLyQuetBarcode()"]
    H -->|"Chưa có trong cache"| I["Tự reload Catalog còn hạn dùng từ DB"]
    H -->|"Có trong cache"| K{"Số QuyDoiDonVi >= 2?"}
    I --> K
    K -->|"1 ĐVT duy nhất"| L["Kiểm tra tổng tồn cơ sở còn hạn dùng (tất cả dòng cùng SP trong giỏ)"]
    K -->|">= 2 ĐVT"| M["Bật ChonDonViTinhDialog chọn ĐVT (Lon / Túi / Thùng...)"]
    M --> L
    L -->|"Đủ tồn"| N["Thêm/cộng dồn vào giỏ (maSanPham, maQuyDoi) + Beep + Clear ô quét"]
    L -->|"Vượt tồn khả dụng"| O["Cảnh báo vượt tồn quy đổi, chặn thêm quá tồn"]
```

---

## 3. Điểm chạm Code & Hướng dẫn Demo bằng Camera Điện thoại

### Điểm chạm Code (không sửa Shared Kernel)
- `src/gui/NhapSanPhamVaLoHangDialog.java`:
  - `tinhCheckDigitEan8()`, `laMaEan8HopLe()`, `sinhMaVachEan8(d, k, stt)`.
  - `veTemBarcode(maVach, tenSP, giaBan)`: tự chọn chuẩn **EAN-8** (67 modules + guard bars + quiet zone) cho mã 8 số hợp lệ, hoặc **Code 39** cho mã cũ (`893500000001` / `SP001`).
  - `hienThiDialogTemBarcode(...)`: xem trước tem và xuất file `.png`.
- `src/gui/KhoLoHangPanel.java`:
  - `moDialogNhapHang()`: lấy `dialog.getMaVach()` truyền vào `SanPham` khi lưu DB.
  - `moTemBarcodeSanPhamDangChon()`: nút **"Tem mã vạch"** xem/xuất PNG cho bất kỳ sản phẩm nào đã có trong kho.
- `src/dao/SanPhamDAO.java`:
  - `layDanhSachSanPhamCatalogPOS()`: lọc lô hàng còn tồn và chưa hết hạn (`soLuongTon > 0 AND hanSuDung >= CAST(GETDATE() AS DATE)`), trả về `maQuyDoi`, `tyLeQuyDoi`, `tonCoSo` để chuẩn hóa kiểm tra tồn kho đa đơn vị.
- `src/gui/ChonDonViTinhDialog.java`:
  - Popup chọn đơn vị tính (`Lon`, `Túi`, `Thùng`...) khi sản phẩm được quét/chọn có từ `>= 2` quy cách `QuyDoiDonVi`, hiển thị tỷ lệ quy đổi, giá bán, tồn khả dụng theo ĐVT và phần cơ sở còn lại sau khi trừ số lượng đã có trong giỏ.
- `src/gui/BanHangPOSPanel.java` & `src/gui/DoiTraHangPanel.java`:
  - `xuLyQuetBarcode(code)`: nếu không thấy trong catalog cache thì tự đồng bộ từ DB; nếu sản phẩm có `>= 2` ĐVT thì mở `ChonDonViTinhDialog`; cộng dồn số lượng quy đổi về đơn vị cơ sở trên mọi dòng cùng `maSanPham` để chặn vượt tồn khả dụng.

### Hướng dẫn Demo không cần đồ vật lý
1. Vào **Kho & Lô FEFO** → bấm **Thêm Sản phẩm & Lô mới** → chọn Danh mục + Khu vực kệ → hệ thống tự sinh mã EAN-8 (vd `1100015x`).
2. Bấm **Xem tem** → **Lưu ảnh PNG...** (hoặc dùng nút **Tem mã vạch** trên bất kỳ SP nào) → mở ảnh tem trên màn hình điện thoại thứ 2 hoặc in ra giấy.
3. Trên điện thoại quét: cài **Barcode to PC** (kết nối cùng Wi-Fi với laptop cài Barcode to PC Server).
4. Sang tab **Bán hàng POS**, bấm **`F2`** (focus vào ô quét) → dùng điện thoại quét vào ảnh tem → nếu SP có từ 2 ĐVT trở lên, hộp thoại chọn ĐVT bật lên → chọn ĐVT và nhấn `Enter` → sản phẩm nhảy thẳng vào giỏ hàng, kiểm tra đủ tồn kho quy đổi, kêu `beep` và sẵn sàng quét món tiếp theo.

---

## 4. Câu hỏi phản biện giảng viên hay hỏi (Q&A)

- **Q1: Tại sao nhóm chọn 8 chữ số (`DKSSSSSC`) thay vì 13 số EAN-13?**
  > *Trả lời:* EAN-13 dùng cho hàng hóa lưu thông toàn cầu (cần mã quốc gia 3 số + mã doanh nghiệp 4-5 số). Với mã vạch **nội bộ cửa hàng**, 8 chữ số EAN-8 rút ngắn gần một nửa độ dài để thu ngân dễ đọc/gõ tay khi tem bị mờ, nhưng vẫn mã hóa đủ 3 thông tin: Danh mục (`D`), Khu vực kệ (`K`), Số thứ tự (`SSSSS` = 99.999 SP mỗi cặp `D×K`, tổng > 8 triệu SP), kèm Check Digit (`C`) chuẩn GS1 chống gõ nhầm.

- **Q2: Khi sản phẩm có nhiều đơn vị tính (Lon và Thùng 24 Lon) nhưng dùng chung 1 mã vạch, làm sao không bán lố tồn kho?**
  > *Trả lời:* Nhóm giữ đúng **1 `maVach` duy nhất trên bảng `SanPham`**. Khi quét mã, hệ thống tìm tất cả quy cách `QuyDoiDonVi` của sản phẩm đó; nếu có từ 2 ĐVT trở lên thì bật popup `ChonDonViTinhDialog`. Mọi dòng trong giỏ hàng dù khác ĐVT nhưng cùng `maSanPham` đều được quy đổi về **đơn vị cơ sở** (`soLuong * tyLeQuyDoi`) và cộng dồn để đối chiếu với tổng tồn `LoHang` còn hạn sử dụng.

- **Q3: Làm sao quét được mã vạch trên Java Swing mà không cần tích hợp thư viện camera nặng?**
  > *Trả lời:* Cả máy quét USB chuyên dụng lẫn app biến điện thoại thành máy quét (như Barcode to PC) đều hoạt động theo chuẩn **HID Keyboard Wedge**: giải mã hình ảnh thành chuỗi ký tự và gửi phím `Enter` vào ô `JTextField` đang focus (`[F2]` trên POS hoặc ô Mã vạch khi nhập kho). Cách này không cần thêm `.jar` nặng, không phụ thuộc driver camera Windows.

- **Q4: Nếu vừa nhập sản phẩm mới bên Kho xong sang POS quét ngay thì có nhận không?**
  > *Trả lời:* Có. Khi lưu xong bên Kho, `KhoLoHangPanel` gọi `BanHangPOSPanel.dongBoToanBoCatalogVaGiaoDien()`. Ngoài ra trong `xuLyQuetBarcode()`, nếu không tìm thấy mã trong cache `allItems`, hệ thống tự động đồng bộ lại từ SQL Server 1 lần trước khi kết luận không tìm thấy.
