package com.foodrescue.javafx.examplefeature;

/** Thrown when available, non-expired stock cannot satisfy a food request. */
public class InsufficientStockException extends FoodRescueException {

    private final String foodName;
    private final int requestedQuantity;

    public InsufficientStockException(String foodName, int requestedQuantity) {
        super("Cannot accept request. Food is expired, unavailable, or quantity is insufficient.");
        this.foodName = foodName;
        this.requestedQuantity = requestedQuantity;
    }

    public String getFoodName() {
        return foodName;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }
}
