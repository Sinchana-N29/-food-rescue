package com.foodrescue.javafx.examplefeature;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Abstract base entity shared by persistent Food Rescue records.
 * Uses {@link MappedSuperclass} so the existing MySQL table schemas remain unchanged.
 */
@MappedSuperclass
public abstract class BaseRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String status;

    protected BaseRecord() {
    }

    protected BaseRecord(String status) {
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** Polymorphic summary implemented differently by each concrete record type. */
    public abstract String getSummary();
}
