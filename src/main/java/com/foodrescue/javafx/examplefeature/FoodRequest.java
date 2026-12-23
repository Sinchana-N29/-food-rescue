package com.foodrescue.javafx.examplefeature;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "food_requests")
public class FoodRequest extends BaseRecord {

    private String requesterName;
    private String foodName;
    private int quantity;
    private String contactNumber;

    public FoodRequest() {
        super(RequestStatus.PENDING.getLabel());
    }

    public FoodRequest(String requesterName, String foodName,
                       int quantity, String contactNumber) {
        super(RequestStatus.PENDING.getLabel());
        this.requesterName = requesterName;
        this.foodName = foodName;
        this.quantity = quantity;
        this.contactNumber = contactNumber;
    }

    @Override
    public String getSummary() {
        return String.format("%s requested %d x %s [%s]",
                requesterName, quantity, foodName, getStatus());
    }

    public String getRequesterName() {
        return requesterName;
    }

    public String getFoodName() {
        return foodName;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getContactNumber() {
        return contactNumber;
    }
}