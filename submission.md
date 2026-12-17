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
| 1 | `sample-agent.diff`, `StayService.cancelStay`: đoạn kiểm tra `stay.getStatus() != StayStatus.BOOKED` bị xóa; code sau đó luôn `stay.setStatus(StayStatus.CANCELLED)`. | Hủy một đơn `CANCELLED` hoặc `COMPLETED` có thể ghi đè trạng thái thành `CANCELLED`, làm sai transition và dữ liệu báo cáo/occupancy. | Khôi phục kiểm tra trạng thái; chỉ đơn `BOOKED` mới được set `CANCELLED` và lưu, trạng thái khác trả HTTP 409; không tìm thấy trả 404. |
| 2 | `sample-agent.diff`, `StayService.rescheduleStay`: `countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` thiếu `kennelType`, dùng tổng capacity của SMALL và LARGE. | Có thể từ chối đổi hợp lệ do capacity loại khác đầy, hoặc cho phép vượt giới hạn 4 của một loại kennel cụ thể, gây quá tải và occupancy sai. | Query theo cả ngày, `stay.kennelType` và trạng thái `BOOKED`, ví dụ `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), BOOKED)`, rồi so với 4 riêng cho SMALL/LARGE. |
| 3 | `sample-agent.diff`, `StayService.rescheduleStay`: tính `daysBefore = DAYS.between(oldCheckInDate, newCheckInDate)` thay vì old date trừ `PAWCARE_TODAY`; không tạo/lưu `reschedule_logs` và không thấy `@Transactional` bao stay/history. | Phí có thể sai (ví dụ TODAY 2026-12-20, old 2026-12-22, new 2026-12-20: đề yêu cầu 15%, diff tính -2 và có thể rơi nhánh 0%); history rỗng/mất sau restart; lưu stay/history có thể nửa vẹn. | Tính `daysNotice = DAYS.between(PAWCARE_TODAY, oldCheckInDate)`, áp đúng nhánh 0/15%/30%; lưu reschedule log; đóng gói cập nhật stay và lưu history trong `@Transactional` để commit/rollback nhất quán. |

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

---

## 10. Task 4 – Phản biện `sample-agent.diff`

Đã đối chiếu toàn bộ nội dung [sample-agent.diff](/D:/RA/AIDD/student-pack/starter-kit/starter-kit/sample-agent.diff) với:
- [AGENTS.md](/D:/RA/AIDD/student-pack/starter-kit/starter-kit/AGENTS.md)
- [đặc tả PawCare](/D:/RA/AIDD/student-pack/starter-kit/starter-kit/docs/specs/pawcare.md)
- [kế hoạch PawCare](/D:/RA/AIDD/student-pack/starter-kit/starter-kit/docs/plans/pawcare.md)
- code backend hiện tại tại [StayService.java](/D:/RA/AIDD/student-pack/starter-kit/starter-kit/pawcare-clinic/backend/src/main/java/com/pawcare/service/StayService.java)

### Lỗi 1 – `cancelStay` cho phép hủy lại đơn không ở trạng thái BOOKED

**Vị trí:** `sample-agent.diff`, hunks đầu, `backend/src/main/java/com/pawcare/service/StayService.java`, phương thức `cancelStay`, các dòng diff mới tương ứng khoảng 6-13. Trong diff, đoạn kiểm tra trạng thái:
`if (stay.getStatus() != StayStatus.BOOKED) ...` bị xóa; sau đó code luôn đặt `StayStatus.CANCELLED`.

**Code đang làm sai điều gì:** `cancelStay` không còn chặn `CANCELLED` và `COMPLETED`; mọi đơn được tìm thấy đều được ghi đè thành `CANCELLED`.

**Vì sao nghiêm trọng:** Đặc tả bắt buộc chỉ đơn `BOOKED` mới được hủy; `CANCELLED`/`COMPLETED` hủy lại phải trả HTTP 409. Đây là vi phạm trực tiếp transition trạng thái và có thể làm sai trạng thái kinh doanh.

**Tình huống thực tế:** Staff gọi hủy một đơn đã `COMPLETED`.

**Hậu quả:** Đơn hoàn tất bị chuyển ngược về `CANCELLED`, dữ liệu báo cáo/đơn hàng không nhất quán, occupancy và kết quả tài chính có thể bị tính sai; API không còn phản ánh trạng thái hợp lệ.

**Cách sửa đúng:** Khôi phục check trước khi đổi trạng thái:
`if (stay.getStatus() != StayStatus.BOOKED) throw 409`; chỉ khi `BOOKED` mới set `CANCELLED` và lưu. Trả 404 nếu không tìm thấy.

### Lỗi 2 – Capacity reschedule gộp SMALL và LARGE

**Vị trí:** `sample-agent.diff`, hunks reschedule, `StayService.rescheduleStay`, đoạn:
`countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` và `usedCapacity >= MAX_CAPACITY_PER_TYPE`.

**Code đang làm sai điều gì:** Repository query chỉ lọc theo ngày và trạng thái, không lọc `kennelType` của đơn hiện tại. Điểm chặn này dùng tổng đơn `BOOKED` của cả SMALL và LARGE cho cùng ngày như một capacity chung.

**Vì sao nghiêm trọng:** Đề bài quy định capacity riêng cho mỗi `(check-in date, kennel type)`, mỗi loại tối đa 4. Query diff không biểu diễn điều kiện loại chuồng.

**Tình huống thực tế:** Ngày X đã có 4 đơn LARGE `BOOKED`, nhưng đơn SMALL muốn đổi sang ngày X. Query tổng có thể từ chối sai dù capacity SMALL còn trống; ngược lại 3 SMALL + 2 LARGE = 5 có thể làm logic tổng sai theo giới hạn từng loại.

**Hậu quả:** Từ chối đặt đổi lịch hợp lệ hoặc cho phép vượt capacity của một loại cụ thể, làm sai occupancy và dẫn đến quá tải chuồng.

**Cách sửa đúng:** Query theo cả ngày, kennel type và trạng thái, ví dụ `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), BOOKED)`, rồi so với 4; SMALL và LARGE phải được kiểm tra độc lập.

### Lỗi 3 – Khối reschedule không tuân thủ cơ sở phí và tính nhất quán lịch sử

**Vị trí:** `sample-agent.diff`, `StayService.rescheduleStay`, đoạn tính phí:
`daysBefore = ChronoUnit.DAYS.between(stay.getCheckInDate(), newDate)`; sau đó cập nhật stay và `return new RescheduleResponse(stay, fee, List.of())`.

**Code đang làm sai điều gì:** Có ba vi phạm riêng trong khối reschedule:

1. **Sai cơ sở tính phí:** Diff tính `oldCheckInDate -> newCheckInDate`, trong khi đề bài bắt buộc tính `daysNotice = oldCheckInDate - PAWCARE_TODAY`. Ví dụ ngắn: với `PAWCARE_TODAY = 2026-12-20`, `oldCheckInDate = 2026-12-22`, `newCheckInDate = 2026-12-20`, đề bài cho `daysNotice = 2`, vì vậy fee = 15% `totalPrice`; diff tính `ChronoUnit.DAYS.between(oldDate, newDate) = -2`, rơi vào nhánh mặc định 0% thay vì 15%.

2. **Không lưu history:** Diff không tạo/lưu bản ghi `reschedule_logs`, không có repository history và trả `List.of()` thay vì lịch sử persistent.

3. **Không bảo đảm transaction:** Diff không thể hiện `@Transactional` bao quát cập nhật stay và lưu history; việc lưu stay/history không được bảo đảm nhất quán trong cùng transaction.

**Vì sao nghiêm trọng:** Tính phí sai làm sai số tiền mà nhân viên thu hoặc báo cáo; thiếu history làm mất audit trail sau restart; thiếu transaction có thể để stay đổi ngày nhưng history không được lưu, hoặc ngược lại tạo dữ liệu nửa vẹn.

**Tình huống thực tế:** Nhân viên đổi một đơn có ngày nhận 2026-12-22 sang ngày hôm nay 2026-12-20. Theo đề bài đơn phải chịu 15% `totalPrice`, nhưng diff có thể ghi fee 0 do oldDate-newDate là -2 và rơi nhánh mặc định.

**Hậu quả:** Người dùng bị tính sai phí, dữ liệu lịch sử thay đổi thiếu hoặc rỗng, và cập nhật đơn có thể không khớp với history sau lỗi hệ thống/restart.

**Cách sửa đúng:** Tính `daysNotice = ChronoUnit.DAYS.between(today, oldCheckInDate)` từ cấu hình `pawcare.today`; reject old date < TODAY, áp đúng nhánh >=3 là 0, 1-2 là 15%, 0 là 30%, làm tròn integer VND. Bổ sung lưu history bắt buộc với old/new/daysNotice/fee/actionDate. Bao `@Transactional` quanh cập nhật stay và lưu history để cả hai commit/rollback cùng nhau, rồi truy xuất history đầy đủ để trả response.

## Kết luận Task 4

3 lỗi nghiêm trọng được xác định trực tiếp từ diff là: (1) bỏ guard hủy trạng thái, (2) query capacity không phân loại kennel, (3) khối reschedule sai cơ sở phí và thiếu persistence/history nhất quán. Không có sửa code backend/frontend. `sample-agent.diff` không được chỉnh sửa.

---

## 11. Bằng chứng Problem 3 – Completion và Daily Report

```text
Lệnh build: C:\Gradle\gradle-8.14.9\bin\gradle.bat build
Kết quả build cuối: BUILD SUCCESSFUL.
JUnit: 30 tests (22 service + 8 controller), 0 failures, 0 errors, 0 skipped.

Lệnh thử khởi động:
C:\Gradle\gradle-8.14.9\bin\gradle.bat bootRun
Kết quả: backend không khởi động được do MySQL trả Access denied
for user 'root'@'localhost' (using password: NO).

Các test Problem 3 hiện tại là unit/service với Mockito và controller MockMvc
standalone; chưa có kết nối MySQL thành công nên không tuyên bố đã kiểm thử
persistence/API với MySQL thật.
```