package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;
import com.foodrescue.javafx.examplefeature.AdminSession;
import com.foodrescue.javafx.examplefeature.Donation;
import com.foodrescue.javafx.examplefeature.DonationService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AvailableFoodScreen extends BorderPane {

    private final String GREEN = "#187a43";
    private final String DARK_GREEN = "#174d2c";

    private final FlowPane foodContainer = new FlowPane();
    private final TextField searchField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();

    private final ObservableList<FoodItem> donations =
            FXCollections.observableArrayList();

    private FilteredList<FoodItem> filteredDonations;

    private final DonationService donationService;

    public AvailableFoodScreen() {

        donationService = FoodRescueFX.getBean(DonationService.class);

        setStyle("-fx-background-color: #f7fbf8;");

        Label title = new Label("Available Food");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Explore donated food and help reduce food waste."
        );
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setTextFill(Color.GRAY);

        searchField.setPromptText("Search food...");
        searchField.setPrefWidth(250);
        searchField.setStyle(
                "-fx-background-radius: 8; -fx-padding: 10;"
        );

        categoryFilter.getItems().addAll(
                "All Categories",
                "Vegetables",
                "Fruits",
                "Bakery",
                "Cooked Food",
                "Other"
        );

        categoryFilter.setValue("All Categories");

        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle(
                "-fx-background-color: " + GREEN +
                "; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-background-radius: 8; -fx-padding: 10 20;"
        );

        refreshButton.setOnAction(e -> loadDonations());

        HBox filters = new HBox(
                12, searchField, categoryFilter, refreshButton
        );
        filters.setAlignment(Pos.CENTER_LEFT);

        foodContainer.setHgap(20);
        foodContainer.setVgap(20);
        foodContainer.setPadding(new Insets(10));
        foodContainer.setAlignment(Pos.TOP_LEFT);

        filteredDonations = new FilteredList<>(donations, p -> true);

        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters()
        );

        categoryFilter.valueProperty().addListener(
                (obs, oldValue, newValue) -> applyFilters()
        );

        VBox heading = new VBox(8, title, subtitle);
        heading.setPadding(new Insets(25, 30, 15, 30));

        VBox filterBox = new VBox(filters);
        filterBox.setPadding(new Insets(10, 30, 15, 30));

        ScrollPane scrollPane = new ScrollPane(foodContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f7fbf8;");

        VBox content = new VBox(10, heading, filterBox, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        setTop(NavigationBar.create("Available Food"));
        setCenter(content);

        loadDonations();
    }

    private void loadDonations() {

        donations.clear();

        try {
            for (Donation donation : donationService.getAllDonations()) {

                donations.add(new FoodItem(
                        donation.getId(),
                        donation.getFoodName(),
                        donation.getCategory(),
                        donation.getQuantity(),
                        donation.getDonor(),
                        donation.getExpiryTime(),
                        donation.getStatus()
                ));
            }

            applyFilters();

        } catch (Exception e) {

            foodContainer.getChildren().clear();

            Label error = new Label(
                    "Unable to load food records. Please check database connection."
            );

            error.setTextFill(Color.RED);
            foodContainer.getChildren().add(error);

            e.printStackTrace();
        }
    }

    private void applyFilters() {

        String search = searchField.getText() == null
                ? ""
                : searchField.getText().toLowerCase().trim();

        String category = categoryFilter.getValue();

        filteredDonations.setPredicate(item -> {

            boolean matchesSearch =
                    item.foodName.toLowerCase().contains(search)
                    || item.donor.toLowerCase().contains(search);

            boolean matchesCategory =
                    category == null
                    || category.equals("All Categories")
                    || category.equalsIgnoreCase(item.category);

            return matchesSearch && matchesCategory;
        });

        foodContainer.getChildren().clear();

        if (filteredDonations.isEmpty()) {

            Label empty = new Label("No food donations found.");
            empty.setFont(Font.font("Arial", 17));
            empty.setTextFill(Color.GRAY);

            foodContainer.getChildren().add(empty);
            return;
        }

        for (FoodItem item : filteredDonations) {
            foodContainer.getChildren().add(createFoodCard(item));
        }
    }

    private VBox createFoodCard(FoodItem item) {

        VBox card = new VBox(12);
        card.setPrefWidth(290);
        card.setMinWidth(270);
        card.setMaxWidth(310);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #dce9df;" +
                "-fx-border-radius: 14;"
        );

        Label foodName = new Label(item.foodName);
        foodName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        foodName.setTextFill(Color.web(DARK_GREEN));

        Label category = new Label("Category: " + item.category);
        Label quantity = new Label("Quantity: " + item.quantity);
        Label donor = new Label("Donor: " + item.donor);
        Label expiry = new Label("Expiry Date: " + item.expiry);

        String statusText = item.status == null
                ? "Unknown"
                : item.status;

        Label status = new Label(statusText);

        if ("Available".equalsIgnoreCase(statusText)) {
            status.setStyle(
                    "-fx-background-color: #d8f5df;" +
                    "-fx-text-fill: #187a43;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );
        } else if ("Expired".equalsIgnoreCase(statusText)) {
            status.setStyle(
                    "-fx-background-color: #ffe0e0;" +
                    "-fx-text-fill: #c62828;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );
        } else {
            status.setStyle(
                    "-fx-background-color: #eeeeee;" +
                    "-fx-text-fill: #555555;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );
        }

        Button deleteButton = new Button("Delete");

        deleteButton.setMaxWidth(Double.MAX_VALUE);

        deleteButton.setStyle(
                "-fx-background-color: #c62828;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 9;"
        );

        deleteButton.setOnAction(e -> {

            Alert confirmation = new Alert(
                    Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Delete Donation");
            confirmation.setHeaderText("Delete " + item.foodName + "?");
            confirmation.setContentText(
                    "This donation will be permanently deleted."
            );

            confirmation.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {

                    try {
                        donationService.deleteDonation(item.id);
                        loadDonations();

                    } catch (Exception ex) {
                        showMessage(
                                "Error",
                                "Unable to delete donation."
                        );
                        ex.printStackTrace();
                    }
                }
            });
        });

        card.getChildren().addAll(
                foodName,
                status,
                category,
                quantity,
                donor,
                expiry
        );

        if (FoodRescueFX.getBean(AdminSession.class).isAdmin()) {
            card.getChildren().add(deleteButton);
        }

        return card;
    }

    private void showMessage(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class FoodItem {

        int id;
        String foodName;
        String category;
        int quantity;
        String donor;
        String expiry;
        String status;

        FoodItem(
                int id,
                String foodName,
                String category,
                int quantity,
                String donor,
                String expiry,
                String status) {

            this.id = id;
            this.foodName = foodName == null ? "" : foodName;
            this.category = category == null ? "" : category;
            this.quantity = quantity;
            this.donor = donor == null ? "" : donor;
            this.expiry = expiry == null ? "" : expiry;
            this.status = status == null ? "" : status;
        }
    }
}