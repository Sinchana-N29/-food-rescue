package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;
import com.foodrescue.javafx.examplefeature.AdminSession;
import com.foodrescue.javafx.examplefeature.FoodRequest;
import com.foodrescue.javafx.examplefeature.FoodRequestService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class FoodRequestsScreen extends VBox {

    private final String GREEN = "#187a43";
    private final String DARK_GREEN = "#174d2c";

    private final FlowPane requestsList = new FlowPane();

    private final FoodRequestService requestService;

    public FoodRequestsScreen() {

        requestService = FoodRescueFX.getBean(FoodRequestService.class);

        setSpacing(15);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f7fbf8;");

        Label title = new Label("Food Requests");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Manage food requests and allocate available donations."
        );
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setTextFill(Color.GRAY);

        Button refreshButton = new Button("Refresh");

        refreshButton.setStyle(
                "-fx-background-color: " + GREEN +
                "; -fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 10 22;"
        );

        refreshButton.setOnAction(e -> loadRequests());

        HBox actions = new HBox(refreshButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        requestsList.setHgap(20);
        requestsList.setVgap(20);
        requestsList.setPadding(new Insets(10));
        requestsList.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(requestsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f7fbf8;");

        VBox content = new VBox(
                15,
                title,
                subtitle,
                actions,
                scrollPane
        );

        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(
                NavigationBar.create("Food Requests"),
                content
        );

        loadRequests();
    }

    private void loadRequests() {

        requestsList.getChildren().clear();

        try {

            List<FoodRequest> requests =
                    requestService.getAllRequests();

            if (requests.isEmpty()) {

                Label empty = new Label("No food requests found.");

                empty.setFont(Font.font("Arial", 18));
                empty.setTextFill(Color.GRAY);

                requestsList.getChildren().add(empty);
                return;
            }

            for (FoodRequest request : requests) {
                requestsList.getChildren().add(
                        createRequestCard(request)
                );
            }

        } catch (Exception e) {

            Label error = new Label(
                    "Unable to load requests. Please check the database."
            );

            error.setTextFill(Color.RED);
            requestsList.getChildren().add(error);

            e.printStackTrace();
        }
    }

    private VBox createRequestCard(FoodRequest request) {

        VBox card = new VBox(12);

        card.setPrefWidth(300);
        card.setMinWidth(270);
        card.setMaxWidth(320);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 14;" +
                "-fx-border-color: #dce9df;" +
                "-fx-border-radius: 14;"
        );

        Label name = new Label(request.getRequesterName());

        name.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        name.setTextFill(Color.web(DARK_GREEN));

        Label food = new Label(
                "Food: " + request.getFoodName()
        );

        Label quantity = new Label(
                "Quantity: " + request.getQuantity()
        );

        Label contact = new Label(
                "Contact: " + request.getContactNumber()
        );

        String currentStatus = request.getStatus() == null
                ? "Pending"
                : request.getStatus();

        Label status = new Label(currentStatus);

        if ("Pending".equalsIgnoreCase(currentStatus)) {

            status.setStyle(
                    "-fx-background-color: #fff2cc;" +
                    "-fx-text-fill: #946200;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );

        } else if ("Accepted".equalsIgnoreCase(currentStatus)) {

            status.setStyle(
                    "-fx-background-color: #d8f5df;" +
                    "-fx-text-fill: #187a43;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );

        } else {

            status.setStyle(
                    "-fx-background-color: #ffe0e0;" +
                    "-fx-text-fill: #c62828;" +
                    "-fx-padding: 6 12;" +
                    "-fx-background-radius: 20;" +
                    "-fx-font-weight: bold;"
            );
        }

        card.getChildren().addAll(
                name,
                food,
                quantity,
                contact,
                status
        );

        if ("Pending".equalsIgnoreCase(currentStatus)
                && FoodRescueFX.getBean(AdminSession.class).isAdmin()) {

            Button acceptButton = new Button("Accept");
            Button rejectButton = new Button("Reject");

            acceptButton.setStyle(
                    "-fx-background-color: #187a43;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 9 20;"
            );

            rejectButton.setStyle(
                    "-fx-background-color: #c62828;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-padding: 9 20;"
            );

            acceptButton.setOnAction(e -> {

                acceptButton.setDisable(true);
                rejectButton.setDisable(true);

                try {

                    String result =
                            requestService.acceptRequest(request.getId());

                    showMessage(
                            result.startsWith("Request accepted")
                                    ? Alert.AlertType.INFORMATION
                                    : Alert.AlertType.WARNING,
                            result
                    );

                    loadRequests();

                } catch (Exception ex) {

                    showMessage(
                            Alert.AlertType.ERROR,
                            "Unable to accept request: " + ex.getMessage()
                    );

                    loadRequests();
                    ex.printStackTrace();
                }
            });

            rejectButton.setOnAction(e -> {

                try {

                    String result =
                            requestService.rejectRequest(request.getId());

                    showMessage(
                            Alert.AlertType.INFORMATION,
                            result
                    );

                    loadRequests();

                } catch (Exception ex) {

                    showMessage(
                            Alert.AlertType.ERROR,
                            "Unable to reject request: " + ex.getMessage()
                    );

                    ex.printStackTrace();
                }
            });

            HBox buttons = new HBox(
                    10,
                    acceptButton,
                    rejectButton
            );

            buttons.setAlignment(Pos.CENTER_LEFT);

            card.getChildren().add(buttons);
        }

        return card;
    }

    private void showMessage(
            Alert.AlertType type,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Food Rescue");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}