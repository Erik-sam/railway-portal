package railway.pricing;

import railway.model.Customer;
import railway.model.RailCard;
import railway.model.Train;
import railway.model.TripType;

/**
 * All pricing rules of the portal in one place.
 * The discounts are applied one after another: saver, child, senior, passenger type, coupon.
 */
public class PriceCalculator {

    private static final int SAVER_START = 930;
    private static final int SAVER_END = 1600;
    private static final int RUSH_END = 1930;
    private static final int CHILD_AGE = 16;
    private static final int SENIOR_AGE = 60;

    private static final double SAVER_DISCOUNT = 0.05;
    private static final double FAMILY_CHILD_DISCOUNT = 0.50;
    private static final double CHILD_DISCOUNT = 0.10;
    private static final double SENIOR_DISCOUNT = 0.34;

    /** FR4, FR5: saver from 09:30 to 16:00 and after 19:30, otherwise rush hour (full fare). */
    public boolean isSaverTime(int time) {
        if ((time >= SAVER_START && time <= SAVER_END) || time > RUSH_END) {
            return true;
        }
        return false;
    }

    /**
     * Calculates the final price of a ticket, rounded to 2 decimals.
     *
     * @param couponDiscount 0.10 for 10%, or 0 when no coupon is used
     */
    public double calculatePrice(Train train, TripType tripType, Customer customer, double couponDiscount) {
        double price = tripType.fareFor(train.baseFare());

        if (isSaverTime(train.departure())) {                                          // FR5
            price = price * (1 - SAVER_DISCOUNT);
        }
        if (customer.age() < CHILD_AGE) {                                              // FR7
            if (customer.railCard() == RailCard.FAMILY) {
                price = price * (1 - FAMILY_CHILD_DISCOUNT);
            } else {
                price = price * (1 - CHILD_DISCOUNT);
            }
        }
        if (customer.age() >= SENIOR_AGE && customer.railCard() == RailCard.OVER_60) { // FR6
            price = price * (1 - SENIOR_DISCOUNT);
        }
        price = price * (1 - customer.passengerType().discount());                     // FR13
        price = price * (1 - couponDiscount);                                           // FR14

        return Math.round(price * 100) / 100.0;
    }
}
