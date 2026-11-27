package buspass.service;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * LOGGING (CO5): Configures java.util.logging.Logger with a FileHandler
 * to record system events, pass issuances, validations, and exceptions
 * into buspass_system.log.
 */
public class PassLogger {
    private static final Logger LOGGER = Logger.getLogger("BusPassLogger");
    private static boolean initialized = false;

    public static synchronized Logger getLogger() {
        if (!initialized) {
            try {
                FileHandler fileHandler = new FileHandler("buspass_system.log", true);
                fileHandler.setFormatter(new SimpleFormatter());
                LOGGER.addHandler(fileHandler);
                LOGGER.setUseParentHandlers(false); // keep console output clean
                LOGGER.setLevel(Level.ALL);
                initialized = true;
                LOGGER.info("Bus Pass Management Logger initialized.");
            } catch (IOException e) {
                System.err.println("Failed to initialize log file: " + e.getMessage());
            }
        }
        return LOGGER;
    }
}
