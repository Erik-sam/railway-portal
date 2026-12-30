# Lab 4 – Unit Testing

[← Back to README](../README.md)

A **unit test** checks one class or method alone. The test data from [Lab 3](03-white-box-testing.md) is written as **JUnit 5** tests.

## Where the tests are

The tests are in `src/test/java`, in the **same package** as the class they test.

| Test class | Tests | Class under test |
|---|---|---|
| [`search/TrainSearchTest`](../src/test/java/railway/search/TrainSearchTest.java) | T1–T3 | `TrainSearch` |
| [`pricing/PriceCalculatorTest`](../src/test/java/railway/pricing/PriceCalculatorTest.java) | S1–S3, P1–P5 | `PriceCalculator` |
| [`booking/BookingServiceTest`](../src/test/java/railway/booking/BookingServiceTest.java) | B1–B6 | `BookingService` |
| [`pricing/CouponServiceTest`](../src/test/java/railway/pricing/CouponServiceTest.java) | K1–K3 | `CouponService` |
| [`customer/CustomerServiceTest`](../src/test/java/railway/customer/CustomerServiceTest.java) | C1–C3 | `CustomerService` |

## Structure of a test: Given / When / Then

```java
@Test
@Tag("SC") @Tag("DC") @Tag("CC")
@DisplayName("P3 [SC DC CC] 08:00, senior 70, Over 60s card -> 100 * 0.66 = 66.00")
void givenSeniorWithOver60Card_whenCalculating_thenSeniorDiscount() {
    // Given
    Customer senior = customer(70, PassengerType.ADULT, RailCard.OVER_60);
    // When
    double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY, senior, 0);
    // Then
    assertEquals(66.00, price);
}
```

- **Given** – the start state (test data).
- **When** – the action (the method under test).
- **Then** – the assertion (expected result).
- The method name reads the same way: `given…_when…_then…`.

## JUnit 5 features used

| Feature | Meaning | Example |
|---|---|---|
| `@Test` | a test method | every test |
| `@DisplayName` | readable name in the results | `"P3 [SC DC CC] …"` |
| `@Tag` | coverage set from Lab 3 | `@Tag("CC")` |
| `@BeforeEach` | runs before every test, fresh objects | `BookingServiceTest.setUp()` |
| `@ParameterizedTest` + `@CsvSource` | one test, many data rows | `DecisionTableTest` |
| `assertEquals` | expected = actual | `assertEquals(66.00, price)` |
| `assertTrue` / `assertFalse` | a condition | `assertTrue(calculator.isSaverTime(1200))` |
| `assertThrows` | an error is expected | second cancel → `IllegalStateException` |
| `assertAll` | several checks, all are reported | number, price and status of a booking |

## Shared test data

[`TestData`](../src/test/java/railway/TestData.java) holds trains and a short way to create a customer, so every test stays short:

```java
Customer child = customer(10, PassengerType.ADULT, RailCard.FAMILY);
Train train = train100(1200);   // base fare 100 at 12:00
```

## Running

| How | Command |
|---|---|
| VS Code | *Testing* panel (flask icon) → ▶ |
| All tests | `mvn test` |
| One class | `mvn test -Dtest=PriceCalculatorTest` |
| One coverage set | `mvn test -Dgroups=CC` |
| GitHub | every push runs the tests (see the *Actions* tab) |
