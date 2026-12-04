package com.foodrescue.examplefeature;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FoodRequestService {

    private final FoodRequestRepository repository;

    public FoodRequestService(FoodRequestRepository repository) {
        this.repository = repository;
    }

    public FoodRequest saveRequest(FoodRequest request) {
        return repository.save(request);
    }

    public List<FoodRequest> getAllRequests() {
        return repository.findAll();
    }

    public void deleteRequest(int id) {
        repository.deleteById(id);
    }

    public void updateStatus(int id, String status) {

        FoodRequest request = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(status);
        repository.save(request);
    }

    // DASHBOARD STATISTICS

    public long getTotalRequests() {
        return repository.count();
    }

    public long getAcceptedRequests() {
        return repository.findAll().stream()
            .filter(r -> "Accepted".equals(r.getStatus()))
            .count();
    }

    public long getPendingRequests() {
        return repository.findAll().stream()
            .filter(r -> "Pending".equals(r.getStatus()))
            .count();
    }

    public long getRejectedRequests() {
        return repository.findAll().stream()
            .filter(r -> "Rejected".equals(r.getStatus()))
            .count();
    }
}