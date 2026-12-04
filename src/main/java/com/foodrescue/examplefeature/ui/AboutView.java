package com.foodrescue.examplefeature.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Route;

@Route("about")
public class AboutView extends VerticalLayout {

    public AboutView() {

        // NAVIGATION BAR

        H2 logo = new H2("🌿 FOOD RESCUE");
        logo.getStyle().set("color", "#187a43").set("margin", "0");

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

        nav.getStyle()
            .set("background", "white")
            .set("padding", "20px 5%")
            .set("box-shadow", "0 3px 12px #dddddd");

        // ABOUT US CONTENT

        H2 heading = new H2("About Us");

        Paragraph intro = new Paragraph(
            "Food Rescue is a platform designed to reduce food waste " +
            "by connecting food donors with people who need food."
        );

        H3 mission = new H3("Our Mission");
        Paragraph missionText = new Paragraph(
            "Our mission is to prevent food wastage and ensure that " +
            "surplus food reaches people in need."
        );

        H3 vision = new H3("Our Vision");
        Paragraph visionText = new Paragraph(
            "We aim to create a world where no food is wasted " +
            "and everyone has access to nutritious food."
        );

        H3 objectives = new H3("Our Objectives");
        Paragraph objectivesText = new Paragraph(
            "1. Reduce food wastage.\n" +
            "2. Connect donors with recipients.\n" +
            "3. Encourage food sharing.\n" +
            "4. Promote responsible consumption."
        );

        add(
            nav,
            heading,
            intro,
            mission,
            missionText,
            vision,
            visionText,
            objectives,
            objectivesText
        );

        setWidthFull();
        setPadding(false);
        setSpacing(true);

        getStyle().set("background", "#f7faf7");
    }
}