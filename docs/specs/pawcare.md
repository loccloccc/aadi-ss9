# PawCare Clinic — Functional Specification

## 1. Project Goal

Build an internal pet-stay management application for PawCare Clinic.

The system allows clinic staff to manage pet-stay orders, including creating, viewing, filtering, cancelling, rescheduling, completing orders, and viewing daily reports.

## 2. Technology and Architecture

- Backend: Java 17+, Spring Boot 3, Gradle.
- Database: MySQL 8.
- Frontend: React and Vite.
- Backend port: 8080.
- Frontend port: 5173.
- All order and rescheduling history data must be persisted in MySQL.
- Frontend must communicate with the backend through HTTP APIs.

## 3. Shared Business Rules

### 3.1. Business Date

- Default business date: `2026-12-20`.
- The application reads `PAWCARE_TODAY` from the environment when configured.
- If the environment variable is absent, use `2026-12-20`.
- All date-based business rules must use this business date.

### 3.2. Kennel Types and Pricing

| Kennel type | Price per night | Capacity |
|---|---:|---:|
| SMALL | 200,000 VND | 4 |
| LARGE | 250,000 VND | 4 |

- Capacity is calculated separately for each check-in date and kennel type.
- Only BOOKED orders occupy capacity.
- CANCELLED and COMPLETED orders do not occupy capacity.

### 3.3. Order Status

Supported statuses:
- BOOKED
- CANCELLED
- COMPLETED

Status transitions:

| Current status | Operation | Result |
|---|---|---|
| BOOKED | Cancel | CANCELLED |
| BOOKED | Complete | COMPLETED |
| BOOKED | Reschedule | BOOKED, updated date |
| CANCELLED | Cancel/Complete/Reschedule | HTTP 409 |
| COMPLETED | Cancel/Complete/Reschedule | HTTP 409 |

A missing order must return HTTP 404.

## 4. Problem 1 — Order Management

### 4.1. List Orders

The system must:
- Retrieve orders from MySQL.
- Sort orders by ID in ascending order.
- Support fuzzy pet-name filtering.
- Ignore leading and trailing whitespace in the search keyword.
- Perform case-insensitive matching.
- Support filtering by status: BOOKED, CANCELLED, COMPLETED.

Invalid status filter:
- Return HTTP 400.
- Response must contain an `error` field.

### 4.2. Create Order

Required input:
- petName
- ownerName
- kennelType
- checkInDate
- nights

Validation:
- petName must not be empty.
- ownerName must not be empty.
- kennelType must be SMALL or LARGE.
- checkInDate must use YYYY-MM-DD format.
- checkInDate must be a real calendar date.
- checkInDate must be greater than or equal to TODAY.
- nights must be an integer from 1 through 30.

Pricing:
- SMALL: 200,000 VND per night.
- LARGE: 250,000 VND per night.
- `totalPrice = pricePerNight * nights`.

Capacity:
- Maximum 4 BOOKED orders for each check-in date and kennel type.
- If capacity is full, return HTTP 409.
- Capacity must be checked before creating the order.

Success:
- Persist the order with BOOKED status.
- Return HTTP 201.
- Response includes the created order and calculated totalPrice.

Validation failure:
- Return HTTP 400 with an `error` field.

### 4.3. Cancel Order

Input:
- Order ID.

Rules:
- Missing order: HTTP 404.
- Only BOOKED orders can be cancelled.
- CANCELLED or COMPLETED order: HTTP 409.
- Do not delete the database row.
- Update status to CANCELLED.

Success:
- Return HTTP 200.
- Response includes the updated order.

## 5. Problem 2 — Rescheduling

### 5.1. Reschedule Rules

Only BOOKED orders can be rescheduled.

- Missing order: HTTP 404.
- CANCELLED or COMPLETED order: HTTP 409.
- New date must use YYYY-MM-DD.
- New date must be a real calendar date.
- New date must differ from the current check-in date.
- New date must be greater than or equal to TODAY.
- Invalid date: HTTP 400.
- An order can be rescheduled at most twice.
- A third rescheduling attempt returns HTTP 409.
- Capacity for the new date and kennel type must not exceed 4 BOOKED orders.

The order's original kennel type and number of nights remain unchanged.

### 5.2. Rescheduling Fee

Calculate notice days using:

`daysNotice = oldCheckInDate - TODAY`

Fee rules:
- daysNotice >= 3: 0 VND.
- daysNotice = 1 or 2: 15% of totalPrice.
- daysNotice = 0: 30% of totalPrice.
- daysNotice < 0: reject with HTTP 409.

Round the fee to an integer VND amount.

### 5.3. Persistence

When rescheduling succeeds:
- Update checkInDate.
- Increment rescheduleCount.
- Add the fee to totalFee.
- Save a rescheduling history record.

Each history record must contain:
- oldCheckInDate
- newCheckInDate
- daysNotice
- fee
- actionDate

History must be stored in MySQL and remain available after application restart.

### 5.4. Response and UI

Successful rescheduling:
- Return HTTP 200.
- Include the updated order.
- Include the fee for this rescheduling operation.
- Include the complete rescheduling history.

The frontend must allow staff to:
- Select a new check-in date.
- View the rescheduling fee.
- View rescheduling history.
- See success and error messages.

## 6. Problem 3 — Completion and Daily Report

### 6.1. Complete Order

Input:
- Order ID.
- Optional loyaltyCode.

Rules:
- Missing order: HTTP 404.
- Only BOOKED orders can be completed.
- CANCELLED or COMPLETED order: HTTP 409.
- Missing loyaltyCode means discount is 0.
- Valid loyalty code: PAW10.
- PAW10 is valid only when nights >= 2.
- Invalid loyalty code or PAW10 with fewer than 2 nights returns HTTP 400.

Discount:
- 10% of totalPrice.
- Round to an integer VND amount.
- Maximum discount: 100,000 VND.

Final amount:

`finalAmount = totalPrice + totalFee - discount`

On success:
- Persist discount.
- Persist finalAmount.
- Update status to COMPLETED.
- Return HTTP 200 with the updated order.

### 6.2. Daily Report

Input:
- Report date in YYYY-MM-DD format.

Validation:
- Date is required.
- Date must be a valid real calendar date.
- Missing or invalid date returns HTTP 400.

Occupancy:
- Count BOOKED orders whose checkInDate matches the report date.
- Show SMALL used capacity and available capacity out of 4.
- Show LARGE used capacity and available capacity out of 4.

Completed orders:
- Include COMPLETED orders whose checkInDate matches the report date.
- Show:
  - completedCount
  - grossTotalPrice
  - totalFee
  - totalDiscount
  - finalAmountRevenue

All monetary values must be integer VND amounts.

## 7. Frontend Acceptance Criteria

The React application must provide:
- Order list.
- Pet-name search.
- Status filter.
- Create-order form.
- Cancel-order action.
- Reschedule-order action.
- Rescheduling history view.
- Complete-order action with optional loyalty code.
- Daily report view.

The UI must:
- Display data returned by the real backend.
- Show validation and API error messages.
- Refresh relevant data after successful operations.
- Display monetary values in VND.
- Remain usable after browser reload.

## 8. Acceptance Criteria by Problem

### Problem 1

- [ ] Orders are loaded from MySQL and sorted by ID ascending.
- [ ] Fuzzy pet-name search is trimmed and case-insensitive.
- [ ] Status filtering works for all supported statuses.
- [ ] Invalid status returns HTTP 400.
- [ ] Valid order creation returns HTTP 201 and correct totalPrice.
- [ ] Invalid input returns HTTP 400.
- [ ] Full kennel capacity returns HTTP 409.
- [ ] Cancellation changes status without deleting the row.
- [ ] Missing order returns HTTP 404.
- [ ] Non-BOOKED cancellation returns HTTP 409.

### Problem 2

- [ ] Only BOOKED orders can be rescheduled.
- [ ] Invalid date returns HTTP 400.
- [ ] Same date returns HTTP 400.
- [ ] Date earlier than TODAY returns HTTP 400.
- [ ] Third reschedule returns HTTP 409.
- [ ] Full destination capacity returns HTTP 409.
- [ ] Fee rules are correct for 0, 1–2, and at least 3 days of notice.
- [ ] Past old check-in date returns HTTP 409.
- [ ] Total fee accumulates correctly.
- [ ] Every successful reschedule creates a persistent history record.
- [ ] History is available after application restart.
- [ ] Frontend supports rescheduling and viewing history.

### Problem 3

- [ ] Only BOOKED orders can be completed.
- [ ] Missing loyalty code produces zero discount.
- [ ] PAW10 applies only for orders with at least 2 nights.
- [ ] Discount is rounded and capped at 100,000 VND.
- [ ] Invalid loyalty code returns HTTP 400.
- [ ] Final amount is calculated correctly.
- [ ] Completed order is persisted and cannot be rescheduled or cancelled.
- [ ] Daily report validates its date.
- [ ] Occupancy is calculated separately for SMALL and LARGE.
- [ ] Completed order totals match the report date.

## 9. Out of Scope

Unless explicitly required by the assignment, do not implement:
- User authentication and authorization.
- Online payment integration.
- Customer registration.
- Email or SMS notifications.
- Multi-clinic management.
- Advanced analytics beyond the specified daily report.

## 10. Verification Requirements

Every acceptance criterion must be checked using actual application behavior.

For API behavior:
- Record the request method and URL.
- Record actual request body or query parameters.
- Record actual HTTP status.
- Record actual response body.

For persistence:
- Verify database records.
- Restart the application and verify persisted data when required.

For frontend:
- Verify actual user interactions in the browser.
- Run `npm run build`.

Do not fabricate evidence. Record only tests that were actually executed.