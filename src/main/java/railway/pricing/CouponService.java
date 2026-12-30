package railway.pricing;

import java.util.HashMap;
import java.util.Map;

/** Discount coupons used during booking (FR14), e.g. "SUMMER10" = 10%. */
public class CouponService {

    private final Map<String, Double> coupons = new HashMap<>();

    /** @param discount between 0 and 1, e.g. 0.10 for 10% */
    public void addCoupon(String code, double discount) {
        if (discount <= 0 || discount >= 1) {
            throw new IllegalArgumentException("Discount must be between 0 and 1: " + discount);
        }
        coupons.put(code, discount);
    }

    /** Returns the discount of the code, 0 for an empty code, or an error for an unknown code. */
    public double getDiscount(String code) {
        if (code == null || code.isBlank()) {
            return 0;
        }
        Double discount = coupons.get(code);
        if (discount == null) {
            throw new IllegalArgumentException("Unknown coupon: " + code);
        }
        return discount;
    }
}
