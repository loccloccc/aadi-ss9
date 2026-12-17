# AGENTS.md — PawCare Clinic

## 1. Project Overview

Build an internal pet-stay management application for PawCare Clinic.

The application must support:
- Viewing and filtering pet-stay orders.
- Creating new orders.
- Cancelling booked orders.
- Rescheduling booked orders with fee calculation and history.
- Completing orders with optional loyalty discounts.
- Viewing daily occupancy and revenue reports.

Follow the existing starter-kit structure. Do not replace the project with a new unrelated implementation.

## 2. Technology Stack

- Backend: Java 17+, Spring Boot 3, Gradle.
- Database: MySQL 8.
- Frontend: React and Vite.
- Backend URL: `http://localhost:8080`.
- Frontend URL: `http://localhost:5173`.

Use the dependencies and conventions already present in the project unless a change is necessary.

## 3. Working Rules

Before changing code:
1. Inspect the relevant source files.
2. Understand the existing implementation and project structure.
3. Read the applicable specification and plan.
4. Identify which files need to change.
5. Explain the intended changes before implementing a task.

While changing code:
- Implement one task at a time.
- Keep changes focused on the current task.
- Use meaningful English names for classes, methods, variables, files, and database columns.
- Keep business logic out of frontend components.
- Handle errors consistently.
- Preserve existing working functionality.
- Do not introduce unnecessary dependencies.

After changing code:
1. Run the relevant tests.
2. Verify the actual API behavior.
3. Check edge cases and error responses.
4. Report the files changed and commands executed.
5. Report actual test results, including failures.

Never claim a task is complete without verification.

## 4. Business Rules

### 4.1 Date Configuration

- Default TODAY is `2026-12-20`.
- Read `PAWCARE_TODAY` from the environment when provided.
- Do not change the required default date.
- Do not hardcode a different current date in business logic.

### 4.2 Kennel Capacity and Pricing

- SMALL: 200,000 VND per night.
- LARGE: 250,000 VND per night.
- Maximum capacity: 4 BOOKED orders per check-in date and kennel type.
- SMALL and LARGE capacity must be checked separately.
- CANCELLED and COMPLETED orders do not occupy capacity.

### 4.3 Order Creation

- Pet name and owner name must not be empty.
- Check-in date must be valid and not earlier than TODAY.
- Nights must be an integer from 1 to 30.
- Calculate totalPrice from kennel type and number of nights.
- New orders must have BOOKED status.
- Reject requests that exceed capacity.

### 4.4 Cancellation

- Only BOOKED orders can be cancelled.
- Cancellation must update status to CANCELLED.
- Never delete the order record.
- CANCELLED and COMPLETED orders cannot be cancelled again.

### 4.5 Rescheduling

- Only BOOKED orders can be rescheduled.
- New check-in date must be valid, different from the current date, and not earlier than TODAY.
- An order can be rescheduled at most twice.
- Check capacity for the new date and kennel type.
- Calculate the fee using the old check-in date:
  - At least 3 days of notice: free.
  - 1–2 days of notice: 15% of totalPrice.
  - 0 days of notice: 30% of totalPrice.
  - Old check-in date earlier than TODAY: reject with HTTP 409.
- Round fee to an integer.
- Accumulate totalFee.
- Persist every rescheduling event in the database.

### 4.6 Completing Orders

- Only BOOKED orders can be completed.
- PAW10 gives a 10% discount when the order has at least 2 nights.
- Discount is rounded to an integer and capped at 100,000 VND.
- Missing loyalty code means no discount.
- Invalid loyalty code or PAW10 for fewer than 2 nights must be rejected.
- Calculate:
  `finalAmount = totalPrice + totalFee - discount`.
- Persist discount, finalAmount, and COMPLETED status.

### 4.7 Daily Report

- Validate the requested date.
- Show BOOKED occupancy separately for SMALL and LARGE.
- Each kennel type has capacity 4.
- Show completed orders whose check-in date matches the report date.
- Report completed count, gross totalPrice, totalFee, discount, and finalAmount revenue.

## 5. API and Error Handling

Follow the specification for HTTP methods, endpoints, request fields, and response fields.

Use the required status codes:
- 200: successful update or query.
- 201: successful creation.
- 400: invalid input.
- 404: order not found.
- 409: business rule conflict.

Error responses must contain an `error` field with a meaningful message.

Do not silently accept invalid input.

## 6. Database Rules

- Use MySQL as the persistent data source.
- Do not replace database persistence with in-memory storage.
- Preserve the provided seed data and database initialization script.
- Persist order changes and rescheduling history.
- Verify that data remains correct after application restart.
- Do not expose database credentials.

## 7. Frontend Rules

- Use the existing React and Vite application.
- Connect the UI to the real backend API.
- Provide clear loading, success, empty, and error states.
- Allow users to view rescheduling history.
- Refresh or update displayed data after successful operations.
- Do not use hardcoded sample data as a substitute for backend integration.

## 8. Security and Protected Files

- NEVER open, print, copy, expose, or commit `.env`.
- Use `.env.example` as the safe reference for required environment variables.
- NEVER modify `sample-agent.diff`.
- Do not commit `backend/build/`, `backend/.gradle/`, `frontend/node_modules/`, or generated build files.
- Never put passwords, API keys, or other secrets in source code or Git commits.

## 9. Testing and Evidence

For each feature:
- Test successful behavior.
- Test invalid input.
- Test missing records.
- Test business rule conflicts.
- Verify database persistence when relevant.

Record actual inputs, actual outputs, and test results in `submission.md`.

Do not fabricate test results, screenshots, API responses, or agent execution logs.

A successful build alone does not prove that a feature works.

## 10. Git Discipline

- Make meaningful commits after completing logical tasks.
- Do not commit secrets or generated dependencies.
- Check `git status` before committing.
- Keep the repository clean after completing the work.
- Do not overwrite unrelated changes.

## 11. Scope Control

- Follow the assignment requirements.
- Do not add unrelated features.
- Do not skip required acceptance criteria.
- If a requirement is ambiguous, identify the ambiguity and ask before making a risky assumption.

## 12. Completion Report

At the end of each task, report:
1. What was implemented.
2. Which files were changed.
3. Which tests or commands were executed.
4. Actual test results.
5. Any remaining issues or incomplete requirements.