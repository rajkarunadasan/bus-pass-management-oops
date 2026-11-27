package buspass.model;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2):
 * GeneralPass extends Pass and provides a 10% discount for 6+ months.
 */
public class GeneralPass extends Pass {
    public GeneralPass(int id, Passenger p, Route r, int months) {
        super(id, p, r, months);
    }

    @Override
    public String getType() {
        return "General";
    }

    // RUNTIME POLYMORPHISM: Method Overriding (10% discount for 6+ months)
    @Override
    public double calculateFare() {
        if (getMonths() >= 6) {
            return super.calculateFare() * 0.9;
        } else {
            return super.calculateFare();
        }
    }
}
