package com.foodrescue.javafx.examplefeature;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Remembers whether the admin is logged in to this running app. */
@Component
public class AdminSession {

    private final String adminPassword;
    private boolean loggedIn;

    public AdminSession(@Value("${app.admin.password}") String adminPassword) {
        this.adminPassword = adminPassword;
    }

    public boolean login(String password) {
        loggedIn = !adminPassword.isBlank() && adminPassword.equals(password);
        return loggedIn;
    }

    public void logout() {
        loggedIn = false;
    }

    public boolean isAdmin() {
        return loggedIn;
    }

    public void requireAdmin() {
        if (!loggedIn) {
            throw new IllegalStateException("Only the admin can do this.");
        }
    }
}
