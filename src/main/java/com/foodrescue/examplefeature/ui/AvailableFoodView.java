package com.foodrescue.examplefeature.ui;

import com.foodrescue.examplefeature.Donation;
import com.foodrescue.examplefeature.DonationService;

import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Route;

@Route("available")
public class AvailableFoodView extends VerticalLayout {

    private final DonationService donationService;

    private final Grid<Donation> grid = new Grid<>();

    private final TextField searchField =
        new TextField("Search Food");

    private final ComboBox<String> categoryFilter =
        new ComboBox<>("Filter by Category");

    public AvailableFoodView(DonationService donationService) {

        this.donationService = donationService;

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
            .set("box-shadow", "0 3px 12px #dddddd")
            .set("flex-wrap", "wrap")
            .set("gap", "15px");

        // SEARCH FOOD

        searchField.setPlaceholder("Enter food name...");
        searchField.setClearButtonVisible(true);

        // CATEGORY FILTER

        categoryFilter.setItems(
            "All",
            "Cooked Food",
            "Fruits",
            "Vegetables",
            "Bakery",
            "Packaged Food"
        );

        categoryFilter.setValue("All");

        searchField.addValueChangeListener(
            event -> loadDonations()
        );

        categoryFilter.addValueChangeListener(
            event -> loadDonations()
        );

        // HEADING

        H2 heading = new H2("Available Food");

        Paragraph description = new Paragraph(
            "Explore food donations available for people in need."
        );

        // GRID COLUMNS

        grid.addColumn(Donation::getFoodName)
            .setHeader("Food Name");

        grid.addColumn(Donation::getCategory)
            .setHeader("Category");

        grid.addColumn(Donation::getQuantity)
            .setHeader("Quantity");

        grid.addColumn(Donation::getDonor)
            .setHeader("Donor");

        grid.addColumn(Donation::getExpiryTime)
            .setHeader("Expiry Time");

        grid.addColumn(Donation::getStatus)
            .setHeader("Status");

        // DELETE BUTTON

        grid.addComponentColumn(donation -> {

            Button delete = new Button("Delete", event -> {

                donationService.deleteDonation(donation.getId());

                loadDonations();

                Notification.show(
                    "Donation deleted successfully!"
                );
            });

            delete.getStyle()
                .set("background", "#d32f2f")
                .set("color", "white");

            return delete;

        }).setHeader("Actions");

        grid.setWidthFull();

        // REFRESH BUTTON

        Button refresh = new Button(
            "Refresh Food List",
            event -> {
                loadDonations();
                Notification.show("Food list updated!");
            }
        );

        loadDonations();

        add(
            nav,
            heading,
            description,
            searchField,
            categoryFilter,
            refresh,
            grid
        );

        setWidthFull();
        setPadding(false);
        setSpacing(true);

        getStyle().set("background", "#f7faf7");
    }

    // LOAD AND FILTER DONATIONS

    private void loadDonations() {

        String search = searchField.getValue() == null
            ? ""
            : searchField.getValue().trim().toLowerCase();

        String category = categoryFilter.getValue();

        var filteredDonations = donationService.getAllDonations()
            .stream()

            // SHOW ONLY FOOD WITH AVAILABLE QUANTITY
            .filter(d -> d.getQuantity() > 0)

            // HIDE FULLY ALLOCATED FOOD
            .filter(d -> "Available".equalsIgnoreCase(d.getStatus()))

            // SEARCH BY FOOD NAME
            .filter(d -> d.getFoodName() != null &&
                d.getFoodName().toLowerCase().contains(search))

            // FILTER BY CATEGORY
            .filter(d -> category == null ||
                category.equals("All") ||
                (d.getCategory() != null &&
                d.getCategory().equalsIgnoreCase(category)))

            .toList();

        grid.setItems(filteredDonations);
    }
}