package railway.functional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import railway.customer.CustomerService;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.TripType;
import railway.pricing.PriceCalculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static railway.TestData.customer;
import static railway.TestData.train100;

/** Lab 6: Equivalence Class Partitioning of the passenger age and the fare categories. Fare 100, 08:00. */
class EquivalencePartitioningTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    @DisplayName("EP-01: age -1 (invalid) -> error")
    void invalidAge() {
        assertThrows(IllegalArgumentException.class, () -> new CustomerService()
                .addCustomer("Test", "test@mail.bg", -1, PassengerType.ADULT, RailCard.NONE));
    }

    @ParameterizedTest(name = "{0}: age {1}, card {2} -> {3}")
    @CsvSource({
            "EP-02, 10, NONE,     90.00",   // child: child discount
            "EP-03, 30, NONE,    100.00",   // adult: normal fare
            "EP-04, 70, OVER_60,  66.00"    // senior: senior discount
    })
    void ageClasses(String id, int age, RailCard card, double expectedPrice) {
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY,
                customer(age, PassengerType.ADULT, card), 0);
        assertEquals(expectedPrice, price);
    }

    @ParameterizedTest(name = "{0}: {1} -> {2}")
    @CsvSource({
            "EP-05, ADULT,    100.00",
            "EP-06, STUDENT,   85.00",
            "EP-07, DISABLED,  50.00"
    })
    void fareCategories(String id, PassengerType type, double expectedPrice) {
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY,
                customer(30, type, RailCard.NONE), 0);
        assertEquals(expectedPrice, price);
    }
}
