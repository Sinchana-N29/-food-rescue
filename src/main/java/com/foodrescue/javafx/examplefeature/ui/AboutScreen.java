package com.foodrescue.javafx.examplefeature.ui;

import com.foodrescue.javafx.FoodRescueFX;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AboutScreen extends BorderPane {

    public AboutScreen() {

        setStyle("-fx-background-color: #f7faf7;");

        // NAVIGATION BAR

        HBox nav = NavigationBar.create("About Us");

        // PAGE HEADING

        Label heading = new Label("About Us");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.web("#145c35"));

        Label intro = new Label(
                "Food Rescue is a platform designed to reduce food waste " +
                "by connecting food donors with people who need food."
        );

        intro.setWrapText(true);
        intro.setFont(Font.font("Arial", 16));
        intro.setTextFill(Color.web("#647568"));

        // INTRODUCTION CARD

        VBox introCard = new VBox(15, heading, intro);
        styleCard(introCard);

        // MISSION CARD

        VBox missionCard = createInfoCard(
                "🎯 Our Mission",
                "Prevent food wastage and ensure that surplus food " +
                "reaches people in need."
        );

        // VISION CARD

        VBox visionCard = createInfoCard(
                "🌍 Our Vision",
                "Create a world where no food is wasted and everyone " +
                "has access to nutritious food."
        );

        // OBJECTIVES CARD

        VBox objectivesCard = createInfoCard(
                "🌱 Our Objectives",
                "1. Reduce food wastage.\n" +
                "2. Connect donors with recipients.\n" +
                "3. Encourage food sharing.\n" +
                "4. Promote responsible consumption."
        );

        // INFORMATION CARDS

        HBox information = new HBox(
                20,
                missionCard,
                visionCard,
                objectivesCard
        );

        information.setAlignment(Pos.CENTER);

        HBox.setHgrow(missionCard, Priority.ALWAYS);
        HBox.setHgrow(visionCard, Priority.ALWAYS);
        HBox.setHgrow(objectivesCard, Priority.ALWAYS);

        // SDG SECTION

        Label sdgHeading = new Label(
                "Sustainable Development Goals"
        );

        sdgHeading.setFont(
                Font.font("Arial", FontWeight.BOLD, 25)
        );

        sdgHeading.setTextFill(Color.web("#145c35"));

        VBox sdg2 = createInfoCard(
                "SDG 2 – Zero Hunger",
                "Helping ensure that surplus food reaches people " +
                "who need it."
        );

        VBox sdg12 = createInfoCard(
                "SDG 12 – Responsible Consumption",
                "Reducing food waste and encouraging responsible " +
                "use of food resources."
        );

        HBox sdgCards = new HBox(20, sdg2, sdg12);
        sdgCards.setAlignment(Pos.CENTER);

        HBox.setHgrow(sdg2, Priority.ALWAYS);
        HBox.setHgrow(sdg12, Priority.ALWAYS);

        // MAIN CONTENT

        VBox content = new VBox(
                22,
                introCard,
                information,
                sdgHeading,
                sdgCards
        );

        content.setPadding(new Insets(35));
        content.setFillWidth(true);

        // SCROLL PANE

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setStyle(
                "-fx-background: #f7faf7;" +
                "-fx-background-color: #f7faf7;"
        );

        // FOOTER

        Label footerText = new Label(
                "🌿 Save Food | Reduce Waste | Share Hope"
        );

        footerText.setTextFill(Color.WHITE);
        footerText.setFont(Font.font("Arial", 14));

        HBox footer = new HBox(footerText);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(18));

        footer.setStyle(
                "-fx-background-color: #145c35;"
        );

        // SET PAGE

        setTop(nav);
        setCenter(scrollPane);
        setBottom(footer);
    }

   

    // COMMON CARD DESIGN

    private VBox createInfoCard(
            String title,
            String description) {

        Label cardHeading = new Label(title);

        cardHeading.setFont(
                Font.font("Arial", FontWeight.BOLD, 19)
        );

        cardHeading.setTextFill(Color.web("#187a43"));
        cardHeading.setWrapText(true);

        Label cardDescription = new Label(description);

        cardDescription.setFont(Font.font("Arial", 14));
        cardDescription.setTextFill(Color.web("#647568"));
        cardDescription.setWrapText(true);

        VBox card = new VBox(
                12,
                cardHeading,
                cardDescription
        );

        styleCard(card);

        card.setMinWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // COMMON CARD STYLING

    private void styleCard(VBox card) {

        card.setMaxWidth(Double.MAX_VALUE);
        card.setPadding(new Insets(22));
        card.setSpacing(15);

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 16;" +
                "-fx-effect: dropshadow(three-pass-box, #dce8dc, 10, 0, 0, 4);"
        );
    }
}