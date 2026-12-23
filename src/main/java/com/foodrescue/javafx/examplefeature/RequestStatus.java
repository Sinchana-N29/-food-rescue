package com.foodrescue.javafx.examplefeature;

/** Review statuses for food requests. */
public enum RequestStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static RequestStatus fromLabel(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Request status cannot be null.");
        }
        String trimmed = value.trim();
        for (RequestStatus status : values()) {
            if (status.label.equalsIgnoreCase(trimmed)
                    || status.name().equalsIgnoreCase(trimmed)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown request status: " + value);
    }

    @Override
    public String toString() {
        return label;
    }
}
