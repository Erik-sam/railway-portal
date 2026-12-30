# Lab 3 – White-Box Testing

[← Back to README](../README.md)

White-box tests are chosen by **looking at the code**: every path through a method should be run.
Code: [`TrainSearch.search`](../src/main/java/railway/search/TrainSearch.java),
[`PriceCalculator.isSaverTime` and `calculatePrice`](../src/main/java/railway/pricing/PriceCalculator.java),
[`BookingService.book`](../src/main/java/railway/booking/BookingService.java).

## Coverage criteria

| Criterion | Requires | In the graph |
|---|---|---|
| **SC** – Statement coverage | every statement runs at least once | every box |
| **DC** – Decision (branch) coverage | every decision is once true and once false | every T and F arrow |
| **CC** – Condition coverage | every single condition in `&&` / `\|\|` is once true and once false | every part inside a diamond |

SC ⊂ DC ⊂ CC: a stronger criterion needs more tests.
An `if` without `else` can run all statements with `true` only, so **100% SC is not 100% DC**.

## Control flow graphs

Boxes are statements, diamonds are decisions. Numbers in brackets are the line numbers in the source file.

| Method | Decisions | Cyclomatic complexity V(G) = decisions + 1 |
|---|---|---|
| `search` | 2 (loop, if) | 3 |
| `isSaverTime` | 1 | 2 |
| `calculatePrice` | 4 | 5 |
| `book` | 1 | 2 |

### search()

```mermaid
flowchart TD
    S([Start]) --> N1["1: results = empty list"]
    N1 --> N2{"2: next train?"}
    N2 -- T --> N3{"3: A destination matches and B departure at or after time?"}
    N2 -- F --> N5["5: return results"]
    N3 -- T --> N4["4: results.add(train)"]
    N3 -- F --> N2
    N4 --> N2
    N5 --> E([End])
```

### isSaverTime()

```mermaid
flowchart TD
    S([Start]) --> N1{"1: (A from 09:30 and B until 16:00) or C after 19:30?"}
    N1 -- T --> N2["2: return true"]
    N1 -- F --> N3["3: return false"]
    N2 --> E([End])
    N3 --> E
```

### calculatePrice()

```mermaid
flowchart TD
    S([Start]) --> N1["1: price = trip fare"]
    N1 --> N2{"2: D1 saver time?"}
    N2 -- T --> N3["3: price x 0.95"]
    N2 -- F --> N4
    N3 --> N4{"4: D2 age under 16?"}
    N4 -- T --> N5{"5: D3 Family card?"}
    N4 -- F --> N8
    N5 -- T --> N6["6: price x 0.50"]
    N5 -- F --> N7["7: price x 0.90"]
    N6 --> N8{"8: D4 A age 60 or more and B Over 60s card?"}
    N7 --> N8
    N8 -- T --> N9["9: price x 0.66"]
    N8 -- F --> N10
    N9 --> N10["10: passenger type, coupon, round"]
    N10 --> E([End])
```

### book()

```mermaid
flowchart TD
    S([Start]) --> N1{"1: train is null?"}
    N1 -- T --> N2["2: throw 'Please select a train'"]
    N1 -- F --> N3["3: get customer and coupon, calculate price, save booking"]
    N2 --> E([End])
    N3 --> E
```

The same graphs as images, with line numbers:
[search](images/cfg-search.png) ·
[isSaverTime](images/cfg-isSaverTime.png) ·
[calculatePrice](images/cfg-calculatePrice.png) ·
[book](images/cfg-book.png)

## Test data for SC, DC and CC

### search(trains, "Plovdiv", 07:00)

Decision 3: **A** = destination matches, **B** = departure ≥ 07:00.

| Test | Trains in the list | A / B per train | SC | DC | CC |
|---|---|---|---|---|---|
| T1 | Plovdiv 08:00 | T/T | ✔ | | |
| T2 | Plovdiv 08:00, Varna 09:00 | T/T, F/T | | ✔ | |
| T3 | Plovdiv 08:00, Varna 09:00, Plovdiv 06:00 | T/T, F/T, T/F | | | ✔ |

- **SC:** one matching train runs every statement.
- **DC:** a train to another city makes decision 3 false.
- **CC:** B was never false, so a Plovdiv train that is too early is added.

### isSaverTime(time)

| Test | Time | A ≥ 09:30 | B ≤ 16:00 | C > 19:30 | Result | SC | DC | CC |
|---|---|---|---|---|---|---|---|---|
| S1 | 12:00 | T | T | F | true | ✔ | ✔ | ✔ |
| S2 | 08:00 | F | T | F | false | ✔ | ✔ | ✔ |
| S3 | 20:00 | T | F | T | true | | | ✔ |

SC and DC need the same 2 tests (both returns). CC needs 20:00: the only time where B is false and C is true.

### calculatePrice(fare 100, one-way, adult type, no coupon)

| Test | Time | Age | Card | D1 | D2 | D3 | D4 (A, B) | Price | SC | DC | CC |
|---|---|---|---|---|---|---|---|---|---|---|---|
| P1 | 12:00 | 10 | Family | T | T | T | F (F, F) | 47.50 | ✔ | ✔ | ✔ |
| P2 | 08:00 | 10 | none | F | T | F | F (F, F) | 90.00 | ✔ | ✔ | ✔ |
| P3 | 08:00 | 70 | Over 60s | F | F | – | T (T, T) | 66.00 | ✔ | ✔ | ✔ |
| P4 | 08:00 | 70 | none | F | F | – | F (T, **F**) | 100.00 | | | ✔ |

- **SC:** P1 runs ×0.95 and ×0.50, P2 runs ×0.90, P3 runs ×0.66.
- **DC:** the same 3 tests already make every decision T and F.
- **CC:** in D4, B (Over 60s card) was never false for a senior. P4 is a senior **without** the card.

### book()

| Test | Input | Path | Result | SC | DC | CC |
|---|---|---|---|---|---|---|
| B1 | no train | 1 → 2 | error "Please select a train" | ✔ | ✔ | ✔ |
| B2 | valid round trip at 08:00 | 1 → 3 | R-1001, 24.00 EUR | ✔ | ✔ | ✔ |

One decision with one condition: SC = DC = CC.

## Summary

| Set | Tests | Run only this set |
|---|---|---|
| SC | T1, S1, S2, P1, P2, P3, B1, B2 | `mvn test -Dgroups=SC` |
| DC | T2, S1, S2, P1, P2, P3, B1, B2 | `mvn test -Dgroups=DC` |
| CC | T3, S1–S3, P1–P4, B1, B2 | `mvn test -Dgroups=CC` |

The tests are written in [Lab 4](04-unit-testing.md).

> **Coverage does not find every defect.** Changing `time <= SAVER_END` to `time < SAVER_END` keeps 100% CC, but BVA-04 (16:00) in [Lab 6](06-functional-testing.md) fails. Coverage checks that every path runs; boundary tests check that the rule is exact.
