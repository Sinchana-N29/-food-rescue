package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;
import com.foodrescue.javafx.examplefeature.FoodRequest;
import com.foodrescue.javafx.examplefeature.FoodRequestService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RequestFoodScreen extends BorderPane {

    private final String GREEN = "#187a43";
    private final String DARK_GREEN = "#174d2c";

    private final FoodRequestService requestService;

    private TextField nameField;
    private TextField foodField;
    private TextField quantityField;
    private TextField phoneField;

    public RequestFoodScreen() {

        requestService = FoodRescueFX.getBean(FoodRequestService.class);

        setStyle("-fx-background-color: #f5faf6;");

        Label title = new Label("Request Food");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Submit your food requirement."
        );
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setTextFill(Color.GRAY);

        nameField = new TextField();
        nameField.setPromptText("Enter your full name");

        foodField = new TextField();
        foodField.setPromptText("Enter required food name");

        quantityField = new TextField();
        quantityField.setPromptText("Enter required quantity");

        phoneField = new TextField();
        phoneField.setPromptText("Enter 10-digit mobile number");

        Button submitButton = new Button("Submit Request");

        submitButton.setMaxWidth(Double.MAX_VALUE);

        submitButton.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12;"
        );

        submitButton.setOnAction(e -> submitRequest());

        VBox form = new VBox(15);

        form.setMaxWidth(500);
        form.setPadding(new Insets(30));

        form.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;" +
                "-fx-border-color: #dce9df;" +
                "-fx-border-radius: 15;"
        );

        form.getChildren().addAll(
                createField("Your Name", nameField),
                createField("Food Required", foodField),
                createField("Quantity", quantityField),
                createField("Mobile Number", phoneField),
                submitButton
        );

        VBox content = new VBox(20, title, subtitle, form);

        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(30));

        setTop(NavigationBar.create("Request Food"));
        setCenter(content);
    }

    private VBox createField(String labelText, TextField field) {

        Label label = new Label(labelText);

        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setTextFill(Color.web(DARK_GREEN));

        field.setMaxWidth(Double.MAX_VALUE);

        field.setStyle(
                "-fx-background-radius: 7;" +
                "-fx-padding: 10;" +
                "-fx-border-color: #dce9df;" +
                "-fx-border-radius: 7;"
        );

        return new VBox(7, label, field);
    }

    private void submitRequest() {

        String name = nameField.getText().trim();
        String food = foodField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String phone = phoneField.getText().trim();

        if (!name.matches("[\\p{L}][\\p{L} .'-]*")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid name."
            );
            return;
        }

        if (food.isEmpty() || !food.matches(".*\\p{L}.*")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid food name."
            );
            return;
        }

        int quantity;

        try {

            quantity = Integer.parseInt(quantityText);

            if (quantity <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid positive quantity."
            );
            return;
        }

        if (!phone.matches("[0-9]{10}")) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid 10-digit mobile number."
            );
            return;
        }

        try {

            FoodRequest request = new FoodRequest(
                    name,
                    food,
                    quantity,
                    phone
            );

            requestService.saveRequest(request);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Food request submitted successfully!"
            );

            nameField.clear();
            foodField.clear();
            quantityField.clear();
            phoneField.clear();

            FoodRescueFX.showPage("foodrequests");

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Unable to submit request: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private void showAlert(
            Alert.AlertType type,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Food Rescue");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}