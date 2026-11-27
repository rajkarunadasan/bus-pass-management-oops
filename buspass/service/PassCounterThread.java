package buspass.service;

import buspass.model.InvalidPassException;
import buspass.model.Pass;

/**
 * MULTITHREADING & THREAD PRIORITY (CO4):
 * Simulates simultaneous pass issuance counters (Express Student Counter
 * vs General Counter) feeding a shared synchronized PassPrintQueue.
 */
public class PassCounterThread extends Thread {
    private final PassRepository repo;
    private final PassPrintQueue printQueue;
    private final String passengerName;
    private final int age;
    private final int routeIndex;
    private final int months;
    private final int passType;

    public PassCounterThread(String counterName, int priority, PassRepository repo,
                             PassPrintQueue printQueue, String passengerName,
                             int age, int routeIndex, int months, int passType) {
        super(counterName);
        this.setPriority(priority);
        this.repo = repo;
        this.printQueue = printQueue;
        this.passengerName = passengerName;
        this.age = age;
        this.routeIndex = routeIndex;
        this.months = months;
        this.passType = passType;
    }

    @Override
    public void run() {
        try {
            System.out.println("[" + getName() + " | Priority=" + getPriority()
                    + "] Processing request for " + passengerName + "...");
            Pass issued = repo.issuePass(passengerName, age, routeIndex, months, passType);
            Thread.sleep(150); // simulate verification delay
            printQueue.submitForPrinting(issued, getName());
        } catch (InvalidPassException e) {
            System.out.println("[" + getName() + "] Rejected: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Consumer Runnable that prints issued passes from PassPrintQueue.
     */
    public static class CardPrinterWorker implements Runnable {
        private final PassPrintQueue printQueue;

        public CardPrinterWorker(PassPrintQueue printQueue) {
            this.printQueue = printQueue;
        }

        @Override
        public void run() {
            try {
                Pass p;
                while ((p = printQueue.takeNextPass()) != null) {
                    System.out.println("[CardPrinter] Printed Smart Card -> ID:"
                            + p.getId() + " | " + p.getPassenger().getFormattedName()
                            + " | " + p.getType() + " | Rs." + String.format("%.2f", p.calculateFare()));
                    Thread.sleep(120);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
