package com.foodrescue.javafx.examplefeature.ui;
import java.util.ArrayList;
import java.util.List;

import com.foodrescue.javafx.examplefeature.Donation;

public class DonationStore {

    private static final List<Donation> donations =
            new ArrayList<>();

    public static void addDonation(Donation donation) {
        donations.add(donation);
    }

    public static List<Donation> getDonations() {
        return donations;
    }
}