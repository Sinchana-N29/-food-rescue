package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class HomeScreen extends BorderPane {

    private final String green = "#187a43";

    public HomeScreen() {

        setStyle("-fx-background-color: #f7faf7;");

        VBox page = new VBox();
        page.setSpacing(0);

        page.getChildren().addAll(
                createNavigation(),
                createHeroSection(),
                createStatisticsSection(),
                createHowItWorksSection(),
                createCategoriesSection(),
                createMissionSection(),
                createSDGSection(),
                createFooter()
        );

        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        setCenter(scroll);
    }

    // NAVIGATION BAR

    private HBox createNavigation() {

        Label logo = new Label("🌿 FOOD RESCUE");

        logo.setFont(Font.font("Arial", FontWeight.BOLD, 23));
        logo.setTextFill(Color.web(green));

        HBox nav = new HBox(20);

        nav.setAlignment(Pos.CENTER);
        nav.setPadding(new Insets(20, 35, 20, 35));
        nav.setStyle("-fx-background-color: white;");

        nav.getChildren().add(logo);

        String[] links = {
                "Home",
                "Dashboard",
                "Donate Food",
                "Available Food",
                "Request Food",
                "Food Requests",
                "About Us"
        };

        for (String text : links) {

            Button button = new Button(text);

            button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #245C3A;" +
                    "-fx-font-weight: " +
                    (text.equals("Home") ? "700" : "400") + ";" +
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

    // HERO SECTION

    private HBox createHeroSection() {

        Label line1 = new Label("SAVE FOOD,");
        Label line2 = new Label("SHARE HOPE!");

        line1.setFont(Font.font("Arial", FontWeight.BOLD, 46));
        line2.setFont(Font.font("Arial", FontWeight.BOLD, 46));

        line1.setTextFill(Color.web(green));
        line2.setTextFill(Color.web(green));

        VBox heading = new VBox(12, line1, line2);

        Label description = new Label(
                "Every meal matters! Join our mission to reduce food " +
                "waste and provide fresh meals to people in need."
        );

        description.setFont(Font.font("Arial", 19));
        description.setWrapText(true);
        description.setMaxWidth(500);

        Button explore = new Button("EXPLORE DONATIONS →");

        explore.setStyle(
                "-fx-background-color: #187a43;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 16 25;" +
                "-fx-background-radius: 10;" +
                "-fx-font-weight: bold;"
        );

        explore.setOnAction(e ->
                FoodRescueFX.showPage("available")
        );

        VBox heroText = new VBox(25, heading, description, explore);

        heroText.setAlignment(Pos.CENTER_LEFT);
        heroText.setPadding(new Insets(20));
        heroText.setPrefWidth(550);

        ImageView heroImage = loadImage(
                "https://images.unsplash.com/photo-1542838132-92c53300491e",
                430, 380
        );

        HBox hero = new HBox(30, heroText, heroImage);

        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(40, 5, 40, 5));
        hero.setStyle("-fx-background-color: #eaf6ec;");

        return hero;
    }

    // STATISTICS SECTION

    private VBox createStatisticsSection() {

        Label title = createHeading(
                "Together, We Can Make A Difference"
        );

        HBox stats = new HBox(25);

        stats.setAlignment(Pos.CENTER);

        stats.getChildren().addAll(
                createStat("🍱", "Food Donations", "Reduce food waste"),
                createStat("🤝", "Community", "Help people in need"),
                createStat("🌍", "Environment", "Build a greener planet")
        );

        VBox section = new VBox(25, title, stats);

        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(45));

        return section;
    }

    private VBox createStat(
            String emoji,
            String title,
            String description) {

        Label icon = new Label(emoji);
        icon.setFont(Font.font(32));

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 17));

        Label text = new Label(description);

        VBox card = new VBox(12, icon, heading, text);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(230);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(three-pass-box, #dddddd, 8, 0, 0, 2);"
        );

        return card;
    }

    // HOW IT WORKS SECTION

    private VBox createHowItWorksSection() {

        Label title = createHeading("How Food Rescue Works");

        HBox steps = new HBox(25);

        steps.setAlignment(Pos.CENTER);

        steps.getChildren().addAll(

                createCard(
                        "https://images.unsplash.com/photo-1556911220-bff31c812dba",
                        "1. Donate Food",
                        "Restaurants and organisations list their surplus food."
                ),

                createCard(
                        "https://images.unsplash.com/photo-1547592180-85f173990554",
                        "2. Find Food",
                        "People explore available food donations."
                ),

                createCard(
                        "https://images.unsplash.com/photo-1469571486292-0ba58a3f068b",
                        "3. Share Happiness",
                        "Surplus food reaches people who need it."
                )
        );

        VBox section = new VBox(25, title, steps);

        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(45));
        section.setStyle("-fx-background-color: #eef7ef;");

        return section;
    }

    private VBox createCard(
            String url,
            String title,
            String description) {

        ImageView image = loadImage(url, 290, 160);

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 17));

        Label text = new Label(description);
        text.setWrapText(true);

        VBox card = new VBox(15, image, heading, text);

        card.setPadding(new Insets(15));
        card.setPrefWidth(290);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(three-pass-box, #dddddd, 8, 0, 0, 2);"
        );

        return card;
    }

    // FOOD CATEGORIES SECTION

    private VBox createCategoriesSection() {

        Label title = createHeading("Explore Food Categories");

        HBox categories = new HBox(20);

        categories.setAlignment(Pos.CENTER);

        categories.getChildren().addAll(
                createCategory("🥗", "Vegetables"),
                createCategory("🍎", "Fruits"),
                createCategory("🍞", "Bakery"),
                createCategory("🍱", "Cooked Food")
        );

        VBox section = new VBox(25, title, categories);

        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(45));

        return section;
    }

    private VBox createCategory(String emoji, String title) {

        Label icon = new Label(emoji);
        icon.setFont(Font.font(32));

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        VBox card = new VBox(12, icon, heading);

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(190);

        card.setStyle(
                "-fx-background-color: #eaf6ec;" +
                "-fx-background-radius: 15;"
        );

        return card;
    }

    // MISSION SECTION

    private VBox createMissionSection() {

        Label title = createHeading("Our Mission 💚");

        Label mission = new Label(
                "We believe that food should never go to waste " +
                "while people go hungry. Food Rescue connects " +
                "restaurants, colleges and organisations with " +
                "communities to redistribute surplus food."
        );

        mission.setFont(Font.font(18));
        mission.setWrapText(true);
        mission.setMaxWidth(800);

        VBox section = new VBox(20, title, mission);

        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(45));
        section.setStyle("-fx-background-color: #e0f2e5;");

        return section;
    }

    // SDG SECTION

    private VBox createSDGSection() {

        Label title = createHeading(
                "🌍 Our Sustainable Development Goals"
        );

        Label sdgText = new Label(
                "SDG 2: Zero Hunger  |  " +
                "SDG 12: Responsible Consumption and Production"
        );

        VBox section = new VBox(15, title, sdgText);

        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(45));

        return section;
    }

    // FOOTER

    private VBox createFooter() {

        Label title = new Label("🌿 FOOD RESCUE");

        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);

        Label footerText = new Label(
                "Save Food | Reduce Waste | Share Hope"
        );

        Label copyright = new Label(
                "Together, let's create a world without food waste."
        );

        footerText.setTextFill(Color.WHITE);
        copyright.setTextFill(Color.WHITE);

        VBox footer = new VBox(12, title, footerText, copyright);

        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(30));
        footer.setStyle("-fx-background-color: #145c35;");

        return footer;
    }

    // COMMON HEADING

    private Label createHeading(String text) {

        Label heading = new Label(text);

        heading.setFont(Font.font("Arial", FontWeight.BOLD, 25));
        heading.setTextFill(Color.web(green));

        return heading;
    }

    // IMAGE LOADER

    private ImageView loadImage(
            String url,
            double width,
            double height) {

        Image image = new Image(url, true);

        ImageView view = new ImageView(image);

        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(false);

        return view;
    }
}