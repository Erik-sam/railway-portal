package railway.model;

/**
 * A train from Sofia.
 *
 * @param departure departure time as a number HHMM, e.g. 1310 means 13:10
 * @param baseFare  price of a one-way ticket before any discount, in EUR
 */
public record Train(String id, String destination, int departure, double baseFare) {
}
