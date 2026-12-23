package com.foodrescue.javafx.examplefeature;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {

    @Mock
    private DonationRepository repository;

    @Mock
    private AdminSession adminSession;

    @InjectMocks
    private DonationService service;

    @Test
    void saveDonationRejectsPastExpiryDate() {
        Donation expired = new Donation(
                "Rice", FoodCategory.COOKED_FOOD.getLabel(), 10, "Donor A",
                LocalDate.now().minusDays(1).toString());

        assertThrows(IllegalArgumentException.class, () -> service.saveDonation(expired));
    }

    @Test
    void saveDonationSetsAvailableStatusAndSaves() {
        Donation fresh = new Donation(
                "Bread", FoodCategory.BAKERY.getLabel(), 15, "Bakery",
                LocalDate.now().plusDays(2).toString());
        fresh.setStatus("Expired");
        when(repository.save(any(Donation.class))).thenAnswer(inv -> inv.getArgument(0));

        Donation saved = service.saveDonation(fresh);

        assertEquals(DonationStatus.AVAILABLE.getLabel(), saved.getStatus());
        verify(repository).save(fresh);
    }

    @Test
    void updateExpiredDonationsMarksPastItemsExpired() {
        Donation past = new Donation(
                "Idli", FoodCategory.COOKED_FOOD.getLabel(), 5, "Tiffins",
                LocalDate.now().minusDays(2).toString());
        Donation future = new Donation(
                "Apple", FoodCategory.FRUITS.getLabel(), 20, "Farm",
                LocalDate.now().plusDays(5).toString());
        when(repository.findAll()).thenReturn(List.of(past, future));

        service.updateExpiredDonations();

        assertEquals(DonationStatus.EXPIRED.getLabel(), past.getStatus());
        assertEquals(DonationStatus.AVAILABLE.getLabel(), future.getStatus());
        verify(repository).save(past);
    }

    @Test
    void allocateFoodSpansMultipleDonationsAndMarksDepleted() {
        Donation batch1 = new Donation(
                "Rice", FoodCategory.COOKED_FOOD.getLabel(), 10, "D1",
                LocalDate.now().plusDays(2).toString());
        Donation batch2 = new Donation(
                "Rice", FoodCategory.COOKED_FOOD.getLabel(), 15, "D2",
                LocalDate.now().plusDays(3).toString());
        when(repository.findAll()).thenReturn(List.of(batch1, batch2));

        boolean allocated = service.allocateFood("Rice", 18);

        assertTrue(allocated);
        assertEquals(0, batch1.getQuantity());
        assertEquals(DonationStatus.FULLY_ALLOCATED.getLabel(), batch1.getStatus());
        assertEquals(7, batch2.getQuantity());
        assertEquals(DonationStatus.AVAILABLE.getLabel(), batch2.getStatus());
    }

    @Test
    void allocateOrThrowThrowsInsufficientStockExceptionWhenNotEnough() {
        Donation small = new Donation(
                "Cake", FoodCategory.BAKERY.getLabel(), 5, "Shop",
                LocalDate.now().plusDays(2).toString());
        when(repository.findAll()).thenReturn(List.of(small));

        assertFalse(service.allocateFood("Cake", 12));
        assertThrows(InsufficientStockException.class,
                () -> service.allocateOrThrow("Cake", 12));
    }

    @Test
    void overloadedFilterDonationsFiltersByCategoryAndStatus() {
        Donation fruits = new Donation(
                "Banana", FoodCategory.FRUITS.getLabel(), 30, "Stall",
                LocalDate.now().plusDays(3).toString());
        Donation expiredBakery = new Donation(
                "Bun", FoodCategory.BAKERY.getLabel(), 10, "Bake",
                LocalDate.now().minusDays(1).toString());
        when(repository.findAll()).thenReturn(List.of(fruits, expiredBakery));

        assertEquals(1, service.filterDonations(FoodCategory.FRUITS.getLabel()).size());
        assertEquals(1, service.filterDonations(DonationStatus.AVAILABLE).size());
        assertEquals(1, service.filterDonations(FoodCategory.FRUITS.getLabel(), DonationStatus.AVAILABLE).size());
        assertEquals(0, service.filterDonations(FoodCategory.BAKERY.getLabel(), DonationStatus.AVAILABLE).size());
    }
}
