# Lab 1 – Requirements

[← Back to README](../README.md)

The requirements come from the case description *Railway ticketing portal*.
A **functional requirement (FR)** says *what* the system does. A **non-functional requirement (NFR)** says *how well* it does it.

## Functional requirements

| ID | Requirement | Implemented |
|---|---|---|
| FR1 | The ticket price depends on the travelled distance. | – |
| FR2 | The user can search trains (basic and advanced search). | ✅ by destination and time |
| FR3 | Search supports one-way, round trip and multi-city. | ✅ one-way and round trip |
| FR4 | Full fare for trains before 09:30 and between 16:00 and 19:30 (rush hour). | ✅ |
| FR5 | A saver ticket for trains between 09:30 and 16:00 or after 19:30 has a 5% discount. | ✅ |
| FR6 | The Over 60s rail card gives a 34% discount. | ✅ |
| FR7 | A child under 16 gets 50% with a Family rail card, otherwise 10%. | ✅ |
| FR8 | A user can hold only one type of rail card. | ✅ by design: one field |
| FR9 | Tickets can be added to a shopping cart, available for one week. | – |
| FR10 | The user can see previous reservations. | ✅ |
| FR11 | The user can create, modify and cancel reservations. | ✅ |
| FR12 | The user can add, edit and view customer profiles. | ✅ |
| FR13 | Different passenger types with their discounts. | ✅ Adult, Student, Disabled |
| FR14 | Promotions and discount coupons during booking. | ✅ |
| FR15 | Multi-language user interface. | – |
| FR16 | Automated supplier payments, reconciliation and adjustments. | – |
| FR17 | Integration with accounting systems (SAP, QuickBooks, Microsoft AX). | – |

> **Interpretation used in the code:** FR6 and FR7 are checked with the age of the passenger from the customer profile: under 16 is a child, 60 or more is a senior. The Over 60s card works only for seniors.

## Non-functional requirements

| ID | Category | Requirement |
|---|---|---|
| NFR1 | Performance | Search results are shown in under 3 seconds. |
| NFR2 | Scalability | At least 5 000 users at the same time. |
| NFR3 | Availability | The system works 99.5% of the time. |
| NFR4 | Security | Passwords are stored encrypted, communication is encrypted. |
| NFR5 | Security | Payments follow PCI DSS. |
| NFR6 | Data protection | Personal data follows GDPR. |
| NFR7 | Usability | The UI works on desktop and mobile. |
| NFR8 | Localisation | A new language is added without changing the code. |
| NFR9 | Accuracy | Prices are rounded to 2 decimals. |
| NFR10 | Compatibility | Accounting systems are integrated through a standard API. |
| NFR11 | Reliability | The cart is kept for 7 days, also after a restart. |

Good NFRs are **measurable**: "the system is fast" cannot be tested, "results in under 3 seconds" can.

## Gherkin scenarios

Gherkin describes behaviour as `Given` (start state) → `When` (action) → `Then` (expected result).
The full scenarios of the implemented features are in [`features/`](features):

- [`ticket_pricing.feature`](features/ticket_pricing.feature) – saver time and passenger discounts (FR4–FR7)
- [`reservations.feature`](features/reservations.feature) – create, view, modify, cancel (FR10, FR11)

Example:

```gherkin
Scenario: Saver ticket during the day
  Given an adult without a rail card
  When the adult buys a one-way ticket for 100.00 EUR on a train at 12:00
  Then the ticket price is 95.00 EUR
```
