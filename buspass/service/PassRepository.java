package buspass.service;

import buspass.model.*;
import java.util.*;
import java.util.logging.Logger;

/**
 * COLLECTIONS & SYNCHRONIZATION (CO4, CO5):
 * Uses ArrayList, LinkedList, HashSet, LinkedHashSet, and TreeSet
 * to manage TCE routes, buses, issued passes, recent queue, unique IDs,
 * active routes, and sorted passenger directory.
 */
public class PassRepository {
    private final ArrayList<Route> routes = new ArrayList<>();
    private final ArrayList<Bus> buses = new ArrayList<>();
    private final ArrayList<Pass> passes = new ArrayList<>();
    private final LinkedList<Pass> recentQueue = new LinkedList<>();
    private final HashSet<Integer> issuedPassIds = new HashSet<>();
    private final LinkedHashSet<String> activeRoutes = new LinkedHashSet<>();
    private final TreeSet<String> sortedPassengers = new TreeSet<>();

    private int nextPassId = 1000;
    private final Logger logger = PassLogger.getLogger();

    public PassRepository() {
        initializeTceRoutes();
    }

    private void initializeTceRoutes() {
        routes.add(new Route("Periyar - TCE", 300));
        routes.add(new Route("Mattuthavani - TCE", 400));
        routes.add(new Route("Anna Nagar - TCE", 350));
        routes.add(new Route("Thirumangalam - TCE", 450));
        routes.add(new Route("Simmakkal - TCE", 280));
        routes.add(new Route("KK Nagar - TCE", 320));
        routes.add(new Route("Goripalayam - TCE", 330));
        routes.add(new Route("Villapuram - TCE", 380));

        for (int i = 0; i < routes.size(); i++) {
            buses.add(new Bus(101 + i, routes.get(i)));
        }
        logger.info("Initialized " + routes.size() + " TCE Madurai bus routes.");
    }

    public ArrayList<Route> getRoutes() { return routes; }
    public ArrayList<Bus> getBuses() { return buses; }
    public synchronized ArrayList<Pass> getPasses() { return new ArrayList<>(passes); }
    public synchronized LinkedList<Pass> getRecentQueue() { return new LinkedList<>(recentQueue); }
    public synchronized HashSet<Integer> getIssuedPassIds() { return new HashSet<>(issuedPassIds); }
    public synchronized LinkedHashSet<String> getActiveRoutes() { return new LinkedHashSet<>(activeRoutes); }
    public synchronized TreeSet<String> getSortedPassengers() { return new TreeSet<>(sortedPassengers); }

    /**
     * SYNCHRONIZED ISSUANCE (CO4): Ensures thread-safe Pass ID allocation
     * and collection updates across concurrent counters.
     */
    public synchronized Pass issuePass(String name, int age, int routeIndex, int months, int type)
            throws InvalidPassException {
        if (name == null || name.trim().isEmpty()) {
            logger.warning("Pass issuance failed: Empty passenger name.");
            throw new InvalidPassException("Passenger name cannot be empty.");
        }
        if (age <= 0 || age > 100) {
            logger.warning("Pass issuance failed: Invalid age " + age);
            throw new InvalidPassException("Age must be between 1 and 100.");
        }
        if (routeIndex < 0 || routeIndex >= routes.size()) {
            logger.warning("Pass issuance failed: Invalid route index " + routeIndex);
            throw new InvalidPassException("Invalid route selection.");
        }
        if (months < 1 || months > 12) {
            logger.warning("Pass issuance failed: Invalid duration " + months);
            throw new InvalidPassException("Months must be between 1 and 12.");
        }

        Passenger passenger = new Passenger(name, age);
        Route selectedRoute = routes.get(routeIndex);
        int assignedId = nextPassId++;

        Pass newPass;
        if (type == 1) {
            if (age > 25) {
                nextPassId--;
                logger.warning("StudentPass rejected for age " + age + " (" + name + ")");
                throw new InvalidPassException("Student pass is valid only for age 25 or below.");
            }
            newPass = new StudentPass(assignedId, passenger, selectedRoute, months);
        } else if (type == 2) {
            newPass = new GeneralPass(assignedId, passenger, selectedRoute, months);
        } else {
            nextPassId--;
            throw new InvalidPassException("Invalid pass type (1-Student, 2-General).");
        }

        registerPass(newPass);
        logger.info("Issued " + newPass.getType() + " Pass ID=" + assignedId
                + " to " + passenger.getName() + " | Route=" + selectedRoute.getName()
                + " | Fare=Rs." + newPass.calculateFare());
        return newPass;
    }

    public synchronized void registerPass(Pass pass) {
        if (!issuedPassIds.contains(pass.getId())) {
            passes.add(pass);
            issuedPassIds.add(pass.getId());
            activeRoutes.add(pass.getRoute().getName());
            sortedPassengers.add(pass.getPassenger().getName());

            recentQueue.addFirst(pass);
            if (recentQueue.size() > 5) {
                recentQueue.removeLast();
            }
            if (pass.getId() >= nextPassId) {
                nextPassId = pass.getId() + 1;
            }
        }
    }

    public synchronized Pass validatePassById(int id) throws InvalidPassException {
        if (!issuedPassIds.contains(id)) {
            logger.warning("Validation failed: Pass ID " + id + " not found.");
            throw new InvalidPassException("Pass ID " + id + " not found.");
        }
        for (Pass p : passes) {
            if (p.getId() == id) {
                logger.info("Validated Pass ID=" + id + " (" + p.getPassenger().getName() + ")");
                return p;
            }
        }
        throw new InvalidPassException("Pass ID " + id + " not found.");
    }

    // String handling search (case-insensitive substring match)
    public synchronized ArrayList<Pass> searchPasses(String keyword) {
        ArrayList<Pass> result = new ArrayList<>();
        String query = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (Pass p : passes) {
            if (query.isEmpty()
                    || p.getPassenger().getName().toLowerCase().contains(query)
                    || p.getRoute().getName().toLowerCase().contains(query)
                    || p.getType().toLowerCase().contains(query)
                    || String.valueOf(p.getId()).contains(query)) {
                result.add(p);
            }
        }
        return result;
    }
}
