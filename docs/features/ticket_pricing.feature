# Lab 1 + Lab 6: the pricing rules written in Gherkin.
# Each Examples table is the same test data as the JUnit tests in railway.functional.

Feature: Ticket price
  As a passenger
  I want the correct discounts to be applied
  So that I pay the right price

  Scenario Outline: Saver time boundaries (FR4, FR5) - Boundary Value Analysis
    Given an adult without a rail card
    When the adult buys a one-way ticket for 100.00 EUR on a train at <time>
    Then the ticket price is <price> EUR

    Examples:
      | test   | time  | price  |
      | BVA-01 | 00:00 | 100.00 |
      | BVA-02 | 09:29 | 100.00 |
      | BVA-03 | 09:30 | 95.00  |
      | BVA-04 | 16:00 | 95.00  |
      | BVA-05 | 16:01 | 100.00 |
      | BVA-06 | 19:30 | 100.00 |
      | BVA-07 | 19:31 | 95.00  |
      | BVA-08 | 23:59 | 95.00  |

  Scenario Outline: Passenger discounts (FR6, FR7) - Decision Table
    Given a passenger aged <age> with the rail card "<card>"
    When the passenger buys a one-way ticket for 100.00 EUR on a train at 08:00
    Then the ticket price is <price> EUR

    Examples:
      | test  | rule | age | card    | price  |
      | DT-01 | R1   | 10  | FAMILY  | 50.00  |
      | DT-02 | R2   | 10  | NONE    | 90.00  |
      | DT-03 | R2   | 10  | OVER_60 | 90.00  |
      | DT-04 | R3   | 30  | NONE    | 100.00 |
      | DT-05 | R3   | 30  | FAMILY  | 100.00 |
      | DT-06 | R3   | 30  | OVER_60 | 100.00 |
      | DT-07 | R5   | 70  | NONE    | 100.00 |
      | DT-08 | R5   | 70  | FAMILY  | 100.00 |
      | DT-09 | R4   | 70  | OVER_60 | 66.00  |

  Scenario: Student with a coupon on a round trip (FR3, FR13, FR14)
    Given a student without a rail card
    And the coupon "SUMMER10" gives 10%
    When the student buys a round trip for 100.00 EUR on a train at 08:00 with the coupon "SUMMER10"
    Then the ticket price is 153.00 EUR

  Scenario: Unknown coupon
    Given an adult without a rail card
    When the adult books a ticket with the coupon "FREE100"
    Then the error "Unknown coupon: FREE100" is shown
    And no reservation is made
