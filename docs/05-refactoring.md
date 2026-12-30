# Lab 5 – Refactoring and New Features

[← Back to README](../README.md)

**Refactoring** changes the structure of the code **without changing its behaviour**.
The tests from Lab 4 are the safety net: after every change they must give the same results (47.50, 90.00, 66.00, R-1001 / 24.00 …).

## 1. Refactorings

| # | Refactoring (catalogue name) | Before | After | Effect on testing |
|---|---|---|---|---|
| R1 | Replace type code with enum | `"over60"`, `"round"` as strings | `RailCard.OVER_60`, `TripType.ROUND` | Wrong values cannot be passed, the compiler rejects them, so no tests are needed for them. |
| R2 | Move method | a `TripFare` class with `if / else` | `TripType.fareFor()` (`ONE_WAY` ×1, `ROUND` ×2) | No `if`, one path, fewer tests. |
| R3 | Introduce parameter object | `calculatePrice(fare, time, age, card, type, coupon, …)` | `calculatePrice(train, tripType, customer, coupon)` | 4 parameters instead of 7, shorter tests. |
| R4 | Dependency injection | `BookingService` created its own services | services are given in the constructor | The test prepares customers and coupons in `@BeforeEach`. |
| R5 | Extract method | the same checks in several methods | `checkTrain`, `getActiveBooking` | Each rule is written and tested in one place. |

Example of R4 in a test:

```java
@BeforeEach
void setUp() {
    CustomerService customerService = new CustomerService();
    ivan = customerService.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE);
    CouponService couponService = new CouponService();
    couponService.addCoupon("SUMMER10", 0.10);
    bookingService = new BookingService(customerService, couponService, new PriceCalculator());
}
```

## 2. New features

| Feature | Requirement | Class | Tests |
|---|---|---|---|
| View, create, modify, cancel reservations | FR10, FR11 | `BookingService` | B2–B6 |
| Add, edit, view customer profiles | FR12 | `CustomerService` | C1–C3 |
| Passenger types | FR13 | `PassengerType` | P5, EP-05 … EP-07 |
| Discount coupons | FR14 | `CouponService` | K1–K3, B3 |

### Rules of the new features

- A reservation is `ACTIVE` after booking and `CANCELLED` after cancelling. A cancelled reservation **cannot** be modified or cancelled again.
- After a change of train or trip type the price is **calculated again**, with the same coupon.
- A profile needs a name, an email with `@` and an age of 0 or more.
- A coupon discount must be more than 0 and less than 1. An unknown code is an error; an empty code means no coupon.

## 3. Order of the discounts

```mermaid
flowchart LR
    A["Trip fare (x1 / x2)"] --> B["Saver -5%"] --> C["Child -50% / -10%"] --> D["Senior -34%"] --> E["Passenger type"] --> F["Coupon"] --> G["Round to 0.01"]
```
