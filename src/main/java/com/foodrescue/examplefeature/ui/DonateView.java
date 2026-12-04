package com.foodrescue.examplefeature.ui;

import com.foodrescue.examplefeature.Donation;
import com.foodrescue.examplefeature.DonationService;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.Route;

@Route("donate")
public class DonateView extends VerticalLayout {

    private final DonationService donationService;

    public DonateView(DonationService donationService) {

        this.donationService = donationService;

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

        // DONATION FORM

        H2 heading = new H2("Donate Food");

        Paragraph description = new Paragraph(
            "Share extra food and help someone in need."
        );

        TextField foodName = new TextField("Food Name");

        ComboBox<String> category = new ComboBox<>("Food Category");
        category.setItems(
            "Cooked Food", "Fruits", "Vegetables",
            "Bakery", "Packaged Food"
        );

        IntegerField quantity = new IntegerField("Quantity (Packets)");
        quantity.setMin(1);
        quantity.setValue(1);

        TextField donor = new TextField("Donor Name");

        TextField expiry = new TextField("Expiry Time");

        Button submit = new Button("Submit Donation", event -> {

            if (foodName.isEmpty() || category.isEmpty()
                    || quantity.getValue() == null
                    || quantity.getValue() <= 0
                    || donor.isEmpty() || expiry.isEmpty()) {

                Notification.show("Please fill all fields correctly!");
                return;
            }

            Donation donation = new Donation(
                foodName.getValue(),
                category.getValue(),
                quantity.getValue(),
                donor.getValue(),
                expiry.getValue()
            );

            donationService.saveDonation(donation);

            Notification.show("Donation saved successfully in MySQL!");

            foodName.clear();
            category.clear();
            quantity.setValue(1);
            donor.clear();
            expiry.clear();
        });

        add(
            nav,
            heading,
            description,
            foodName,
            category,
            quantity,
            donor,
            expiry,
            submit
        );

        setWidthFull();
        setAlignItems(Alignment.CENTER);
        setSpacing(true);
        setPadding(false);
        getStyle().set("background", "#f7faf7");
    }
}