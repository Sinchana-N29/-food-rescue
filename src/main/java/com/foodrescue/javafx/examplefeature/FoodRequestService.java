
package com.foodrescue.javafx.examplefeature;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoodRequestService {

    private final FoodRequestRepository repository;
    private final DonationService donationService;
    private final AdminSession adminSession;

    public FoodRequestService(
            FoodRequestRepository repository,
            DonationService donationService,
            AdminSession adminSession) {
        this.repository = repository;
        this.donationService = donationService;
        this.adminSession = adminSession;
    }

    public FoodRequest saveRequest(FoodRequest request) {
        request.setStatus("Pending");
        return repository.save(request);
    }

    public List<FoodRequest> getAllRequests() {
        return repository.findAll();
    }

    public void deleteRequest(int id) {
        adminSession.requireAdmin();
        repository.deleteById(id);
    }

    @Transactional
    public String acceptRequest(int id) {
        adminSession.requireAdmin();

        FoodRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Request not found."));

        if (!"Pending".equalsIgnoreCase(request.getStatus())) {
            return "This request has already been processed.";
        }

        boolean allocated = donationService.allocateFood(
                request.getFoodName(),
                request.getQuantity()
        );

        if (!allocated) {
            return "Cannot accept request. Food is expired, unavailable, or quantity is insufficient.";
        }

        request.setStatus("Accepted");
        repository.save(request);

        return "Request accepted successfully!";
    }

    public String rejectRequest(int id) {
        adminSession.requireAdmin();

        FoodRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Request not found."));

        if (!"Pending".equalsIgnoreCase(request.getStatus())) {
            return "This request has already been processed.";
        }

        request.setStatus("Rejected");
        repository.save(request);

        return "Request rejected successfully.";
    }

    public void updateStatus(int id, String status) {
        adminSession.requireAdmin();
        FoodRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Request not found."));

        request.setStatus(status);
        repository.save(request);
    }

    public long getTotalRequests() {
        return repository.count();
    }

    public long getAcceptedRequests() {
        return repository.findAll().stream()
                .filter(r -> "Accepted".equalsIgnoreCase(r.getStatus()))
                .count();
    }

    public long getPendingRequests() {
        return repository.findAll().stream()
                .filter(r -> "Pending".equalsIgnoreCase(r.getStatus()))
                .count();
    }

    public long getRejectedRequests() {
        return repository.findAll().stream()
                .filter(r -> "Rejected".equalsIgnoreCase(r.getStatus()))
                .count();
    }
}
