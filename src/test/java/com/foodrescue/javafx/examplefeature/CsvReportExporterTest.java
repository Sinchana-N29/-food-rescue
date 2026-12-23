package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvReportExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void exportDonationsWritesHeaderAndEscapesCsvValues() throws IOException {
        Donation donation = new Donation(
                "Rice, Steamed", FoodCategory.COOKED_FOOD.getLabel(), 40, "Hotel \"Grand\"", "2026-12-30");
        donation.setId(7);

        ReportExporter exporter = new CsvReportExporter();
        Path output = tempDir.resolve("reports/donations.csv");
        exporter.exportDonations(List.of(donation), output);

        List<String> lines = Files.readAllLines(output);
        assertEquals(2, lines.size());
        assertEquals("ID,Food Name,Category,Quantity,Donor,Expiry Date,Status", lines.get(0));
        assertTrue(lines.get(1).contains("\"Rice, Steamed\""));
        assertTrue(lines.get(1).contains("\"Hotel \"\"Grand\"\"\""));
    }

    @Test
    void exportSummaryReportIncludesBothSections() throws IOException {
        Donation d = new Donation("Apple", FoodCategory.FRUITS.getLabel(), 10, "Fresh Mart", "2026-12-31");
        FoodRequest r = new FoodRequest("Asha", "Apple", 5, "9000000001");

        CsvReportExporter exporter = new CsvReportExporter();
        Path output = tempDir.resolve("summary.csv");
        exporter.exportSummaryReport(List.of(d), List.of(r), output);

        String content = Files.readString(output);
        assertTrue(content.contains("DONATIONS"));
        assertTrue(content.contains("REQUESTS"));
        assertTrue(content.contains("Fresh Mart"));
        assertTrue(content.contains("Asha"));
    }
}
