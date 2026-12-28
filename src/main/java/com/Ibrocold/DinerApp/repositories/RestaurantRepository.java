package com.Ibrocold.DinerApp.repositories;

import com.Ibrocold.DinerApp.entities.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant,Long> {

    Boolean existsByRestaurantId(Long Id);
    Optional<Restaurant> findRestaurantByNameAndZipCode(String name, String zipCode);
    List<Restaurant> findByZipCodeAndPeanutScoreGreaterThanOrderByPeanutScoreDesc(String zipCode,Double score);
    List<Restaurant> findByZipCodeAndEggScoreGreaterThanOrderByEggScoreDesc(String zipCode,Double score);;
    List<Restaurant> findByZipCodeAndDairyScoreGreaterThanOrderByDairyScoreDesc(String zipCode,Double score);


}
