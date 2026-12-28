package com.Ibrocold.DinerApp.controllers;

import com.Ibrocold.DinerApp.entities.Restaurant;
import com.Ibrocold.DinerApp.entities.User;
import com.Ibrocold.DinerApp.repositories.RestaurantRepository;
import com.Ibrocold.DinerApp.repositories.UserRepository;
import com.Ibrocold.DinerApp.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class UserController {

    UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }


    @GetMapping("/users/{name}")
    public User getUserByName(@PathVariable String name){
        return userService.getUserByName(name);
    }


    @GetMapping("/users")
    public List<User> getAllUsers(){
        return this.userService.getAllUsers();
    }



}
