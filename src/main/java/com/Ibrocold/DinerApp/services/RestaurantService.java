package com.Ibrocold.DinerApp.services;

import com.Ibrocold.DinerApp.entities.DiningReview;
import com.Ibrocold.DinerApp.entities.Restaurant;
import com.Ibrocold.DinerApp.repositories.RestaurantRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {

   private final RestaurantRepository restaurantRepository;
   private static final double MIN_SCORE = 0;

    public RestaurantService(RestaurantRepository restaurantRepository){
        this.restaurantRepository = restaurantRepository;
    }

    public boolean existsByRestaurantId(Long restaurantId){
        return this.restaurantRepository.existsByRestaurantId(restaurantId);
    }

    @Transactional
    public Restaurant createRestaurant(Restaurant restaurant){
        if(restaurant.getName()== null||restaurant.getName().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Name");
        }
        if(restaurant.getZipCode()==null || restaurant.getZipCode().isBlank()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ZipCode");
        }
        restaurant.setAverageOverallScore(null);
        restaurant.setDairyScore(null);
        restaurant.setEggScore(null);
        restaurant.setPeanutScore(null);
        Optional<Restaurant> optionalExistingRestaurant = this.restaurantRepository.findRestaurantByNameAndZipCode(restaurant.getName(),restaurant.getZipCode());
        if(optionalExistingRestaurant.isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Restaurant with "+ restaurant.getName() + " exists already");
        }
        return this.restaurantRepository.save(restaurant);
    }


    public Restaurant getRestaurantById(Long restaurantId){
        Optional<Restaurant> existingRestaurant = this.restaurantRepository.findById(restaurantId);
        if(existingRestaurant.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant with " + restaurantId + " not found");
        }
        return existingRestaurant.get();
    }
    public List<Restaurant> getRestaurantByZipCodeAndPeanutScore(String zipCode){
        return this.restaurantRepository.findByZipCodeAndPeanutScoreGreaterThanOrderByPeanutScoreDesc(zipCode, MIN_SCORE);
    }

    public List<Restaurant> getRestaurantByZipCodeAndEggScore(String zipCode){

        return this.restaurantRepository.findByZipCodeAndEggScoreGreaterThanOrderByEggScoreDesc(zipCode, MIN_SCORE);
    }
    public List<Restaurant> getRestaurantByZipCodeAndDairyScore(String zipCode,String allergy){
        return this.restaurantRepository.findByZipCodeAndDairyScoreGreaterThanOrderByDairyScoreDesc(zipCode, MIN_SCORE);
    }

    @Transactional
    public void setScores(List<DiningReview> reviews, Long id){
        int peanutCount= 0;
        int dairyCount = 0;
        int eggCount= 0;

        double peanutSum=0;
        double dairySum=0;
        double eggSum=0;
        Double totalScore = 0.00;
        Double totalCount = 0.00;

        Double peanutAverage=0.00;
        Double dairyAverage=0.00;
        Double eggAverage=0.00;
        Double restaurantAverage=0.00;


        for(DiningReview review: reviews){
            if(review.getDairy()!=null){
                dairyCount++;
                dairySum+=review.getDairy();
            }
            if(review.getEgg()!=null){
                eggCount++;
                eggSum+=review.getEgg();
            }
            if(review.getPeanut()!=null){
                peanutCount++;
                peanutSum+=review.getPeanut();
            }
        }
        if(peanutCount==0){
            peanutAverage = null;
        } else {
            peanutAverage=peanutSum/peanutCount;
            totalScore+=peanutSum;
            totalCount+=peanutCount;
        }

        if(eggCount==0){
            eggAverage = null;
        } else{
            eggAverage=eggSum/eggCount;
            totalScore+=eggSum;
            totalCount+=eggCount;
        }

        if(dairyCount==0){
            dairyAverage = null;
        } else {
            dairyAverage=dairySum/dairyCount;
            totalScore+=dairySum;
            totalCount+=dairyCount;
        }
        if(totalCount == 0){
             restaurantAverage= null;
        } else {restaurantAverage= totalScore/totalCount;}

        Restaurant newRestaurant = this.getRestaurantById(id);

        if(eggAverage != null){
            newRestaurant.setEggScore(Math.round(eggAverage*100.0)/100.0);
        }else{newRestaurant.setEggScore(eggAverage);}

        if(dairyAverage != null){
            newRestaurant.setDairyScore(Math.round(dairyAverage*100.0)/100.0);
        }else{newRestaurant.setDairyScore(dairyAverage);}

        if(restaurantAverage != null){
            newRestaurant.setAverageOverallScore(Math.round(restaurantAverage*100.0)/100.0);
        }else{newRestaurant.setAverageOverallScore(restaurantAverage);}

        if(peanutAverage != null){
            newRestaurant.setPeanutScore(Math.round(peanutAverage*100.0)/100.0);
        }else{newRestaurant.setPeanutScore(peanutAverage);}

        this.restaurantRepository.save(newRestaurant);
    }

}
