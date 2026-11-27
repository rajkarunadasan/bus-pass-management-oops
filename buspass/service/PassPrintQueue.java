package buspass.service;

import buspass.model.Pass;
import java.util.LinkedList;
import java.util.logging.Logger;

/**
 * INTER-THREAD COMMUNICATION (CO4):
 * Producer-Consumer queue using synchronized, wait(), and notifyAll()
 * to coordinate concurrent pass counters and the card printing daemon.
 */
public class PassPrintQueue {
    private final LinkedList<Pass> printBuffer = new LinkedList<>();
    private final int capacity;
    private boolean finished = false;
    private final Logger logger = PassLogger.getLogger();

    public PassPrintQueue(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void submitForPrinting(Pass pass, String counterName) throws InterruptedException {
        while (printBuffer.size() == capacity) {
            wait(); // wait until printer clears a slot
        }
        printBuffer.addLast(pass);
        System.out.println("[" + counterName + "] Queued Pass #" + pass.getId()
                + " (" + pass.getPassenger().getName() + ") for Smart Card Printing.");
        logger.info(counterName + " queued Pass #" + pass.getId());
        notifyAll();
    }

    public synchronized Pass takeNextPass() throws InterruptedException {
        while (printBuffer.isEmpty() && !finished) {
            wait(); // wait until a counter produces a pass
        }
        if (printBuffer.isEmpty()) {
            return null;
        }
        Pass next = printBuffer.removeFirst();
        notifyAll();
        return next;
    }

    public synchronized void markFinished() {
        this.finished = true;
        notifyAll();
    }
}
