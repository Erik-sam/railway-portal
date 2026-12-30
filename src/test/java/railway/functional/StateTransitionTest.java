package railway.functional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import railway.booking.BookingService;
import railway.customer.CustomerService;
import railway.model.Booking;
import railway.model.BookingStatus;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.TripType;
import railway.pricing.CouponService;
import railway.pricing.PriceCalculator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static railway.TestData.PLOVDIV_0800;
import static railway.TestData.PLOVDIV_1200;

/** Lab 6: State Transition Testing of a reservation: No Reservation -> Active -> Cancelled. */
class StateTransitionTest {

    private BookingService bookingService;
    private String customerId;

    @BeforeEach
    void setUp() {
        CustomerService customers = new CustomerService();
        customerId = customers.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE).id();
        bookingService = new BookingService(customers, new CouponService(), new PriceCalculator());
    }

    private Booking active() {
        return bookingService.book(customerId, PLOVDIV_0800, TripType.ONE_WAY, "");
    }

    private Booking cancelled() {
        return bookingService.cancel(active().getNumber());
    }

    @Test
    @DisplayName("ST-01: No Reservation --create--> Active")
    void create() {
        assertEquals(BookingStatus.ACTIVE, active().getStatus());
    }

    @Test
    @DisplayName("ST-02: Active --view--> Active")
    void viewActive() {
        String number = active().getNumber();
        assertEquals(BookingStatus.ACTIVE, bookingService.getBooking(number).getStatus());
    }

    @Test
    @DisplayName("ST-03: Active --modify--> Active")
    void modifyActive() {
        Booking booking = bookingService.modify(active().getNumber(), PLOVDIV_1200, TripType.ONE_WAY);
        assertEquals(BookingStatus.ACTIVE, booking.getStatus());
    }

    @Test
    @DisplayName("ST-04: Active --cancel--> Cancelled")
    void cancelActive() {
        assertEquals(BookingStatus.CANCELLED, bookingService.cancel(active().getNumber()).getStatus());
    }

    @Test
    @DisplayName("ST-05: Cancelled --view--> Cancelled")
    void viewCancelled() {
        String number = cancelled().getNumber();
        assertEquals(BookingStatus.CANCELLED, bookingService.getBooking(number).getStatus());
    }

    @Test
    @DisplayName("ST-06: Cancelled --modify--> error")
    void modifyCancelled() {
        String number = cancelled().getNumber();
        assertThrows(IllegalStateException.class, () -> bookingService.modify(number, PLOVDIV_1200, TripType.ONE_WAY));
    }

    @Test
    @DisplayName("ST-07: Cancelled --cancel--> error")
    void cancelCancelled() {
        String number = cancelled().getNumber();
        assertThrows(IllegalStateException.class, () -> bookingService.cancel(number));
    }

    @Test
    @DisplayName("ST-08: No Reservation --modify--> error")
    void modifyMissing() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.modify("R-9999", PLOVDIV_1200, TripType.ONE_WAY));
    }

    @Test
    @DisplayName("ST-09: No Reservation --cancel--> error")
    void cancelMissing() {
        assertThrows(IllegalArgumentException.class, () -> bookingService.cancel("R-9999"));
    }
}
