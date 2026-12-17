# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:**
- **Lớp:**
- **Link repository GitHub:**
- **Hệ điều hành:** (Windows / macOS)
- **Phiên bản Java, Gradle, Node:**

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository
Liệt kê đường dẫn các tệp quy ước, phân tích/đặc tả và kế hoạch bạn đã tạo trong repository:

```text
(Ghi ngắn gọn tại đây)
```

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)
Dán đầu vào và kết quả chạy thực tế (cả ca thành công lẫn ca lỗi biên như tìm `" milo "`, trạng thái sai, đầy 4 chuồng, huỷ đơn đã huỷ):

```text
(Dán kết quả tại đây)
```

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)
Dán đầu vào và kết quả chạy thực tế (phí 0%, phí 15%, phí 30%, chặn lần 3, chặn đầy 4 chỗ cùng loại, lịch sử đổi):

```text
(Dán kết quả tại đây)
```

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)
Dán đầu vào và kết quả chạy thực tế (hoàn tất đơn #2 có PAW10, từ chối mã sai/đơn 1 đêm, báo cáo ngày 2026-12-29 & 2026-12-26):

```text
(Dán kết quả tại đây)
```

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi | Hậu quả khi chạy thực tế | Cách sửa đúng |
|---|---|---|---|
| 1 | | | |
| 2 | | | |
| 3 | | | |

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git
Dán kết quả `git log --oneline`, `git diff --stat` (hoặc `git log --stat -n 3`), `git status` và kết quả `npm run build` ở `frontend/`:

```text
(Dán kết quả tại đây)
```

---

## 7. Bằng chứng Task 1 – Database và Backend Foundation

```text
Lệnh: C:\Gradle\gradle-8.14.9\bin\gradle.bat build
Kết quả: BUILD SUCCESSFUL; 5 actionable tasks, 5 executed.

Lệnh khởi động backend: C:\Gradle\gradle-8.14.9\bin\gradle.bat bootRun
Kết quả: backend không khởi động được do kết nối MySQL mặc định bị từ chối
quyền truy cập cho root@localhost (không dùng password).

MySQL CLI không có trong PATH và Docker daemon không khả dụng trong phiên làm việc,
nên init.sql và dữ liệu chạy thật chưa được thực thi/xác nhận trong Task này.
```

---

## 8. Bằng chứng Task 2 – Problem 1: Order Management API

```text
Lệnh: C:\Gradle\gradle-8.14.9\bin\gradle.bat build
Kết quả: BUILD SUCCESSFUL.
Test JUnit: 10 tests, 0 failures, 0 errors, 0 skipped
(6 service tests + 4 controller tests).

Lệnh thử khởi động: C:\Gradle\gradle-8.14.9\bin\gradle.bat bootRun
Kết quả: backend không khởi động được do MySQL trả Access denied
for user 'root'@'localhost' (using password: NO).

Do đó API không được tuyên bố đã kiểm thử với MySQL thật.
Các test hiện tại kiểm thử service/repository boundary bằng Mockito
và controller/mapping bằng MockMvc standalone, không thay thế kiểm thử MySQL runtime.
```

---

## 9. Bằng chứng Task 3 – Problem 2: Reschedule Booking

```text
Lệnh: C:\Gradle\gradle-8.14.9\bin\gradle.bat build
Kết quả lần build cuối: BUILD SUCCESSFUL.
Test JUnit: 18 tests (13 service + 5 controller),
0 failures, 0 errors, 0 skipped.

Lệnh thử khởi động:
C:\Gradle\gradle-8.14.9\bin\gradle.bat bootRun
Kết quả: backend không khởi động được do MySQL trả Access denied
for user 'root'@'localhost' (using password: NO).

Do đó API reschedule và reschedule_logs chưa được tuyên bố đã kiểm thử
với MySQL thật. Các test là unit/service và MockMvc standalone,
không thay thế kết nối/schema/persistence runtime MySQL.
```