package com.foodrescue.examplefeature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DonationService {

    private final DonationRepository repository;

    public DonationService(DonationRepository repository) {
        this.repository = repository;
    }

    public Donation saveDonation(Donation donation) {
        return repository.save(donation);
    }

    public List<Donation> getAllDonations() {
        return repository.findAll();
    }

    public void deleteDonation(int id) {
        repository.deleteById(id);
    }

    // MATCH FOOD REQUEST WITH DONATIONS

    @Transactional
    public boolean allocateFood(String foodName, int requestedQuantity) {

        List<Donation> matchingDonations = repository.findAll()
            .stream()
            .filter(d -> d.getFoodName().equalsIgnoreCase(foodName))
            .filter(d -> d.getQuantity() > 0)
            .filter(d -> "Available".equalsIgnoreCase(d.getStatus()))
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

            int available = donation.getQuantity();

            int used = Math.min(available, remaining);

            donation.setQuantity(available - used);

            if (donation.getQuantity() == 0) {
                donation.setStatus("Fully Allocated");
            }

            repository.save(donation);

            remaining -= used;
        }

        return true;
    }
}