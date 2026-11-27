package buspass.model;

/**
 * ENCAPSULATION (CO2): Represents a TCE Madurai college bus route
 * with private fields and controlled getter/setter access.
 */
public class Route {
    private String name;
    private double fare;

    public Route(String name, double fare) {
        this.name = name.trim();
        this.fare = fare;
    }

    public String getName() {
        return name;
    }

    public double getFare() {
        return fare;
    }

    public void setFare(double fare) {
        if (fare > 0) {
            this.fare = fare;
        }
    }

    @Override
    public String toString() {
        return name + " (Rs." + fare + "/month)";
    }
}
