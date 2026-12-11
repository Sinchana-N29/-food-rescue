package com.foodrescue.javafx.examplefeature;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodRequestRepository extends JpaRepository<FoodRequest, Integer> {

}