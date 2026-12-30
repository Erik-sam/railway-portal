package railway.model;

/**
 * A reservation (FR11). It can be changed while it is ACTIVE.
 * The coupon discount is kept, so a new price can be calculated after a change.
 */
public class Booking {

    private final String number;
    private final String customerId;
    private final double couponDiscount;
    private Train train;
    private TripType tripType;
    private double price;
    private BookingStatus status = BookingStatus.ACTIVE;

    public Booking(String number, String customerId, Train train, TripType tripType,
                   double couponDiscount, double price) {
        this.number = number;
        this.customerId = customerId;
        this.train = train;
        this.tripType = tripType;
        this.couponDiscount = couponDiscount;
        this.price = price;
    }

    public void change(Train newTrain, TripType newTripType, double newPrice) {
        train = newTrain;
        tripType = newTripType;
        price = newPrice;
    }

    public void cancel() {
        status = BookingStatus.CANCELLED;
    }

    public String getNumber() { return number; }
    public String getCustomerId() { return customerId; }
    public double getCouponDiscount() { return couponDiscount; }
    public Train getTrain() { return train; }
    public TripType getTripType() { return tripType; }
    public double getPrice() { return price; }
    public BookingStatus getStatus() { return status; }

    @Override
    public String toString() {
        return number + " | " + train.id() + " to " + train.destination() + " | " + tripType
                + " | " + String.format("%.2f EUR", price) + " | " + status;
    }
}
