package com.foodrescue.javafx.examplefeature;

import java.util.Arrays;
import java.util.List;

/** Supported food donation categories. */
public enum FoodCategory {
    VEGETABLES("Vegetables"),
    FRUITS("Fruits"),
    BAKERY("Bakery"),
    COOKED_FOOD("Cooked Food"),
    OTHER("Other");

    private final String label;

    FoodCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static List<String> labels() {
        return Arrays.stream(values())
                .map(FoodCategory::getLabel)
                .toList();
    }

    public static FoodCategory fromLabel(String value) {
        if (value == null) {
            return OTHER;
        }
        String trimmed = value.trim();
        for (FoodCategory category : values()) {
            if (category.label.equalsIgnoreCase(trimmed)
                    || category.name().equalsIgnoreCase(trimmed)) {
                return category;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return label;
    }
}
