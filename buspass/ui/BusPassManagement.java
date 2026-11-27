package buspass.ui;

import buspass.model.*;
import buspass.service.*;
import java.io.IOException;
import java.util.Scanner;

/**
 * MAIN DRIVER (CO1 - CO6):
 * Command-Line Compilation & Execution:
 *   javac -d . buspass/model/*.java buspass/service/*.java buspass/ui/*.java
 *   java buspass.ui.BusPassManagement
 */
public class BusPassManagement {
    static Scanner sc = new Scanner(System.in);

    static int readInt(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        PassRepository repo = new PassRepository();

        // Auto-load saved passes if passes_data.txt exists
        try {
            int loaded = PassFileManager.loadPasses(repo, "passes_data.txt");
            if (loaded > 0) {
                System.out.println("Restored " + loaded + " saved pass(es) from passes_data.txt");
            }
        } catch (IOException e) {
            System.out.println("Startup load note: " + e.getMessage());
        }

        int choice;
        do {
            System.out.println("\n=== TCE Bus Pass Management System (Assignment 2) ===");
            System.out.println("1. View TCE Routes and Buses");
            System.out.println("2. Issue New Bus Pass");
            System.out.println("3. View All Passes & Collections Analytics");
            System.out.println("4. Validate Pass (with Rs.50 Coupon)");
            System.out.println("5. Run Multithreaded Counter & Print Queue Demo");
            System.out.println("6. Save Passes to File (passes_data.txt)");
            System.out.println("7. Launch AWT Event Handling GUI");
            System.out.println("8. Exit");
            choice = readInt("Choice: ");

            switch (choice) {
                case 1:
                    for (int i = 0; i < repo.getBuses().size(); i++) {
                        System.out.println((i + 1) + ". " + repo.getBuses().get(i));
                    }
                    break;

                case 2:
                    System.out.print("Passenger name: ");
                    String name = sc.nextLine();
                    int age = readInt("Age: ");
                    int r = readInt("Route (1-" + repo.getRoutes().size() + "): ");
                    int months = readInt("Months (1-12): ");
                    int type = readInt("Type (1-Student, 2-General): ");
                    try {
                        Pass ps = repo.issuePass(name, age, r - 1, months, type);
                        System.out.println("Pass issued -> " + ps);
                    } catch (InvalidPassException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 3:
                    if (repo.getPasses().isEmpty()) {
                        System.out.println("No passes issued yet.");
                    } else {
                        System.out.println("--- Issued Passes (ArrayList) ---");
                        for (Pass ps : repo.getPasses()) {
                            System.out.println(ps);
                        }
                        System.out.println("HashSet Unique IDs       : " + repo.getIssuedPassIds());
                        System.out.println("LinkedHashSet Active Rts : " + repo.getActiveRoutes());
                        System.out.println("TreeSet Sorted Names     : " + repo.getSortedPassengers());
                        System.out.println("LinkedList Recent Queue  : " + repo.getRecentQueue().size() + " item(s)");
                    }
                    break;

                case 4:
                    int id = readInt("Enter Pass ID: ");
                    try {
                        Pass found = repo.validatePassById(id);
                        System.out.println("Valid pass of " + found.getPassenger().getName()
                                + " | Fare: Rs." + found.calculateFare()
                                + " | With Rs.50 Coupon: Rs." + found.calculateFare(50));
                    } catch (InvalidPassException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 5:
                    PassPrintQueue queue = new PassPrintQueue(2);
                    Thread printer = new Thread(new PassCounterThread.CardPrinterWorker(queue), "CardPrinter");
                    PassCounterThread t1 = new PassCounterThread("Express-Counter-1", Thread.MAX_PRIORITY,
                            repo, queue, "Raj Karunadasan A", 19, 0, 6, 1);
                    PassCounterThread t2 = new PassCounterThread("General-Counter-2", Thread.NORM_PRIORITY,
                            repo, queue, "Mukesh Sundar M", 20, 1, 6, 2);
                    PassCounterThread t3 = new PassCounterThread("Express-Counter-3", Thread.MAX_PRIORITY,
                            repo, queue, "Sabarish P", 19, 2, 4, 1);
                    printer.start();
                    t1.start();
                    t2.start();
                    t3.start();
                    try {
                        t1.join();
                        t2.join();
                        t3.join();
                        queue.markFinished();
                        printer.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    break;

                case 6:
                    try {
                        PassFileManager.savePasses(repo.getPasses(), "passes_data.txt");
                        System.out.println("Saved passes to passes_data.txt successfully.");
                    } catch (IOException e) {
                        System.out.println("Save error: " + e.getMessage());
                    }
                    break;

                case 7:
                    System.out.println("Launching AWT Event Handling GUI...");
                    new BusPassGUI(repo);
                    break;

                case 8:
                    try {
                        PassFileManager.savePasses(repo.getPasses(), "passes_data.txt");
                    } catch (IOException ignored) {}
                    System.out.println("Data saved. Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 8);
    }
}
