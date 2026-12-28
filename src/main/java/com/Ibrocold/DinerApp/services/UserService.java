package com.Ibrocold.DinerApp.services;

import com.Ibrocold.DinerApp.entities.User;
import com.Ibrocold.DinerApp.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(final UserRepository userRepository){
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(User newUser){
        if (newUser.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Name cannot be null");
        }
        Optional<User> findUserOptional = this.userRepository.findByName(newUser.getName());
        if(findUserOptional.isPresent()){
           throw new ResponseStatusException(HttpStatus.CONFLICT,"User with the name " + newUser.getName() + " exists already");
        }
        User createdUser = this.userRepository.save(newUser);
        return createdUser;
    }

    @Transactional
    public User updateUser(User newUser){
        if (newUser.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Name cannot be null");
        };
        Optional<User> existingUserOptional = this.userRepository.findByName(newUser.getName());
        if(existingUserOptional.isEmpty()){
           throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with the name " + newUser.getName() + " does not exist");
        };
        User existingUser = existingUserOptional.get();
        existingUser.setCity(newUser.getCity());
        existingUser.setDairyInterested(newUser.getDairyInterested());
        existingUser.setEggInterested(newUser.getEggInterested());
        existingUser.setPeanutInterested(newUser.getPeanutInterested());
        existingUser.setState(newUser.getState());
        existingUser.setZipCode(newUser.getZipCode());
        User updatedUser = this.userRepository.save(existingUser);
        return updatedUser;

    }
    public User getUserByName(String name) {
        if (name.isBlank()) {
           throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Name cannot be null");
        }
        Optional<User> getUserByNameOptional = this.userRepository.findByName(name);
        if (getUserByNameOptional.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User with the name " + name + " does not exist");
        }
        return getUserByNameOptional.get();
    }
    public boolean existsByName(String name){
        return this.userRepository.findByName(name).isPresent();
    }
    public List<User> getAllUsers(){
        return this.userRepository.findAll();
    }
}
