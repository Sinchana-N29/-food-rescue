package com.foodrescue.javafx.examplefeature;

/** Thrown when a requested donation or food request record does not exist. */
public class ResourceNotFoundException extends FoodRescueException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
