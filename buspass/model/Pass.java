package buspass.model;

/**
 * BASE CLASS IMPLEMENTING INTERFACE (CO2, CO3):
 * Demonstrates Encapsulation, Constructor Overloading, Static/this,
 * and Compile-Time Polymorphism (method overloading).
 */
public class Pass implements Payable {
    private int id;
    private Passenger passenger;
    private Route route;
    private int months;

    // Constructor 1 (standard)
    public Pass(int id, Passenger passenger, Route route, int months) {
        this.id = id;
        this.passenger = passenger;
        this.route = route;
        this.months = months;
    }

    // Constructor 2 (Constructor Overloading - defaults to 1 month)
    public Pass(int id, Passenger passenger, Route route) {
        this(id, passenger, route, 1);
    }

    public int getId() { return id; }
    public Passenger getPassenger() { return passenger; }
    public Route getRoute() { return route; }
    public int getMonths() { return months; }
    public String getType() { return "Pass"; }

    @Override
    public double calculateFare() {
        return route.getFare() * months;
    }

    // COMPILE-TIME POLYMORPHISM: Method Overloading with coupon discount
    public double calculateFare(double coupon) {
        double discounted = calculateFare() - coupon;
        return Math.max(0.0, discounted);
    }

    // Formats pass record for File I/O persistence (pipe-delimited)
    public String toFileRecord() {
        return id + "|" + passenger.getName() + "|" + passenger.getAge() + "|"
                + getType() + "|" + route.getName() + "|" + route.getFare() + "|" + months;
    }

    @Override
    public String toString() {
        return id + " | " + passenger.getName() + " (" + passenger.getAge() + " yrs)"
                + " | " + getType() + " | " + route.getName()
                + " | " + months + " months | Rs." + String.format("%.2f", calculateFare());
    }
}
