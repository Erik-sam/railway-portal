package railway.model;

/** Passenger types with their own discount (FR13). */
public enum PassengerType {
    ADULT(0.0),
    STUDENT(0.15),
    DISABLED(0.5);

    private final double discount;

    PassengerType(double discount) {
        this.discount = discount;
    }

    public double discount() {
        return discount;
    }
}
