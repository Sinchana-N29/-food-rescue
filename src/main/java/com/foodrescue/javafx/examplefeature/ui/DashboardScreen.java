
package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;
import com.foodrescue.javafx.examplefeature.Donation;
import com.foodrescue.javafx.examplefeature.DonationService;
import com.foodrescue.javafx.examplefeature.FoodCategory;
import com.foodrescue.javafx.examplefeature.FoodRequest;
import com.foodrescue.javafx.examplefeature.FoodRequestService;
import com.foodrescue.javafx.examplefeature.JdbcDonationDao;
import com.foodrescue.javafx.examplefeature.ReportExporter;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class DashboardScreen extends BorderPane {

    private final String GREEN = "#187a43";
    private final String DARK_GREEN = "#145c35";
    private final String BACKGROUND = "#f4f8f3";

    private final DonationService donationService;
    private final FoodRequestService requestService;
    private final ReportExporter reportExporter;
    private final JdbcDonationDao jdbcDonationDao;

    private Label totalDonationsValue;
    private Label remainingFoodValue;
    private Label totalRequestsValue;
    private Label acceptedValue;
    private Label pendingValue;
    private Label rejectedValue;

    private Label acceptedPercentage;
    private Label pendingPercentage;
    private Label rejectedPercentage;

    private ProgressBar acceptedBar;
    private ProgressBar pendingBar;
    private ProgressBar rejectedBar;

    private TableView<Donation> table;
    private FlowPane categoryStockPane;

    public DashboardScreen() {

        donationService = FoodRescueFX.getBean(DonationService.class);
        requestService = FoodRescueFX.getBean(FoodRequestService.class);
        reportExporter = FoodRescueFX.getBean(ReportExporter.class);
        jdbcDonationDao = FoodRescueFX.getBean(JdbcDonationDao.class);

        setStyle(
                "-fx-background-color: " + BACKGROUND + ";" +
                "-fx-font-family: Arial;"
        );

        VBox content = new VBox(25);
        content.setPadding(new Insets(30, 45, 35, 45));

        Label heading = new Label("Food Rescue Command Centre");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.web(DARK_GREEN));

        Label subtitle = new Label(
                "Track donations, manage requests and monitor food redistribution."
        );
        subtitle.setFont(Font.font("Arial", 16));
        subtitle.setTextFill(Color.web("#647568"));

        // WELCOME SECTION

        VBox welcome = new VBox(12);

        Label welcomeTitle = new Label(
                "🌱 Together, Let's Reduce Food Waste"
        );

        welcomeTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 23)
        );

        welcomeTitle.setTextFill(Color.web(DARK_GREEN));

        Label welcomeText = new Label(
                "Every donation makes a difference. Let's make sure surplus food reaches people in need."
        );

        welcomeText.setFont(Font.font("Arial", 16));
        welcomeText.setWrapText(true);

        welcome.getChildren().addAll(welcomeTitle, welcomeText);
        welcome.setPadding(new Insets(25));

        welcome.setStyle(
                "-fx-background-color: #e0f1e4;" +
                "-fx-background-radius: 18;"
        );

        // STATISTICS CARDS

        FlowPane cards = new FlowPane();

        cards.setHgap(18);
        cards.setVgap(18);
        cards.setAlignment(Pos.CENTER_LEFT);

        totalDonationsValue = new Label("0");
        remainingFoodValue = new Label("0");
        totalRequestsValue = new Label("0");
        acceptedValue = new Label("0");
        pendingValue = new Label("0");
        rejectedValue = new Label("0");

        cards.getChildren().addAll(

                createCard(
                        "🍱",
                        "Total Donations",
                        totalDonationsValue
                ),

                createCard(
                        "🥗",
                        "Remaining Food",
                        remainingFoodValue
                ),

                createCard(
                        "📋",
                        "Total Requests",
                        totalRequestsValue
                ),

                createCard(
                        "✅",
                        "Accepted",
                        acceptedValue
                ),

                createCard(
                        "⏳",
                        "Pending",
                        pendingValue
                ),

                createCard(
                        "❌",
                        "Rejected",
                        rejectedValue
                )
        );

        // ANALYTICS SECTION

        VBox analytics = new VBox(18);

        Label analyticsTitle = new Label(
                "Request Status Analytics"
        );

        analyticsTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 23)
        );

        analyticsTitle.setTextFill(Color.web(DARK_GREEN));

        Label analyticsSubtitle = new Label(
                "Graphical representation of request statuses."
        );

        analyticsSubtitle.setFont(Font.font("Arial", 15));
        analyticsSubtitle.setTextFill(Color.web("#647568"));

        acceptedPercentage = new Label("0.0%");
        pendingPercentage = new Label("0.0%");
        rejectedPercentage = new Label("0.0%");

        acceptedBar = new ProgressBar(0);
        pendingBar = new ProgressBar(0);
        rejectedBar = new ProgressBar(0);

        analytics.getChildren().addAll(

                analyticsTitle,
                analyticsSubtitle,

                createGraphRow(
                        "Accepted",
                        "#23864b",
                        acceptedPercentage,
                        acceptedBar
                ),

                createGraphRow(
                        "Pending",
                        "#e6a23c",
                        pendingPercentage,
                        pendingBar
                ),

                createGraphRow(
                        "Rejected",
                        "#dc5555",
                        rejectedPercentage,
                        rejectedBar
                )
        );

        stylePanel(analytics);

        // CATEGORY STOCK REPORT (JDBC PreparedStatement + GROUP BY)

        VBox categoryReport = new VBox(14);
        Label categoryReportTitle = new Label("Available Stock by Category");
        categoryReportTitle.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        categoryReportTitle.setTextFill(Color.web(DARK_GREEN));

        Label categoryReportSubtitle = new Label(
                "Live category totals queried via JDBC PreparedStatement (GROUP BY category)."
        );
        categoryReportSubtitle.setFont(Font.font("Arial", 15));
        categoryReportSubtitle.setTextFill(Color.web("#647568"));

        categoryStockPane = new FlowPane(14, 14);
        categoryStockPane.setAlignment(Pos.CENTER_LEFT);

        categoryReport.getChildren().addAll(
                categoryReportTitle,
                categoryReportSubtitle,
                categoryStockPane
        );
        stylePanel(categoryReport);

        // DONATION TABLE

        Label tableTitle = new Label(
                "Food Donation Records"
        );

        tableTitle.setFont(
                Font.font("Arial", FontWeight.BOLD, 23)
        );

        tableTitle.setTextFill(Color.web(DARK_GREEN));

        table = new TableView<>();

        TableColumn<Donation, String> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getId())
                )
        );

        TableColumn<Donation, String> foodColumn =
                new TableColumn<>("Food Name");

        foodColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getFoodName()
                )
        );

        TableColumn<Donation, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getCategory()
                )
        );

        TableColumn<Donation, String> quantityColumn =
                new TableColumn<>("Quantity");

        quantityColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf(data.getValue().getQuantity())
                )
        );

        TableColumn<Donation, String> donorColumn =
                new TableColumn<>("Donor");

        donorColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getDonor()
                )
        );

        TableColumn<Donation, String> expiryColumn =
                new TableColumn<>("Expiry");

        expiryColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getExpiryTime()
                )
        );

        TableColumn<Donation, String> statusColumn =
                new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getStatus()
                )
        );

        table.getColumns().addAll(List.of(
                idColumn,
                foodColumn,
                categoryColumn,
                quantityColumn,
                donorColumn,
                expiryColumn,
                statusColumn
        ));

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPrefHeight(300);

        table.setPlaceholder(
                new Label("No food donations available yet.")
        );

        // REFRESH & EXPORT BUTTONS

        Button refresh = new Button("↻ Refresh Dashboard");

        refresh.setFont(
                Font.font("Arial", FontWeight.BOLD, 14)
        );

        refresh.setTextFill(Color.WHITE);
        refresh.setCursor(Cursor.HAND);

        refresh.setStyle(
                "-fx-background-color: " + GREEN + ";" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 12 22;"
        );

        refresh.setOnAction(event -> refreshDashboard());

        Button exportCsv = new Button("Export CSV Report");
        exportCsv.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        exportCsv.setTextFill(Color.web(DARK_GREEN));
        exportCsv.setCursor(Cursor.HAND);
        exportCsv.setStyle(
                "-fx-background-color: white;" +
                "-fx-border-color: " + GREEN + ";" +
                "-fx-border-width: 2;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 10 20;"
        );
        exportCsv.setOnAction(event -> exportDonationsCsv());

        HBox actionButtons = new HBox(14, refresh, exportCsv);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        // MAIN CONTENT

        content.getChildren().addAll(
                heading,
                subtitle,
                welcome,
                cards,
                analytics,
                categoryReport,
                actionButtons,
                tableTitle,
                table
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND + ";" +
                "-fx-background-color: " + BACKGROUND + ";"
        );

        setTop(NavigationBar.create("Dashboard"));
        setCenter(scrollPane);

        // LOAD DATABASE DATA WHEN DASHBOARD OPENS

        refreshDashboard();
    }

    // STATISTICS CARD

    private VBox createCard(
            String emoji,
            String title,
            Label number) {

        Label icon = new Label(emoji);
        icon.setFont(Font.font(29));

        Label heading = new Label(title);

        heading.setFont(
                Font.font("Arial", FontWeight.BOLD, 14)
        );

        heading.setTextFill(Color.web("#647568"));

        number.setFont(
                Font.font("Arial", FontWeight.BOLD, 28)
        );

        number.setTextFill(Color.web(GREEN));

        VBox card = new VBox(
                12,
                icon,
                heading,
                number
        );

        card.setAlignment(Pos.CENTER);
        card.setPrefSize(210, 150);
        card.setMinSize(180, 140);
        card.setPadding(new Insets(18));

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: #23864b;" +
                "-fx-border-width: 4 0 0 0;" +
                "-fx-border-radius: 16;"
        );

        return card;
    }

    // ANALYTICS GRAPH

    private VBox createGraphRow(
            String title,
            String color,
            Label percentage,
            ProgressBar bar) {

        Label label = new Label(title);

        label.setFont(
                Font.font("Arial", FontWeight.BOLD, 14)
        );

        percentage.setTextFill(Color.web(color));

        HBox header = new HBox(label, percentage);

        header.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(label, Priority.ALWAYS);

        bar.setMaxWidth(Double.MAX_VALUE);
        bar.setPrefHeight(13);

        bar.setStyle("-fx-accent: " + color + ";");

        return new VBox(10, header, bar);
    }

    // REFRESH DATABASE DATA

    private void refreshDashboard() {

        try {

            // FETCH DONATIONS FROM MYSQL

            List<Donation> donations =
                    donationService.getAllDonations();

            // FETCH REQUESTS FROM MYSQL

            List<FoodRequest> requests =
                    requestService.getAllRequests();

            // DONATION STATISTICS

            int totalDonations = donations.size();

            int remainingFood = donations.stream()
                    .filter(d ->
                            "Available".equalsIgnoreCase(d.getStatus())
                    )
                    .mapToInt(Donation::getQuantity)
                    .sum();

            // REQUEST STATISTICS

            long totalRequests = requests.size();

            long accepted = requests.stream()
                    .filter(r ->
                            "Accepted".equalsIgnoreCase(r.getStatus())
                    )
                    .count();

            long pending = requests.stream()
                    .filter(r ->
                            "Pending".equalsIgnoreCase(r.getStatus())
                    )
                    .count();

            long rejected = requests.stream()
                    .filter(r ->
                            "Rejected".equalsIgnoreCase(r.getStatus())
                    )
                    .count();

            // UPDATE STATISTICS CARDS

            totalDonationsValue.setText(
                    String.valueOf(totalDonations)
            );

            remainingFoodValue.setText(
                    String.valueOf(remainingFood)
            );

            totalRequestsValue.setText(
                    String.valueOf(totalRequests)
            );

            acceptedValue.setText(
                    String.valueOf(accepted)
            );

            pendingValue.setText(
                    String.valueOf(pending)
            );

            rejectedValue.setText(
                    String.valueOf(rejected)
            );

            // UPDATE ANALYTICS

            double acceptedPercent = totalRequests == 0
                    ? 0
                    : (accepted * 100.0 / totalRequests);

            double pendingPercent = totalRequests == 0
                    ? 0
                    : (pending * 100.0 / totalRequests);

            double rejectedPercent = totalRequests == 0
                    ? 0
                    : (rejected * 100.0 / totalRequests);

            acceptedPercentage.setText(
                    String.format("%.1f%%", acceptedPercent)
            );

            pendingPercentage.setText(
                    String.format("%.1f%%", pendingPercent)
            );

            rejectedPercentage.setText(
                    String.format("%.1f%%", rejectedPercent)
            );

            acceptedBar.setProgress(acceptedPercent / 100);
            pendingBar.setProgress(pendingPercent / 100);
            rejectedBar.setProgress(rejectedPercent / 100);

            // UPDATE DONATION TABLE

            table.setItems(
                    FXCollections.observableArrayList(donations)
            );

            // UPDATE CATEGORY STOCK SUMMARY VIA JDBC PREPARED STATEMENT

            categoryStockPane.getChildren().clear();
            Map<String, Integer> categoryTotals =
                    jdbcDonationDao.getTotalAvailableQuantityByCategory();

            if (categoryTotals.isEmpty()) {
                Label empty = new Label("No available stock recorded yet.");
                empty.setTextFill(Color.web("#647568"));
                categoryStockPane.getChildren().add(empty);
            } else {
                for (Map.Entry<String, Integer> entry : categoryTotals.entrySet()) {
                    VBox chip = new VBox(4);
                    chip.setPadding(new Insets(12, 18, 12, 18));
                    chip.setAlignment(Pos.CENTER);
                    chip.setStyle(
                            "-fx-background-color: #eef7f0;" +
                            "-fx-background-radius: 12;" +
                            "-fx-border-color: #cde6d3;" +
                            "-fx-border-radius: 12;"
                    );

                    Label catLabel = new Label(
                            entry.getKey() == null ? FoodCategory.OTHER.getLabel() : entry.getKey()
                    );
                    catLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
                    catLabel.setTextFill(Color.web(DARK_GREEN));

                    Label qtyLabel = new Label(entry.getValue() + " units");
                    qtyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                    qtyLabel.setTextFill(Color.web(GREEN));

                    chip.getChildren().addAll(catLabel, qtyLabel);
                    categoryStockPane.getChildren().add(chip);
                }
            }

        } catch (Exception e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Dashboard Error");

            alert.setHeaderText(
                    "Unable to refresh dashboard."
            );

            alert.setContentText(
                    "Please check your database connection.\n"
                    + e.getMessage()
            );

            alert.showAndWait();

            e.printStackTrace();
        }
    }

    // EXPORT CSV REPORT (FILE I/O)

    private void exportDonationsCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Food Donations Report");
        chooser.setInitialFileName("food_donations_report.csv");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );

        File selected = chooser.showSaveDialog(getScene() == null ? null : getScene().getWindow());
        if (selected == null) {
            return;
        }

        try {
            List<Donation> donations = donationService.getAllDonations();
            reportExporter.exportDonations(donations, selected.toPath());
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Export Successful");
            info.setHeaderText(null);
            info.setContentText("Report saved to:\n" + selected.getAbsolutePath());
            info.showAndWait();
        } catch (IOException | RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Error");
            alert.setHeaderText("Unable to export CSV report.");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // PANEL STYLE

    private void stylePanel(VBox panel) {

        panel.setPadding(new Insets(25));

        panel.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;"
        );
    }
}
