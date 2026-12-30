package railway.booking;

import railway.customer.CustomerService;
import railway.model.Booking;
import railway.model.BookingStatus;
import railway.model.Customer;
import railway.model.Train;
import railway.model.TripType;
import railway.pricing.CouponService;
import railway.pricing.PriceCalculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Reservations: book, view, modify and cancel (FR10, FR11).
 * Connects the customer, the coupon and the price calculator.
 * The services are given in the constructor, so a test can prepare them (dependency injection).
 */
public class BookingService {

    private final CustomerService customerService;
    private final CouponService couponService;
    private final PriceCalculator priceCalculator;
    private final List<Booking> bookings = new ArrayList<>();

    public BookingService(CustomerService customerService, CouponService couponService,
                          PriceCalculator priceCalculator) {
        this.customerService = customerService;
        this.couponService = couponService;
        this.priceCalculator = priceCalculator;
    }

    /** Creates a reservation R-1001, R-1002, ... The coupon code may be empty. */
    public Booking book(String customerId, Train train, TripType tripType, String couponCode) {
        checkTrain(train);
        Customer customer = customerService.getCustomer(customerId);
        double couponDiscount = couponService.getDiscount(couponCode);
        double price = priceCalculator.calculatePrice(train, tripType, customer, couponDiscount);

        Booking booking = new Booking("R-" + (1001 + bookings.size()), customerId, train, tripType,
                couponDiscount, price);
        bookings.add(booking);
        return booking;
    }

    public Booking getBooking(String number) {
        for (Booking booking : bookings) {
            if (booking.getNumber().equals(number)) {
                return booking;
            }
        }
        throw new IllegalArgumentException("Booking not found: " + number);
    }

    /** All reservations of one customer, cancelled ones included. */
    public List<Booking> getBookings(String customerId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.getCustomerId().equals(customerId)) {
                result.add(booking);
            }
        }
        return result;
    }

    /** Changes the train and trip type of an active reservation and calculates the price again. */
    public Booking modify(String number, Train newTrain, TripType newTripType) {
        checkTrain(newTrain);
        Booking booking = getActiveBooking(number);
        Customer customer = customerService.getCustomer(booking.getCustomerId());
        double newPrice = priceCalculator.calculatePrice(newTrain, newTripType, customer, booking.getCouponDiscount());
        booking.change(newTrain, newTripType, newPrice);
        return booking;
    }

    public Booking cancel(String number) {
        Booking booking = getActiveBooking(number);
        booking.cancel();
        return booking;
    }

    private void checkTrain(Train train) {
        if (train == null) {
            throw new IllegalArgumentException("Please select a train");
        }
    }

    /** A cancelled reservation cannot be modified or cancelled again. */
    private Booking getActiveBooking(String number) {
        Booking booking = getBooking(number);
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled: " + number);
        }
        return booking;
    }
}
