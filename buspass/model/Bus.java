package buspass.model;

/**
 * ENCAPSULATION (CO2): Associates a college bus number with its Route.
 */
public class Bus {
    private int busNo;
    private Route route;

    public Bus(int busNo, Route route) {
        this.busNo = busNo;
        this.route = route;
    }

    public int getBusNo() {
        return busNo;
    }

    public Route getRoute() {
        return route;
    }

    @Override
    public String toString() {
        return "Bus " + busNo + " : " + route.toString();
    }
}
