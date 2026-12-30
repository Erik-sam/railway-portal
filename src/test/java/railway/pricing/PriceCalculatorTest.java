package railway.pricing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.TripType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static railway.TestData.customer;
import static railway.TestData.train100;

/**
 * Lab 3 + 4: white-box tests of {@link PriceCalculator} (tags = coverage set SC, DC, CC).
 * Lab 5: round trip, passenger type and coupon together.
 */
class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator();

    // isSaverTime: (A: time >= 930 && B: time <= 1600) || C: time > 1930

    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("S1 [SC DC CC] 12:00 is saver (A=T, B=T, C=F)")
    void givenNoon_whenCheckingSaverTime_thenTrue() {
        assertTrue(calculator.isSaverTime(1200));
    }

    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("S2 [SC DC CC] 08:00 is rush hour (A=F, B=T, C=F)")
    void givenMorningRushHour_whenCheckingSaverTime_thenFalse() {
        assertFalse(calculator.isSaverTime(800));
    }

    @Test
    @Tag("CC")
    @DisplayName("S3 [CC] 20:00 is saver (A=T, B=F, C=T)")
    void givenEvening_whenCheckingSaverTime_thenTrue() {
        assertTrue(calculator.isSaverTime(2000));
    }

    // calculatePrice: fare 100, one-way, adult type, no coupon
    // D1 saver | D2 age < 16 | D3 family card | D4 (A: age >= 60 && B: card == OVER_60)

    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("P1 [SC DC CC] 12:00, child 10, family card -> 100 * 0.95 * 0.5 = 47.50")
    void givenSaverTimeChildWithFamilyCard_whenCalculating_thenBothDiscounts() {
        // Given
        Customer child = customer(10, PassengerType.ADULT, RailCard.FAMILY);
        // When
        double price = calculator.calculatePrice(train100(1200), TripType.ONE_WAY, child, 0);
        // Then
        assertEquals(47.50, price);
    }

    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("P2 [SC DC CC] 08:00, child 10, no card -> 100 * 0.9 = 90.00")
    void givenRushHourChildWithoutCard_whenCalculating_thenChildDiscount() {
        // Given
        Customer child = customer(10, PassengerType.ADULT, RailCard.NONE);
        // When
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY, child, 0);
        // Then
        assertEquals(90.00, price);
    }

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

    @Test
    @Tag("CC")
    @DisplayName("P4 [CC] 08:00, senior 70, no card -> 100.00 (A=T, B=F)")
    void givenSeniorWithoutCard_whenCalculating_thenNoDiscount() {
        // Given
        Customer senior = customer(70, PassengerType.ADULT, RailCard.NONE);
        // When
        double price = calculator.calculatePrice(train100(800), TripType.ONE_WAY, senior, 0);
        // Then
        assertEquals(100.00, price);
    }

    // Lab 5

    @Test
    @DisplayName("P5 round trip, student, coupon 10% -> 100 * 2 * 0.85 * 0.9 = 153.00")
    void givenRoundTripStudentWithCoupon_whenCalculating_thenAllApply() {
        // Given
        Customer student = customer(20, PassengerType.STUDENT, RailCard.NONE);
        // When
        double price = calculator.calculatePrice(train100(800), TripType.ROUND, student, 0.10);
        // Then
        assertEquals(153.00, price);
    }
}
