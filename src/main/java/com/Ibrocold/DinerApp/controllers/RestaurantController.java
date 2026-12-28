package com.Ibrocold.DinerApp.controllers;

import com.Ibrocold.DinerApp.entities.Restaurant;
import com.Ibrocold.DinerApp.repositories.RestaurantRepository;
import com.Ibrocold.DinerApp.services.RestaurantService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RestaurantController {

    RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService){
        this.restaurantService = restaurantService;
    }

    @GetMapping("/restaurants/{id}")
    public Restaurant getRestaurant(@PathVariable Long id){
        return this.restaurantService.getRestaurantById(id);
    }

    @GetMapping("/restaurants")
    public List<Restaurant> getRestaurantByZipCodeAndDairyAllergy(@RequestParam String zipCode, @RequestParam String allergy){
        return this.restaurantService.getRestaurantByZipCodeAndDairyScore(zipCode,allergy);
    }
}
