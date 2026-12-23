package com.foodrescue.javafx.examplefeature;

/** Thrown when an admin-only action is attempted without an active admin session. */
public class UnauthorizedAdminException extends FoodRescueException {

    public UnauthorizedAdminException() {
        super("Only the admin can do this.");
    }

    public UnauthorizedAdminException(String message) {
        super(message);
    }
}
