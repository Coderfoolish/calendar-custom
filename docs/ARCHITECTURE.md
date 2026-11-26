# Kiến trúc lịch

## Hiện trạng

Ứng dụng có module `app`, dùng Kotlin, Jetpack Compose và Material 3. [MainActivity](../app/src/main/java/com/example/calendar_custom/MainActivity.kt) khởi tạo theme và `Scaffold`, hiển thị `CalendarScreen` và thu thập trạng thái theo vòng đời. Màn hình dùng logic lưới tháng và `CalendarViewModel`. Màn hình hiển thị sự kiện của ngày được chọn và lưu chúng cục bộ.

## Các thành phần

| Phần | Trách nhiệm |
| --- | --- |
| `MainActivity` | Khởi tạo theme và cung cấp vùng nội dung cho màn hình lịch. |
| `CalendarScreen` | Hiển thị tiêu đề tháng, hàng thứ và lưới ngày. Gửi thao tác chuyển tháng hoặc chọn ngày. Viền đánh dấu hôm nay và màu nền đánh dấu ngày được chọn. |
| `CalendarViewModel` | Quản lý tháng đang xem, ngày được chọn và hôm nay trong một `StateFlow`. Mặc định chọn hôm nay và hiển thị tháng hiện tại. Chuyển tháng giữ nguyên ngày đã chọn. |
| `CalendarEvents` | Hiển thị sự kiện của ngày đã chọn và cung cấp thao tác thêm, sửa, xóa. |
| `CalendarEventStore` | Lưu mã, ngày ISO và tiêu đề trong SQLite. Thao tác đọc và ghi chạy trên dispatcher I/O. |
| Phép tính lịch | Tạo các ô theo tháng và ngày bắt đầu tuần. Dùng Kotlin thuần để kiểm thử độc lập với giao diện. |

### Luồng trạng thái

1. Màn hình đọc trạng thái từ ViewModel theo vòng đời.
2. Người dùng chuyển tháng hoặc chọn ngày, màn hình chuyển thao tác cho ViewModel.
3. ViewModel cập nhật trạng thái, Compose hiển thị lại dữ liệu tương ứng.
4. Phần sự kiện đọc dữ liệu theo ngày được chọn. Sau khi ghi thành công, kho sự kiện phát tín hiệu để tải lại danh sách.

### Quy tắc xử lý ngày

- Biểu diễn tháng đang xem bằng `YearMonth` và ngày được chọn bằng `LocalDate`. Module `app` bật core library desugaring để hỗ trợ các API này trên Android 24–25. Chạy `gradlew.bat :app:connectedDebugAndroidTest` với thiết bị hoặc emulator API 24 và 25 để xác minh.
- `createMonthGrid(month, locale)` trả về thứ tự ngày trong tuần và các hàng gồm bảy ô. Ngày đầu tuần lấy từ `WeekFields.of(locale)`. Các ô ngoài tháng là `null`. Lưới chỉ có đủ số hàng để chứa các ngày trong tháng.
- ViewModel lấy ngày hôm nay theo múi giờ hiện tại của thiết bị. `MainActivity` gọi `refreshToday()` trong `onResume()` để cập nhật hôm nay mà vẫn giữ tháng đang xem và ngày đã chọn.

### Kiểm thử khi triển khai

- `MonthGridTest` kiểm thử tháng Hai năm thường và năm nhuận, chuyển tháng 12 sang tháng 1 và căn lưới theo tuần bắt đầu vào Chủ Nhật hoặc thứ Hai. Chạy `gradlew.bat :app:testDebugUnitTest`.
- `CalendarViewModel` lưu tháng hiển thị và ngày đã chọn dưới dạng chuỗi ISO trong `SavedStateHandle`. Khi được tạo lại, ViewModel khôi phục hai giá trị này và tính lại hôm nay theo múi giờ thiết bị. Unit test dùng một ViewModel mới với dữ liệu đã lưu để kiểm tra khôi phục.
- `CalendarScreenTest` mở `MainActivity`, chọn ngày, chuyển tháng và tái tạo Activity. Bài kiểm thử xác nhận tháng đang xem và ngày đã chọn vẫn được giữ. `CalendarEventsTest` kiểm tra thêm, sửa và xóa trong giao diện. `CalendarEventStoreTest` kiểm tra lưu bền vững sau khi mở lại cơ sở dữ liệu và cô lập dữ liệu theo ngày. Chạy `gradlew.bat :app:connectedDebugAndroidTest` để kiểm tra trên thiết bị.
