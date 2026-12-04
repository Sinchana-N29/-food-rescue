package com.foodrescue.examplefeature.ui;

import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.router.Route;

@Route("home")
public class HomeView extends VerticalLayout {

    public HomeView() {

        setSizeFull();
        setPadding(false);
        setSpacing(false);

        getStyle().set("background", "#f7faf7");

        // ================= NAVIGATION BAR =================

        H2 logo = new H2("🌿 FOOD RESCUE");

        logo.getStyle()
            .set("color", "#187a43")
            .set("margin", "0");

        Anchor home = new Anchor("/home", "Home");
        Anchor dashboard = new Anchor("/", "Dashboard");
        Anchor donate = new Anchor("/donate", "Donate Food");
        Anchor available = new Anchor("/available", "Available Food");
        Anchor request = new Anchor("/request", "Request Food");
        Anchor requests = new Anchor("/requests", "Food Requests");
        Anchor about = new Anchor("/about", "About Us");

        HorizontalLayout nav = new HorizontalLayout(
            logo, home, dashboard, donate, available,
            request, requests, about
);

        nav.setWidthFull();
        nav.setAlignItems(Alignment.CENTER);
        nav.setJustifyContentMode(JustifyContentMode.BETWEEN);
        nav.setPadding(true);

        nav.getStyle()
            .set("background", "white")
            .set("padding", "20px 5%")
            .set("box-shadow", "0 3px 12px #dddddd");

        // ================= HERO SECTION =================

        Div heading = new Div();

Span line1 = new Span("SAVE FOOD,");
Span line2 = new Span("SHARE HOPE!");

line1.getStyle()
    .set("display", "block")
    .set("font-size", "46px")
    .set("font-weight", "bold")
    .set("line-height", "1.2");

line2.getStyle()
    .set("display", "block")
    .set("font-size", "46px")
    .set("font-weight", "bold")
    .set("line-height", "1.2");

heading.add(line1, line2);

heading.getStyle()
    .set("color", "#187a43")
    .set("display", "flex")
    .set("flex-direction", "column")
    .set("gap", "12px")
    .set("margin-bottom", "20px");


        Paragraph description = new Paragraph(
            "Every meal matters! Join our mission to reduce food " +
            "waste and provide fresh meals to people in need."
        );

        description.getStyle()
            .set("font-size", "19px")
            .set("line-height", "1.6")
            .set("max-width", "500px");

        Anchor explore = new Anchor(
            "/available",
            "EXPLORE DONATIONS →"
        );

        explore.getStyle()
            .set("background", "#187a43")
            .set("color", "white")
            .set("padding", "16px 25px")
            .set("border-radius", "10px")
            .set("text-decoration", "none")
            .set("font-weight", "bold");

        VerticalLayout heroText = new VerticalLayout(
            heading, description, explore
        );

        heroText.setWidth("50%");
        heroText.setPadding(true);
        heroText.setJustifyContentMode(
            JustifyContentMode.CENTER
        );

        Image heroImage = new Image(
            "https://images.unsplash.com/photo-1542838132-92c53300491e",
            "Fresh vegetables and fruits"
        );

        heroImage.setWidth("100%");
        heroImage.setHeight("380px");

        heroImage.getStyle()
            .set("object-fit", "cover")
            .set("border-radius", "20px");

        VerticalLayout imageBox = new VerticalLayout(heroImage);
        imageBox.setWidth("50%");
        imageBox.setPadding(true);

        HorizontalLayout hero = new HorizontalLayout(
            heroText, imageBox
        );

        hero.setWidthFull();
        hero.setAlignItems(Alignment.CENTER);
        hero.setPadding(true);

        hero.getStyle()
            .set("background", "#eaf6ec")
            .set("padding", "40px 5%");

        // ================= STATISTICS SECTION =================

        H2 statsTitle = new H2(
            "Together, We Can Make A Difference"
        );

        statsTitle.getStyle()
            .set("color", "#187a43");

        HorizontalLayout stats = new HorizontalLayout(
            createStat("🍱", "Food Donations", "Reduce food waste"),
            createStat("🤝", "Community", "Help people in need"),
            createStat("🌍", "Environment", "Build a greener planet")
        );

        stats.setWidthFull();
        stats.setJustifyContentMode(
            JustifyContentMode.CENTER
        );

        stats.getStyle()
            .set("flex-wrap", "wrap")
            .set("gap", "25px");

        VerticalLayout statsSection = new VerticalLayout(
            statsTitle, stats
        );

        statsSection.setWidthFull();
        statsSection.setAlignItems(Alignment.CENTER);
        statsSection.setPadding(true);

        statsSection.getStyle()
            .set("padding", "45px 5%");

        // ================= HOW IT WORKS =================

        H2 howTitle = new H2("How Food Rescue Works");

        howTitle.getStyle()
            .set("color", "#187a43");

        HorizontalLayout steps = new HorizontalLayout(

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

        steps.setWidthFull();
        steps.setJustifyContentMode(
            JustifyContentMode.CENTER
        );

        steps.getStyle()
            .set("flex-wrap", "wrap")
            .set("gap", "25px");

        VerticalLayout howSection = new VerticalLayout(
            howTitle, steps
        );

        howSection.setWidthFull();
        howSection.setAlignItems(Alignment.CENTER);
        howSection.setPadding(true);

        howSection.getStyle()
            .set("background", "#eef7ef")
            .set("padding", "45px 5%");

        // ================= FOOD CATEGORIES =================

        H2 categoryTitle = new H2("Explore Food Categories");

        categoryTitle.getStyle()
            .set("color", "#187a43");

        HorizontalLayout categories = new HorizontalLayout(
            createCategory("🥗", "Vegetables"),
            createCategory("🍎", "Fruits"),
            createCategory("🍞", "Bakery"),
            createCategory("🍱", "Cooked Food")
        );

        categories.setWidthFull();
        categories.setJustifyContentMode(
            JustifyContentMode.CENTER
        );

        categories.getStyle()
            .set("flex-wrap", "wrap")
            .set("gap", "20px");

        VerticalLayout categorySection = new VerticalLayout(
            categoryTitle, categories
        );

        categorySection.setWidthFull();
        categorySection.setAlignItems(Alignment.CENTER);
        categorySection.setPadding(true);

        categorySection.getStyle()
            .set("padding", "45px 5%");

        // ================= MISSION SECTION =================

        H2 missionTitle = new H2("Our Mission 💚");

        missionTitle.getStyle()
            .set("color", "#187a43");

        Paragraph mission = new Paragraph(
            "We believe that food should never go to waste " +
            "while people go hungry. Food Rescue connects " +
            "restaurants, colleges and organisations with " +
            "communities to redistribute surplus food."
        );

        mission.getStyle()
            .set("font-size", "18px")
            .set("line-height", "1.7")
            .set("max-width", "800px")
            .set("text-align", "center");

        VerticalLayout missionSection = new VerticalLayout(
            missionTitle, mission
        );

        missionSection.setWidthFull();
        missionSection.setAlignItems(Alignment.CENTER);
        missionSection.setPadding(true);

        missionSection.getStyle()
            .set("background", "#e0f2e5")
            .set("padding", "45px 5%");

        // ================= SDG SECTION =================

        H2 sdgTitle = new H2(
            "🌍 Our Sustainable Development Goals"
        );

        Paragraph sdgText = new Paragraph(
            "SDG 2: Zero Hunger  |  " +
            "SDG 12: Responsible Consumption and Production"
        );

        VerticalLayout sdgSection = new VerticalLayout(
            sdgTitle, sdgText
        );

        sdgSection.setWidthFull();
        sdgSection.setAlignItems(Alignment.CENTER);
        sdgSection.setPadding(true);

        // ================= FOOTER =================

        H2 footerTitle = new H2("🌿 FOOD RESCUE");

        Paragraph footerText = new Paragraph(
            "Save Food | Reduce Waste | Share Hope"
        );

        Paragraph copyright = new Paragraph(
            "Together, let's create a world without food waste."
        );

        VerticalLayout footer = new VerticalLayout(
            footerTitle, footerText, copyright
        );

        footer.setWidthFull();
        footer.setAlignItems(Alignment.CENTER);

        footer.getStyle()
            .set("background", "#145c35")
            .set("color", "white")
            .set("padding", "30px");

        // ================= ADD ALL SECTIONS =================

        add(
            nav,
            hero,
            statsSection,
            howSection,
            categorySection,
            missionSection,
            sdgSection,
            footer
        );
    }

    // ================= STATISTICS CARD =================

    private VerticalLayout createStat(
        String emoji, String title, String description
    ) {

        H2 icon = new H2(emoji);
        H3 heading = new H3(title);
        Paragraph text = new Paragraph(description);

        VerticalLayout card = new VerticalLayout(
            icon, heading, text
        );

        card.setWidth("230px");
        card.setAlignItems(Alignment.CENTER);

        card.getStyle()
            .set("background", "white")
            .set("padding", "20px")
            .set("border-radius", "15px")
            .set("box-shadow", "0 3px 12px #dddddd");

        return card;
    }

    // ================= HOW IT WORKS CARD =================

    private VerticalLayout createCard(
        String url, String title, String description
    ) {

        Image image = new Image(url, title);

        image.setWidth("100%");
        image.setHeight("160px");

        image.getStyle()
            .set("object-fit", "cover")
            .set("border-radius", "12px");

        H3 heading = new H3(title);

        Paragraph text = new Paragraph(description);

        VerticalLayout card = new VerticalLayout(
            image, heading, text
        );

        card.setWidth("290px");

        card.getStyle()
            .set("background", "white")
            .set("padding", "15px")
            .set("border-radius", "15px")
            .set("box-shadow", "0 3px 12px #dddddd");

        return card;
    }

    // ================= FOOD CATEGORY CARD =================

    private VerticalLayout createCategory(
        String emoji, String title
    ) {

        H2 icon = new H2(emoji);
        H3 heading = new H3(title);

        VerticalLayout card = new VerticalLayout(
            icon, heading
        );

        card.setWidth("190px");
        card.setAlignItems(Alignment.CENTER);

        card.getStyle()
            .set("background", "#eaf6ec")
            .set("padding", "20px")
            .set("border-radius", "15px");

        return card;
    }
}