# Lab 6 – Functional Testing

[← Back to README](../README.md)

Functional (black-box) tests are chosen from the **requirements**, not from the code.
All test cases below are automated in [`src/test/java/railway/functional`](../src/test/java/railway/functional).

| Technique | Main question | Requirement | Test class |
|---|---|---|---|
| Boundary Value Analysis | What happens around the boundaries? | time boundaries / age | `BoundaryValueTest` |
| Equivalence Class Partitioning | How can the input be split into groups? | passenger age / fare categories | `EquivalencePartitioningTest` |
| Decision Table Testing | What happens for each combination of conditions? | passenger discounts | `DecisionTableTest` |
| State Transition Testing | How does the system react when the state changes? | reservation life cycle | `StateTransitionTest` |

## 1. Requirements Traceability Matrix (RTM)

| Requirement | Functional tests | Unit tests | Status |
|---|---|---|---|
| FR1 distance pricing | – | – | not implemented |
| FR2 search | – | T1–T3 | ✅ |
| FR3 one-way / round trip | – | P5, B2 | ✅ (no multi-city) |
| FR4 full fare in rush hour | BVA-01, 02, 05, 06 | S2 | ✅ |
| FR5 saver −5% | BVA-03, 04, 07, 08 | S1, S3, P1 | ✅ |
| FR6 Over 60s −34% | EP-04, DT-06 … DT-09 | P3, P4 | ✅ |
| FR7 child −50% / −10% | BVA-09 … 12, EP-01 … 03, DT-01 … DT-03 | P1, P2 | ✅ |
| FR8 one rail card | by design (one field) | – | ✅ |
| FR9 shopping cart | – | – | not implemented |
| FR10 view reservations | ST-02, ST-05 | B4 | ✅ |
| FR11 create, modify, cancel | ST-01, 03, 04, 06 … 09 | B1, B2, B5, B6 | ✅ |
| FR12 customer profiles | EP-01 | C1–C3 | ✅ |
| FR13 passenger types | EP-05 … EP-07 | P5, B3 | ✅ |
| FR14 coupons | – | K1–K3, B3 | ✅ |
| FR15–FR17 | – | – | not implemented |

## 2. Boundary Value Analysis

Test exactly **on** the boundary and **next** to it.

### Departure time (FR4, FR5)

```
00:00 ──── 09:29 │ 09:30 ──── 16:00 │ 16:01 ──── 19:30 │ 19:31 ──── 23:59
      FULL       │      SAVER       │      FULL        │      SAVER
```

| Test | Time | Expected |
|---|---|---|
| BVA-01 | 00:00 | full fare |
| BVA-02 | 09:29 | full fare |
| BVA-03 | 09:30 | saver |
| BVA-04 | 16:00 | saver |
| BVA-05 | 16:01 | full fare |
| BVA-06 | 19:30 | full fare |
| BVA-07 | 19:31 | saver |
| BVA-08 | 23:59 | saver |

### Age (FR7). Family card, 08:00, fare 100

| Test | Age | Expected |
|---|---|---|
| BVA-09 | −1 | error "Invalid age" |
| BVA-10 | 0 | 50.00 (child) |
| BVA-11 | 15 | 50.00 (child) |
| BVA-12 | 16 | 100.00 (not a child) |

## 3. Equivalence Class Partitioning

One representative value from every class. Fare 100, 08:00.

### Passenger age

| Class | Range | Valid | Test | Input | Expected |
|---|---|---|---|---|---|
| Invalid | below 0 | no | EP-01 | −1 | error |
| Child | 0 – 15 | yes | EP-02 | 10, no card | 90.00 (child rules) |
| Adult | 16 – 59 | yes | EP-03 | 30, no card | 100.00 (normal fare) |
| Senior | 60 + | yes | EP-04 | 70, Over 60s card | 66.00 (senior rules) |

### Fare categories (passenger type)

| Class | Valid | Test | Input | Expected |
|---|---|---|---|---|
| Adult | yes | EP-05 | ADULT | 100.00 |
| Student | yes | EP-06 | STUDENT | 85.00 |
| Disabled | yes | EP-07 | DISABLED | 50.00 |
| Unknown category | no | EP-08 | "PENSIONER" | rejected – cannot be entered, the type is an enum |

## 4. Decision Table Testing

Passenger discounts (FR6, FR7). Fare 100, 08:00, adult passenger type, no coupon.

**Conditions:** C1 age group (child under 16 / adult 16–59 / senior 60+) · C2 rail card (none / Family / Over 60s).
**Actions:** A1 −50% · A2 −10% · A3 −34% · A4 no discount.

### Full table (extended entry): 3 × 3 = 9 combinations

| | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
|---|---|---|---|---|---|---|---|---|---|
| **C1 Age group** | Child | Child | Child | Adult | Adult | Adult | Senior | Senior | Senior |
| **C2 Rail card** | Family | none | Over 60s | none | Family | Over 60s | none | Family | Over 60s |
| A1 −50% | X | | | | | | | | |
| A2 −10% | | X | X | | | | | | |
| A3 −34% | | | | | | | | | X |
| A4 no discount | | | | X | X | X | X | X | |
| **Price** | 50.00 | 90.00 | 90.00 | 100.00 | 100.00 | 100.00 | 100.00 | 100.00 | 66.00 |
| **Test** | DT-01 | DT-02 | DT-03 | DT-04 | DT-05 | DT-06 | DT-07 | DT-08 | DT-09 |

### Reduced table: columns with the same action are merged ("–" = does not matter)

| | R1 | R2 | R3 | R4 | R5 |
|---|---|---|---|---|---|
| **C1 Age group** | Child | Child | Adult | Senior | Senior |
| **C2 Rail card** | Family | not Family | – | Over 60s | not Over 60s |
| A1 −50% | X | | | | |
| A2 −10% | | X | | | |
| A3 −34% | | | | X | |
| A4 no discount | | | X | | X |
| **Tests** | DT-01 | DT-02, DT-03 | DT-04 … DT-06 | DT-09 | DT-07, DT-08 |

Interesting rules: a **child with an Over 60s card** (DT-03) gets only −10%, and an **adult with an Over 60s card** (DT-06) gets nothing. DT-06 found a real defect (see [Lab 2](02-static-testing.md)).

The same table in two other notations:

- **JUnit** `@CsvSource` – [`DecisionTableTest.java`](../src/test/java/railway/functional/DecisionTableTest.java)
- **Gherkin** `Scenario Outline` + `Examples` – [`features/ticket_pricing.feature`](features/ticket_pricing.feature)

## 5. State Transition Testing

```mermaid
stateDiagram-v2
    [*] --> NoReservation
    NoReservation --> Active : create (ST-01)
    Active --> Active : view (ST-02) / modify (ST-03)
    Active --> Cancelled : cancel (ST-04)
    Cancelled --> Cancelled : view (ST-05)
    note right of Cancelled : modify / cancel = error (ST-06, ST-07)
    note left of NoReservation : modify / cancel = error (ST-08, ST-09)
```

![Reservation states](images/states.png)

### State table

| State \ Event | create | view | modify | cancel |
|---|---|---|---|---|
| No Reservation | → Active | – | error | error |
| Active | – | → Active | → Active | → Cancelled |
| Cancelled | – | → Cancelled | error | error |

### Test cases

| Test | Initial state | Action | Expected state | Result |
|---|---|---|---|---|
| ST-01 | No Reservation | create | Active | success |
| ST-02 | Active | view | Active | reservation shown |
| ST-03 | Active | modify | Active | reservation updated |
| ST-04 | Active | cancel | Cancelled | reservation cancelled |
| ST-05 | Cancelled | view | Cancelled | shown as cancelled |
| ST-06 | Cancelled | modify | Cancelled | error |
| ST-07 | Cancelled | cancel | Cancelled | error |
| ST-08 | No Reservation | modify | No Reservation | error |
| ST-09 | No Reservation | cancel | No Reservation | error |
