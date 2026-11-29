# Task 1 & Task 3: Black-Box Testing & Defect Reporting

## 1. Selected Features & Justification
1. **User Registration & Authentication** (`AuthController`, `UserService`, `SecurityConfig`): Enforces unique email validation, password rules (`8–100` chars), BCrypt hashing, and role-based access (`ROLE_USER` vs `ROLE_ADMIN`).
2. **Package Catalog Search & Filtering** (`CatalogController`, `CatalogService`): Core discovery flow handling keyword (`q`), destination/category filters, sorting, and pagination.
3. **Server-Side Dynamic Price Quote Engine** (`QuoteApiController`, `BookingService.quote()`): Financial-critical REST endpoint calculating adult/child pricing, overrides, 5% taxes, and seat inventory.
4. **Booking Lifecycle & Payment Verification** (`BookingController`, `AdminBookingController`, `BookingStatus`): Stateful 8-status workflow managing reservations, manual bank transfers, approvals, cancellations, and refunds.
5. **Public Inquiry & Newsletter Forms** (`InquiryController`, `ContentService`): Public POST endpoints exposed to malformed inputs, XSS, and SQL injection attempts.

## 2. Included Files
* `BlackBox_Test_Cases_and_Execution.xlsx` — Executive Dashboard (with dynamic formulas & chart), Test Scenarios (`TS-01`–`TS-06`), Technique Derivations (EP, BVA, Decision Table, State Transition, Scenario-Based, Error Guessing), 14 Executed Test Cases (`TC-01`–`TC-14`), and 4 Defect Reports (`DEF-01`–`DEF-04`).
* `blackbox-test-cases.csv` — Machine-readable CSV of all 14 executed black-box test cases.
* `defect-reports.csv` — Machine-readable CSV of all 4 verified defects.
* `state-transition-booking.png` — State Transition Diagram of the `BookingStatus` lifecycle.
