package com.foodrescue.javafx.examplefeature;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "donations")
public class Donation extends BaseRecord {

    @Column(name = "food_name")
    private String foodName;

    private String category;

    private int quantity;

    private String donor;

    @Column(name = "expiry_time")
    private String expiryTime;

    public Donation() {
        super(DonationStatus.AVAILABLE.getLabel());
    }

    public Donation(String foodName, String category,
                    int quantity, String donor, String expiryTime) {
        super(DonationStatus.AVAILABLE.getLabel());
        this.foodName = foodName;
        this.category = category;
        this.quantity = quantity;
        this.donor = donor;
        this.expiryTime = expiryTime;
    }

    @Override
    public String getSummary() {
        return String.format("%s (%s) - %d units by %s [%s]",
                foodName, category, quantity, donor, getStatus());
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDonor() {
        return donor;
    }

    public void setDonor(String donor) {
        this.donor = donor;
    }

    public String getExpiryTime() {
        return expiryTime;
    }

    public void setExpiryTime(String expiryTime) {
        this.expiryTime = expiryTime;
    }
}