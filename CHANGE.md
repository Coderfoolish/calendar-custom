# Nhật ký thay đổi

## 2026-11-26

- Thêm danh sách sự kiện theo ngày cùng thao tác thêm, sửa, xóa và lưu bền vững trong SQLite.

- Lưu tháng đang xem và ngày đã chọn bằng `SavedStateHandle`. Kiểm thử luồng mở lịch, chọn ngày, chuyển tháng và tái tạo `MainActivity`.

- Hiển thị `CalendarScreen` trong `MainActivity` với lưới tháng, nút chuyển tháng và dấu hiệu riêng cho hôm nay và ngày được chọn. Thêm kiểm thử Compose cho việc giữ ngày đã chọn khi chuyển tháng.

- Bật core library desugaring cho `YearMonth` và `LocalDate` với `minSdk 24`.
- Thêm bài kiểm thử trên thiết bị cho ngày nhuận và chuyển tháng qua năm mới.
- Thêm bộ tạo lưới tháng theo locale và unit test cho tháng Hai, chuyển năm và ngày đầu tuần.
- Thêm `CalendarViewModel` để giữ ngày đã chọn khi chuyển tháng và lấy ngày hôm nay theo múi giờ thiết bị.

## 2026-11-25

- Thêm [AGENT.md](AGENT.md) hướng dẫn làm việc với dự án và cập nhật tài liệu.
- Tạo [mục lục tài liệu](docs/README.md) và ghi lại [hiện trạng cùng kiến trúc đề xuất cho lịch](docs/ARCHITECTURE.md).
- Khởi tạo nhật ký thay đổi. Thêm mục mới ở đầu nhật ký, ghi ngày và tóm tắt thay đổi.
