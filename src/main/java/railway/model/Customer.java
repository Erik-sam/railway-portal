package railway.model;

/**
 * A customer profile (FR12). The age decides the child and senior discounts,
 * and a customer holds only one rail card (FR8).
 */
public record Customer(String id, String name, String email, int age,
                       PassengerType passengerType, RailCard railCard) {
}
