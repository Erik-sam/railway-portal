# Lab 1 + Lab 6: the life cycle of a reservation (State Transition Testing) in Gherkin.
# Same cases as railway.functional.StateTransitionTest (ST-01 ... ST-09).

Feature: Reservations
  As a customer
  I want to view, change and cancel my reservations
  So that I can manage my trips

  Background:
    Given the customer "Ivan" is logged in

  Scenario: ST-01 Create a reservation
    Given Ivan has no reservation
    When Ivan books a one-way ticket on the train at 08:00
    Then the reservation "R-1001" is "ACTIVE"

  Scenario: ST-02 / ST-05 View a reservation
    Given Ivan has the reservation "R-1001"
    When Ivan opens "My reservations"
    Then "R-1001" is shown with its status

  Scenario: ST-03 Modify an active reservation
    Given the reservation "R-1001" is "ACTIVE"
    When Ivan changes it to a round trip on the train at 12:00
    Then the reservation stays "ACTIVE"
    And the price is calculated again

  Scenario: ST-04 Cancel an active reservation
    Given the reservation "R-1001" is "ACTIVE"
    When Ivan cancels it
    Then the reservation "R-1001" is "CANCELLED"

  Scenario Outline: Not allowed actions
    Given the reservation "<number>" is "<state>"
    When Ivan tries to <action> it
    Then an error is shown

    Examples:
      | test  | number | state          | action |
      | ST-06 | R-1001 | CANCELLED      | modify |
      | ST-07 | R-1001 | CANCELLED      | cancel |
      | ST-08 | R-9999 | NO RESERVATION | modify |
      | ST-09 | R-9999 | NO RESERVATION | cancel |
