package com.foodrescue.examplefeature.ui;

import com.foodrescue.examplefeature.Donation;
import com.foodrescue.examplefeature.DonationService;
import com.foodrescue.examplefeature.FoodRequestService;

import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Food Rescue Dashboard")
public class TaskListView extends VerticalLayout {

    private final DonationService donationService;
    private final FoodRequestService requestService;

    private final Grid<Donation> grid = new Grid<>();

    private final Paragraph totalDonations = new Paragraph("0");
    private final Paragraph totalFood = new Paragraph("0");
    private final Paragraph totalRequests = new Paragraph("0");
    private final Paragraph acceptedRequests = new Paragraph("0");
    private final Paragraph pendingRequests = new Paragraph("0");
    private final Paragraph rejectedRequests = new Paragraph("0");

    public TaskListView(
            DonationService donationService,
            FoodRequestService requestService) {

        this.donationService = donationService;
        this.requestService = requestService;

        setWidthFull();
        setPadding(false);
        setSpacing(true);

        getStyle().set("background", "#f0f7f0");

        // NAVIGATION BAR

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
            logo, home, dashboard, donate,
            available, request, requests, about
        );

        nav.setWidthFull();
        nav.setAlignItems(Alignment.CENTER);
        nav.setJustifyContentMode(JustifyContentMode.BETWEEN);

        nav.getStyle()
            .set("background", "white")
            .set("padding", "20px 3%")
            .set("flex-wrap", "wrap")
            .set("gap", "15px");

        // DASHBOARD HEADING

        H1 heading = new H1("FOOD RESCUE");
        heading.getStyle().set("color", "#187a43");

        Paragraph subtitle = new Paragraph(
            "Food Waste Tracking & Redistribution Management System"
        );

        Paragraph sdg = new Paragraph(
            "SDG 2: Zero Hunger | SDG 12: Responsible Consumption"
        );

        // BANNER IMAGE

        Image banner = new Image(
            "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=1400&q=85",
            "Fresh vegetables and food donation"
        );

        banner.setWidthFull();
        banner.setHeight("230px");

        banner.getStyle()
            .set("object-fit", "cover")
            .set("border-radius", "18px")
            .set("margin", "15px 0");

        // DONATION STATISTICS

        VerticalLayout card1 = createCard(
            "Total Donations", totalDonations
        );

        VerticalLayout card2 = createCard(
            "Remaining Food Quantity", totalFood
        );

        // REQUEST STATISTICS

        VerticalLayout card3 = createCard(
            "Total Requests", totalRequests
        );

        VerticalLayout card4 = createCard(
            "Accepted Requests", acceptedRequests
        );

        VerticalLayout card5 = createCard(
            "Pending Requests", pendingRequests
        );

        VerticalLayout card6 = createCard(
            "Rejected Requests", rejectedRequests
        );

        HorizontalLayout cards = new HorizontalLayout(
            card1, card2, card3, card4, card5, card6
        );

        cards.setWidthFull();
        cards.getStyle()
            .set("flex-wrap", "wrap")
            .set("gap", "15px");

        // DONATION TABLE

        grid.addColumn(Donation::getFoodName)
            .setHeader("Food Name");

        grid.addColumn(Donation::getCategory)
            .setHeader("Category");

        grid.addColumn(Donation::getQuantity)
            .setHeader("Quantity");

        grid.addColumn(Donation::getDonor)
            .setHeader("Donor");

        grid.addColumn(Donation::getExpiryTime)
            .setHeader("Expiry");

        grid.addColumn(Donation::getStatus)
            .setHeader("Status");

        grid.setWidthFull();

        // REFRESH BUTTON

        Button refresh = new Button(
            "Refresh Dashboard",
            event -> {
                refreshDashboard();
                com.vaadin.flow.component.notification.Notification
                    .show("Dashboard updated!");
            }
        );

        H3 tableTitle = new H3("AVAILABLE FOOD DONATIONS");

        refreshDashboard();

        add(
            nav,
            heading,
            subtitle,
            banner,
            sdg,
            cards,
            refresh,
            tableTitle,
            grid
        );

        getStyle().set("padding", "20px");
    }

    // STATISTICS CARD DESIGN

    private VerticalLayout createCard(
            String title, Paragraph value) {

        H3 heading = new H3(title);

        value.getStyle()
            .set("font-size", "25px")
            .set("font-weight", "bold")
            .set("color", "#187a43");

        VerticalLayout card = new VerticalLayout(
            heading, value
        );

        card.setWidth("200px");

        card.getStyle()
            .set("background", "white")
            .set("padding", "20px")
            .set("border-radius", "15px")
            .set("box-shadow", "0 3px 12px #dddddd");

        return card;
    }

    // REFRESH DASHBOARD DATA

    private void refreshDashboard() {

        var donations = donationService.getAllDonations();

        grid.setItems(donations);

        totalDonations.setText(
            String.valueOf(donations.size())
        );

        int total = donations.stream()
            .mapToInt(Donation::getQuantity)
            .sum();

        totalFood.setText(total + " packets");

        totalRequests.setText(
            String.valueOf(requestService.getTotalRequests())
        );

        acceptedRequests.setText(
            String.valueOf(requestService.getAcceptedRequests())
        );

        pendingRequests.setText(
            String.valueOf(requestService.getPendingRequests())
        );

        rejectedRequests.setText(
            String.valueOf(requestService.getRejectedRequests())
        );
    }
}