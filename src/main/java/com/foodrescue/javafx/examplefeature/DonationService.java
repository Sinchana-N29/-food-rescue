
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
            if (DonationStatus.AVAILABLE.getLabel().equalsIgnoreCase(donation.getStatus())
                    && !isValidAndNotExpired(donation.getExpiryTime())) {
                donation.setStatus(DonationStatus.EXPIRED.getLabel());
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

        donation.setStatus(DonationStatus.AVAILABLE.getLabel());
        return repository.save(donation);
    }

    public List<Donation> getAllDonations() {
        updateExpiredDonations();
        return repository.findAll();
    }

    /** Overloaded filter: by category label. */
    public List<Donation> filterDonations(String category) {
        return getAllDonations().stream()
                .filter(d -> d.getCategory() != null
                        && d.getCategory().equalsIgnoreCase(category.trim()))
                .toList();
    }

    /** Overloaded filter: by lifecycle status enum. */
    public List<Donation> filterDonations(DonationStatus status) {
        return getAllDonations().stream()
                .filter(d -> status.getLabel().equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    /** Overloaded filter: by both category and lifecycle status. */
    public List<Donation> filterDonations(String category, DonationStatus status) {
        return getAllDonations().stream()
                .filter(d -> d.getCategory() != null
                        && d.getCategory().equalsIgnoreCase(category.trim()))
                .filter(d -> status.getLabel().equalsIgnoreCase(d.getStatus()))
                .toList();
    }

    public void deleteDonation(int id) {
        adminSession.requireAdmin();
        repository.deleteById(id);
    }

    @Transactional
    public void allocateOrThrow(String foodName, int requestedQuantity) {
        if (!allocateFood(foodName, requestedQuantity)) {
            throw new InsufficientStockException(foodName, requestedQuantity);
        }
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
                .filter(d -> DonationStatus.AVAILABLE.getLabel().equalsIgnoreCase(d.getStatus()))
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
                donation.setStatus(DonationStatus.FULLY_ALLOCATED.getLabel());
            }

            repository.save(donation);
            remaining -= used;
        }

        return remaining == 0;
    }
}
