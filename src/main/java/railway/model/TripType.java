package railway.model;

/** One-way or round trip (FR3). Each type knows how many times the base fare is paid. */
public enum TripType {
    ONE_WAY(1),
    ROUND(2);

    private final int multiplier;

    TripType(int multiplier) {
        this.multiplier = multiplier;
    }

    public double fareFor(double baseFare) {
        return baseFare * multiplier;
    }
}
