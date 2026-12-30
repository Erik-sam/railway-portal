# Lab 7 – Validation, Verification and Testing Plan

[← Back to README](../README.md)

- **Verification:** is the system built **right** (according to the requirements)? → automated JUnit tests.
- **Validation:** is it the **right** system for the user? → manual test cases through the GUI.

## 1. General information

| Item | Value |
|---|---|
| System | Railway Ticketing Portal (RTP) |
| Organization | Student project, TU Sofia – FDIBA, Software Testing course |
| Status | Under development |
| Environment | Java 17 desktop application (Swing), JUnit 5, VS Code on Windows |
| In scope | search, pricing, booking, profiles, reservations, passenger types, coupons |
| Out of scope | payments, distance pricing (FR1), cart (FR9), languages (FR15), accounting (FR16, FR17) |

## 2. Test evaluation

**Traceability:** see the RTM in [Lab 6](06-functional-testing.md#1-requirements-traceability-matrix-rtm). Every implemented requirement has a manual test case below and automated JUnit tests.

| Requirement | Manual test case |
|---|---|
| FR2 | TC-01 |
| FR3, FR4, FR5 | TC-02 |
| FR6, FR7 | TC-03 |
| FR12 | TC-04 |
| FR10 | TC-05 |
| FR11 | TC-02, TC-06, TC-07 |
| FR13, FR14 | TC-08 |

**Pass / fail:** a test case passes when the actual result equals the expected result and no unhandled error occurs.
**Acceptance:** all manual test cases and all JUnit tests pass, wrong input is rejected with a clear message, and no critical defect is open.

## 3. Testing characteristics

| Item | Description |
|---|---|
| Test data | Trains: Plovdiv 07:15, 11:40, 17:20 (12 EUR) · Varna 06:50, 13:10, 21:45 (30 EUR) · Burgas 08:30, 15:55 (28 EUR). Customers: C-1 Ivan 30 adult · C-2 Maria 20 student · C-3 Petar 70 Over 60s · C-4 Ani 10 Family. Coupon SUMMER10 = −10%. |
| Extent | 8 manual test cases + all automated unit and functional tests. |
| Recording | test case ID, date, tester, actual result, status (Passed / Failed / Blocked), screenshot. |
| Constraints | test data only, no payment, data only in memory (run TC-01 … TC-08 in one session). |
| Progression | 1. automated tests → 2. TC-01 … TC-08 in order → 3. report and fix defects → 4. run everything again (regression). |
| Tolerance | prices within 0.01 EUR; numbers and statuses exactly. |
| System break | mark *Blocked*, record the steps, restart, repeat from TC-01. |

## 4. Test cases (manual, through the GUI)

Start: run `RailwayApp`. The window opens with customer C-1 Ivan selected. Messages appear at the bottom: green for success, red with "Error:" for rejected input.

| TC | Function | Input / steps | Expected result |
|---|---|---|---|
| TC-01 | Search (FR2) | Varna, after 10:00 → Search | T203 13:10 and T205 21:45. After 22:00 → "No trains found." |
| TC-02 | Book, saver, round trip (FR3, FR5, FR11) | select T203, ROUND → Book | R-1001, 30 × 2 × 0.95 = **57.00 EUR**, ACTIVE |
| TC-03 | Child and senior (FR6, FR7) | Plovdiv after 07:00, T101 07:15: book for C-4 Ani, then for C-3 Petar | Ani **6.00 EUR** (×0.5), Petar **7.92 EUR** (×0.66) |
| TC-04 | Customer profile (FR12) | add Elena, elena@mail.bg, 25, Student; then age 26; then email elena.mail.bg | C-5 added; age 26 saved; "Error: Invalid email", not saved |
| TC-05 | View reservations (FR10) | Ivan → My reservations | only R-1001 |
| TC-06 | Modify (FR11) | select T101 and ONE_WAY, then R-1001 → Modify | R-1001: T101, ONE_WAY, **12.00 EUR** |
| TC-07 | Cancel (FR11) | R-1001 → Cancel, Cancel again, Modify | CANCELLED; then "Error: Booking is already cancelled" |
| TC-08 | Passenger type, coupon (FR13, FR14) | C-2 Maria, T101, coupon SUMMER10 → Book; then FREE100 | **9.18 EUR** (12 × 0.85 × 0.9); "Error: Unknown coupon", nothing booked |

## 5. Self code review

See [Lab 2 – Self code review](02-static-testing.md#2-self-code-review).
