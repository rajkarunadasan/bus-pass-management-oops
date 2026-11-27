package buspass.service;

import buspass.model.*;
import java.io.*;
import java.util.List;
import java.util.StringTokenizer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * FILE HANDLING WITH STRING & STRINGTOKENIZER (CO5):
 * Writes issued passes to passes_data.txt and reloads records using
 * BufferedReader and StringTokenizer.
 */
public class PassFileManager {
    private static final String DEFAULT_FILE = "passes_data.txt";
    private static final Logger logger = PassLogger.getLogger();

    public static void savePasses(List<Pass> passes, String filename) throws IOException {
        String target = (filename == null || filename.trim().isEmpty()) ? DEFAULT_FILE : filename;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target))) {
            writer.write("ID|NAME|AGE|TYPE|ROUTE|FARE|MONTHS");
            writer.newLine();
            for (Pass p : passes) {
                writer.write(p.toFileRecord());
                writer.newLine();
            }
        }
        logger.info("Saved " + passes.size() + " passes to file: " + target);
    }

    public static int loadPasses(PassRepository repo, String filename) throws IOException {
        String target = (filename == null || filename.trim().isEmpty()) ? DEFAULT_FILE : filename;
        File file = new File(target);
        if (!file.exists()) {
            logger.warning("Data file not found: " + target);
            return 0;
        }

        int loadedCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header row
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // StringTokenizer parses pipe-delimited pass records
                StringTokenizer st = new StringTokenizer(line, "|");
                if (st.countTokens() == 7) {
                    int id = Integer.parseInt(st.nextToken().trim());
                    String name = st.nextToken().trim();
                    int age = Integer.parseInt(st.nextToken().trim());
                    String type = st.nextToken().trim();
                    String routeName = st.nextToken().trim();
                    double routeFare = Double.parseDouble(st.nextToken().trim());
                    int months = Integer.parseInt(st.nextToken().trim());

                    Passenger passenger = new Passenger(name, age);
                    Route route = new Route(routeName, routeFare);
                    Pass pass = type.equalsIgnoreCase("Student")
                            ? new StudentPass(id, passenger, route, months)
                            : new GeneralPass(id, passenger, route, months);

                    repo.registerPass(pass);
                    loadedCount++;
                }
            }
        } catch (NumberFormatException e) {
            logger.log(Level.SEVERE, "Corrupted numeric record in " + target, e);
        }
        logger.info("Loaded " + loadedCount + " passes from file: " + target);
        return loadedCount;
    }
}
