package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;
import com.foodrescue.javafx.examplefeature.Donation;
import com.foodrescue.javafx.examplefeature.DonationService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class DonateScreen extends BorderPane {

    private final String GREEN = "#187a43";
    private final String DARK_GREEN = "#174d2c";

    private final DonationService donationService;

    private TextField foodNameField;
    private TextField quantityField;
    private TextField donorNameField;
    private TextField expiryField;

    private ComboBox<String> categoryBox;

    public DonateScreen() {

        donationService = FoodRescueFX.getBean(DonationService.class);

        setStyle("-fx-background-color: #f5faf6;");

        Label title = new Label("Donate Food");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Share surplus food and help someone in need."
        );
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setTextFill(Color.GRAY);

        foodNameField = new TextField();
        foodNameField.setPromptText("Enter food name");

        categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(
                "Vegetables",
                "Fruits",
                "Bakery",
                "Cooked Food",
                "Other"
        );
        categoryBox.setPromptText("Select food category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);

        quantityField = new TextField();
        quantityField.setPromptText("Enter quantity");

        donorNameField = new TextField();
        donorNameField.setPromptText("Enter donor name");

        expiryField = new TextField();
        expiryField.setPromptText("YYYY-MM-DD (Example: 2026-12-25)");

        Button donateButton = new Button("Donate Food");

        donateButton.setMaxWidth(Double.MAX_VALUE);
        donateButton.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12;"
        );

        donateButton.setOnAction(e -> saveDonation());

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
                createField("Food Name", foodNameField),
                createField("Food Category", categoryBox),
                createField("Quantity", quantityField),
                createField("Donor Name", donorNameField),
                createField("Expiry Date", expiryField),
                donateButton
        );

       VBox content = new VBox(20, title, subtitle, form);
content.setAlignment(Pos.TOP_CENTER);
content.setPadding(new Insets(30));

ScrollPane scrollPane = new ScrollPane(content);

scrollPane.setFitToWidth(true);
scrollPane.setFitToHeight(false);
scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
scrollPane.setPannable(true);

scrollPane.setStyle(
        "-fx-background: #f5faf6;" +
        "-fx-background-color: #f5faf6;"
);

setTop(NavigationBar.create("Donate Food"));
setCenter(scrollPane);
    }

    private VBox createField(String labelText, Control field) {

        Label label = new Label(labelText);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setTextFill(Color.web(DARK_GREEN));

        field.setStyle(
                "-fx-background-radius: 7;" +
                "-fx-padding: 10;" +
                "-fx-border-color: #dce9df;" +
                "-fx-border-radius: 7;"
        );

        if (field instanceof TextField) {
            ((TextField) field).setMaxWidth(Double.MAX_VALUE);
        }

        VBox box = new VBox(7, label, field);
        return box;
    }

    private void saveDonation() {

        String foodName = foodNameField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String donorName = donorNameField.getText().trim();
        String expiryText = expiryField.getText().trim();

        if (foodName.isEmpty() || !foodName.matches(".*\\p{L}.*")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid food name."
            );
            return;
        }

        if (categoryBox.getValue() == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Please select a food category."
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

        if (!donorName.matches("[\\p{L}][\\p{L} .'-]*")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Please enter a valid name."
            );
            return;
        }

        LocalDate expiryDate;

        try {
            expiryDate = LocalDate.parse(expiryText);

        } catch (DateTimeParseException e) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid expiry date! Use format: YYYY-MM-DD"
            );
            return;
        }

        if (expiryDate.isBefore(LocalDate.now())) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Expiry date cannot be in the past."
            );
            return;
        }

        try {

            Donation donation = new Donation(
                    foodName,
                    categoryBox.getValue(),
                    quantity,
                    donorName,
                    expiryDate.toString()
            );

            donationService.saveDonation(donation);

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Food donation submitted successfully!"
            );

            foodNameField.clear();
            quantityField.clear();
            donorNameField.clear();
            expiryField.clear();
            categoryBox.setValue(null);

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Unable to save donation: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Food Rescue");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}