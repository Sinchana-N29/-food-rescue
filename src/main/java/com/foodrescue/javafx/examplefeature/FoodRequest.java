package com.foodrescue.javafx.examplefeature;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

@Entity
@Table(name = "food_requests")
public class FoodRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String requesterName;
    private String foodName;
    private int quantity;
    private String contactNumber;

    private String status = "Pending";

    public FoodRequest() {
    }

    public FoodRequest(String requesterName, String foodName,
                       int quantity, String contactNumber) {
        this.requesterName = requesterName;
        this.foodName = foodName;
        this.quantity = quantity;
        this.contactNumber = contactNumber;
    }

    public int getId() {
        return id;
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

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
    this.status = status;
}
}