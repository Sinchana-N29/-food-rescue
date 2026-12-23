package com.foodrescue.javafx.examplefeature;

import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports donations and food requests to UTF-8 CSV files using buffered File I/O.
 */
@Component
public class CsvReportExporter implements ReportExporter {

    private static final String DONATION_HEADER =
            "ID,Food Name,Category,Quantity,Donor,Expiry Date,Status";
    private static final String REQUEST_HEADER =
            "ID,Requester Name,Food Name,Quantity,Contact Number,Status";

    @Override
    public void exportDonations(List<Donation> donations, Path outputPath) throws IOException {
        ensureParentExists(outputPath);
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write(DONATION_HEADER);
            writer.newLine();
            for (Donation d : donations) {
                writer.write(String.join(",",
                        String.valueOf(d.getId()),
                        escape(d.getFoodName()),
                        escape(d.getCategory()),
                        String.valueOf(d.getQuantity()),
                        escape(d.getDonor()),
                        escape(d.getExpiryTime()),
                        escape(d.getStatus())));
                writer.newLine();
            }
        }
    }

    @Override
    public void exportRequests(List<FoodRequest> requests, Path outputPath) throws IOException {
        ensureParentExists(outputPath);
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write(REQUEST_HEADER);
            writer.newLine();
            for (FoodRequest r : requests) {
                writer.write(String.join(",",
                        String.valueOf(r.getId()),
                        escape(r.getRequesterName()),
                        escape(r.getFoodName()),
                        String.valueOf(r.getQuantity()),
                        escape(r.getContactNumber()),
                        escape(r.getStatus())));
                writer.newLine();
            }
        }
    }

    /** Overloaded helper that writes both donations and requests into one combined report file. */
    public void exportSummaryReport(List<Donation> donations,
                                    List<FoodRequest> requests,
                                    Path outputPath) throws IOException {
        ensureParentExists(outputPath);
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write("DONATIONS");
            writer.newLine();
            writer.write(DONATION_HEADER);
            writer.newLine();
            for (Donation d : donations) {
                writer.write(String.join(",",
                        String.valueOf(d.getId()),
                        escape(d.getFoodName()),
                        escape(d.getCategory()),
                        String.valueOf(d.getQuantity()),
                        escape(d.getDonor()),
                        escape(d.getExpiryTime()),
                        escape(d.getStatus())));
                writer.newLine();
            }
            writer.newLine();
            writer.write("REQUESTS");
            writer.newLine();
            writer.write(REQUEST_HEADER);
            writer.newLine();
            for (FoodRequest r : requests) {
                writer.write(String.join(",",
                        String.valueOf(r.getId()),
                        escape(r.getRequesterName()),
                        escape(r.getFoodName()),
                        String.valueOf(r.getQuantity()),
                        escape(r.getContactNumber()),
                        escape(r.getStatus())));
                writer.newLine();
            }
        }
    }

    private static void ensureParentExists(Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
