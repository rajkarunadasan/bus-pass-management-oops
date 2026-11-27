package buspass.model;

/**
 * ENCAPSULATION & STRING HANDLING (CO2, CO5): Stores passenger details
 * with normalized string formatting.
 */
public class Passenger {
    private String name;
    private int age;

    public Passenger(String name, int age) {
        // String handling: trim extra spaces and capitalize neatly
        String cleaned = (name == null) ? "" : name.trim();
        this.name = cleaned.isEmpty() ? "Unknown" : cleaned;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getFormattedName() {
        return name.toUpperCase();
    }
}
