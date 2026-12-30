package railway.booking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import railway.customer.CustomerService;
import railway.model.Booking;
import railway.model.BookingStatus;
import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.TripType;
import railway.pricing.CouponService;
import railway.pricing.PriceCalculator;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static railway.TestData.PLOVDIV_0800;
import static railway.TestData.PLOVDIV_1200;

/**
 * Lab 3 + 4: white-box tests of {@link BookingService#book} (one decision: train == null).
 * Lab 5: coupons, view, modify and cancel reservations.
 */
class BookingServiceTest {

    private BookingService bookingService;
    private Customer ivan;    // 30 years, adult, no card
    private Customer maria;   // 20 years, student, no card

    @BeforeEach
    void setUp() {
        CustomerService customerService = new CustomerService();
        ivan = customerService.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE);
        maria = customerService.addCustomer("Maria", "maria@mail.bg", 20, PassengerType.STUDENT, RailCard.NONE);
        CouponService couponService = new CouponService();
        couponService.addCoupon("SUMMER10", 0.10);
        bookingService = new BookingService(customerService, couponService, new PriceCalculator());
    }


    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("B1 [SC DC CC] no train selected -> error")
    void givenNoTrain_whenBooking_thenError() {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.book(ivan.id(), null, TripType.ONE_WAY, ""));
    }

    @Test
    @Tag("SC") @Tag("DC") @Tag("CC")
    @DisplayName("B2 [SC DC CC] round trip at 08:00 -> R-1001 for 24.00")
    void givenValidRoundTrip_whenBooking_thenReservationIsSaved() {
        // When
        Booking booking = bookingService.book(ivan.id(), PLOVDIV_0800, TripType.ROUND, "");
        // Then
        assertAll(
                () -> assertEquals("R-1001", booking.getNumber()),
                () -> assertEquals(24.00, booking.getPrice()),
                () -> assertEquals(BookingStatus.ACTIVE, booking.getStatus()));
    }

    // Lab 5

    @Test
    @DisplayName("B3 student with coupon -> 12 * 0.85 * 0.9 = 9.18")
    void givenStudentWithCoupon_whenBooking_thenBothDiscounts() {
        Booking booking = bookingService.book(maria.id(), PLOVDIV_0800, TripType.ONE_WAY, "SUMMER10");
        assertEquals(9.18, booking.getPrice());
    }

    @Test
    @DisplayName("B4 view reservations -> only the customer's own")
    void givenBookingsOfTwoCustomers_whenViewing_thenOnlyOwnAreShown() {
        // Given
        bookingService.book(ivan.id(), PLOVDIV_0800, TripType.ONE_WAY, "");
        bookingService.book(maria.id(), PLOVDIV_0800, TripType.ONE_WAY, "");
        // When + Then
        assertEquals(1, bookingService.getBookings(ivan.id()).size());
    }

    @Test
    @DisplayName("B5 modify -> new train and trip, new price 12 * 2 * 0.95 = 22.80")
    void givenBooking_whenModifying_thenPriceIsCalculatedAgain() {
        // Given
        Booking booking = bookingService.book(ivan.id(), PLOVDIV_0800, TripType.ONE_WAY, "");
        // When
        bookingService.modify(booking.getNumber(), PLOVDIV_1200, TripType.ROUND);
        // Then
        assertAll(
                () -> assertEquals("T3", booking.getTrain().id()),
                () -> assertEquals(22.80, booking.getPrice()));
    }

    @Test
    @DisplayName("B6 cancel twice -> second time is an error")
    void givenCancelledBooking_whenCancellingAgain_thenError() {
        // Given
        Booking booking = bookingService.book(ivan.id(), PLOVDIV_0800, TripType.ONE_WAY, "");
        bookingService.cancel(booking.getNumber());
        // When + Then
        assertThrows(IllegalStateException.class, () -> bookingService.cancel(booking.getNumber()));
    }
}
