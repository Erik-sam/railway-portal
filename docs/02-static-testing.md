# Lab 2 – Static Testing

[← Back to README](../README.md)

Static testing finds defects **without running the program**: documents and code are read and checked against a checklist.

## 1. Inspection of the requirements

### Inspection team

| Role | Task |
|---|---|
| Moderator | Plans and leads the meeting, checks that the defects are fixed. |
| Author | Wrote the requirements, answers questions, fixes the defects. |
| Inspectors | Check the requirements with the checklist (tester, developer, customer). |
| Scribe | Writes down every defect. |

### Procedure

1. **Planning** – the moderator sends the requirements and the checklist.
2. **Kick-off** – the author explains the system shortly.
3. **Preparation** – every inspector checks the requirements alone.
4. **Meeting** – the defects are discussed and recorded (found, not solved).
5. **Rework** – the author fixes the defects.
6. **Follow-up** – the moderator checks the fixes.

### Defects found with the checklist (RQ1–RQ16)

| ID | Requirement | Check | Defect | Fix |
|---|---|---|---|---|
| D1 | FR4, FR5 | RQ10 consistent | 16:00 is in both rules ("until 4 pm" and "after 4 pm"). | Saver includes 16:00, rush hour starts at 16:01. |
| D2 | FR5–FR7 | RQ8 complete | It is not said whether discounts add up. | Discounts are applied one after another. |
| D3 | FR7 | RQ8 complete | "50% discount" – of which ticket? | The discount is on the passenger's own ticket. |
| D4 | FR6 | RQ8 complete | Can a younger person use an Over 60s card? | The card works only from age 60. |
| D5 | FR13 | RQ4 unambiguous | "Various passenger types" are not named. | Adult 0%, Student 15%, Disabled 50%. |
| D6 | NFR4 | RQ3 implementation-neutral | "HTTPS" says *how*, not *what*. | "Data is sent encrypted." |
| D7 | all | RQ15, RQ16 | No priority. | Add a priority column. |

All defect fixes D1–D5 are used in the code.

## 2. Self code review

The final code was checked with this checklist. Result: **9 of 12 passed**, 3 with accepted notes.

| # | Question | Result | Note |
|---|---|---|---|
| CR1 | Does the code implement the requirements? | ✅ | Each rule has a `// FR..` comment. |
| CR2 | Are the boundary values correct? | ✅ | Checked by BVA-01 … BVA-12. |
| CR3 | Are there magic numbers? | ✅ | Times, ages and discounts are named constants. |
| CR4 | Is the input checked? | ⚠️ | The time is not checked (25:00 is accepted). |
| CR5 | Are the error messages clear? | ✅ | "Invalid email: …", "Booking is already cancelled: R-1001". |
| CR6 | Are the names clear? | ✅ | `isSaverTime`, `calculatePrice`, `getActiveBooking`. |
| CR7 | Does every method do one thing? | ⚠️ | `calculatePrice` has 5 rules, kept together on purpose. |
| CR8 | Is there repeated code? | ✅ | Shared checks: `checkTrain`, `getActiveBooking`. |
| CR9 | Can a rule be changed in one place? | ✅ | One constant or one enum value. |
| CR10 | Are there tests for boundaries and wrong input? | ✅ | See [Lab 6](06-functional-testing.md). |
| CR11 | Do all tests pass? | ✅ | |
| CR12 | Is the data kept safely? | ⚠️ | Only in memory, lost when the app closes. |

### Defects found by the tests and fixed

| ID | Found by | Defect | Fix |
|---|---|---|---|
| D8 | EP-01 (age −1) | A negative age was accepted and got a child discount. | `CustomerService` rejects an age below 0. |
| D9 | DT-06 (age 30, Over 60s card) | The card gave −34% to a passenger under 60. | `calculatePrice` checks age and card together. |
