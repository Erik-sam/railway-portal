# Railway Ticketing Portal

A small Java desktop application for searching trains, booking tickets and managing reservations,
built and tested step by step in the **Software Testing** course (TU Sofia – FDIBA).

![GUI](docs/images/gui.png)

## Features

- **Search** trains by destination and departure time (FR2)
- **Book** one-way or round-trip tickets (FR3)
- **Dynamic pricing:** saver time −5%, child −50% / −10%, senior with Over 60s card −34%, passenger types, coupons (FR4–FR7, FR13, FR14)
- **Reservations:** view, modify, cancel (FR10, FR11)
- **Customer profiles:** add, edit, view (FR12)

## Quick start

Requirements: **JDK 17+** and **VS Code** with the *Extension Pack for Java* (or Maven).

| Task | VS Code | Command line |
|---|---|---|
| Run the application | open `src/main/java/railway/gui/RailwayApp.java` → **Run** | – |
| Run all tests | *Testing* panel (flask icon) → ▶ | `mvn test` |
| Run one coverage set (Lab 3) | – | `mvn test -Dgroups=SC` (or `DC`, `CC`) |

The tests also run automatically on GitHub after every push (tab **Actions**).

## Project structure

```
railway-portal/
├── src/main/java/railway/
│   ├── model/        Train, Customer, Booking and the enums (TripType, RailCard, PassengerType, BookingStatus)
│   ├── search/       TrainSearch          – search by destination and time
│   ├── pricing/      PriceCalculator      – all pricing rules
│   │                 CouponService        – discount coupons
│   ├── customer/     CustomerService      – customer profiles
│   ├── booking/      BookingService       – book, view, modify, cancel
│   └── gui/          RailwayApp           – Swing window (start here)
├── src/test/java/railway/
│   ├── search/ pricing/ customer/ booking/   unit tests (Labs 3–5)
│   └── functional/                           functional tests (Lab 6)
└── docs/             documentation of every lab, diagrams, Gherkin features
```

## How it works

```mermaid
flowchart LR
    GUI["RailwayApp (GUI)"] --> Search["TrainSearch"]
    GUI --> Booking["BookingService"]
    GUI --> Customers["CustomerService"]
    Booking --> Customers
    Booking --> Coupons["CouponService"]
    Booking --> Price["PriceCalculator"]
```

The GUI only reads the input and calls the services. All rules are in the service classes, so they can be tested without the GUI.

## Documentation of the labs

| Lab | Topic | Document | Code / tests |
|---|---|---|---|
| 1 | Requirements, Gherkin | [01-requirements.md](docs/01-requirements.md) | [`docs/features`](docs/features) |
| 2 | Static testing: inspection, self code review | [02-static-testing.md](docs/02-static-testing.md) | `PriceCalculator` |
| 3 | White-box testing: CFGs, SC / DC / CC | [03-white-box-testing.md](docs/03-white-box-testing.md) | `search`, `pricing`, `booking` |
| 4 | Unit testing with JUnit 5 | [04-unit-testing.md](docs/04-unit-testing.md) | `src/test/java/railway/*` |
| 5 | Refactoring and new features | [05-refactoring.md](docs/05-refactoring.md) | `customer`, `pricing`, `booking` |
| 6 | Functional testing: RTM, BVA, EP, DT, ST | [06-functional-testing.md](docs/06-functional-testing.md) | `src/test/java/railway/functional` |
| 7 | Validation, verification and testing plan | [07-test-plan.md](docs/07-test-plan.md) | manual test cases TC-01 … TC-08 |

## Tests at a glance

| Kind | Classes | Technique |
|---|---|---|
| Unit (white-box) | `TrainSearchTest`, `PriceCalculatorTest`, `BookingServiceTest` | statement, decision, condition coverage (tags `SC`, `DC`, `CC`) |
| Unit (features) | `CustomerServiceTest`, `CouponServiceTest`, `BookingServiceTest` | Given / When / Then |
| Functional (black-box) | `BoundaryValueTest`, `EquivalencePartitioningTest`, `DecisionTableTest`, `StateTransitionTest` | BVA, EP, decision table, state transition |
| Manual (GUI) | TC-01 … TC-08 | validation through the user interface |
