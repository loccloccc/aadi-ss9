# PawCare Clinic — Implementation Plan

## 1. Goal

Implement the PawCare Clinic assignment using the existing starter kit.

The implementation must satisfy all acceptance criteria in:

- `docs/specs/pawcare.md`
- `AGENTS.md`
- The original assignment document.

Do not rebuild the project from scratch.

## 2. Implementation Principles

- Complete tasks in dependency order.
- Make small, focused changes.
- Preserve existing working code.
- Use meaningful English names.
- Keep business logic in the backend.
- Use MySQL for persistent data.
- Connect the existing React frontend to real APIs.
- Verify actual behavior before marking a task complete.
- Do not fabricate evidence.

## 3. Task 0 — Inspect and Prepare the Project

### Work

1. Inspect all relevant backend, frontend, and database files.
2. Confirm the existing Gradle and npm configuration.
3. Confirm the existing database name, seed data, and application settings.
4. Identify the existing API behavior.
5. Review `AGENTS.md` and the functional specification.
6. Identify any conflicts between the existing starter kit and the specification.

### Verification

- Existing backend project structure is understood.
- Existing frontend project structure is understood.
- Existing health endpoint remains available.
- No secrets are exposed.
- No protected files are modified unnecessarily.

### Deliverable

A short inspection report identifying files to create or modify.

## 4. Task 1 — Database and Backend Foundation

### Work

1. Design the database structure for pet-stay orders.
2. Preserve the provided nine seed orders.
3. Extend the existing `stays` table with fields required by the specification:
   - total_fee
   - reschedule_count
   - discount
   - final_amount
4. Create a persistent `reschedule_logs` table.
5. Include the required history fields:
   - stay/order reference
   - old_check_in_date
   - new_check_in_date
   - days_notice
   - fee
   - action_date
6. Implement or update JPA entities and relationships.
7. Implement repositories.
8. Ensure monetary fields use integer VND amounts.
9. Ensure the application can connect to MySQL.
10. Keep the default business date at 2026-12-20.

### Verification

- Initialize a fresh database using `database/init.sql`.
- Confirm all nine seed orders exist.
- Confirm the additional columns and history table exist.
- Start the backend successfully.
- Check `GET /api/health`.
- Confirm the returned date is `2026-12-20` when no override is supplied.
- Confirm database records survive application restart.

### Deliverable

A working database and backend foundation.

## 5. Task 2 — Problem 1: Order Management API

### Work

Implement the API operations required for:

1. Listing orders.
2. Sorting by ID ascending.
3. Fuzzy pet-name filtering.
4. Case-insensitive matching and whitespace trimming.
5. Filtering by status.
6. Creating orders.
7. Validating order fields.
8. Calculating totalPrice.
9. Checking kennel capacity.
10. Cancelling orders without deleting database records.

Use the existing project structure and choose clear REST API routes.

### Verification

Test actual HTTP requests and responses.

Required cases:

- List all seeded orders.
- Confirm ascending ID order.
- Search using a partial pet name.
- Search using uppercase/lowercase variations.
- Search with leading and trailing spaces.
- Filter each supported status.
- Submit an invalid status.
- Create a valid SMALL order.
- Create a valid LARGE order.
- Submit empty pet name.
- Submit empty owner name.
- Submit an invalid kennel type.
- Submit malformed or impossible dates.
- Submit a date earlier than TODAY.
- Submit nights below 1 and above 30.
- Attempt to create an order when capacity is full.
- Cancel a BOOKED order.
- Attempt to cancel a CANCELLED order.
- Attempt to cancel a COMPLETED order.
- Attempt to cancel a missing order.

Expected HTTP results must follow the specification:

- 200: successful query or update.
- 201: successful creation.
- 400: invalid input.
- 404: missing order.
- 409: business rule conflict.

### Deliverable

Problem 1 API implemented and verified.

## 6. Task 3 — Problem 2: Rescheduling API

### Work

1. Implement the rescheduling operation.
2. Allow only BOOKED orders to be rescheduled.
3. Validate the new check-in date.
4. Reject the same date.
5. Reject dates earlier than TODAY.
6. Enforce the maximum of two reschedules.
7. Check destination kennel capacity.
8. Calculate daysNotice using the old check-in date.
9. Calculate the rescheduling fee according to the specification.
10. Round the fee to an integer VND amount.
11. Accumulate totalFee.
12. Increment rescheduleCount.
13. Update the order's check-in date.
14. Save every successful rescheduling operation in MySQL.
15. Return the updated order, current operation fee, and complete history.

Use a database transaction so that the order update and history insertion remain consistent.

### Verification

Test:

- Rescheduling with at least 3 days of notice.
- Rescheduling with 1 day of notice.
- Rescheduling with 2 days of notice.
- Rescheduling with 0 days of notice.
- Attempting to reschedule an order whose old date is in the past.
- Attempting to use the same date.
- Attempting to use an invalid date.
- Attempting to reschedule CANCELLED orders.
- Attempting to reschedule COMPLETED orders.
- Attempting to reschedule a missing order.
- Attempting a third reschedule.
- Attempting to move into a full kennel.
- Accumulation of multiple rescheduling fees.
- Correct history records in MySQL.
- History remains available after backend restart.

### Deliverable

Problem 2 API and persistent rescheduling history.

## 7. Task 4 — Problem 3: Completion and Daily Report API

### Work

1. Implement order completion.
2. Allow only BOOKED orders to be completed.
3. Validate optional loyaltyCode.
4. Implement PAW10 discount rules.
5. Calculate discount with integer rounding and the required cap.
6. Calculate finalAmount.
7. Persist discount and finalAmount.
8. Update status to COMPLETED.
9. Implement daily report.
10. Validate report date.
11. Calculate SMALL and LARGE occupancy separately.
12. Calculate completed order count and financial totals for the requested check-in date.

### Verification

Test completion:

- Complete an order without loyaltyCode.
- Complete an eligible order with PAW10.
- Confirm discount is 10% of totalPrice.
- Confirm discount does not exceed 100,000 VND.
- Try PAW10 on an order with fewer than two nights.
- Try an invalid loyalty code.
- Complete an already completed order.
- Complete a CANCELLED order.
- Complete a missing order.
- Confirm finalAmount equals totalPrice plus totalFee minus discount.
- Confirm completed orders cannot be cancelled or rescheduled.

Test daily report:

- Valid report date.
- Missing report date.
- Invalid date format.
- Impossible calendar date.
- SMALL occupancy.
- LARGE occupancy.
- Completed order count.
- Gross totalPrice.
- Total rescheduling fees.
- Total discounts.
- Final revenue.

Compare API results with actual database records.

### Deliverable

Problem 3 API and verified daily report.

## 8. Task 5 — Frontend Integration

### Work

Continue using the existing React and Vite application.

Implement:

1. Loading and displaying orders from the backend.
2. Pet-name search.
3. Status filtering.
4. Create-order form.
5. Cancel-order action.
6. Reschedule-order form.
7. Rescheduling history view.
8. Order completion form.
9. Optional loyalty code input.
10. Daily report display.
11. Loading indicators.
12. Success and error messages.
13. Data refresh