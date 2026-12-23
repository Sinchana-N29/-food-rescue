package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminSessionTest {

    @Test
    void loginLogoutAndRequireAdminBehaveCorrectly() {
        AdminSession session = new AdminSession("secret123");

        assertFalse(session.isAdmin());
        assertThrows(UnauthorizedAdminException.class, session::requireAdmin);

        assertFalse(session.login("wrong"));
        assertFalse(session.isAdmin());

        assertTrue(session.login("secret123"));
        assertTrue(session.isAdmin());
        assertDoesNotThrow(session::requireAdmin);

        session.logout();
        assertFalse(session.isAdmin());
        assertThrows(UnauthorizedAdminException.class, session::requireAdmin);
    }

    @Test
    void blankConfiguredPasswordNeverAllowsLogin() {
        AdminSession session = new AdminSession("   ");
        assertFalse(session.login("   "));
        assertFalse(session.login(""));
        assertFalse(session.isAdmin());
    }
}
