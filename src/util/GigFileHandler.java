
package src.util;

import src.model.Gig;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class GigFileHandler {

    public static Path exportGigs(
            int sellerId, List<Gig> gigs) throws IOException {

        Path folder = Paths.get("reports");

        Files.createDirectories(folder);

        Path file = folder.resolve(
                "seller_gigs_" + sellerId + ".csv");

        try (BufferedWriter writer = Files.newBufferedWriter(
                file, StandardCharsets.UTF_8)) {

            writer.write("Gig ID,Title,Description,Price,Status");
            writer.newLine();

            for (Gig gig : gigs) {

                writer.write(
                    gig.getGigId() + "," +
                    csv(gig.getTitle()) + "," +
                    csv(gig.getDescription()) + "," +
                    gig.getPrice() + "," +
                    gig.getStatus()
                );

                writer.newLine();
            }
        }

        return file;
    }

    private static String csv(String value) {
        if (value == null) return "";

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
