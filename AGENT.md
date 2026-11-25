# Hướng dẫn làm việc với Calendar Custom

- Mã ứng dụng nằm trong module `app`, package `com.example.calendar_custom`. Giao diện dùng Kotlin, Jetpack Compose và Material 3.
- Đọc [kiến trúc lịch](docs/ARCHITECTURE.md) trước khi thay đổi cách tính ngày, trạng thái màn hình hoặc luồng tương tác. Cập nhật tài liệu khi cách triển khai thay đổi.
- Giữ phép tính ngày ở Kotlin thuần để có thể kiểm thử độc lập. Dùng một nguồn trạng thái cho tháng hiển thị và ngày được chọn.
- Với thay đổi về ngày tháng, kiểm tra chuyển tháng qua giao thừa, tháng Hai năm nhuận và cách xác định ngày đầu tuần. Giữ tương thích với `minSdk 24`.
- Ghi các thay đổi đáng chú ý vào [CHANGE.md](CHANGE.md). Xem [mục lục tài liệu](docs/README.md) khi thêm tài liệu mới.
