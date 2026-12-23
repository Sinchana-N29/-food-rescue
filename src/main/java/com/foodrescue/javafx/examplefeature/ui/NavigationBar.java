
package com.foodrescue.javafx.examplefeature.ui;
import com.foodrescue.javafx.FoodRescueFX;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import com.foodrescue.javafx.examplefeature.AdminSession;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.paint.Color;

public class NavigationBar {

    public static HBox create(String activePage) {

        Label logo = new Label("🌿 FOOD RESCUE");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        logo.setTextFill(Color.web("#187a43"));

        HBox nav = new HBox(20);
        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(20, 35, 20, 35));
        nav.setStyle("-fx-background-color: white;");

        nav.getChildren().add(logo);

        String[] links = {
            "Home", "Dashboard", "Donate Food",
            "Available Food", "Request Food",
            "Food Requests", "About Us"
        };

        for (String text : links) {

            Button button = new Button(text);

            button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #245C3A;" +
                "-fx-font-weight: " +
                (text.equals(activePage) ? "700" : "400") + ";" +
                "-fx-font-size: 15px;" +
                "-fx-cursor: hand;"
            );

            button.setOnAction(e -> {
                switch (text) {
                    case "Home":
                        FoodRescueFX.showPage("home");
                        break;
                    case "Dashboard":
                        FoodRescueFX.showPage("dashboard");
                        break;
                    case "Donate Food":
                        FoodRescueFX.showPage("donate");
                        break;
                    case "Available Food":
                        FoodRescueFX.showPage("available");
                        break;
                    case "Request Food":
                        FoodRescueFX.showPage("request");
                        break;
                    case "Food Requests":
                        FoodRescueFX.showPage("foodrequests");
                        break;
                    case "About Us":
                        FoodRescueFX.showPage("about");
                        break;
                }
            });

            nav.getChildren().add(button);
        }

        AdminSession session = FoodRescueFX.getBean(AdminSession.class);
        Button adminButton = new Button(
                session.isAdmin() ? "Admin Logout" : "Admin Login");
        adminButton.setStyle(
                "-fx-background-color: #187a43; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-background-radius: 8;");
        adminButton.setOnAction(e -> {
            if (session.isAdmin()) {
                session.logout();
            } else if (!askPassword(session)) {
                return;
            }
            // reload the current page so admin buttons appear or disappear
            FoodRescueFX.showPage(pageKey(activePage));
        });
        nav.getChildren().add(adminButton);

        return nav;
    }

    private static boolean askPassword(AdminSession session) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Admin Login");
        dialog.setHeaderText("Enter the admin password");
        PasswordField field = new PasswordField();
        dialog.getDialogPane().setContent(field);
        dialog.getDialogPane().getButtonTypes()
                .addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return false;
        }
        if (session.login(field.getText())) {
            return true;
        }
        new Alert(Alert.AlertType.ERROR, "Wrong password.").showAndWait();
        return false;
    }

    private static String pageKey(String page) {
        return switch (page) {
            case "Dashboard" -> "dashboard";
            case "Donate Food" -> "donate";
            case "Available Food" -> "available";
            case "Request Food" -> "request";
            case "Food Requests" -> "foodrequests";
            case "About Us" -> "about";
            default -> "home";
        };
    }
}
