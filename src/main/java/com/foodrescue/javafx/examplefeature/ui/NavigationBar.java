
package com.foodrescue.javafx.examplefeature.ui;
import com.foodrescue.javafx.FoodRescueFX;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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

        return nav;
    }
}
