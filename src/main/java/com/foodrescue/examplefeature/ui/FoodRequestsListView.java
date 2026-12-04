package com.foodrescue.examplefeature.ui;

import com.foodrescue.examplefeature.FoodRequest;
import com.foodrescue.examplefeature.FoodRequestService;
import com.foodrescue.examplefeature.DonationService;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("requests")
public class FoodRequestsListView extends VerticalLayout {

    private final FoodRequestService requestService;
    private final DonationService donationService;

    private final Grid<FoodRequest> grid = new Grid<>();

    public FoodRequestsListView(
            FoodRequestService requestService,
            DonationService donationService) {

        this.requestService = requestService;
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
            .set("flex-wrap", "wrap")
            .set("gap", "15px");

        // FOOD REQUESTS

        H2 heading = new H2("Food Requests");

        Paragraph description = new Paragraph(
            "View food requests submitted by people in need."
        );

        grid.addColumn(FoodRequest::getId)
            .setHeader("Request ID");

        grid.addColumn(FoodRequest::getRequesterName)
            .setHeader("Requester");

        grid.addColumn(FoodRequest::getFoodName)
            .setHeader("Food Required");

        grid.addColumn(FoodRequest::getQuantity)
            .setHeader("Quantity");

        grid.addColumn(FoodRequest::getContactNumber)
            .setHeader("Contact");

        grid.addColumn(FoodRequest::getStatus)
            .setHeader("Status");

        // ACCEPT AND REJECT BUTTONS

        grid.addComponentColumn(foodRequest -> {

            Button accept = new Button("Accept", event -> {

                if (!"Pending".equals(foodRequest.getStatus())) {
                    Notification.show(
                        "This request is already processed!"
                    );
                    return;
                }

                boolean allocated = donationService.allocateFood(
                    foodRequest.getFoodName(),
                    foodRequest.getQuantity()
                );

                if (allocated) {

                    requestService.updateStatus(
                        foodRequest.getId(), "Accepted"
                    );

                    Notification.show(
                        "Request accepted! Food quantity updated."
                    );

                } else {

                    Notification.show(
                        "Insufficient food available!"
                    );
                }

                loadRequests();
            });

            Button reject = new Button("Reject", event -> {

                if (!"Pending".equals(foodRequest.getStatus())) {
                    Notification.show(
                        "This request is already processed!"
                    );
                    return;
                }

                requestService.updateStatus(
                    foodRequest.getId(), "Rejected"
                );

                Notification.show("Request Rejected!");

                loadRequests();
            });

            boolean pending =
                "Pending".equals(foodRequest.getStatus());

            accept.setEnabled(pending);
            reject.setEnabled(pending);

            return new HorizontalLayout(accept, reject);

        }).setHeader("Actions");

        grid.setWidthFull();

        Button refresh = new Button("Refresh Requests", event -> {
            loadRequests();
            Notification.show("Request list updated!");
        });

        loadRequests();

        add(
            nav,
            heading,
            description,
            refresh,
            grid
        );

        setWidthFull();
        setPadding(false);
        setSpacing(true);
    }

    private void loadRequests() {
        grid.setItems(requestService.getAllRequests());
    }
}