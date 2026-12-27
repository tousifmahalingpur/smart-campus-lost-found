# Test Plan & Verification Cases — Smart Campus

## 1. Automated Unit Tests (JUnit 5)

Run via `mvn test`:
- `MatchingServiceTest`:
  - Verifies high score (>= 85%) for matching example (`Black Wallet` / `Wallet`, `Near Library`, 1 day apart).
  - Verifies low score (< 60%) for mismatched categories and unrelated items.
  - Verifies proportionate location scoring for nearby campus zones.
  - Verifies non-negative date proximity scoring.
  - Verifies `LOST` vs `LOST` and `FOUND` vs `FOUND` pairs are rejected (`null`).
  - Verifies `CLOSED`, `REJECTED`, `CLAIM_APPROVED`, and `RECOVERED` items are excluded from matching.
- `ValidationAndSecurityTest`:
  - Verifies BCrypt hashing & verification.
  - Verifies email, phone, and password strength validation.
  - Verifies HTML escaping against XSS payloads.

## 2. End-to-End Manual Functional & Security Test Matrix

| ID | Module | Test Scenario | Expected Result |
| :--- | :--- | :--- | :--- |
| TC-01 | Auth | Register new student with valid details | `USER` account created in `users` with BCrypt hash; redirected to `/login`. |
| TC-02 | Auth | Register with existing email | Rejected with duplicate email validation message. |
| TC-03 | Auth | Login with invalid password | Rejected with generic error; session not created. |
| TC-04 | Auth | Normal `USER` visits `/admin/dashboard` | Blocked with HTTP `403 Forbidden`. |
| TC-05 | Auth | Logout | HTTP session invalidated; protected `/user/*` routes redirect to `/login`. |
| TC-06 | Lost Item | Submit Lost report with valid fields & JPG image | Saved in `items` with `LOST`, `OPEN`, unique `SC-L-*` code; `item_status_history` & notification created. |
| TC-07 | Found Item | Submit Found report with `privateNotes` & `hideImageFromPublic` checked | Public search hides private notes and image; visible only to reporter and `ADMIN`. |
| TC-08 | Upload | Upload `.exe` or `.txt` renamed to `.jpg` | Rejected by `FileUploadUtil` magic-byte check. |
| TC-09 | Search | Search by keyword, category, type, location, date range | Filtered results returned via `PreparedStatement`; friendly empty message if none. |
| TC-10 | Matching | Report matching Lost and Found items | Appears in `/user/matches` with >= 60% score & breakdown; `POTENTIAL_MATCH` notification sent once. |
| TC-11 | Claims | Submit claim on own Found item | Blocked with validation error. |
| TC-12 | Claims | Submit duplicate active claim on same Found item | Blocked by `ClaimService` duplicate check. |
| TC-13 | Admin Claim | Admin approves claim via `/admin/claim-review` | Claim becomes `APPROVED`, item becomes `CLAIM_APPROVED` (not `RECOVERED`), competing pending claims rejected, history & notifications created. |
| TC-14 | Recovery | Admin confirms physical handover on `/admin/recovery` | Item status changes from `CLAIM_APPROVED` to `RECOVERED`; history & notifications recorded. |
| TC-15 | Security | Submit SQL injection string `' OR '1'='1` in search or login | Safely treated as literal string via `PreparedStatement`; no unauthorized rows returned. |
| TC-16 | Claims | Submit a claim for another user's `OPEN` Found item | Claim appears as `PENDING` in My Claims and the administrator's Ownership Claims list. |
| TC-17 | Admin Item Status | Set `CLAIM_APPROVED` or `RECOVERED` in the generic item status editor | Rejected; use Ownership Claims approval or Item Recovery after handover. |
