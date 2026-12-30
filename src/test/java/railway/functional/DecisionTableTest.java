package railway.functional;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.TripType;
import railway.pricing.PriceCalculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static railway.TestData.customer;
import static railway.TestData.train100;

/**
 * Lab 6: Decision Table Testing of the passenger discounts (FR6, FR7).
 * Conditions: age group (child 10, adult 30, senior 70) x rail card. 3 x 3 = 9 combinations.
 * The reduced table (rules R1-R5) is in docs/06-functional-testing.md.
 * Fare 100, 08:00 (no saver), adult passenger type, no coupon.
 */
class DecisionTableTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @ParameterizedTest(name = "{0} ({1}): age {2}, card {3} -> {4}")
    @CsvSource({
            // test,  rule, age, card,    price
            "DT-01, R1, 10, FAMILY,   50.00",
            "DT-02, R2, 10, NONE,     90.00",
            "DT-03, R2, 10, OVER_60,  90.00",
            "DT-04, R3, 30, NONE,    100.00",
            "DT-05, R3, 30, FAMILY,  100.00",
            "DT-06, R3, 30, OVER_60, 100.00",
            "DT-07, R5, 70, NONE,    100.00",
            "DT-08, R5, 70, FAMILY,  100.00",
            "DT-09, R4, 70, OVER_60,  66.00"
    })
    void givenAgeAndRailCard_whenCalculatingPrice_thenRuleOfDecisionTableApplies(
            String test, String rule, int age, RailCard card, double expectedPrice) {
        // Given
        Customer passenger = customer(age, PassengerType.ADULT, card);

        // When
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY, passenger, 0);

        // Then
        assertEquals(expectedPrice, price);
    }
}
