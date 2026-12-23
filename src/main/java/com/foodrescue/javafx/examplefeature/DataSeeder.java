package com.foodrescue.javafx.examplefeature;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Adds sample records once. Real data already in the database is kept. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final DonationRepository donations;
    private final FoodRequestRepository requests;

    public DataSeeder(DonationRepository donations,
                      FoodRequestRepository requests) {
        this.donations = donations;
        this.requests = requests;
    }

    @Override
    public void run(String... args) {
        if (donations.count() < 20) {
            donate("Rice", "Cooked Food", 40, "Annapoorna Caterers", 3);
            donate("Sambar", "Cooked Food", 30, "BMS Canteen", 2);
            donate("Chapati", "Cooked Food", 60, "Hotel Udupi Grand", 2);
            donate("Vegetable Pulao", "Cooked Food", 25, "Green Leaf Events", 3);
            donate("Idli", "Cooked Food", 50, "Sri Sai Tiffins", 1);
            donate("Curd Rice", "Cooked Food", 20, "Anita Rao", 2);
            donate("Bread", "Bakery", 35, "Daily Bake House", 4);
            donate("Buns", "Bakery", 45, "Iyengar Bakery", 3);
            donate("Cake", "Bakery", 10, "Sweet Crumbs", 2);
            donate("Banana", "Fruits", 80, "Lakshmi Fruit Stall", 4);
            donate("Apple", "Fruits", 40, "Fresh Mart", 10);
            donate("Orange", "Fruits", 55, "Ravi Kumar", 8);
            donate("Watermelon", "Fruits", 15, "Farm Direct", 6);
            donate("Tomato", "Vegetables", 30, "KR Market Traders", 5);
            donate("Potato", "Vegetables", 70, "KR Market Traders", 20);
            donate("Carrot", "Vegetables", 25, "Organic Roots", 9);
            donate("Beans", "Vegetables", 18, "Organic Roots", 5);
            donate("Biscuits", "Other", 100, "Metro Stores", 60);
            donate("Milk Packets", "Other", 40, "City Dairy", 3);
            donate("Juice", "Other", 48, "Fresh Mart", 30);
        }

        if (requests.count() < 12) {
            request("Asha Foundation", "Rice", 15, "9000000001", "Pending");
            request("Hope Shelter", "Chapati", 20, "9000000002", "Pending");
            request("Sunrise Orphanage", "Banana", 30, "9000000003", "Accepted");
            request("Seva Trust", "Bread", 10, "9000000004", "Pending");
            request("Care Old Age Home", "Apple", 12, "9000000005", "Accepted");
            request("Meera N", "Curd Rice", 5, "9000000006", "Rejected");
            request("Nava Jeevan Home", "Sambar", 10, "9000000007", "Pending");
            request("Kiran S", "Buns", 8, "9000000008", "Accepted");
            request("Street Aid Group", "Idli", 25, "9000000009", "Pending");
            request("Little Stars School", "Biscuits", 40, "9000000010", "Accepted");
            request("Suresh P", "Cake", 10, "9000000011", "Rejected");
            request("Helping Hands", "Potato", 20, "9000000012", "Pending");
        }
    }

    private void donate(String food, String category, int quantity,
                        String donor, int daysLeft) {
        donations.save(new Donation(food, category, quantity, donor,
                LocalDate.now().plusDays(daysLeft).toString()));
    }

    private void request(String name, String food, int quantity,
                         String phone, String status) {
        FoodRequest r = new FoodRequest(name, food, quantity, phone);
        r.setStatus(status);
        requests.save(r);
    }
}
