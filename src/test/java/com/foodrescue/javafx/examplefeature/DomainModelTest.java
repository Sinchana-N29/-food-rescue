package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainModelTest {

    @Test
    void baseRecordPolymorphismProducesDistinctSummaries() {
        List<BaseRecord> records = List.of(
                new Donation("Bread", "Bakery", 20, "Daily Bake", "2026-12-30"),
                new FoodRequest("Hope Shelter", "Bread", 10, "9000000002")
        );

        assertTrue(records.get(0).getSummary().contains("Daily Bake"));
        assertTrue(records.get(1).getSummary().contains("Hope Shelter"));
    }

    @Test
    void enumsRoundTripLabelsAndValidateInvalidValues() {
        assertEquals(DonationStatus.FULLY_ALLOCATED, DonationStatus.fromLabel("Fully Allocated"));
        assertEquals(RequestStatus.ACCEPTED, RequestStatus.fromLabel("accepted"));
        assertEquals(FoodCategory.COOKED_FOOD, FoodCategory.fromLabel("Cooked Food"));
        assertEquals(FoodCategory.OTHER, FoodCategory.fromLabel("Unknown"));
        assertEquals(5, FoodCategory.labels().size());

        assertThrows(IllegalArgumentException.class, () -> DonationStatus.fromLabel("Invalid"));
        assertThrows(IllegalArgumentException.class, () -> RequestStatus.fromLabel(null));
    }
}
