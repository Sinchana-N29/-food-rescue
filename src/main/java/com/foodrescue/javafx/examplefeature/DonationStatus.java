package com.foodrescue.javafx.examplefeature;

/** Lifecycle statuses for food donations. */
public enum DonationStatus {
    AVAILABLE("Available"),
    EXPIRED("Expired"),
    FULLY_ALLOCATED("Fully Allocated");

    private final String label;

    DonationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static DonationStatus fromLabel(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Donation status cannot be null.");
        }
        String trimmed = value.trim();
        for (DonationStatus status : values()) {
            if (status.label.equalsIgnoreCase(trimmed)
                    || status.name().equalsIgnoreCase(trimmed)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown donation status: " + value);
    }

    @Override
    public String toString() {
        return label;
    }
}
