# Hôm nay

Ứng dụng Android quản lý việc cần làm, gọn và dễ nhìn, kèm widget màn hình chính.

## Tính năng

- **Gõ nhanh một dòng**: `Họp nhóm mai 9h !cao #công-việc` tự hiểu ngày mai, 9 giờ, ưu tiên cao, nhãn "công việc".
  Hiểu `nay`, `mai`, `mốt`, `tuần sau`, `thứ 2`…`thứ 7`, `CN`, `20/12`, `9h`, `9h30`, `14:00`, `!cao` `!vừa` `!thấp`, `#nhãn`.
- **Danh sách chia nhóm**: Quá hạn, Hôm nay, Sắp tới, Không có hạn, Đã xong (thu gọn được).
- Mỗi việc có ưu tiên (chấm màu), nhãn, ghi chú, việc con. Tìm kiếm và lọc theo nhãn.
- Tick xong, xoá, sửa đều có **Hoàn tác**.
- **Sắp tới**: dải 14 ngày tới (chạm một ngày để nhảy tới), lịch việc theo từng ngày từ ngày mai trở đi.
- **Tổng quan**: vòng tiến độ hôm nay, 3 việc kế tiếp (tick ngay), cảnh báo quá hạn, cột 7 ngày, chuỗi ngày làm việc.
- Chế độ tối tự động theo máy.

## Widget

| Widget | Cỡ | Nội dung |
|---|---|---|
| Tiến độ hôm nay | 2×2 | Vòng phần trăm, số việc xong, số việc quá hạn |
| Việc hôm nay | 4×2 đến 4×4 | Vòng tiến độ, các việc kế tiếp (chạm để đánh dấu xong), cột 7 ngày khi đủ cao |

Thêm widget: trong app, thẻ Tổng quan > "Đặt cỡ lớn"/"Đặt cỡ nhỏ", hoặc nhấn giữ màn hình chính > Tiện ích > Hôm nay.

## Cài và cập nhật qua Obtainium

1. Trong Obtainium bấm **Add App**, dán `https://github.com/Mrhieu2598/list-todo`, bấm Add.
2. Obtainium tải APK từ mục Releases. Mỗi lần có commit mới lên nhánh `main`, GitHub Actions tự build và tạo bản phát hành mới, Obtainium sẽ báo cập nhật.

Bản phát hành được ký bằng một khoá cố định nằm trong repo (`signing/homnay.jks`, mật khẩu trong workflow) để bản mới cài đè được bản cũ. Khoá này công khai, chỉ dùng cho app cá nhân.

## Mở bằng Android Studio

File > Open, chọn thư mục này, bấm Run. Yêu cầu Android 8.0 (API 26) trở lên.

## Cấu trúc mã

- `data/`: việc (`Task`), lưu tệp JSON (`Repo`), hiểu câu gõ nhanh (`QuickParse`), số liệu tiến độ (`Stats`), việc mẫu.
- `ui/`: Jetpack Compose, gồm Tổng quan, Danh sách, bảng sửa việc.
- `widget/`: 2 widget Jetpack Glance; vòng tiến độ và cột tuần được vẽ thành ảnh.
