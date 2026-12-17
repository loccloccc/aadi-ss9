# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:**
- **Lớp:**
- **Link repository GitHub:**
- **Hệ điều hành:** Windows
- **Phiên bản Java, Gradle, Node:** Project toolchain Java 17; máy kiểm tra chạy Java/Launcher 25.0.5.1, Gradle 8.14.9, Node v26.13.1, npm 11.20.0

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository
Quy trình thực hiện được tổ chức theo trình tự: đọc quy tắc trong [AGENTS.md](AGENTS.md), đặc tả trong [docs/specs/pawcare.md](docs/specs/pawcare.md) và kế hoạch trong [docs/plans/pawcare.md](docs/plans/pawcare.md); kiểm tra cấu trúc backend/frontend/database; triển khai theo từng Problem; chạy build/test; đối chiếu diff và ghi bằng chứng phân biệt code review, unit test và runtime.

Không tìm thấy một file đề bài gốc riêng trong workspace. Vì vậy phiếu này đối chiếu repository spec và plan, không tuyên bố đã đối chiếu một đề bài gốc không có trong thư mục.

Tài liệu quy ước và triển khai chính:

```text
AGENTS.md
docs/specs/pawcare.md
docs/plans/pawcare.md
sample-agent.diff
pawcare-clinic/database/init.sql
pawcare-clinic/backend/
pawcare-clinic/frontend/
submission.md
```

AI-Driven được sử dụng để phân tích code và tài liệu, phát hiện thiếu/xung đột, tạo thay đổi có mục tiêu và kiểm tra build/diff; mọi kết luận runtime chỉ ghi theo output thực tế, không dùng unit test để thay thế MySQL/API runtime.

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)
Implementation đã có trong backend và frontend:

- `GET /api/stays`: lấy danh sách; repository hỗ trợ sắp xếp ID tăng dần.
- `petName` trim ở service, fuzzy search không phân biệt hoa/thường ở repository.
- `status` hỗ trợ BOOKED/CANCELLED/COMPLETED; status khác được validation.
- `POST /api/stays`: validation tên, kennel, ngày và nights; SMALL 200.000/đêm, LARGE 250.000/đêm; capacity tối đa 4 đơn BOOKED/ngày/type.
- `PUT /api/stays/{id}/cancel`: chỉ BOOKED được hủy, thiếu đơn 404, trạng thái khác 409, không xóa bản ghi.

Kết quả kiểm thử thực tế:

```text
Lệnh backend: C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
Kết quả: BUILD SUCCESSFUL.

StayServiceTest: 22 tests, 0 failures, 0 errors, 0 skipped.
StayControllerTest: 8 tests, 0 failures, 0 errors, 0 skipped.
Tổng: 30 tests, 0 failures, 0 errors.
```

Các test Problem 1 bao gồm tạo đơn SMALL/tính 400000, capacity đầy, ngày trước TODAY, cập nhật hủy, hủy trạng thái sai, missing 404 và controller list/status/create/cancel.

Chưa kiểm chứng runtime MySQL/API Problem 1. `bootRun` không khởi động do MySQL trả `Access denied for user 'root'@'localhost' (using password: NO)`. Vì vậy chưa có HTTP status/response 201/200/400/404/409 thực tế từ server để ghi trong mục này; các behavior trên là kết luận code và unit/MockMvc test, không phải API runtime đã chạy.

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)
Implementation đã có:

- `PUT /api/stays/{id}/reschedule` với body `{ "newCheckInDate": "YYYY-MM-DD" }`.
- Chỉ BOOKED, giới hạn tối đa 2 lần, ngày hợp lệ/khác ngày hiện tại/không trước TODAY, capacity destination theo ngày và kennel type.
- `daysNotice = oldCheckInDate - TODAY`: >=3 miễn phí; 1–2 là 15% totalPrice; 0 là 30%; old date trước TODAY trả 409.
- Cập nhật checkInDate, rescheduleCount, cộng totalFee.
- Reschedule method có `@Transactional`, lưu stay và reschedule log trong cùng transaction.
- Response có `stay`, `fee`, `history`.

Kết quả test thực tế:

```text
Lệnh backend: C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
Kết quả: BUILD SUCCESSFUL.

StayServiceTest: 22 tests, 0 failures, 0 errors, 0 skipped.
StayControllerTest: 8 tests, 0 failures, 0 errors, 0 skipped.

Test reschedule đã chạy bao gồm:
- fee 0%/15%/30%;
- giới hạn lần thứ 3;
- capacity đầy;
- old date quá khứ;
- lưu/cập nhật stay và history ở repository boundary;
- controller response reschedule.
```

Chưa kiểm chứng MySQL/API runtime. Không có output HTTP thực tế hoặc dữ liệu reschedule_logs trong MySQL thật để ghi là đã chạy. Một ví dụ 15% với TODAY 2026-12-20, old date 2026-12-22, totalPrice 400000 cho fee kỳ vọng 60000 chỉ là phép tính theo implementation/test, không phải response server đã nhận.

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)
Implementation đã có:

- `PUT /api/stays/{id}/complete`, optional loyaltyCode.
- Chỉ BOOKED được hoàn tất; missing 404; CANCELLED/COMPLETED 409.
- Không mã = discount 0; PAW10 chỉ nights >=2; mã sai/PAW10 dưới 2 đêm 400.
- PAW10 = 10% totalPrice, làm tròn số nguyên, cap 100000; finalAmount = totalPrice + totalFee - discount.
- `GET /api/stays/report?date=YYYY-MM-DD`; occupancy SMALL/LARGE riêng; completedCount và các tổng completed revenue theo checkInDate.

Kết quả test thực tế:

```text
Lệnh backend: C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
Kết quả: BUILD SUCCESSFUL.

StayServiceTest: 22 tests, 0 failures, 0 errors, 0 skipped.
StayControllerTest: 8 tests, 0 failures, 0 errors, 0 skipped.

Test Problem 3 đã chạy bao gồm:
- PAW10/không mã;
- mã sai và PAW10 một đêm;
- CANCELLED/COMPLETED/missing;
- report ngày 2026-12-29;
- report ngày 2026-12-26;
- occupancy và tổng completed;
- ngày không hợp lệ.
```

Chưa kiểm chứng MySQL/API runtime; chưa có response server thật cho hoàn tất/report. Ví dụ test PAW10 totalPrice 400000, totalFee 30000, discount 40000, finalAmount 390000 là assertion unit test, không phải output HTTP/MySQL runtime.

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi | Hậu quả khi chạy thực tế | Cách sửa đúng |
|---|---|---|---|
| 1 | `sample-agent.diff`, `StayService.cancelStay`: đoạn kiểm tra `stay.getStatus() != StayStatus.BOOKED` bị xóa; code sau đó luôn `stay.setStatus(StayStatus.CANCELLED)`. | Hủy một đơn `CANCELLED` hoặc `COMPLETED` có thể ghi đè trạng thái thành `CANCELLED`, làm sai transition và dữ liệu báo cáo/occupancy. | Khôi phục kiểm tra trạng thái; chỉ đơn `BOOKED` mới được set `CANCELLED` và lưu, trạng thái khác trả HTTP 409; không tìm thấy trả 404. |
| 2 | `sample-agent.diff`, `StayService.rescheduleStay`: `countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` thiếu `kennelType`, dùng tổng capacity của SMALL và LARGE. | Có thể từ chối đổi hợp lệ do capacity loại khác đầy, hoặc cho phép vượt giới hạn 4 của một loại kennel cụ thể, gây quá tải và occupancy sai. | Query theo cả ngày, `stay.kennelType` và trạng thái `BOOKED`, ví dụ `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), BOOKED)`, rồi so với 4 riêng cho SMALL/LARGE. |
| 3 | `sample-agent.diff`, `StayService.rescheduleStay`: tính `daysBefore = DAYS.between(oldCheckInDate, newDate)` thay vì old date trừ `PAWCARE_TODAY`; không tạo/lưu `reschedule_logs` và không thấy `@Transactional` bao stay/history. | Phí có thể sai cơ sở; history rỗng/không persistent; cập nhật stay/history có thể nửa vẹn. Ví dụ TODAY 2026-12-20, old 2026-12-22, new 2026-12-20: diff tính -2 và có thể rơi nhánh 0% thay vì đề bài daysNotice=2 và fee 15%. | Tính fee theo oldCheckInDate-TODAY, áp đúng nhánh, lưu reschedule_logs và dùng transaction bao cập nhật stay/history. |

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git
Git log mới nhất:

```text
a597323 feat: add stay completion and daily report UI
853e2c1 feat: add stay cancellation and rescheduling UI
0e3d78e feat: integrate stay creation and listing frontend
075a181 feat: implement stay completion and daily report
7bcdec7 docs: document sample agent diff review
c83014c feat: implement stay management and rescheduling
209c3a4 docs: add PawCare agent rules spec and plan
52e4814 chore: initial starter kit
```

Frontend build thực tế:

```text
Lệnh: cd pawcare-clinic/frontend && npm run build
Kết quả: vite build thành công; 31 modules transformed.
Tạo index.html và bundle assets.
```

Backend build/test thực tế:

```text
C:\Gradle\gradle-8.14.9\bin\gradle.bat test build
Kết quả: BUILD SUCCESSFUL.

C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
Kết quả: 30 tests, 0 failures, 0 errors.
```

Trạng thái Git kiểm tra:

```text
git status --short:
 M submission.md

submission.md đang modified; working tree không được tuyên bố clean.
git diff --check: không có whitespace error; có cảnh báo line-ending LF→CRLF ở working copy.
git diff -- sample-agent.diff: không có thay đổi.
```

---

## 7. Bằng chứng Task 1 – Database và Backend Foundation

```text
Database/init.sql:
- tạo/cập nhật bảng stays và các cột total_fee, reschedule_count, discount, final_amount;
- tạo reschedule_logs;
- seed/giữ 9 đơn mẫu bằng điều kiện không trùng.

Backend foundation:
- Entity/Repository Stay và RescheduleLog;
- application cấu hình datasource/JPA và pawcare.today.

Lệnh build:
C:\Gradle\gradle-8.14.9\bin\gradle.bat test build
Kết quả: BUILD SUCCESSFUL.

Lệnh khởi động:
C:\Gradle\gradle-8.14.9\bin\gradle.bat bootRun
Kết quả: thất bại; MySQL trả Access denied for user 'root'@'localhost'
(using password: NO).

Schema/seed/MySQL runtime, health và persistence restart chưa kiểm chứng.
```

---

## 8. Bằng chứng Task 2 – Problem 1: Order Management API

```text
Các API implementation:
GET /api/stays
POST /api/stays
PUT /api/stays/{id}/cancel

Kết quả kiểm thử mới nhất:
C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
BUILD SUCCESSFUL.
StayServiceTest: 22 tests.
StayControllerTest: 8 tests.
Tổng: 30 tests, 0 failures, 0 errors.

Các test thuộc Problem 1 bao gồm create, capacity, date, cancel
và controller list/status/create/cancel.

Chưa có MySQL/API runtime: bootRun bị Access denied
for user 'root'@'localhost' (using password: NO).
Các test trên không thay thế kiểm thử HTTP/MySQL thật.
```

---

## 9. Bằng chứng Task 3 – Problem 2: Reschedule Booking

```text
API implementation:
PUT /api/stays/{id}/reschedule

Kết quả kiểm thử mới nhất:
C:\Gradle\gradle-8.14.9\bin\gradle.bat test --rerun-tasks
BUILD SUCCESSFUL.
StayServiceTest: 22 tests.
StayControllerTest: 8 tests.
Tổng: 30 tests, 0 failures, 0 errors.

Test reschedule bao gồm fee 0/15/30%, giới hạn lần, capacity,
old date quá khứ, repository boundary và controller response.

Chưa có MySQL/API runtime hoặc persistence reschedule_logs thật:
bootRun bị Access denied for user 'root'@'localhost'
(using password: NO).
```

---

## 10. Task 4 – Phản biện `sample-agent.diff`

Đã đối chiếu toàn bộ nội dung [sample-agent.diff](sample-agent.diff) với [AGENTS.md](AGENTS.md), [docs/specs/pawcare.md](docs/specs/pawcare.md), [docs/plans/pawcare.md](docs/plans/pawcare.md) và code backend hiện tại.

### Lỗi 1 – `cancelStay` cho phép hủy lại đơn không ở trạng thái BOOKED

**Vị trí:** `sample-agent.diff`, hunks đầu, `StayService.cancelStay`, diff xóa check `stay.getStatus() != StayStatus.BOOKED` rồi luôn set `StayStatus.CANCELLED`.

**Code đang làm sai:** CANCELLED/COMPLETED có thể được ghi đè thành CANCELLED thay vì bị từ chối.

**Vì sao nghiêm trọng:** Vi phạm transition trạng thái, có thể làm sai occupancy và báo cáo.

**Tình huống thực tế:** Staff gọi hủy một đơn đã COMPLETED.

**Hậu quả:** Dữ liệu trạng thái/báo cáo không nhất quán.

**Cách sửa:** Khôi phục check chỉ BOOKED được hủy; trạng thái khác 409, thiếu 404.

### Lỗi 2 – Capacity reschedule gộp SMALL và LARGE

**Vị trí:** `sample-agent.diff`, `StayService.rescheduleStay`, `countByCheckInDateAndStatus(newDate, StayStatus.BOOKED)` không lọc `kennelType`.

**Code đang làm sai:** Tổng capacity hai loại được dùng như một ngưỡng chung.

**Vì sao nghiêm trọng:** Có thể từ chối hợp lệ hoặc cho phép vượt capacity riêng của một loại.

**Tình huống thực tế:** SMALL đổi sang ngày đã đầy LARGE nhưng còn chỗ SMALL; hoặc tổng đơn của hai loại làm sai giới hạn từng loại.

**Hậu quả:** Occupancy/cho phép đặt sai.

**Cách sửa:** Count theo ngày + kennelType + status và so với 4 riêng từng loại.

### Lỗi 3 – Khối reschedule sai cơ sở phí và tính nhất quán lịch sử

**Vị trí:** `sample-agent.diff`, `StayService.rescheduleStay`, `daysBefore = ChronoUnit.DAYS.between(oldCheckInDate, newCheckInDate)` và `RescheduleResponse(..., List.of())`.

**Code đang làm sai:** Có ba vi phạm:

1. Phí tính theo oldDate-newDate thay vì oldDate-TODAY.
2. Không lưu reschedule_logs/history persistent.
3. Không thấy transaction bao stay và history.

**Vì sao nghiêm trọng:** Phí có thể sai, lịch sử thiếu/sau restart không có, cập nhật stay/history có thể nửa vẹn.

**Tình huống thực tế:** TODAY 2026-12-20, old 2026-12-22, new 2026-12-20: đề bài daysNotice=2 và fee 15%; diff tính -2 và có thể rơi nhánh 0%.

**Hậu quả:** Thu phí sai, audit/history thiếu, dữ liệu nửa vẹn.

**Cách sửa:** Tính theo oldDate-TODAY, áp fee 0/15/30 đúng, lưu reschedule_log đầy đủ và transaction cho stay/history.

`sample-agent.diff` không được sửa.
