package buspass.model;

/**
 * INHERITANCE & RUNTIME POLYMORPHISM (CO2):
 * StudentPass extends Pass and provides a 50% student concession.
 */
public class StudentPass extends Pass {
    public StudentPass(int id, Passenger p, Route r, int months) {
        super(id, p, r, months);
    }

    @Override
    public String getType() {
        return "Student";
    }

    // RUNTIME POLYMORPHISM: Method Overriding (50% student discount)
    @Override
    public double calculateFare() {
        return super.calculateFare() * 0.5;
    }
}
