# Kiến trúc lịch

## Hiện trạng

Ứng dụng có module `app`, dùng Kotlin, Jetpack Compose và Material 3. [MainActivity](../app/src/main/java/com/example/calendar_custom/MainActivity.kt) khởi tạo theme và `Scaffold`, hiện đang hiển thị màn hình chào mẫu. Màn hình lịch, trạng thái chọn ngày và lưu trữ sự kiện thuộc phạm vi phát triển sau.

## Thiết kế đề xuất

| Phần | Trách nhiệm |
| --- | --- |
| `MainActivity` | Khởi tạo theme và cung cấp vùng nội dung cho màn hình lịch. |
| `CalendarScreen` | Hiển thị tiêu đề tháng, hàng thứ và lưới ngày. Gửi thao tác chuyển tháng hoặc chọn ngày. |
| `CalendarViewModel` | Quản lý tháng đang xem và ngày được chọn. Dùng `SavedStateHandle` nếu cần khôi phục hai giá trị sau khi hệ thống tái tạo tiến trình. |
| Phép tính lịch | Tạo các ô theo tháng và ngày bắt đầu tuần. Dùng Kotlin thuần để kiểm thử độc lập với giao diện. |

### Luồng trạng thái

1. Màn hình đọc trạng thái từ ViewModel theo vòng đời.
2. Người dùng chuyển tháng hoặc chọn ngày, màn hình chuyển thao tác cho ViewModel.
3. ViewModel cập nhật trạng thái, Compose hiển thị lại dữ liệu tương ứng.

### Quy tắc xử lý ngày

- Biểu diễn tháng đang xem bằng `YearMonth` và ngày được chọn bằng `LocalDate`. Module `app` bật core library desugaring để hỗ trợ các API này trên Android 24–25. Chạy `gradlew.bat :app:connectedDebugAndroidTest` với thiết bị hoặc emulator API 24 và 25 để xác minh.
- `createMonthGrid(month, locale)` trả về thứ tự ngày trong tuần và các hàng gồm bảy ô. Ngày đầu tuần lấy từ `WeekFields.of(locale)`. Các ô ngoài tháng là `null`. Lưới chỉ có đủ số hàng để chứa các ngày trong tháng.
- Xác định ngày hôm nay theo múi giờ của thiết bị. Giữ tháng hiển thị và ngày được chọn là hai phần trạng thái riêng để có thể duyệt tháng mà vẫn giữ lựa chọn.

### Kiểm thử khi triển khai

- `MonthGridTest` kiểm thử tháng Hai năm thường và năm nhuận, chuyển tháng 12 sang tháng 1 và căn lưới theo tuần bắt đầu vào Chủ Nhật hoặc thứ Hai. Chạy `gradlew.bat :app:testDebugUnitTest`.
- Kiểm thử giao diện khi chuyển tháng, chọn ngày và tái tạo màn hình.
