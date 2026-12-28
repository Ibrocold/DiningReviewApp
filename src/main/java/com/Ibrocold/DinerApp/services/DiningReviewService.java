package com.Ibrocold.DinerApp.services;

import com.Ibrocold.DinerApp.entities.AdminReview;
import com.Ibrocold.DinerApp.entities.DiningReview;
import com.Ibrocold.DinerApp.entities.Status;
import com.Ibrocold.DinerApp.repositories.DiningReviewRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class DiningReviewService {

    private final DiningReviewRepository diningReviewRepository;
    private final UserService userService;
    private final RestaurantService restaurantService;


    public DiningReviewService(DiningReviewRepository diningReviewRepository,UserService userService, RestaurantService restaurantService){
        this.diningReviewRepository = diningReviewRepository;
        this.userService = userService;
        this.restaurantService= restaurantService;
    }

    @Transactional
    public DiningReview createReview(DiningReview diningReview){
        if(!userService.existsByName(diningReview.getDisplayName())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"User does not exist");
        }
        if(!restaurantService.existsByRestaurantId(diningReview.getRestaurantId())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Restaurant does not exist");
        }
        if (diningReview.getDairy() != null){
                if(diningReview.getDairy()<1||diningReview.getDairy()>5) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Value");
                }
        }
        if (diningReview.getEgg() != null){
            if(diningReview.getEgg()<1||diningReview.getEgg()>5) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Value");
            }
        }
        if (diningReview.getPeanut() != null){
            if(diningReview.getPeanut()<1||diningReview.getPeanut()>5) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Value");
            }
        }
        
        diningReview.setStatus(Status.PENDING);
        return this.diningReviewRepository.save(diningReview);
    }

    public List<DiningReview> getAllPendingReview(){
        return this.diningReviewRepository.findByStatus(Status.PENDING);
    }


    @Transactional
    public DiningReview reviewRequest(Long Id,AdminReview adminReview){
        if(adminReview==null||adminReview.getApproveReview()==null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Admin review is invalid");
        }
        Optional<DiningReview> optionalDiningReview =  this.diningReviewRepository.findById(Id);
        if(optionalDiningReview.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Review with "+ Id + " does not exist");
        }
        DiningReview retrievedReview = optionalDiningReview.get();
        if(adminReview.getApproveReview()){
            retrievedReview.setStatus(Status.APPROVED);
            this.diningReviewRepository.save(retrievedReview);
            List<DiningReview> approvedReviews = this.getAllApprovedStatusByRestaurantId(retrievedReview.getRestaurantId());
            this.restaurantService.setScores(approvedReviews,retrievedReview.getRestaurantId());
            return retrievedReview;
        }
        retrievedReview.setStatus(Status.REJECTED);
        return this.diningReviewRepository.save(retrievedReview);
    }

    public List<DiningReview> getAllApprovedStatusByRestaurantId(Long Id){
        return this.diningReviewRepository.findByStatusAndRestaurantId(Status.APPROVED,Id);
    }

    public DiningReview getReview(Long id){
        Optional<DiningReview> optionalDiningReview= this.diningReviewRepository.findById(id);
        if(optionalDiningReview.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review with the requested "+ id + " not found");
        }
        return optionalDiningReview.get();
    }
    public DiningReview updateReview(DiningReview diningReview, Long id){
        Optional<DiningReview> optionalDiningReview= this.diningReviewRepository.findById(id);
        if(optionalDiningReview.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review with the requested "+ id + " not found");
        }
        DiningReview reviewFound = optionalDiningReview.get();
        reviewFound.setStatus(diningReview.getStatus());
        reviewFound.setCommentary(diningReview.getCommentary());
        reviewFound.setDairy(diningReview.getDairy());
        reviewFound.setPeanut(diningReview.getPeanut());
        reviewFound.setEgg(diningReview.getEgg());

        return this.diningReviewRepository.save(reviewFound);
    }

}
