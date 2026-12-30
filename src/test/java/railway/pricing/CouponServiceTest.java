package railway.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Lab 5: discount coupons (FR14). */
class CouponServiceTest {

    private CouponService couponService;

    @BeforeEach
    void setUp() {
        couponService = new CouponService();
        couponService.addCoupon("SUMMER10", 0.10);
    }

    @Test
    @DisplayName("K1 existing coupon -> its discount")
    void givenExistingCoupon_whenGettingDiscount_thenItIsReturned() {
        assertEquals(0.10, couponService.getDiscount("SUMMER10"));
    }

    @Test
    @DisplayName("K2 no coupon -> discount 0")
    void givenNoCode_whenGettingDiscount_thenZero() {
        assertEquals(0.0, couponService.getDiscount(""));
    }

    @Test
    @DisplayName("K3 unknown coupon -> error")
    void givenUnknownCode_whenGettingDiscount_thenError() {
        assertThrows(IllegalArgumentException.class, () -> couponService.getDiscount("FREE100"));
    }
}
