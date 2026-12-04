package com.foodrescue.examplefeature.ui;

import com.foodrescue.examplefeature.FoodRequest;
import com.foodrescue.examplefeature.FoodRequestService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Route;

@Route("request")
public class FoodRequestView extends VerticalLayout {

    private final FoodRequestService requestService;

    public FoodRequestView(FoodRequestService requestService) {

        this.requestService = requestService;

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

        // REQUEST FOOD FORM

        H2 heading = new H2("Request Food");

        Paragraph description = new Paragraph(
            "Request food donations from available donors."
        );

        TextField requesterName = new TextField("Your Name");

        TextField foodName = new TextField("Food Required");

        IntegerField quantity = new IntegerField("Quantity Needed");
        quantity.setMin(1);
        quantity.setValue(1);

        TextField contact = new TextField("Contact Number");

        Button submit = new Button("Submit Request", event -> {

            if (requesterName.isEmpty() || foodName.isEmpty()
                    || quantity.getValue() == null
                    || quantity.getValue() <= 0
                    || contact.isEmpty()) {

                Notification.show("Please fill all fields!");
                return;
            }

            FoodRequest foodRequest = new FoodRequest(
                requesterName.getValue(),
                foodName.getValue(),
                quantity.getValue(),
                contact.getValue()
            );

            requestService.saveRequest(foodRequest);

            Notification.show("Food request submitted successfully!");

            requesterName.clear();
            foodName.clear();
            quantity.setValue(1);
            contact.clear();
        });

        add(
            nav,
            heading,
            description,
            requesterName,
            foodName,
            quantity,
            contact,
            submit
        );

        setWidthFull();
        setAlignItems(Alignment.CENTER);
        setSpacing(true);
        setPadding(false);

        getStyle().set("background", "#f7faf7");
    }
}