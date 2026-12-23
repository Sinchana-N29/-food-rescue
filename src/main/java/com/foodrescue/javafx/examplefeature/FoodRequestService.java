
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
        request.setStatus(RequestStatus.PENDING.getLabel());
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
                        new ResourceNotFoundException("Request not found: " + id));

        if (!RequestStatus.PENDING.getLabel().equalsIgnoreCase(request.getStatus())) {
            return "This request has already been processed.";
        }

        try {
            donationService.allocateOrThrow(
                    request.getFoodName(),
                    request.getQuantity()
            );
        } catch (InsufficientStockException e) {
            return e.getMessage();
        }

        request.setStatus(RequestStatus.ACCEPTED.getLabel());
        repository.save(request);

        return "Request accepted successfully!";
    }

    public String rejectRequest(int id) {
        adminSession.requireAdmin();

        FoodRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found: " + id));

        if (!RequestStatus.PENDING.getLabel().equalsIgnoreCase(request.getStatus())) {
            return "This request has already been processed.";
        }

        request.setStatus(RequestStatus.REJECTED.getLabel());
        repository.save(request);

        return "Request rejected successfully.";
    }

    public void updateStatus(int id, String status) {
        adminSession.requireAdmin();
        FoodRequest request = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Request not found: " + id));

        request.setStatus(status);
        repository.save(request);
    }

    public long getTotalRequests() {
        return repository.count();
    }

    public long getAcceptedRequests() {
        return countByStatus(RequestStatus.ACCEPTED);
    }

    public long getPendingRequests() {
        return countByStatus(RequestStatus.PENDING);
    }

    public long getRejectedRequests() {
        return countByStatus(RequestStatus.REJECTED);
    }

    public long countByStatus(RequestStatus status) {
        return repository.findAll().stream()
                .filter(r -> status.getLabel().equalsIgnoreCase(r.getStatus()))
                .count();
    }
}
