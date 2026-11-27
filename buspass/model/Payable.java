package buspass.model;

/**
 * INTERFACE (CO3): Payable defines the fare calculation contract
 * implemented by Pass and its specialized subclasses.
 */
public interface Payable {
    double calculateFare();
}
