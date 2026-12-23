package com.foodrescue.javafx.examplefeature;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Contract for exporting Food Rescue records to external files. */
public interface ReportExporter {

    void exportDonations(List<Donation> donations, Path outputPath) throws IOException;

    void exportRequests(List<FoodRequest> requests, Path outputPath) throws IOException;

    default void exportDonations(List<Donation> donations, String filePath) throws IOException {
        exportDonations(donations, Path.of(filePath));
    }
}
