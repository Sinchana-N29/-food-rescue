
package com.foodrescue.javafx.examplefeature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class DonationService {

    private final DonationRepository repository;

    private final AdminSession adminSession;

    public DonationService(DonationRepository repository,
                           AdminSession adminSession) {
        this.repository = repository;
        this.adminSession = adminSession;
    }

    private boolean isValidAndNotExpired(String expiry) {
        try {
            LocalDate date = LocalDate.parse(expiry);
            return !date.isBefore(LocalDate.now());
        } catch (DateTimeParseException | NullPointerException e) {
            return false;
        }
    }

    @Transactional
    public void updateExpiredDonations() {
        List<Donation> donations = repository.findAll();

        for (Donation donation : donations) {
            if ("Available".equalsIgnoreCase(donation.getStatus())
                    && !isValidAndNotExpired(donation.getExpiryTime())) {
                donation.setStatus("Expired");
                repository.save(donation);
            }
        }
    }

    public Donation saveDonation(Donation donation) {
        if (!isValidAndNotExpired(donation.getExpiryTime())) {
            throw new IllegalArgumentException(
                    "Expiry date must be today or a future date in YYYY-MM-DD format."
            );
        }

        donation.setStatus("Available");
        return repository.save(donation);
    }

    public List<Donation> getAllDonations() {
        updateExpiredDonations();
        return repository.findAll();
    }

    public void deleteDonation(int id) {
        adminSession.requireAdmin();
        repository.deleteById(id);
    }

    @Transactional
    public boolean allocateFood(String foodName, int requestedQuantity) {

        updateExpiredDonations();

        if (foodName == null || requestedQuantity <= 0) {
            return false;
        }

        List<Donation> matchingDonations = repository.findAll()
                .stream()
                .filter(d -> d.getFoodName() != null)
                .filter(d -> d.getFoodName().equalsIgnoreCase(foodName.trim()))
                .filter(d -> d.getQuantity() > 0)
                .filter(d -> "Available".equalsIgnoreCase(d.getStatus()))
                .filter(d -> isValidAndNotExpired(d.getExpiryTime()))
                .toList();

        int totalAvailable = matchingDonations.stream()
                .mapToInt(Donation::getQuantity)
                .sum();

        if (totalAvailable < requestedQuantity) {
            return false;
        }

        int remaining = requestedQuantity;

        for (Donation donation : matchingDonations) {
            if (remaining <= 0) {
                break;
            }

            int used = Math.min(donation.getQuantity(), remaining);
            donation.setQuantity(donation.getQuantity() - used);

            if (donation.getQuantity() == 0) {
                donation.setStatus("Fully Allocated");
            }

            repository.save(donation);
            remaining -= used;
        }

        return remaining == 0;
    }
}
