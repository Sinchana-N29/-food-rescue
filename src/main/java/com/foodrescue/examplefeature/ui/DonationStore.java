package com.foodrescue.examplefeature.ui;
import com.foodrescue.examplefeature.Donation;

import java.util.ArrayList;
import java.util.List;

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