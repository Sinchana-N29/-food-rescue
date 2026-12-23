package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodRequestServiceTest {

    @Mock
    private FoodRequestRepository repository;

    @Mock
    private DonationService donationService;

    @Mock
    private AdminSession adminSession;

    @InjectMocks
    private FoodRequestService service;

    @Test
    void acceptRequestSucceedsAndMarksAccepted() {
        FoodRequest request = new FoodRequest("Asha", "Rice", 10, "9000000001");
        request.setId(1);
        when(repository.findById(1)).thenReturn(Optional.of(request));

        String result = service.acceptRequest(1);

        assertEquals("Request accepted successfully!", result);
        assertEquals(RequestStatus.ACCEPTED.getLabel(), request.getStatus());
        verify(adminSession).requireAdmin();
        verify(donationService).allocateOrThrow("Rice", 10);
        verify(repository).save(request);
    }

    @Test
    void acceptRequestReturnsFriendlyMessageOnInsufficientStock() {
        FoodRequest request = new FoodRequest("Hope", "Chapati", 100, "9000000002");
        request.setId(2);
        when(repository.findById(2)).thenReturn(Optional.of(request));
        doThrow(new InsufficientStockException("Chapati", 100))
                .when(donationService).allocateOrThrow("Chapati", 100);

        String result = service.acceptRequest(2);

        assertEquals("Cannot accept request. Food is expired, unavailable, or quantity is insufficient.", result);
        assertEquals(RequestStatus.PENDING.getLabel(), request.getStatus());
    }

    @Test
    void acceptRequestThrowsResourceNotFoundExceptionForMissingId() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.acceptRequest(99));
    }

    @Test
    void rejectRequestUpdatesStatusAndHandlesAlreadyProcessed() {
        FoodRequest request = new FoodRequest("Meera", "Idli", 5, "9000000003");
        request.setId(3);
        when(repository.findById(3)).thenReturn(Optional.of(request));

        assertEquals("Request rejected successfully.", service.rejectRequest(3));
        assertEquals(RequestStatus.REJECTED.getLabel(), request.getStatus());
        assertEquals("This request has already been processed.", service.rejectRequest(3));
    }

    @Test
    void statusCountersComputeExpectedCounts() {
        FoodRequest p = new FoodRequest("A", "Rice", 1, "1111111111");
        FoodRequest a = new FoodRequest("B", "Dal", 2, "2222222222");
        a.setStatus(RequestStatus.ACCEPTED.getLabel());
        FoodRequest r = new FoodRequest("C", "Bun", 3, "3333333333");
        r.setStatus(RequestStatus.REJECTED.getLabel());

        when(repository.findAll()).thenReturn(List.of(p, a, r));
        when(repository.count()).thenReturn(3L);

        assertEquals(3L, service.getTotalRequests());
        assertEquals(1L, service.getPendingRequests());
        assertEquals(1L, service.getAcceptedRequests());
        assertEquals(1L, service.getRejectedRequests());
    }
}
