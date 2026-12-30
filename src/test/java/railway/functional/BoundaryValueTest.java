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

/** Lab 6: Boundary Value Analysis of the departure time (FR4, FR5) and the age (FR7). */
class BoundaryValueTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @ParameterizedTest(name = "{0}: departure {1} -> saver = {2}")
    @CsvSource({
            "BVA-01,    0, false",
            "BVA-02,  929, false",
            "BVA-03,  930, true",
            "BVA-04, 1600, true",
            "BVA-05, 1601, false",
            "BVA-06, 1930, false",
            "BVA-07, 1931, true",
            "BVA-08, 2359, true"
    })
    void timeBoundaries(String id, int time, boolean expectedSaver) {
        assertEquals(expectedSaver, calculator.isSaverTime(time));
    }

    @Test
    @DisplayName("BVA-09: age -1 -> error")
    void ageBelowZero() {
        assertThrows(IllegalArgumentException.class, () -> new CustomerService()
                .addCustomer("Ani", "ani@mail.bg", -1, PassengerType.ADULT, RailCard.FAMILY));
    }

    // Family card, 08:00, fare 100: a child is 0-15 years old
    @ParameterizedTest(name = "{0}: age {1} -> {2}")
    @CsvSource({
            "BVA-10,  0,  50.00",
            "BVA-11, 15,  50.00",
            "BVA-12, 16, 100.00"
    })
    void childAgeBoundaries(String id, int age, double expectedPrice) {
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY,
                customer(age, PassengerType.ADULT, RailCard.FAMILY), 0);
        assertEquals(expectedPrice, price);
    }
}
