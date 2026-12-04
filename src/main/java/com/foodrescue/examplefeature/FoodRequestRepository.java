package com.foodrescue.examplefeature;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRequestRepository
        extends JpaRepository<FoodRequest, Integer> {

}