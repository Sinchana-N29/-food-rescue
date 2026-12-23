package com.foodrescue.javafx.examplefeature;

/** Base user-defined exception for domain errors in the Food Rescue application. */
public class FoodRescueException extends RuntimeException {

    public FoodRescueException(String message) {
        super(message);
    }

    public FoodRescueException(String message, Throwable cause) {
        super(message, cause);
    }
}
