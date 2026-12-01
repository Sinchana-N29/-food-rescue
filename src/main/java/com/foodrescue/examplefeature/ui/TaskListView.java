package com.foodrescue.examplefeature.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route("")
@PageTitle("Food Rescue Dashboard")
public class TaskListView extends VerticalLayout {

    private final List<Donation> donations = new ArrayList<>();
    private final Grid<Donation> grid = new Grid<>();

    private final Paragraph totalDonations = new Paragraph("0");
    private final Paragraph totalFood = new Paragraph("0");

    public TaskListView() {

        setSizeFull();
        setPadding(true);
        getStyle().set("background", "#f0f7f0");

        H1 heading = new H1("FOOD RESCUE");
        heading.getStyle().set("color", "#187a43");

        Paragraph subtitle = new Paragraph(
            "Food Waste Tracking & Redistribution Management System"
        );

        Paragraph sdg = new Paragraph(
            "SDG 2: Zero Hunger  |  SDG 12: Responsible Consumption"
        );

        HorizontalLayout header = new HorizontalLayout(heading);
        header.setWidthFull();

        VerticalLayout card1 = new VerticalLayout(
            new H3("Total Donations"), totalDonations
        );

        VerticalLayout card2 = new VerticalLayout(
            new H3("Food Quantity Saved"), totalFood
        );

        HorizontalLayout cards = new HorizontalLayout(card1, card2);

        H3 formTitle = new H3("ADD FOOD DONATION");

        TextField foodName = new TextField("Food Name");
        foodName.setPlaceholder("Example: Rice");

        ComboBox<String> category = new ComboBox<>("Food Category");
        category.setItems(
            "Cooked Food",
            "Fruits",
            "Vegetables",
            "Bakery",
            "Packaged Food"
        );

        IntegerField quantity = new IntegerField("Quantity (Packets)");
        quantity.setMin(1);
        quantity.setValue(1);

        TextField donor = new TextField("Donor Organisation");
        donor.setPlaceholder("Example: College Canteen");

        TextField expiry = new TextField("Expiry Time");
        expiry.setPlaceholder("Example: 8 PM");

        Button addButton = new Button("ADD DONATION");

        addButton.getStyle()
            .set("background", "#187a43")
            .set("color", "white");

        addButton.addClickListener(event -> {

            if (foodName.isEmpty() || category.isEmpty()
                    || quantity.getValue() == null
                    || quantity.getValue() <= 0
                    || donor.isEmpty() || expiry.isEmpty()) {

                com.vaadin.flow.component.notification.Notification
                    .show("Please fill all fields correctly!");

                return;
            }

            Donation donation = new Donation(
                foodName.getValue(),
                category.getValue(),
                quantity.getValue(),
                donor.getValue(),
                expiry.getValue()
            );

            donations.add(donation);
            grid.setItems(donations);

            totalDonations.setText(
                String.valueOf(donations.size())
            );

            int total = donations.stream()
                .mapToInt(Donation::getQuantity)
                .sum();

            totalFood.setText(total + " packets");

            com.vaadin.flow.component.notification.Notification
                .show("Food donation added successfully!");

            foodName.clear();
            category.clear();
            quantity.setValue(1);
            donor.clear();
            expiry.clear();
        });

        HorizontalLayout row1 = new HorizontalLayout(
            foodName, category, quantity
        );

        HorizontalLayout row2 = new HorizontalLayout(
            donor, expiry
        );

        grid.addColumn(Donation::getFoodName)
            .setHeader("Food Name");

        grid.addColumn(Donation::getCategory)
            .setHeader("Category");

        grid.addColumn(Donation::getQuantity)
            .setHeader("Quantity");

        grid.addColumn(Donation::getDonor)
            .setHeader("Donor");

        grid.addColumn(Donation::getExpiry)
            .setHeader("Expiry");

        grid.addColumn(Donation::getStatus)
            .setHeader("Status");

        grid.setWidthFull();

        H3 tableTitle = new H3("AVAILABLE FOOD DONATIONS");

        add(
            header,
            subtitle,
            sdg,
            cards,
            formTitle,
            row1,
            row2,
            addButton,
            tableTitle,
            grid
        );
    }

    public static class Donation {

        private String foodName;
        private String category;
        private int quantity;
        private String donor;
        private String expiry;
        private String status = "Available";

        public Donation(String foodName, String category,
                        int quantity, String donor, String expiry) {

            this.foodName = foodName;
            this.category = category;
            this.quantity = quantity;
            this.donor = donor;
            this.expiry = expiry;
        }

        public String getFoodName() {
            return foodName;
        }

        public String getCategory() {
            return category;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getDonor() {
            return donor;
        }

        public String getExpiry() {
            return expiry;
        }

        public String getStatus() {
            return status;
        }
    }
}